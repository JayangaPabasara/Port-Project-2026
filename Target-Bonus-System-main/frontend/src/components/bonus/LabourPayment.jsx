import React, { useEffect, useRef, useState } from "react";
import api from "../../utils/axiosConfig";
import useCurrentUser from "../../utils/useCurrentUser";
import {
  CheckCircle,
  AlertCircle,
  Search,
  X,
  Calculator,
  Loader2,
} from "lucide-react";
import ConfirmModal from "../layout/ConfirmModal";
import Pagination from "../layout/Pagination";

const PAGE_SIZE = 10;

const MONTH_NAMES = [
  "January",
  "February",
  "March",
  "April",
  "May",
  "June",
  "July",
  "August",
  "September",
  "October",
  "November",
  "December",
];

const now = new Date();
const currentMonth = now.getMonth() + 1;
const currentYear = now.getFullYear();
const YEAR_OPTIONS = [
  currentYear - 2,
  currentYear - 1,
  currentYear,
  currentYear + 1,
];

const getMonthName = (m) => MONTH_NAMES[m - 1];

const LabourPayment = () => {
  const { isAdmin } = useCurrentUser();

  const [month, setMonth] = useState(currentMonth);
  const [year, setYear] = useState(currentYear);

  const [empNoFilter, setEmpNoFilter] = useState(null);
  const [empSearchQuery, setEmpSearchQuery] = useState("");
  const [empSearchResults, setEmpSearchResults] = useState([]);
  const [showEmpResults, setShowEmpResults] = useState(false);
  const debounceRef = useRef(null);

  const [nameFilter, setNameFilter] = useState("");
  const [payOfficeFilter, setPayOfficeFilter] = useState("");
  const [payOffices, setPayOffices] = useState([]);

  const [shifts, setShifts] = useState([]);
  const [loadingShifts, setLoadingShifts] = useState(true);
  const [calculating, setCalculating] = useState(false);
  const [status, setStatus] = useState({ success: "", error: "" });

  const [savedResults, setSavedResults] = useState([]);
  const [alreadyProcessed, setAlreadyProcessed] = useState(false);
  const [processedInfo, setProcessedInfo] = useState("");
  const [currentPage, setCurrentPage] = useState(1);

  const [confirmModal, setConfirmModal] = useState({
    open: false, title: '', message: '', onConfirm: null,
    variant: 'danger', icon: 'delete', confirmText: 'Delete', cancelText: 'Cancel'
  });

  const openConfirm = ({ title, message, variant = 'danger', icon = 'delete',
                         confirmText = 'Delete', onConfirm }) => {
    setConfirmModal({ open: true, title, message, variant, icon, confirmText, cancelText: 'Cancel', onConfirm });
  };
  const closeConfirm = () => setConfirmModal((m) => ({ ...m, open: false }));

  useEffect(() => {
    fetchPayOffices();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  useEffect(() => {
    fetchShifts();
    checkIfProcessed();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [month, year]);

  useEffect(() => {
    if (debounceRef.current) clearTimeout(debounceRef.current);
    if (empSearchQuery.trim().length < 2) {
      setEmpSearchResults([]);
      return;
    }
    debounceRef.current = setTimeout(() => {
      searchEmployees(empSearchQuery.trim());
    }, 300);
    return () => clearTimeout(debounceRef.current);
  }, [empSearchQuery]);

  const fetchPayOffices = async () => {
    try {
      const res = await api.get("/api/public/pay-offices");
      setPayOffices(res.data || []);
    } catch (err) {
      console.error("Failed to load pay offices:", err);
    }
  };

  const searchEmployees = async (q) => {
    try {
      const res = await api.get("/api/public/data-entry/employee-search", {
        params: { q },
      });
      setEmpSearchResults(res.data || []);
      setShowEmpResults(true);
    } catch (err) {
      console.error("Employee search failed:", err);
    }
  };

  const fetchShifts = async (overrides = {}) => {
    setLoadingShifts(true);
    setStatus({ success: "", error: "" });
    try {
      const params = {
        month,
        year,
        empNo: empNoFilter?.empNo,
        name: nameFilter.trim() || undefined,
        payOffice: payOfficeFilter || undefined,
        ...overrides,
      };
      const res = await api.get("/api/public/labour-payment/shifts", {
        params,
      });
      setShifts(res.data || []);
      setCurrentPage(1);
    } catch (err) {
      setStatus({
        success: "",
        error: "Could not load shift records. The backend may not be running.",
      });
    } finally {
      setLoadingShifts(false);
    }
  };

  const checkIfProcessed = async () => {
    try {
      const res = await api.get("/api/labour-bonus/results", {
        params: { month, year },
      });
      if (res.data && res.data.length > 0) {
        setAlreadyProcessed(true);
        const first = res.data[0];
        setProcessedInfo(
          `Bonus for ${getMonthName(month)} ${year} was already calculated ` +
            `on ${new Date(first.calculatedAt).toLocaleString()} ` +
            `by ${first.calculatedBy}`
        );
        setSavedResults(res.data);
      } else {
        setAlreadyProcessed(false);
        setProcessedInfo("");
        setSavedResults([]);
      }
    } catch {
      /* ignore — user may not be ADMIN/PAYMENT_OFFICER */
    }
  };

  const handleSelectEmployee = (emp) => {
    setEmpNoFilter(emp);
    setEmpSearchQuery("");
    setEmpSearchResults([]);
    setShowEmpResults(false);
  };

  const clearSelectedEmployee = () => setEmpNoFilter(null);

  const handleApplyFilter = () => {
    fetchShifts();
  };

  const handleReset = () => {
    setEmpNoFilter(null);
    setEmpSearchQuery("");
    setNameFilter("");
    setPayOfficeFilter("");
    fetchShifts({ empNo: undefined, name: undefined, payOffice: undefined });
  };

  const handleCalculate = async () => {
    if (alreadyProcessed) {
      setStatus({
        success: "",
        error: processedInfo + " — Use Reset to recalculate.",
      });
      return;
    }
    setCalculating(true);
    setStatus({ success: "", error: "" });
    try {
      const res = await api.post(
        "/api/labour-bonus/calculate-and-save",
        null,
        { params: { month, year } }
      );
      setSavedResults(res.data || []);
      setAlreadyProcessed(true);
      setProcessedInfo(`Calculated on ${new Date().toLocaleString()}`);
      setStatus({
        success: `Monthly bonus calculated and saved for ${
          (res.data || []).length
        } employee(s).`,
        error: "",
      });
      fetchShifts();
    } catch (err) {
      const msg =
        err.response?.data?.error || "Failed to calculate monthly bonus.";
      setStatus({ success: "", error: msg });
    } finally {
      setCalculating(false);
    }
  };

  const fmt = (v) => (v == null ? "—" : Number(v).toFixed(2));

  const pagedShifts = shifts.slice(
    (currentPage - 1) * PAGE_SIZE,
    currentPage * PAGE_SIZE
  );

  return (
    <div className="min-h-screen bg-[#020617] text-slate-300">
      <div className="max-w-7xl mx-auto px-4 py-12">
        <header className="mb-10">
          <h1 className="text-4xl font-black uppercase italic text-white tracking-tighter">
            Labour{" "}
            <span className="text-transparent bg-clip-text bg-gradient-to-r from-cyan-400 to-purple-500">
              Payment
            </span>
          </h1>
          <p className="text-slate-500">
            Monthly labour bonus calculation from Data Entry records.
          </p>
        </header>

        {status.success && (
          <div className="bg-green-900/20 border border-green-500 rounded-xl p-4 mb-6 text-green-400 flex items-center gap-3">
            <CheckCircle size={20} /> {status.success}
          </div>
        )}
        {status.error && (
          <div className="bg-red-900/20 border border-red-500 rounded-xl p-4 mb-6 text-red-400 flex items-center gap-3">
            <AlertCircle size={20} /> {status.error}
          </div>
        )}

        {/* Filter bar */}
        <div className="bg-[#0f172a] p-8 rounded-3xl border border-slate-800 shadow-2xl mb-10">
          <h2 className="text-cyan-400 font-bold mb-6 uppercase tracking-widest text-sm">
            Filters
          </h2>
          <div className="grid grid-cols-1 md:grid-cols-5 gap-6 items-end">
            <div>
              <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">
                Month
              </label>
              <select
                value={month}
                onChange={(e) => setMonth(Number(e.target.value))}
                className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white"
              >
                {MONTH_NAMES.map((m, idx) => (
                  <option key={m} value={idx + 1}>
                    {m}
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">
                Year
              </label>
              <select
                value={year}
                onChange={(e) => setYear(Number(e.target.value))}
                className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white"
              >
                {YEAR_OPTIONS.map((y) => (
                  <option key={y} value={y}>
                    {y}
                  </option>
                ))}
              </select>
            </div>
            <div className="relative">
              <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">
                Emp No.
              </label>
              {empNoFilter ? (
                <div className="flex items-center gap-2 bg-[#020617] border border-cyan-500/40 rounded-xl px-4 py-3">
                  <span className="text-cyan-400 font-black text-sm">
                    {empNoFilter.empNo}
                  </span>
                  <span className="text-white font-semibold text-sm truncate">
                    {empNoFilter.name}
                  </span>
                  <button
                    type="button"
                    onClick={clearSelectedEmployee}
                    className="ml-auto p-1 text-slate-400 hover:text-white transition-all"
                  >
                    <X size={16} />
                  </button>
                </div>
              ) : (
                <div className="relative">
                  <Search
                    size={16}
                    className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-500"
                  />
                  <input
                    type="text"
                    value={empSearchQuery}
                    onChange={(e) => setEmpSearchQuery(e.target.value)}
                    onFocus={() =>
                      empSearchResults.length > 0 && setShowEmpResults(true)
                    }
                    placeholder="Search emp no / name..."
                    className="w-full bg-[#020617] border border-slate-700 rounded-xl pl-11 pr-4 py-3 focus:border-cyan-500 outline-none text-white"
                  />
                  {showEmpResults && empSearchResults.length > 0 && (
                    <div className="absolute z-20 mt-1 w-full max-h-64 overflow-y-auto bg-[#0f172a] border border-slate-700 rounded-xl shadow-2xl">
                      {empSearchResults.map((emp) => (
                        <button
                          type="button"
                          key={emp.empNo}
                          onClick={() => handleSelectEmployee(emp)}
                          className="w-full text-left px-4 py-3 hover:bg-slate-800 transition-all border-b border-slate-800 last:border-b-0 flex items-center gap-3"
                        >
                          <span className="text-cyan-400 font-black text-sm">
                            [{emp.empNo}]
                          </span>
                          <span className="text-white font-semibold text-sm">
                            {emp.name}
                          </span>
                        </button>
                      ))}
                    </div>
                  )}
                </div>
              )}
            </div>
            <div>
              <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">
                Name
              </label>
              <input
                type="text"
                value={nameFilter}
                onChange={(e) => setNameFilter(e.target.value)}
                placeholder="Employee name"
                className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white"
              />
            </div>
            <div>
              <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">
                Pay Office
              </label>
              <select
                value={payOfficeFilter}
                onChange={(e) => setPayOfficeFilter(e.target.value)}
                className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white"
              >
                <option value="">All offices</option>
                {payOffices.map((o) => (
                  <option key={o.id} value={o.name}>
                    {o.name}
                  </option>
                ))}
              </select>
            </div>
          </div>
          <div className="flex gap-4 pt-6">
            <button
              type="button"
              onClick={handleApplyFilter}
              className="w-fit bg-gradient-to-r from-cyan-500 to-blue-600 px-8 py-2.5 rounded-full font-semibold text-white text-sm tracking-wide shadow-lg shadow-cyan-500/30 hover:shadow-cyan-500/50 hover:-translate-y-0.5 transition-all active:scale-95"
            >
              Apply Filter
            </button>
            <button
              type="button"
              onClick={handleReset}
              className="w-fit border border-slate-600 text-slate-300 px-8 py-2.5 rounded-full font-semibold text-sm tracking-wide hover:bg-slate-800 hover:text-white hover:border-slate-500 transition-all active:scale-95"
            >
              Reset
            </button>
          </div>
        </div>

        {/* Shift records table */}
        <div className="bg-[#0f172a] rounded-[2.5rem] border border-slate-800 overflow-hidden shadow-2xl mb-10">
          <div className="p-8 border-b border-slate-800 bg-slate-800/30">
            <h2 className="text-xl font-black text-white uppercase italic tracking-tighter">
              Shift Records
            </h2>
          </div>
          <div className="overflow-x-auto">
            <table className="w-full text-left">
              <thead className="bg-slate-800/50 text-cyan-400 text-[10px] font-black uppercase tracking-widest">
                <tr>
                  <th className="px-6 py-4">Emp No</th>
                  <th className="px-6 py-4">Name</th>
                  <th className="px-6 py-4">Pay Office</th>
                  <th className="px-6 py-4">Vessel Key</th>
                  <th className="px-6 py-4">Date</th>
                  <th className="px-6 py-4">Shift</th>
                  <th className="px-6 py-4">Start</th>
                  <th className="px-6 py-4">Stop</th>
                  <th className="px-6 py-4">Detention</th>
                  <th className="px-6 py-4">Cargo</th>
                  <th className="px-6 py-4">Tonnage</th>
                  <th className="px-6 py-4">Total Time</th>
                  <th className="px-6 py-4">Target</th>
                  <th className="px-6 py-4">Actual</th>
                  <th className="px-6 py-4">First</th>
                  <th className="px-6 py-4">Second</th>
                  <th className="px-3 py-4">Status</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {loadingShifts ? (
                  <tr>
                    <td
                      colSpan="17"
                      className="px-6 py-8 text-center text-slate-500"
                    >
                      Loading...
                    </td>
                  </tr>
                ) : shifts.length === 0 ? (
                  <tr>
                    <td
                      colSpan="17"
                      className="px-6 py-8 text-center text-slate-500 italic"
                    >
                      No shift records found for this period.
                    </td>
                  </tr>
                ) : (
                  pagedShifts.map((s, idx) => (
                    <tr
                      key={`${s.empNo}-${s.vesselKey}-${idx}`}
                      className="hover:bg-white/5 transition-colors"
                    >
                      <td className="px-6 py-4 font-bold text-white text-sm">
                        {s.empNo}
                      </td>
                      <td className="px-6 py-4 text-sm">{s.employeeName}</td>
                      <td className="px-6 py-4 text-sm">
                        {s.payOffice || "—"}
                      </td>
                      <td className="px-6 py-4 text-sm font-mono text-slate-400">
                        {s.vesselKey}
                      </td>
                      <td className="px-6 py-4 text-sm">{s.dateWorked}</td>
                      <td className="px-6 py-4 text-sm">
                        <span
                          className={`px-2 py-1 rounded-md text-[10px] font-black uppercase ${
                            s.shift === "D"
                              ? "bg-blue-500/20 text-blue-400"
                              : "bg-purple-500/20 text-purple-400"
                          }`}
                        >
                          {s.shift === "D" ? "Day" : "Night"}
                        </span>
                      </td>
                      <td className="px-6 py-4 text-sm">
                        {s.startTime || "—"}
                      </td>
                      <td className="px-6 py-4 text-sm">{s.stopTime || "—"}</td>
                      <td className="px-6 py-4 text-sm">
                        {s.detention ?? "—"}
                      </td>
                      <td className="px-6 py-4 text-sm font-semibold text-cyan-400">
                        {s.cargoCode || "—"}
                      </td>
                      <td className="px-6 py-4 text-sm">{fmt(s.tonnage)}</td>
                      <td className="px-6 py-4 text-sm">{fmt(s.totalTime)}</td>
                      <td className="px-6 py-4 text-sm">{fmt(s.target)}</td>
                      <td className="px-6 py-4 text-sm">{fmt(s.actual)}</td>
                      <td className="px-6 py-4 text-sm text-emerald-400 font-semibold">
                        {fmt(s.first)}
                      </td>
                      <td className="px-6 py-4 text-sm text-amber-400 font-semibold">
                        {fmt(s.second)}
                      </td>
                      <td className="px-3 py-4 text-sm">
                        <span
                          title={s.processedFlag === "P" ? "Processed" : "Pending"}
                          className={`inline-flex items-center justify-center w-7 h-7 rounded-full text-xs font-black ${
                            s.processedFlag === "P"
                              ? "bg-green-500/20 text-green-400 border border-green-500/40"
                              : "bg-slate-700/50 text-slate-500 border border-slate-600"
                          }`}
                        >
                          {s.processedFlag === "P" ? "P" : "—"}
                        </span>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
            <Pagination
              currentPage={currentPage}
              totalItems={shifts.length}
              pageSize={PAGE_SIZE}
              onPageChange={setCurrentPage}
            />
          </div>
        </div>

        {/* Already-processed warning banner */}
        {alreadyProcessed && (
          <div
            className="bg-amber-900/20 border border-amber-500/40 rounded-xl p-4
                    flex items-center justify-between mb-10"
          >
            <div className="flex items-center gap-3 text-amber-400">
              <span className="text-lg">⚠️</span>
              <div>
                <p className="font-bold text-sm">Already Processed</p>
                <p className="text-xs text-amber-300/70">{processedInfo}</p>
              </div>
            </div>
            {isAdmin() && (
              <button
                type="button"
                onClick={() =>
                  openConfirm({
                    title: "Reset Bonus Calculation",
                    message: `This will DELETE the saved bonus records for ${getMonthName(
                      month
                    )} ${year} and un-mark all processed shifts so they can be recalculated. Only do this if bonuses have NOT yet been paid out. This action cannot be undone.`,
                    icon: "reset",
                    variant: "danger",
                    confirmText: "Yes, Reset",
                    onConfirm: async () => {
                      closeConfirm();
                      try {
                        await api.delete("/api/labour-bonus/reset", {
                          params: { month, year },
                        });
                        setAlreadyProcessed(false);
                        setSavedResults([]);
                        setProcessedInfo("");
                        setStatus({
                          success: "Reset complete. You can now recalculate.",
                          error: "",
                        });
                        fetchShifts();
                      } catch (err) {
                        setStatus({
                          success: "",
                          error: err.response?.data?.error || "Reset failed.",
                        });
                      }
                    },
                  })
                }
                className="text-xs text-red-400 border border-red-500/30 px-3 py-1.5
                           rounded-lg hover:bg-red-500/10 transition-all"
              >
                Reset &amp; Recalculate
              </button>
            )}
          </div>
        )}

        {/* Action button */}
        <div className="flex justify-center mb-10">
          <button
            type="button"
            onClick={handleCalculate}
            disabled={calculating}
            className="flex items-center gap-3 bg-gradient-to-r from-emerald-500 to-cyan-600 px-10 py-4 rounded-full font-bold text-white text-sm uppercase tracking-widest shadow-lg shadow-emerald-500/30 hover:shadow-emerald-500/50 hover:-translate-y-0.5 transition-all active:scale-95 disabled:opacity-50 disabled:cursor-not-allowed disabled:hover:translate-y-0"
          >
            {calculating ? (
              <Loader2 size={18} className="animate-spin" />
            ) : (
              <Calculator size={18} />
            )}
            {calculating ? "Calculating..." : "Calculate Monthly Bonus"}
          </button>
        </div>

        {/* Saved bonus results */}
        {savedResults.length > 0 && (
          <div className="space-y-8">
            <h2 className="text-2xl font-black text-white italic uppercase tracking-tighter mb-6">
              BONUS RESULTS — {getMonthName(month)} {year}
              <span className="ml-3 text-xs font-normal text-green-400 bg-green-500/10 border border-green-500/30 px-3 py-1 rounded-full">
                ✓ SAVED TO DATABASE
              </span>
            </h2>
            <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
              {savedResults.map((result) => (
                <div
                  key={result.id}
                  className="bg-[#0f172a] rounded-3xl border border-slate-800 shadow-2xl overflow-hidden"
                >
                  <div className="p-6 border-b border-slate-800 bg-slate-800/30 flex items-center justify-between">
                    <div>
                      <p className="text-white font-black text-lg">
                        [{result.empNo}] {result.empName}
                      </p>
                      <p className="text-slate-500 text-xs uppercase tracking-widest">
                        Pay Office: {result.payOffice || "—"} · {result.shiftCount}{" "}
                        shift(s)
                      </p>
                    </div>
                    <span className="px-3 py-1 rounded-full text-[10px] font-black uppercase bg-cyan-500/10 text-cyan-400 border border-cyan-500/30">
                      {result.status}
                    </span>
                  </div>
                  <div className="p-6 space-y-2">
                    <div className="flex justify-between text-sm">
                      <span className="text-slate-400">Total First:</span>
                      <span className="text-white font-semibold">
                        {fmt(result.sumFirst)}
                      </span>
                    </div>
                    <div className="flex justify-between text-sm">
                      <span className="text-slate-400">Total Second:</span>
                      <span className="text-white font-semibold">
                        {fmt(result.sumSecond)}
                      </span>
                    </div>
                    <div className="flex justify-between text-sm">
                      <span className="text-slate-400">
                        Slab 1 (First × 0.50):
                      </span>
                      <span className="text-white font-semibold">
                        {fmt(result.slab1Bonus)}
                      </span>
                    </div>
                    <div className="flex justify-between text-sm">
                      <span className="text-slate-400">
                        Slab 2 (Second × 0.75):
                      </span>
                      <span className="text-white font-semibold">
                        {fmt(result.slab2Bonus)}
                      </span>
                    </div>
                    <div className="flex justify-between items-center pt-3 mt-3 border-t border-slate-800">
                      <span className="text-slate-300 font-bold uppercase text-xs tracking-widest">
                        Grand Total
                      </span>
                      <span className="text-transparent bg-clip-text bg-gradient-to-r from-cyan-400 to-emerald-400 font-black text-2xl">
                        Rs. {fmt(result.grandTotal)}
                      </span>
                    </div>
                    {result.calculatedAt && (
                      <p className="text-slate-600 text-[11px] pt-2">
                        Calculated {new Date(result.calculatedAt).toLocaleString()}{" "}
                        by {result.calculatedBy}
                      </p>
                    )}
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

      </div>

      <ConfirmModal {...confirmModal} onCancel={closeConfirm} />
    </div>
  );
};

export default LabourPayment;
