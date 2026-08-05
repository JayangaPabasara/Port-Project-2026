import React, { useEffect, useMemo, useRef, useState } from 'react';
import api from '../../utils/axiosConfig';
import useCurrentUser from '../../utils/useCurrentUser';
import { CheckCircle, AlertCircle, Plus, Trash2, Edit2, X, Search, Lock, ArrowRightLeft } from 'lucide-react';
import ConfirmModal from '../layout/ConfirmModal';
import Pagination from '../layout/Pagination';

const PAGE_SIZE = 10;

const todayStr = () => new Date().toISOString().split('T')[0];

const MONTH_NAMES = [
  'January', 'February', 'March', 'April', 'May', 'June',
  'July', 'August', 'September', 'October', 'November', 'December',
];
const now = new Date();
const currentMonth = now.getMonth() + 1;
const currentYear = now.getFullYear();
const YEAR_OPTIONS = [currentYear - 2, currentYear - 1, currentYear, currentYear + 1];

const ManpowerEntry = () => {
  useCurrentUser();
  const [activeTab, setActiveTab] = useState('labor');

  return (
    <div className="min-h-screen bg-[#020617] text-slate-300">
      <div className="max-w-7xl mx-auto px-4 py-12">
        <header className="mb-10">
          <h1 className="text-4xl font-black uppercase italic text-white tracking-tighter">
            Manpower <span className="text-transparent bg-clip-text bg-gradient-to-r from-cyan-400 to-purple-500">Entry</span>
          </h1>
          <p className="text-slate-500">Assign labour and non-labour manpower to vessel shifts.</p>
        </header>

        {/* Sliding pill tab toggle — matches the hand-drawn sketch */}
        <div className="flex items-center justify-center mb-10">
          <div className="relative inline-flex bg-slate-800/80 rounded-full p-1
                          border border-slate-700/60 shadow-inner">

            {/* Sliding highlight thumb */}
            <div
              className="absolute top-1 bottom-1 rounded-full
                         bg-gradient-to-r from-cyan-500 to-blue-600
                         shadow-lg shadow-cyan-500/40
                         transition-all duration-300 ease-in-out"
              style={{
                left:  activeTab === 'labor' ? '4px' : '50%',
                right: activeTab === 'labor' ? '50%' : '4px',
              }}
            />

            {/* Labor side */}
            <button
              onClick={() => setActiveTab('labor')}
              className={`relative z-10 px-8 py-2.5 rounded-full font-bold text-sm
                          tracking-wide transition-colors duration-200 select-none
                          ${activeTab === 'labor' ? 'text-white' : 'text-slate-400 hover:text-slate-200'}`}
            >
              Labor
            </button>

            {/* Non-Labor side */}
            <button
              onClick={() => setActiveTab('non-labor')}
              className={`relative z-10 px-8 py-2.5 rounded-full font-bold text-sm
                          tracking-wide transition-colors duration-200 select-none
                          ${activeTab === 'non-labor' ? 'text-white' : 'text-slate-400 hover:text-slate-200'}`}
            >
              Non-Labor
            </button>

          </div>
        </div>

        {activeTab === 'labor' ? <LaborTab /> : <NonLaborTab />}
      </div>
    </div>
  );
};

const nonLabourEmptyForm = {
  workDate: todayStr(),
  firstSlab: '',
  secondSlab: '',
};

const NonLaborTab = () => {
  const [form, setForm] = useState(nonLabourEmptyForm);
  const [selectedEmployee, setSelectedEmployee] = useState(null);
  const [searchQuery, setSearchQuery] = useState('');
  const [searchResults, setSearchResults] = useState([]);
  const [showResults, setShowResults] = useState(false);
  const debounceRef = useRef(null);

  const [bonusPreview, setBonusPreview] = useState('0.00');

  const [editingId, setEditingId] = useState(null);

  const [filterMonth, setFilterMonth] = useState(currentMonth);
  const [filterYear, setFilterYear] = useState(currentYear);
  const [entries, setEntries] = useState([]);
  const [loading, setLoading] = useState(false);
  const [loaded, setLoaded] = useState(false);
  const [currentPage, setCurrentPage] = useState(1);

  const [status, setStatus] = useState({ success: '', error: '' });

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
    const first = parseFloat(form.firstSlab);
    const second = parseFloat(form.secondSlab);
    const f = Number.isFinite(first) ? first : 0;
    const s = Number.isFinite(second) ? second : 0;
    setBonusPreview((f * 0.5 + s * 0.75).toFixed(2));
  }, [form.firstSlab, form.secondSlab]);

  useEffect(() => {
    if (debounceRef.current) clearTimeout(debounceRef.current);
    if (searchQuery.trim().length < 2) {
      setSearchResults([]);
      return;
    }
    debounceRef.current = setTimeout(() => {
      searchEmployees(searchQuery.trim());
    }, 300);
    return () => clearTimeout(debounceRef.current);
  }, [searchQuery]);

  const searchEmployees = async (q) => {
    try {
      const res = await api.get('/api/public/data-entry/employee-search', { params: { q } });
      setSearchResults(res.data || []);
      setShowResults(true);
    } catch (err) {
      setStatus((prev) => ({ ...prev, error: 'Employee search failed.' }));
    }
  };

  const handleSelectEmployee = (emp) => {
    setSelectedEmployee(emp);
    setSearchQuery('');
    setSearchResults([]);
    setShowResults(false);
  };

  const clearSelectedEmployee = () => {
    setSelectedEmployee(null);
  };

  const handleChange = (field, value) => {
    setForm((prev) => ({ ...prev, [field]: value }));
  };

  const resetForm = () => {
    setForm(nonLabourEmptyForm);
    setSelectedEmployee(null);
    setSearchQuery('');
    setSearchResults([]);
  };

  const fetchEntries = async (month = filterMonth, year = filterYear) => {
    setLoading(true);
    setLoaded(true);
    try {
      const res = await api.get('/api/public/data-entry/non-labour-entries', {
        params: { month, year },
      });
      setEntries(res.data || []);
      setCurrentPage(1);
    } catch (err) {
      setStatus((prev) => ({
        ...prev,
        error: "Could not load non-labour entries. The backend may not be running.",
      }));
    } finally {
      setLoading(false);
    }
  };

  const handleEdit = (entry) => {
    setEditingId(entry.id);
    setForm({
      workDate: entry.workDate,
      firstSlab: entry.firstSlab != null ? String(entry.firstSlab) : '',
      secondSlab: entry.secondSlab != null ? String(entry.secondSlab) : '',
    });
    setSelectedEmployee({ empNo: entry.empNo, name: entry.empName });
    setSearchQuery('');
    setSearchResults([]);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handleCancelEdit = () => {
    setEditingId(null);
    resetForm();
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setStatus({ success: '', error: '' });

    if (!selectedEmployee) {
      setStatus({ success: '', error: 'Please select an employee.' });
      return;
    }
    if (!form.workDate || form.firstSlab === '' || form.secondSlab === '') {
      setStatus({ success: '', error: 'Work Date, First Slab and Second Slab are required.' });
      return;
    }

    const payload = {
      empNo: selectedEmployee.empNo,
      workDate: form.workDate,
      firstSlab: parseFloat(form.firstSlab),
      secondSlab: parseFloat(form.secondSlab),
    };

    try {
      if (editingId) {
        await api.put(`/api/non-labour-entries/${editingId}`, payload);
        setStatus({ success: 'Non-Labour entry updated!', error: '' });
        setEditingId(null);
      } else {
        await api.post('/api/non-labour-entries', payload);
        setStatus({ success: 'Non-Labour entry added successfully!', error: '' });
      }
      resetForm();
      if (loaded) fetchEntries();
      setTimeout(() => setStatus((p) => ({ ...p, success: '' })), 3000);
    } catch (err) {
      setStatus({
        success: '',
        error: err.response?.data?.error || 'Failed to save non-labour entry.',
      });
    }
  };

  const handleDelete = (id) => {
    openConfirm({
      title: 'Delete Non-Labour Entry',
      message: 'This entry will be permanently removed. This action cannot be undone.',
      icon: 'delete',
      variant: 'danger',
      confirmText: 'Delete',
      onConfirm: async () => {
        closeConfirm();
        setStatus({ success: '', error: '' });
        try {
          await api.delete(`/api/non-labour-entries/${id}`);
          setStatus({ success: 'Non-Labour entry deleted.', error: '' });
          fetchEntries();
          setTimeout(() => setStatus((p) => ({ ...p, success: '' })), 3000);
        } catch (err) {
          setStatus({
            success: '',
            error: err.response?.data?.error || 'Failed to delete non-labour entry.',
          });
        }
      },
    });
  };

  const pagedEntries = entries.slice((currentPage - 1) * PAGE_SIZE, currentPage * PAGE_SIZE);

  return (
    <div>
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

      {/* Form */}
      <div className="bg-[#0f172a] p-8 rounded-3xl border border-slate-800 shadow-2xl mb-10">
        <h2 className="text-cyan-400 font-bold mb-6 flex items-center gap-2 uppercase tracking-widest text-sm">
          {editingId ? <Edit2 size={20} /> : <Plus size={20} />} {editingId ? 'Edit Non-Labour Entry' : 'Add Non-Labour Entry'}
        </h2>
        <form onSubmit={handleSubmit} className="space-y-6">

          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div className="relative">
              <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Employee No. *</label>
              {selectedEmployee ? (
                <div className="flex items-center gap-3 bg-[#020617] border border-cyan-500/40 rounded-xl px-4 py-3">
                  <span className="text-cyan-400 font-black text-sm">{selectedEmployee.empNo}</span>
                  <span className="text-white font-semibold text-sm">{selectedEmployee.name}</span>
                  {selectedEmployee.designation && (
                    <span className="text-slate-500 text-xs">({selectedEmployee.designation})</span>
                  )}
                  <button
                    type="button"
                    onClick={clearSelectedEmployee}
                    className="ml-auto p-1 text-slate-400 hover:text-white transition-all"
                    title="Clear selection"
                  >
                    <X size={16} />
                  </button>
                </div>
              ) : (
                <div className="relative">
                  <div className="relative">
                    <Search size={16} className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-500" />
                    <input
                      type="text"
                      value={searchQuery}
                      onChange={(e) => setSearchQuery(e.target.value)}
                      onFocus={() => searchResults.length > 0 && setShowResults(true)}
                      placeholder="Type employee number or name (min. 2 characters)..."
                      className="w-full bg-[#020617] border border-slate-700 rounded-xl pl-11 pr-4 py-3 focus:border-cyan-500 outline-none text-white"
                    />
                  </div>
                  {showResults && searchResults.length > 0 && (
                    <div className="absolute z-20 mt-1 w-full max-h-64 overflow-y-auto bg-[#0f172a] border border-slate-700 rounded-xl shadow-2xl">
                      {searchResults.map((emp) => (
                        <button
                          type="button"
                          key={emp.empNo}
                          onClick={() => handleSelectEmployee(emp)}
                          className="w-full text-left px-4 py-3 hover:bg-slate-800 transition-all border-b border-slate-800 last:border-b-0 flex items-center gap-3"
                        >
                          <span className="text-cyan-400 font-black text-sm">[{emp.empNo}]</span>
                          <span className="text-white font-semibold text-sm">{emp.name}</span>
                          {emp.designation && <span className="text-slate-500 text-xs ml-auto">{emp.designation}</span>}
                        </button>
                      ))}
                    </div>
                  )}
                </div>
              )}
            </div>

            <div>
              <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Work Date *</label>
              <input
                type="date" value={form.workDate}
                onChange={(e) => handleChange('workDate', e.target.value)}
                max={new Date().toISOString().split('T')[0]}
                style={{ colorScheme: 'dark' }}
                className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white font-bold"
              />
            </div>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">First Slab *</label>
              <input
                type="number" step="0.01" value={form.firstSlab}
                onChange={(e) => handleChange('firstSlab', e.target.value)}
                placeholder="e.g. 24.00"
                className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white"
              />
            </div>
            <div>
              <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Second Slab *</label>
              <input
                type="number" step="0.01" value={form.secondSlab}
                onChange={(e) => handleChange('secondSlab', e.target.value)}
                placeholder="e.g. 409.50"
                className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white"
              />
            </div>
          </div>

          <div className="border-t border-slate-800 pt-6">
            <p className="text-xs text-slate-500 uppercase font-bold mb-2">Live Bonus Preview</p>
            <p className="text-cyan-400 font-black text-lg">
              (First &times; 0.50) + (Second &times; 0.75) = Rs. {bonusPreview}
            </p>
          </div>

          <div className="flex justify-start gap-4 pt-2">
            <button
              type="submit"
              className="w-fit bg-gradient-to-r from-cyan-500 to-blue-600 px-8 py-2.5 rounded-full font-semibold text-white text-sm tracking-wide shadow-lg shadow-cyan-500/30 hover:shadow-cyan-500/50 hover:-translate-y-0.5 transition-all active:scale-95"
            >
              {editingId ? 'Update Entry' : 'Add Entry'}
            </button>
            {editingId && (
              <button
                type="button"
                onClick={handleCancelEdit}
                className="w-fit border border-slate-600 text-slate-300 px-8 py-2.5 rounded-full font-semibold text-sm tracking-wide hover:bg-slate-800 hover:text-white transition-all active:scale-95"
              >
                Cancel Edit
              </button>
            )}
          </div>
        </form>
      </div>

      {/* Filter row */}
      <div className="flex flex-wrap items-center gap-3 mb-6">
        <select
          value={filterMonth}
          onChange={(e) => setFilterMonth(Number(e.target.value))}
          className="bg-[#020617] border border-slate-700 rounded-xl px-4 py-2.5 focus:border-cyan-500 outline-none text-white text-sm"
        >
          {MONTH_NAMES.map((m, idx) => (
            <option key={m} value={idx + 1}>{m}</option>
          ))}
        </select>
        <select
          value={filterYear}
          onChange={(e) => setFilterYear(Number(e.target.value))}
          className="bg-[#020617] border border-slate-700 rounded-xl px-4 py-2.5 focus:border-cyan-500 outline-none text-white text-sm"
        >
          {YEAR_OPTIONS.map((y) => (
            <option key={y} value={y}>{y}</option>
          ))}
        </select>
        <button
          type="button"
          onClick={() => fetchEntries()}
          className="bg-gradient-to-r from-cyan-500 to-blue-600 px-6 py-2.5 rounded-full font-semibold text-white text-sm tracking-wide shadow-lg shadow-cyan-500/30 hover:shadow-cyan-500/50 transition-all active:scale-95"
        >
          Load
        </button>
      </div>

      {/* Entries table */}
      <div className="bg-[#0f172a] rounded-[2.5rem] border border-slate-800 overflow-hidden shadow-2xl">
        <div className="p-8 border-b border-slate-800 bg-slate-800/30">
          <h2 className="text-xl font-black text-white uppercase italic tracking-tighter">
            Non-Labour Entries
          </h2>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full text-left">
            <thead className="bg-slate-800/50 text-cyan-400 text-[10px] font-black uppercase tracking-widest">
              <tr>
                <th className="px-6 py-4">Emp No</th>
                <th className="px-6 py-4">Service No</th>
                <th className="px-6 py-4">Emp Name</th>
                <th className="px-6 py-4">Work Date</th>
                <th className="px-6 py-4">First Slab</th>
                <th className="px-6 py-4">Second Slab</th>
                <th className="px-6 py-4 text-center">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800">
              {!loaded ? (
                <tr><td colSpan="7" className="px-6 py-8 text-center text-slate-500 italic">
                  Select a month and click "Load".
                </td></tr>
              ) : loading ? (
                <tr><td colSpan="7" className="px-6 py-8 text-center text-slate-500">Loading...</td></tr>
              ) : entries.length === 0 ? (
                <tr><td colSpan="7" className="px-6 py-8 text-center text-slate-500 italic">
                  No non-labour entries recorded for this month.
                </td></tr>
              ) : (
                pagedEntries.map((entry) => (
                  <tr key={entry.id} className="hover:bg-white/5 transition-colors">
                    <td className="px-6 py-4 font-bold text-white text-sm">{entry.empNo}</td>
                    <td className="px-6 py-4 text-sm">{entry.serviceToken || '—'}</td>
                    <td className="px-6 py-4 text-sm">{entry.empName || '—'}</td>
                    <td className="px-6 py-4 text-sm">{entry.workDate}</td>
                    <td className="px-6 py-4 text-sm">{Number(entry.firstSlab).toFixed(2)}</td>
                    <td className="px-6 py-4 text-sm">{Number(entry.secondSlab).toFixed(2)}</td>
                    <td className="px-6 py-4 text-center">
                      <div className="flex items-center justify-center gap-1">
                        <button
                          onClick={() => handleEdit(entry)}
                          disabled={entry.processedFlag === 'P'}
                          className="p-2 text-cyan-400 hover:bg-cyan-500/10 rounded-lg transition-all active:scale-90 disabled:opacity-30 disabled:cursor-not-allowed"
                          title="Edit"
                        >
                          <Edit2 size={18} />
                        </button>
                        <button
                          onClick={() => handleDelete(entry.id)}
                          disabled={entry.processedFlag === 'P'}
                          className="p-2 text-red-500 hover:bg-red-500/10 rounded-lg transition-all active:scale-90 disabled:opacity-30 disabled:cursor-not-allowed"
                          title="Delete"
                        >
                          <Trash2 size={18} />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
          <Pagination
            currentPage={currentPage}
            totalItems={entries.length}
            pageSize={PAGE_SIZE}
            onPageChange={setCurrentPage}
          />
        </div>
      </div>

      <ConfirmModal {...confirmModal} onCancel={closeConfirm} />
    </div>
  );
};

const LaborTab = () => {
  const [vesselNos, setVesselNos] = useState([]);
  const [hatches, setHatches] = useState([]);
  const [shifts, setShifts] = useState([]);
  const [roster, setRoster] = useState([]);
  const [loadingRoster, setLoadingRoster] = useState(false);
  const [status, setStatus] = useState({ success: '', error: '' });

  const [form, setForm] = useState({
    vesselNo: '',
    gangHatchNo: '',
    dateWorked: todayStr(),
    shift: '',
    shiftLetter: 'A',
  });

  const [selectedEmployee, setSelectedEmployee] = useState(null);
  const [searchQuery, setSearchQuery] = useState('');
  const [searchResults, setSearchResults] = useState([]);
  const [showResults, setShowResults] = useState(false);
  const [tokenNo, setTokenNo] = useState('');
  const debounceRef = useRef(null);

  const [monthlyMonth, setMonthlyMonth] = useState(currentMonth);
  const [monthlyYear, setMonthlyYear] = useState(currentYear);
  const [monthlyRecords, setMonthlyRecords] = useState([]);
  const [loadingMonthly, setLoadingMonthly] = useState(false);
  const [monthlyLoaded, setMonthlyLoaded] = useState(false);

  // Temporary filter: the Vessel No/Hatch/Shift selects below default to
  // today-only data. Switch to 'month' to pick from any vessel entered
  // earlier in the selected month.
  const [vesselMode, setVesselMode] = useState('today');
  const [vesselFilterMonth, setVesselFilterMonth] = useState(currentMonth);
  const [vesselFilterYear, setVesselFilterYear] = useState(currentYear);
  const [monthVesselEntries, setMonthVesselEntries] = useState([]);
  const [dataEntryLocked, setDataEntryLocked] = useState(false);

  const [monthlyPage, setMonthlyPage] = useState(1);
  const [editingEntryId, setEditingEntryId] = useState(null);
  const [editEmpSearch, setEditEmpSearch] = useState('');
  const [editEmpNo, setEditEmpNo] = useState(null);
  const [editEmpName, setEditEmpName] = useState('');
  const [editTokenNo, setEditTokenNo] = useState('');
  const [editSearchResults, setEditSearchResults] = useState([]);
  const editDebounceRef = useRef(null);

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
    if (vesselMode === 'today') {
      fetchVesselNos();
    } else {
      fetchMonthVesselEntries();
    }
    setForm((prev) => ({ ...prev, vesselNo: '', gangHatchNo: '', shift: '' }));
    setHatches([]);
    setShifts([]);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [vesselMode, vesselFilterMonth, vesselFilterYear]);

  useEffect(() => {
    const checkLock = async () => {
      try {
        const res = await api.get('/api/public/system-settings/data-entry-lock');
        setDataEntryLocked(res.data?.locked === true);
      } catch {
        // Ignore — degrade gracefully, do not block the form on a check failure
      }
    };
    checkLock();
  }, []);

  const monthVesselNos = useMemo(() => {
    if (vesselMode !== 'month') return [];
    return Array.from(new Set(monthVesselEntries.map((e) => e.vesselNo))).sort();
  }, [vesselMode, monthVesselEntries]);

  const monthHatches = useMemo(() => {
    if (vesselMode !== 'month' || !form.vesselNo || !form.dateWorked) return [];
    return Array.from(new Set(
      monthVesselEntries
        .filter((e) => e.vesselNo === form.vesselNo && e.dateWorked === form.dateWorked)
        .map((e) => e.gangHatchNo)
    )).sort();
  }, [vesselMode, form.vesselNo, form.dateWorked, monthVesselEntries]);

  const monthShifts = useMemo(() => {
    if (vesselMode !== 'month' || !form.vesselNo || !form.dateWorked || !form.gangHatchNo) return [];
    return Array.from(new Set(
      monthVesselEntries
        .filter((e) =>
          e.vesselNo === form.vesselNo &&
          e.dateWorked === form.dateWorked &&
          e.gangHatchNo === form.gangHatchNo)
        .map((e) => e.shift)
    )).sort();
  }, [vesselMode, form.vesselNo, form.dateWorked, form.gangHatchNo, monthVesselEntries]);

  const displayedVesselNos = vesselMode === 'month' ? monthVesselNos : vesselNos;
  const displayedHatches = vesselMode === 'month' ? monthHatches : hatches;
  const displayedShifts = vesselMode === 'month' ? monthShifts : shifts;

  useEffect(() => {
    if (form.vesselNo && form.gangHatchNo && form.dateWorked && form.shift) {
      fetchRoster();
    } else {
      setRoster([]);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [form.vesselNo, form.gangHatchNo, form.dateWorked, form.shift, form.shiftLetter]);

  useEffect(() => {
    if (debounceRef.current) clearTimeout(debounceRef.current);
    if (searchQuery.trim().length < 2) {
      setSearchResults([]);
      return;
    }
    debounceRef.current = setTimeout(() => {
      searchEmployees(searchQuery.trim());
    }, 300);
    return () => clearTimeout(debounceRef.current);
  }, [searchQuery]);

  useEffect(() => {
    if (editDebounceRef.current) clearTimeout(editDebounceRef.current);
    if (editEmpSearch.trim().length < 2) {
      setEditSearchResults([]);
      return;
    }
    editDebounceRef.current = setTimeout(async () => {
      try {
        const res = await api.get('/api/public/data-entry/employee-search', { params: { q: editEmpSearch.trim() } });
        setEditSearchResults(res.data || []);
      } catch (err) {
        setStatus((prev) => ({ ...prev, error: 'Employee search failed.' }));
      }
    }, 300);
    return () => clearTimeout(editDebounceRef.current);
  }, [editEmpSearch]);

  const fetchVesselNos = async () => {
    try {
      const res = await api.get('/api/public/data-entry/vessel-nos-today');
      setVesselNos(res.data || []);
    } catch (err) {
      setStatus((prev) => ({ ...prev, error: 'Failed to load vessel numbers.' }));
    }
  };

  const fetchMonthVesselEntries = async () => {
    try {
      const res = await api.get('/api/public/data-entry/vessel-entries-month', {
        params: { month: vesselFilterMonth, year: vesselFilterYear },
      });
      setMonthVesselEntries(res.data || []);
    } catch (err) {
      setStatus((prev) => ({ ...prev, error: 'Failed to load this month\'s vessel entries.' }));
    }
  };

  const fetchHatches = async (vesselNo) => {
    try {
      const res = await api.get('/api/public/data-entry/hatches-today', { params: { vesselNo } });
      setHatches(res.data || []);
    } catch (err) {
      setStatus((prev) => ({ ...prev, error: 'Failed to load hatches.' }));
    }
  };

  const fetchShifts = async (vesselNo, gangHatchNo) => {
    try {
      const res = await api.get('/api/public/data-entry/shifts-today', { params: { vesselNo, gangHatchNo } });
      setShifts(res.data || []);
    } catch (err) {
      setStatus((prev) => ({ ...prev, error: 'Failed to load shifts.' }));
    }
  };

  const fetchRoster = async () => {
    setLoadingRoster(true);
    try {
      const res = await api.get('/api/manpower-entries/by-shift', {
        params: {
          vesselNo: form.vesselNo,
          gangHatchNo: form.gangHatchNo,
          dateWorked: form.dateWorked,
          shift: form.shift,
          shiftLetter: form.shiftLetter,
        },
      });
      setRoster(res.data || []);
    } catch (err) {
      setStatus((prev) => ({ ...prev, error: 'Failed to load roster.' }));
    } finally {
      setLoadingRoster(false);
    }
  };

  const fetchMonthlyRecords = async () => {
    setLoadingMonthly(true);
    setMonthlyLoaded(true);
    try {
      const res = await api.get('/api/public/data-entry/manpower-entries-month', {
        params: { month: monthlyMonth, year: monthlyYear },
      });
      setMonthlyRecords(res.data || []);
      setMonthlyPage(1);
    } catch (err) {
      setStatus((prev) => ({ ...prev, error: 'Failed to load monthly records.' }));
    } finally {
      setLoadingMonthly(false);
    }
  };

  const searchEmployees = async (q) => {
    try {
      const res = await api.get('/api/public/data-entry/employee-search', { params: { q } });
      setSearchResults(res.data || []);
      setShowResults(true);
    } catch (err) {
      setStatus((prev) => ({ ...prev, error: 'Employee search failed.' }));
    }
  };

  const handleVesselChange = (value) => {
    setForm((prev) => ({ ...prev, vesselNo: value, gangHatchNo: '', shift: '' }));
    if (vesselMode === 'today') {
      setHatches([]);
      setShifts([]);
      if (value) fetchHatches(value);
    }
  };

  const handleHatchChange = (value) => {
    setForm((prev) => ({ ...prev, gangHatchNo: value, shift: '' }));
    if (vesselMode === 'today') {
      setShifts([]);
      if (value) fetchShifts(form.vesselNo, value);
    }
  };

  const handleDateChange = (value) => {
    setForm((prev) => ({
      ...prev,
      dateWorked: value,
      // Hatch/shift options are date-dependent in month mode — clear stale picks.
      ...(vesselMode === 'month' ? { gangHatchNo: '', shift: '' } : {}),
    }));
  };

  const handleSelectEmployee = (emp) => {
    setSelectedEmployee(emp);
    setSearchQuery('');
    setSearchResults([]);
    setShowResults(false);
    setTokenNo(emp.serviceToken || '');
  };

  const clearSelectedEmployee = () => {
    setSelectedEmployee(null);
    setTokenNo('');
  };

  const resetEmployeeSearch = () => {
    setSelectedEmployee(null);
    setSearchQuery('');
    setSearchResults([]);
    setTokenNo('');
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setStatus({ success: '', error: '' });

    if (dataEntryLocked) {
      setStatus({ success: '', error: 'Data entry is currently locked for monthly processing.' });
      return;
    }

    if (!form.vesselNo || !form.gangHatchNo || !form.dateWorked || !form.shift) {
      setStatus({ success: '', error: 'Vessel, Hatch, Date and Shift are all required.' });
      return;
    }
    if (!selectedEmployee) {
      setStatus({ success: '', error: 'Please select an employee.' });
      return;
    }

    const payload = {
      vesselNo: form.vesselNo,
      gangHatchNo: form.gangHatchNo,
      dateWorked: form.dateWorked,
      shift: form.shift,
      shiftLetter: form.shiftLetter,
      empNo: selectedEmployee.empNo,
      tokenNo: tokenNo.trim() || null,
    };

    try {
      await api.post('/api/manpower-entries', payload);
      setStatus({ success: 'Employee added to roster!', error: '' });
      resetEmployeeSearch();
      fetchRoster();
    } catch (err) {
      setStatus({ success: '', error: err.response?.data?.message || 'Failed to add to roster.' });
    }
  };

  const handleDelete = (id, onSuccess = fetchRoster) => {
    openConfirm({
      title: 'Remove Employee',
      message: 'This employee will be removed from the shift roster. This action cannot be undone.',
      icon: 'delete',
      variant: 'danger',
      confirmText: 'Remove',
      onConfirm: async () => {
        closeConfirm();
        setStatus({ success: '', error: '' });
        try {
          await api.delete(`/api/manpower-entries/${id}`);
          setStatus({ success: 'Removed from roster.', error: '' });
          onSuccess();
        } catch (err) {
          setStatus({ success: '', error: err.response?.data?.message || 'Failed to remove entry.' });
        }
      },
    });
  };

  const startEditEntry = (entry) => {
    setEditingEntryId(entry.id);
    setEditEmpNo(entry.empNo);
    setEditEmpName(entry.employeeName || '');
    setEditTokenNo(entry.tokenNo || '');
    setEditEmpSearch('');
    setEditSearchResults([]);
  };

  const cancelEditEntry = () => {
    setEditingEntryId(null);
    setEditEmpNo(null);
    setEditEmpName('');
    setEditTokenNo('');
    setEditEmpSearch('');
    setEditSearchResults([]);
  };

  const handleEditEntry = async (entry) => {
    if (!editEmpNo) {
      setStatus({ success: '', error: 'Please select an employee.' });
      return;
    }
    try {
      await api.put(`/api/manpower-entries/${entry.id}`, {
        vesselNo: entry.vesselNo,
        gangHatchNo: entry.gangHatchNo,
        dateWorked: entry.dateWorked,
        shift: entry.shift,
        empNo: editEmpNo,
        tokenNo: editTokenNo.trim() || null,
      });
      cancelEditEntry();
      fetchMonthlyRecords();
      setStatus({ success: 'Employee updated.', error: '' });
    } catch (err) {
      setStatus({ success: '', error: err.response?.data?.message || 'Update failed.' });
    }
  };

  const pagedMonthlyRecords = monthlyRecords.slice(
    (monthlyPage - 1) * PAGE_SIZE,
    monthlyPage * PAGE_SIZE
  );

  return (
    <div>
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

      {dataEntryLocked && (
        <div className="bg-amber-900/20 border border-amber-500 rounded-xl p-4 mb-6 text-amber-400 flex items-center gap-3 font-semibold">
          <Lock size={20} /> Data Entry is currently locked for monthly processing. Please contact your administrator.
        </div>
      )}

      <div className="bg-[#0f172a] p-8 rounded-3xl border border-slate-800 shadow-2xl mb-10">
        <h2 className="text-cyan-400 font-bold mb-6 flex items-center gap-2 uppercase tracking-widest">
          <Plus size={20} /> Add to Roster
        </h2>
        <div className="flex flex-wrap items-center gap-3 mb-6">
          <button
            type="button"
            onClick={() => setVesselMode('today')}
            className={`px-5 py-2 rounded-full font-semibold text-xs uppercase tracking-wide transition-all active:scale-95 ${
              vesselMode === 'today'
                ? 'bg-gradient-to-r from-cyan-500 to-blue-600 text-white shadow-lg shadow-cyan-500/30'
                : 'border border-slate-600 text-slate-300 hover:bg-slate-800 hover:text-white hover:border-slate-500'
            }`}
          >
            Today
          </button>
          <button
            type="button"
            onClick={() => setVesselMode('month')}
            className={`px-5 py-2 rounded-full font-semibold text-xs uppercase tracking-wide transition-all active:scale-95 ${
              vesselMode === 'month'
                ? 'bg-gradient-to-r from-cyan-500 to-blue-600 text-white shadow-lg shadow-cyan-500/30'
                : 'border border-slate-600 text-slate-300 hover:bg-slate-800 hover:text-white hover:border-slate-500'
            }`}
          >
            This Month
          </button>
          {vesselMode === 'month' && (
            <>
              <select
                value={vesselFilterMonth}
                onChange={(e) => setVesselFilterMonth(Number(e.target.value))}
                className="bg-[#020617] border border-slate-700 rounded-xl px-3 py-2 focus:border-cyan-500 outline-none text-white text-xs"
              >
                {MONTH_NAMES.map((m, idx) => (
                  <option key={m} value={idx + 1}>{m}</option>
                ))}
              </select>
              <select
                value={vesselFilterYear}
                onChange={(e) => setVesselFilterYear(Number(e.target.value))}
                className="bg-[#020617] border border-slate-700 rounded-xl px-3 py-2 focus:border-cyan-500 outline-none text-white text-xs"
              >
                {YEAR_OPTIONS.map((y) => (
                  <option key={y} value={y}>{y}</option>
                ))}
              </select>
            </>
          )}
        </div>
        <form onSubmit={handleSubmit} className="space-y-6">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Vessel No. *</label>
              <select
                value={form.vesselNo}
                onChange={(e) => handleVesselChange(e.target.value)}
                className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white"
              >
                <option value="">Select vessel</option>
                {displayedVesselNos.map((v) => (
                  <option key={v} value={v}>{v}</option>
                ))}
              </select>
              {displayedVesselNos.length === 0 && (
                <p className="text-[10px] text-amber-400 mt-1">
                  {vesselMode === 'today'
                    ? 'No vessels entered today — add one in Vessel Information first, or switch to "This Month".'
                    : 'No vessels entered for this month yet.'}
                </p>
              )}
            </div>
            <div>
              <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Gang/Hatch No *</label>
              <select
                value={form.gangHatchNo}
                onChange={(e) => handleHatchChange(e.target.value)}
                disabled={!form.vesselNo || (vesselMode === 'month' && !form.dateWorked)}
                className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white disabled:opacity-50 disabled:cursor-not-allowed"
              >
                <option value="">Select hatch</option>
                {displayedHatches.map((h) => (
                  <option key={h} value={h}>{h}</option>
                ))}
              </select>
              {vesselMode === 'month' && form.vesselNo && (
                <p className="text-[10px] text-slate-500 mt-1">Hatches shown are for the Date Worked below.</p>
              )}
            </div>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Date Worked</label>
              <input
                type="date"
                value={form.dateWorked}
                onChange={(e) => handleDateChange(e.target.value)}
                max={new Date().toISOString().split('T')[0]}
                style={{ colorScheme: 'dark' }}
                className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white font-bold"
              />
            </div>
            <div>
              <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Shift (D/N) *</label>
              <select
                value={form.shift}
                onChange={(e) => setForm((prev) => ({ ...prev, shift: e.target.value }))}
                disabled={!form.gangHatchNo}
                className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white disabled:opacity-50 disabled:cursor-not-allowed"
              >
                <option value="">Select shift</option>
                {displayedShifts.map((s) => (
                  <option key={s} value={s}>{s === 'D' ? 'Day' : 'Night'}</option>
                ))}
              </select>
            </div>
          </div>

          {/* A/B shift letter toggle — placed after the Shift dropdown */}
          <div>
            <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">
              Gang Letter
            </label>
            <div className="flex items-center gap-2">
              <span className={`px-4 py-2.5 rounded-xl font-black text-sm ${
                form.shiftLetter === 'A'
                  ? 'bg-amber-500/20 text-amber-400 border border-amber-500/40'
                  : 'bg-emerald-500/20 text-emerald-400 border border-emerald-500/40'
              }`}>
                {form.shiftLetter}
              </span>
              <button type="button"
                onClick={() => setForm((prev) => ({
                  ...prev, shiftLetter: prev.shiftLetter === 'A' ? 'B' : 'A',
                }))}
                title="Toggle A/B"
                className="p-2.5 rounded-xl bg-slate-800 text-slate-300 hover:bg-slate-700
                           border border-slate-700 transition-all active:scale-90">
                <ArrowRightLeft size={15} />
              </button>
            </div>
          </div>

          <div className="relative">
            <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Emp No. / Computer No.</label>
            {selectedEmployee ? (
              <div className="flex items-center gap-3 bg-[#020617] border border-cyan-500/40 rounded-xl px-4 py-3">
                <span className="text-cyan-400 font-black text-sm">{selectedEmployee.empNo}</span>
                <span className="text-white font-semibold text-sm">{selectedEmployee.name}</span>
                {selectedEmployee.designation && (
                  <span className="text-slate-500 text-xs">({selectedEmployee.designation})</span>
                )}
                <button
                  type="button"
                  onClick={clearSelectedEmployee}
                  className="ml-auto p-1 text-slate-400 hover:text-white transition-all"
                  title="Clear selection"
                >
                  <X size={16} />
                </button>
              </div>
            ) : (
              <div className="relative">
                <div className="relative">
                  <Search size={16} className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-500" />
                  <input
                    type="text"
                    value={searchQuery}
                    onChange={(e) => setSearchQuery(e.target.value)}
                    onFocus={() => searchResults.length > 0 && setShowResults(true)}
                    placeholder="Type employee number or name (min. 2 characters)..."
                    className="w-full bg-[#020617] border border-slate-700 rounded-xl pl-11 pr-4 py-3 focus:border-cyan-500 outline-none text-white"
                  />
                </div>
                {showResults && searchResults.length > 0 && (
                  <div className="absolute z-20 mt-1 w-full max-h-64 overflow-y-auto bg-[#0f172a] border border-slate-700 rounded-xl shadow-2xl">
                    {searchResults.map((emp) => (
                      <button
                        type="button"
                        key={emp.empNo}
                        onClick={() => handleSelectEmployee(emp)}
                        className="w-full text-left px-4 py-3 hover:bg-slate-800 transition-all border-b border-slate-800 last:border-b-0 flex items-center gap-3"
                      >
                        <span className="text-cyan-400 font-black text-sm">[{emp.empNo}]</span>
                        <span className="text-white font-semibold text-sm">{emp.name}</span>
                        {emp.designation && <span className="text-slate-500 text-xs ml-auto">{emp.designation}</span>}
                      </button>
                    ))}
                  </div>
                )}
              </div>
            )}
          </div>

          <div>
            <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Token No.</label>
            <input
              type="text"
              value={tokenNo}
              onChange={(e) => setTokenNo(e.target.value)}
              placeholder="Auto-filled from employee record"
              readOnly={!!selectedEmployee}
              className={`w-full border rounded-xl px-4 py-3 outline-none transition-all ${
                selectedEmployee
                  ? 'bg-slate-900/50 border-slate-600 cursor-not-allowed text-slate-400'
                  : 'bg-[#020617] border-slate-700 text-white focus:border-cyan-500'
              }`}
            />
          </div>

          <div className="flex justify-start gap-4 pt-2">
            <button
              type="submit"
              disabled={dataEntryLocked}
              className="w-fit bg-gradient-to-r from-cyan-500 to-blue-600 px-8 py-2.5 rounded-full font-semibold text-white text-sm tracking-wide shadow-lg shadow-cyan-500/30 hover:shadow-cyan-500/50 hover:-translate-y-0.5 transition-all active:scale-95 disabled:opacity-40 disabled:cursor-not-allowed disabled:hover:translate-y-0"
            >
              {dataEntryLocked ? 'Locked' : 'Add to Roster'}
            </button>
          </div>
        </form>
      </div>

      <div className="bg-[#0f172a] rounded-[2.5rem] border border-slate-800 overflow-hidden shadow-2xl">
        <div className="p-8 border-b border-slate-800 bg-slate-800/30">
          <h2 className="text-xl font-black text-white uppercase italic tracking-tighter">Shift Roster</h2>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full text-left">
            <thead className="bg-slate-800/50 text-cyan-400 text-[10px] font-black uppercase tracking-widest">
              <tr>
                <th className="px-6 py-4">#</th>
                <th className="px-6 py-4">Emp No</th>
                <th className="px-6 py-4">Name</th>
                <th className="px-6 py-4">Token No</th>
                <th className="px-6 py-4 text-center">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800">
              {!form.vesselNo || !form.gangHatchNo || !form.shift ? (
                <tr>
                  <td colSpan="5" className="px-6 py-8 text-center text-slate-500 italic">
                    Select vessel, hatch and shift to view the roster.
                  </td>
                </tr>
              ) : loadingRoster ? (
                <tr>
                  <td colSpan="5" className="px-6 py-8 text-center text-slate-500">Loading...</td>
                </tr>
              ) : roster.length === 0 ? (
                <tr>
                  <td colSpan="5" className="px-6 py-8 text-center text-slate-500 italic">
                    No employees registered for this shift yet.
                  </td>
                </tr>
              ) : (
                roster.map((entry, idx) => (
                  <tr key={entry.id} className="hover:bg-white/5 transition-colors">
                    <td className="px-6 py-4 text-sm text-slate-500">{idx + 1}</td>
                    <td className="px-6 py-4 font-bold text-white text-sm">{entry.empNo}</td>
                    <td className="px-6 py-4 text-sm">{entry.employeeName || '—'}</td>
                    <td className="px-6 py-4 text-sm">{entry.tokenNo || '—'}</td>
                    <td className="px-6 py-4 text-center">
                      <button
                        onClick={() => handleDelete(entry.id)}
                        className="p-2 text-red-500 hover:bg-red-500/10 rounded-lg transition-all active:scale-90"
                        title="Delete"
                      >
                        <Trash2 size={18} />
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* Monthly view */}
      <div className="bg-[#0f172a] rounded-[2.5rem] border border-slate-800 overflow-hidden shadow-2xl mt-10">
        <div className="p-8 border-b border-slate-800 bg-slate-800/30 flex flex-wrap items-center justify-between gap-4">
          <h2 className="text-xl font-black text-white uppercase italic tracking-tighter">Monthly View</h2>
          <div className="flex flex-wrap items-center gap-3">
            <select
              value={monthlyMonth}
              onChange={(e) => setMonthlyMonth(Number(e.target.value))}
              className="bg-[#020617] border border-slate-700 rounded-xl px-4 py-2.5 focus:border-cyan-500 outline-none text-white text-sm"
            >
              {MONTH_NAMES.map((m, idx) => (
                <option key={m} value={idx + 1}>{m}</option>
              ))}
            </select>
            <select
              value={monthlyYear}
              onChange={(e) => setMonthlyYear(Number(e.target.value))}
              className="bg-[#020617] border border-slate-700 rounded-xl px-4 py-2.5 focus:border-cyan-500 outline-none text-white text-sm"
            >
              {YEAR_OPTIONS.map((y) => (
                <option key={y} value={y}>{y}</option>
              ))}
            </select>
            <button
              type="button"
              onClick={fetchMonthlyRecords}
              className="bg-gradient-to-r from-cyan-500 to-blue-600 px-6 py-2.5 rounded-full font-semibold text-white text-sm tracking-wide shadow-lg shadow-cyan-500/30 hover:shadow-cyan-500/50 transition-all active:scale-95"
            >
              Load Monthly Records
            </button>
          </div>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full text-left">
            <thead className="bg-slate-800/50 text-cyan-400 text-[10px] font-black uppercase tracking-widest">
              <tr>
                <th className="px-6 py-4">Vessel No</th>
                <th className="px-6 py-4">Hatch</th>
                <th className="px-6 py-4">Date</th>
                <th className="px-6 py-4">Shift</th>
                <th className="px-6 py-4">Emp No</th>
                <th className="px-6 py-4">Name</th>
                <th className="px-6 py-4">Token No</th>
                <th className="px-6 py-4">Pay Office</th>
                <th className="px-6 py-4 text-center">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800">
              {!monthlyLoaded ? (
                <tr>
                  <td colSpan="9" className="px-6 py-8 text-center text-slate-500 italic">
                    Select a month and click "Load Monthly Records".
                  </td>
                </tr>
              ) : loadingMonthly ? (
                <tr>
                  <td colSpan="9" className="px-6 py-8 text-center text-slate-500">Loading...</td>
                </tr>
              ) : monthlyRecords.length === 0 ? (
                <tr>
                  <td colSpan="9" className="px-6 py-8 text-center text-slate-500 italic">
                    No manpower entries recorded for this month.
                  </td>
                </tr>
              ) : (
                pagedMonthlyRecords.map((entry) => (
                  <React.Fragment key={entry.id}>
                    <tr className="hover:bg-white/5 transition-colors">
                      <td className="px-6 py-4 font-bold text-white text-sm">{entry.vesselNo}</td>
                      <td className="px-6 py-4 text-sm">{entry.gangHatchNo}</td>
                      <td className="px-6 py-4 text-sm">{entry.dateWorked}</td>
                      <td className="px-6 py-4 text-sm">
                        <span className={`px-2 py-1 rounded-md text-[10px] font-black uppercase ${
                          entry.shift === 'D' ? 'bg-blue-500/20 text-blue-400' : 'bg-purple-500/20 text-purple-400'
                        }`}>
                          {entry.shift === 'D' ? 'Day' : 'Night'} ({entry.shiftLetter || 'A'})
                        </span>
                      </td>
                      <td className="px-6 py-4 text-sm">{entry.empNo}</td>
                      <td className="px-6 py-4 text-sm">{entry.employeeName || '—'}</td>
                      <td className="px-6 py-4 text-sm">{entry.tokenNo || '—'}</td>
                      <td className="px-6 py-4 text-sm">{entry.payOffice || '—'}</td>
                      <td className="px-6 py-4 text-center">
                        <div className="flex items-center justify-center gap-1">
                          <button
                            onClick={() => startEditEntry(entry)}
                            className="p-2 text-cyan-400 hover:bg-cyan-500/10 rounded-lg transition-all active:scale-90"
                            title="Edit"
                          >
                            <Edit2 size={16} />
                          </button>
                          <button
                            onClick={() => handleDelete(entry.id, fetchMonthlyRecords)}
                            className="p-2 text-red-500 hover:bg-red-500/10 rounded-lg transition-all active:scale-90"
                            title="Delete"
                          >
                            <Trash2 size={18} />
                          </button>
                        </div>
                      </td>
                    </tr>
                    {editingEntryId === entry.id && (
                      <tr className="bg-cyan-900/10">
                        <td colSpan={9} className="px-6 py-4">
                          <div className="flex flex-wrap items-center gap-3">
                            <span className="text-xs text-slate-400 font-bold uppercase">Change Employee:</span>
                            {editEmpNo && (
                              <span className="flex items-center gap-2 bg-[#020617] border border-cyan-500/40 rounded-lg px-3 py-1.5">
                                <span className="text-cyan-400 font-black text-xs">{editEmpNo}</span>
                                <span className="text-white text-xs">{editEmpName}</span>
                              </span>
                            )}
                            <div className="relative flex-1 max-w-xs">
                              <input
                                value={editEmpSearch}
                                onChange={(e) => setEditEmpSearch(e.target.value)}
                                placeholder="Search employee..."
                                className="w-full bg-[#020617] border border-slate-700 rounded-lg px-3 py-2 text-white text-sm focus:border-cyan-500 outline-none"
                              />
                              {editSearchResults.length > 0 && (
                                <div className="absolute z-20 mt-1 w-full max-h-56 overflow-y-auto bg-[#0f172a] border border-slate-700 rounded-xl shadow-2xl">
                                  {editSearchResults.map((emp) => (
                                    <button
                                      type="button"
                                      key={emp.empNo}
                                      onClick={() => {
                                        setEditEmpNo(emp.empNo);
                                        setEditEmpName(emp.name);
                                        setEditEmpSearch('');
                                        setEditSearchResults([]);
                                      }}
                                      className="w-full text-left px-3 py-2 hover:bg-slate-800 transition-all border-b border-slate-800 last:border-b-0 flex items-center gap-2"
                                    >
                                      <span className="text-cyan-400 font-black text-xs">[{emp.empNo}]</span>
                                      <span className="text-white text-xs">{emp.name}</span>
                                    </button>
                                  ))}
                                </div>
                              )}
                            </div>
                            <span className="text-xs text-slate-400 font-bold uppercase">Token No:</span>
                            <input
                              value={editTokenNo}
                              onChange={(e) => setEditTokenNo(e.target.value)}
                              placeholder="Token No."
                              className="w-32 bg-[#020617] border border-slate-700 rounded-lg px-3 py-2 text-white text-sm focus:border-cyan-500 outline-none"
                            />
                            <button
                              onClick={() => handleEditEntry(entry)}
                              className="bg-gradient-to-r from-cyan-500 to-blue-600 px-4 py-2 rounded-lg text-white text-xs font-bold"
                            >
                              Save
                            </button>
                            <button
                              onClick={cancelEditEntry}
                              className="border border-slate-600 text-slate-400 px-4 py-2 rounded-lg text-xs hover:bg-slate-800"
                            >
                              Cancel
                            </button>
                          </div>
                        </td>
                      </tr>
                    )}
                  </React.Fragment>
                ))
              )}
            </tbody>
          </table>
          <Pagination
            currentPage={monthlyPage}
            totalItems={monthlyRecords.length}
            pageSize={PAGE_SIZE}
            onPageChange={setMonthlyPage}
          />
        </div>
      </div>

      <ConfirmModal {...confirmModal} onCancel={closeConfirm} />
    </div>
  );
};

export default ManpowerEntry;
