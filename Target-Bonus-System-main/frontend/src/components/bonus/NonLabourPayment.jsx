import React, { useEffect, useState } from 'react';
import { toast } from 'react-toastify';
import {
  Edit2, Trash2, DollarSign, RefreshCw, Search, X,
} from 'lucide-react';
import api from '../../utils/axiosConfig';
import useCurrentUser from '../../utils/useCurrentUser';
import ConfirmModal from '../layout/ConfirmModal';
import Pagination from '../layout/Pagination';
import InquireBox from '../layout/InquireBox';

const PAGE_SIZE = 10;
const MONTHS = [
  'January','February','March','April','May','June',
  'July','August','September','October','November','December'
];
const now = new Date();

// r1/r2 default to the legacy 0.50/0.75 multipliers so this still works
// before the admin-editable rates have loaded from /api/public/bonus-rates.
const calcBonus = (f, s, r1 = 0.5, r2 = 0.75) =>
  ((parseFloat(f)||0)*r1 + (parseFloat(s)||0)*r2).toFixed(2);

const NonLabourPayment = () => {
  const { isAdmin } = useCurrentUser();
  const [month, setMonth]   = useState(now.getMonth() + 1);
  const [year, setYear]     = useState(now.getFullYear());
  // Admin-editable bonus slab multipliers (Master Files -> Rate File).
  const [slab1Rate, setSlab1Rate] = useState(0.5);
  const [slab2Rate, setSlab2Rate] = useState(0.75);
  const [entries, setEntries]       = useState([]);
  const [loading, setLoading]       = useState(false);
  const [loaded, setLoaded]         = useState(false);
  const [currentPage, setCurrentPage] = useState(1);
  const [empNoQuery, setEmpNoQuery] = useState('');

  // Calculation state (same P-flag pattern as Labour Payment)
  const [savedResults, setSavedResults]         = useState([]);
  const [alreadyProcessed, setAlreadyProcessed] = useState(false);
  const [processedInfo, setProcessedInfo]       = useState('');
  const [calculating, setCalculating]           = useState(false);
  const [showResetConfirm, setShowResetConfirm] = useState(false);

  // Edit state
  const [editingId, setEditingId]   = useState(null);
  const [editFirst, setEditFirst]   = useState('');
  const [editSecond, setEditSecond] = useState('');

  // Confirm modal
  const [confirmModal, setConfirmModal] = useState({
    open:false, title:'', message:'', onConfirm:null,
    variant:'danger', icon:'delete', confirmText:'Delete', cancelText:'Cancel'
  });
  const openConfirm = (opts) =>
    setConfirmModal({ open:true, cancelText:'Cancel', ...opts });
  const closeConfirm = () =>
    setConfirmModal(m => ({ ...m, open:false }));

  useEffect(() => {
    api.get('/api/public/bonus-rates')
      .then(res => {
        if (res.data?.slab1Rate != null) setSlab1Rate(parseFloat(res.data.slab1Rate));
        if (res.data?.slab2Rate != null) setSlab2Rate(parseFloat(res.data.slab2Rate));
      })
      .catch(() => { /* fall back to the 0.5/0.75 defaults — non-critical */ });
  }, []);

  const fetchEntries = async (m=month, y=year) => {
    setLoading(true); setLoaded(true);
    try {
      const res = await api.get('/api/public/data-entry/non-labour-entries',
        { params: { month:m, year:y } });
      setEntries(res.data||[]);
      setCurrentPage(1);
    } catch {
      toast.error('Failed to load entries.');
    } finally { setLoading(false); }
  };

  const checkIfProcessed = async (m=month, y=year) => {
    try {
      const res = await api.get('/api/non-labour-bonus/results',
        { params: { month:m, year:y } });
      if (res.data?.length > 0) {
        const first = res.data[0];
        setAlreadyProcessed(true);
        setProcessedInfo(
          `${MONTHS[m-1]} ${y} bonus already calculated on ` +
          `${new Date(first.calculatedAt).toLocaleString()} by ${first.calculatedBy}`);
        setSavedResults(res.data);
      } else {
        setAlreadyProcessed(false);
        setProcessedInfo('');
        setSavedResults([]);
      }
    } catch { /* user may not have access */ }
  };

  const handleApply = async () => {
    await fetchEntries(month, year);
    await checkIfProcessed(month, year);
  };

  const handleReset = () => {
    setMonth(now.getMonth()+1);
    setYear(now.getFullYear());
    setEntries([]); setLoaded(false);
    setAlreadyProcessed(false); setSavedResults([]);
    setEmpNoQuery(''); setCurrentPage(1);
  };

  const handleCalculate = async () => {
    if (alreadyProcessed) {
      toast.error(processedInfo + ' — Use Reset to recalculate.');
      return;
    }
    setCalculating(true);
    try {
      const res = await api.post('/api/non-labour-bonus/calculate-and-save',
        null, { params: { month, year } });
      setSavedResults(res.data);
      setAlreadyProcessed(true);
      setProcessedInfo(`Calculated on ${new Date().toLocaleString()}`);
      fetchEntries(month, year);   // refresh so P badges appear
    } catch (err) {
      toast.error(err.response?.data?.error || 'Calculation failed.');
    } finally { setCalculating(false); }
  };

  const doReset = async () => {
    try {
      await api.delete('/api/non-labour-bonus/reset', { params:{ month, year }});
      setAlreadyProcessed(false); setSavedResults([]); setProcessedInfo('');
      setShowResetConfirm(false);
      toast.success('Reset complete. You can now recalculate.');
      fetchEntries(month, year);
    } catch (err) {
      toast.error(err.response?.data?.error || 'Reset failed.');
      setShowResetConfirm(false);
    }
  };

  const startEdit = (e) => {
    setEditingId(e.id);
    setEditFirst(String(e.firstSlab));
    setEditSecond(String(e.secondSlab));
  };
  const cancelEdit = () => { setEditingId(null); };

  const saveEdit = async (id) => {
    try {
      await api.put(`/api/non-labour-entries/${id}`, {
        firstSlab:  parseFloat(editFirst),
        secondSlab: parseFloat(editSecond),
      });
      toast.success('Updated.');
      cancelEdit(); fetchEntries(month, year);
    } catch (err) {
      toast.error(err.response?.data?.error || 'Update failed.');
    }
  };

  const handleDelete = (entry) => {
    openConfirm({
      title:'Delete Entry',
      message:`Delete entry for emp ${entry.empNo} on ${entry.workDate}?`,
      icon:'delete', variant:'danger', confirmText:'Delete',
      onConfirm: async () => {
        closeConfirm();
        try {
          await api.delete(`/api/non-labour-entries/${entry.id}`);
          toast.success('Deleted.');
          fetchEntries(month, year);
        } catch (err) {
          toast.error(err.response?.data?.error || 'Delete failed.');
        }
      }
    });
  };

  const sortedEntries = entries.slice().sort((a, b) => (a.workDate || '').localeCompare(b.workDate || ''));
  const filteredEntries = empNoQuery.trim()
    ? sortedEntries.filter(e => String(e.empNo||'').toLowerCase().includes(empNoQuery.trim().toLowerCase()))
    : sortedEntries;
  const paged = filteredEntries.slice((currentPage-1)*PAGE_SIZE, currentPage*PAGE_SIZE);

  const handleEmpNoQueryChange = (v) => { setEmpNoQuery(v); setCurrentPage(1); };

  return (
    <div className="min-h-screen bg-[#020617] text-slate-300">
      <div className="max-w-7xl mx-auto px-4 py-12">

        {/* Header */}
        <div className="mb-10">
          <h1 className="text-4xl font-black uppercase italic tracking-tighter text-white">
            Non-Labour{' '}
            <span className="text-transparent bg-clip-text bg-gradient-to-r
                             from-amber-400 to-orange-500">Payment</span>
          </h1>
          <p className="text-slate-500 mt-1">
            Filtered by entry date (created_at) — shows all records entered in the
            selected month regardless of work date.
          </p>
        </div>

        {/* Filter */}
        <InquireBox>
          <p className="text-[10px] font-black uppercase tracking-widest text-slate-500 mb-5">
            Filter by Entry Month (created_at)
          </p>
          <div className="grid grid-cols-1 sm:grid-cols-[1fr_1fr_1fr_auto] gap-4 items-end">
            <div>
              <label className="text-[10px] uppercase font-black tracking-widest
                                text-slate-500 block mb-2">Month</label>
              <select value={month} onChange={e=>{setMonth(Number(e.target.value));setEntries([]);setLoaded(false);}}
                className="w-full bg-[#020617] border border-slate-700 rounded-xl
                           px-4 py-3 text-white outline-none focus:border-cyan-500">
                {MONTHS.map((m,i)=><option key={m} value={i+1}>{m}</option>)}
              </select>
            </div>
            <div>
              <label className="text-[10px] uppercase font-black tracking-widest
                                text-slate-500 block mb-2">Year</label>
              <select value={year} onChange={e=>{setYear(Number(e.target.value));setEntries([]);setLoaded(false);}}
                className="w-full bg-[#020617] border border-slate-700 rounded-xl
                           px-4 py-3 text-white outline-none focus:border-cyan-500">
                {Array.from({ length: 6 }, (_, i) => new Date().getFullYear() - 2 + i)
                  .map(y=><option key={y} value={y}>{y}</option>)}
              </select>
            </div>
            <button onClick={handleApply} disabled={loading}
              className="w-full bg-gradient-to-r from-cyan-500 to-blue-600 px-6 py-3
                         rounded-xl font-bold text-white text-sm shadow-lg
                         hover:-translate-y-0.5 transition-all active:scale-95
                         disabled:opacity-50 flex items-center justify-center gap-2">
              <RefreshCw size={16} className={loading?'animate-spin':''}/>
              Apply Filter
            </button>
            <button onClick={handleReset}
              className="border border-slate-600 text-slate-300 px-6 py-3
                         rounded-xl font-bold text-sm hover:bg-slate-800
                         transition-all active:scale-95">
              Reset
            </button>
          </div>

          {loaded && (
            <div className="mt-5 pt-5 border-t border-slate-800">
              <label className="text-[10px] uppercase font-black tracking-widest
                                text-slate-500 block mb-2">
                Search by Computer No
              </label>
              <div className="relative max-w-sm">
                <Search size={16} className="absolute left-4 top-1/2 -translate-y-1/2
                                             text-slate-500 pointer-events-none"/>
                <input type="text" value={empNoQuery}
                  onChange={e=>handleEmpNoQueryChange(e.target.value)}
                  placeholder="e.g. 415422"
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl
                             pl-11 pr-9 py-3 text-white text-sm outline-none
                             focus:border-cyan-500"/>
                {empNoQuery && (
                  <button onClick={()=>handleEmpNoQueryChange('')}
                    className="absolute right-3 top-1/2 -translate-y-1/2
                               text-slate-500 hover:text-white transition-colors">
                    <X size={16}/>
                  </button>
                )}
              </div>
            </div>
          )}
        </InquireBox>

        {/* Already Processed banner */}
        {alreadyProcessed && (
          <div className="mb-6 bg-amber-900/20 border border-amber-500/40
                          rounded-xl p-4 flex items-center justify-between">
            <div className="flex items-center gap-3 text-amber-400">
              <span className="text-lg">⚠️</span>
              <div>
                <p className="font-bold text-sm">Already Processed</p>
                <p className="text-xs text-amber-300/70">{processedInfo}</p>
              </div>
            </div>
            {isAdmin() && (
              <button onClick={()=>setShowResetConfirm(true)}
                className="text-xs text-red-400 border border-red-500/30
                           px-3 py-1.5 rounded-lg hover:bg-red-500/10 transition-all">
                Reset &amp; Recalculate
              </button>
            )}
          </div>
        )}

        {/* Detail table */}
        {loaded && (
          <div className="bg-[#0f172a] border border-slate-800 rounded-3xl
                          overflow-hidden shadow-2xl mb-6">
            <div className="px-6 py-4 border-b border-slate-800
                            flex items-center justify-between">
              <p className="text-sm font-bold text-white">
                Entries — {MONTHS[month-1]} {year}
                <span className="text-slate-500 font-normal ml-2">
                  (filtered by entry date)
                </span>
              </p>
              <span className="text-xs text-slate-500">
                {filteredEntries.length} record{filteredEntries.length!==1?'s':''}
                {empNoQuery.trim() && (
                  <span className="text-slate-600"> of {entries.length}</span>
                )}
              </span>
            </div>
            <div className="overflow-x-auto">
              <table className="w-full text-left">
                <thead className="bg-slate-800/40 border-b border-slate-700">
                  <tr>
                    {['COMPUTER NO','SERVICE NO','WORK DATE',
                      'FIRST SLAB','SECOND SLAB','BONUS','STATUS','ACTIONS']
                      .map(h=>(
                      <th key={h} className="px-5 py-3 text-[10px] font-black
                                             uppercase tracking-widest text-cyan-400">
                        {h}
                      </th>
                    ))}
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-800">
                  {loading ? (
                    <tr><td colSpan={8} className="px-6 py-10 text-center
                                                    text-slate-500">Loading...</td></tr>
                  ) : paged.length === 0 ? (
                    <tr><td colSpan={8} className="px-6 py-10 text-center
                                                    text-slate-500 italic">
                      {empNoQuery.trim()
                        ? `No entries found for computer no "${empNoQuery.trim()}".`
                        : `No entries recorded in ${MONTHS[month-1]} ${year}.`}
                    </td></tr>
                  ) : paged.map(entry => (
                    <React.Fragment key={entry.id}>
                      <tr className="hover:bg-white/5 transition-colors">
                        <td className="px-5 py-4 font-mono font-bold text-white text-sm">
                          {entry.empNo}
                        </td>
                        <td className="px-5 py-4 text-slate-300 text-sm">
                          {entry.serviceToken||'—'}
                        </td>
                        <td className="px-5 py-4 text-slate-300 text-sm">
                          {entry.workDate}
                        </td>
                        <td className="px-5 py-4 text-slate-300 text-sm tabular-nums">
                          {Number(entry.firstSlab).toFixed(2)}
                        </td>
                        <td className="px-5 py-4 text-slate-300 text-sm tabular-nums">
                          {Number(entry.secondSlab).toFixed(2)}
                        </td>
                        <td className="px-5 py-4">
                          <span className="text-cyan-400 font-bold text-sm tabular-nums">
                            Rs. {calcBonus(entry.firstSlab, entry.secondSlab, slab1Rate, slab2Rate)}
                          </span>
                        </td>
                        {/* STATUS — P badge or dash */}
                        <td className="px-5 py-4">
                          <span className={`inline-flex items-center justify-center
                                           w-7 h-7 rounded-full text-xs font-black ${
                            entry.processedFlag==='P'
                              ? 'bg-green-500/20 text-green-400 border border-green-500/40'
                              : 'bg-slate-700/50 text-slate-500 border border-slate-600'
                          }`}>
                            {entry.processedFlag==='P'?'P':'—'}
                          </span>
                        </td>
                        <td className="px-5 py-4">
                          <div className="flex items-center gap-2">
                            <button
                              onClick={()=>startEdit(entry)}
                              disabled={entry.processedFlag==='P'}
                              className="p-2 text-cyan-400 hover:bg-cyan-500/10
                                         rounded-lg transition-all active:scale-90
                                         disabled:opacity-30 disabled:cursor-not-allowed"
                              title={entry.processedFlag==='P'
                                ? 'Cannot edit — already processed'
                                : 'Edit slabs'}>
                              <Edit2 size={16}/>
                            </button>
                            <button
                              onClick={()=>handleDelete(entry)}
                              disabled={entry.processedFlag==='P'}
                              className="p-2 text-red-500 hover:bg-red-500/10
                                         rounded-lg transition-all active:scale-90
                                         disabled:opacity-30 disabled:cursor-not-allowed"
                              title={entry.processedFlag==='P'
                                ? 'Cannot delete — already processed'
                                : 'Delete'}>
                              <Trash2 size={16}/>
                            </button>
                          </div>
                        </td>
                      </tr>

                      {/* Inline edit row */}
                      {editingId===entry.id && (
                        <tr className="bg-cyan-900/10 border-l-2 border-cyan-500/40">
                          <td colSpan={8} className="px-6 py-5">
                            <div className="flex flex-wrap items-end gap-4">
                              <p className="text-xs text-cyan-400 font-bold
                                           uppercase tracking-widest w-full mb-1">
                                Edit Slab Values
                              </p>
                              <div>
                                <label className="text-[10px] text-slate-500
                                                  uppercase font-bold block mb-1">
                                  First Slab
                                </label>
                                <input type="number" step="0.01" value={editFirst}
                                  onChange={e=>setEditFirst(e.target.value)}
                                  className="bg-[#020617] border border-slate-700
                                             rounded-lg px-3 py-2 text-white text-sm
                                             outline-none focus:border-cyan-500 w-32"/>
                              </div>
                              <div>
                                <label className="text-[10px] text-slate-500
                                                  uppercase font-bold block mb-1">
                                  Second Slab
                                </label>
                                <input type="number" step="0.01" value={editSecond}
                                  onChange={e=>setEditSecond(e.target.value)}
                                  className="bg-[#020617] border border-slate-700
                                             rounded-lg px-3 py-2 text-white text-sm
                                             outline-none focus:border-cyan-500 w-32"/>
                              </div>
                              <div>
                                <p className="text-[10px] text-slate-500
                                              uppercase font-bold mb-1">New Bonus</p>
                                <p className="text-cyan-400 font-black text-lg">
                                  Rs. {calcBonus(editFirst, editSecond, slab1Rate, slab2Rate)}
                                </p>
                              </div>
                              <button onClick={()=>saveEdit(entry.id)}
                                className="bg-gradient-to-r from-cyan-500 to-blue-600
                                           px-5 py-2 rounded-lg text-white text-xs
                                           font-bold transition-all active:scale-95">
                                Save
                              </button>
                              <button onClick={cancelEdit}
                                className="border border-slate-600 text-slate-400
                                           px-5 py-2 rounded-lg text-xs
                                           hover:bg-slate-800 transition-all active:scale-95">
                                Cancel
                              </button>
                            </div>
                          </td>
                        </tr>
                      )}
                    </React.Fragment>
                  ))}
                </tbody>
              </table>
            </div>
            <div className="px-6">
              <Pagination currentPage={currentPage} totalItems={filteredEntries.length}
                pageSize={PAGE_SIZE} onPageChange={setCurrentPage}/>
            </div>
          </div>
        )}

        {/* Calculate button */}
        {loaded && !alreadyProcessed && entries.length > 0 && (
          <div className="flex justify-center my-8">
            <button onClick={handleCalculate} disabled={calculating}
              className="flex items-center gap-3 bg-gradient-to-r
                         from-emerald-500 to-teal-600 text-white px-10 py-4
                         rounded-full font-black text-sm tracking-widest uppercase
                         shadow-2xl shadow-emerald-500/30 hover:-translate-y-1
                         transition-all active:scale-95 disabled:opacity-50">
              <DollarSign size={20}/>
              {calculating ? 'Calculating...' : 'Calculate Monthly Bonus'}
            </button>
          </div>
        )}

        {/* Summary cards — one per employee */}
        {savedResults.length > 0 && (
          <div>
            <div className="flex items-center gap-3 mb-6">
              <h2 className="text-2xl font-black italic uppercase tracking-tighter text-white">
                Bonus Results —{' '}
                <span className="text-transparent bg-clip-text
                                 bg-gradient-to-r from-emerald-400 to-teal-400">
                  {MONTHS[month-1]} {year}
                </span>
              </h2>
              <span className="text-xs font-bold text-green-400 bg-green-500/10
                               border border-green-500/30 px-3 py-1 rounded-full">
                ✓ SAVED TO DATABASE
              </span>
            </div>

            {/* Cards grid */}
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6 mb-8">
              {savedResults.map(r => (
                <div key={r.id}
                  className="bg-[#0f172a] border border-slate-800 rounded-2xl
                             p-6 shadow-xl">
                  <div className="flex items-start justify-between mb-4">
                    <div>
                      <p className="text-white font-black text-lg">
                        [{r.empNo}] {r.empName}
                      </p>
                      <p className="text-slate-500 text-xs mt-0.5">
                        PAY OFFICE: {r.payOffice||'—'} · {r.entryCount} ENTRY(S)
                        · TOKEN: {r.serviceToken||'—'}
                      </p>
                    </div>
                    <span className="text-xs font-bold text-emerald-400
                                     bg-emerald-500/10 border border-emerald-500/30
                                     px-2 py-1 rounded-full">
                      CALCULATED
                    </span>
                  </div>
                  <div className="space-y-2 text-sm border-t border-slate-800 pt-4">
                    <div className="flex justify-between text-slate-400">
                      <span>Total First Slab:</span>
                      <span className="font-bold text-slate-200">
                        {Number(r.sumFirstSlab).toFixed(2)}
                      </span>
                    </div>
                    <div className="flex justify-between text-slate-400">
                      <span>Total Second Slab:</span>
                      <span className="font-bold text-slate-200">
                        {Number(r.sumSecondSlab).toFixed(2)}
                      </span>
                    </div>
                    <div className="flex justify-between text-slate-400">
                      <span>Slab 1 (First × {Number(slab1Rate).toFixed(2)}):</span>
                      <span className="font-bold text-slate-200">
                        {Number(r.slab1Bonus).toFixed(2)}
                      </span>
                    </div>
                    <div className="flex justify-between text-slate-400">
                      <span>Slab 2 (Second × {Number(slab2Rate).toFixed(2)}):</span>
                      <span className="font-bold text-slate-200">
                        {Number(r.slab2Bonus).toFixed(2)}
                      </span>
                    </div>
                    <div className="flex justify-between font-black text-base pt-2
                                    border-t border-slate-700 mt-2">
                      <span className="text-white">GRAND TOTAL</span>
                      <span className="text-emerald-400">
                        Rs. {Number(r.grandTotal).toFixed(2)}
                      </span>
                    </div>
                  </div>
                  <p className="text-[10px] text-slate-600 mt-3">
                    Calculated {new Date(r.calculatedAt).toLocaleString()} by {r.calculatedBy}
                  </p>
                </div>
              ))}
            </div>

            {/* Grand total summary row */}
            <div className="bg-[#0f172a] border border-emerald-500/20 rounded-2xl
                            p-5 flex items-center justify-between">
              <p className="text-slate-400 font-bold">
                TOTAL — {savedResults.length} employee(s)
              </p>
              <p className="text-2xl font-black text-emerald-400">
                Rs. {savedResults.reduce(
                  (s,r)=>s+Number(r.grandTotal),0).toFixed(2)}
              </p>
            </div>
          </div>
        )}

        {/* Empty state */}
        {!loaded && (
          <div className="flex flex-col items-center justify-center py-24 text-slate-500">
            <DollarSign size={48} className="mb-4 text-slate-700"/>
            <p className="text-lg font-semibold">
              Select a month and year, then click Apply Filter
            </p>
          </div>
        )}
      </div>

      {/* Reset confirm modal */}
      {showResetConfirm && (
        <div className="fixed inset-0 z-50 flex items-center justify-center
                        bg-black/80 backdrop-blur-sm">
          <div className="bg-[#0f172a] border border-red-500/40 rounded-2xl
                          p-8 max-w-md w-full mx-4 shadow-2xl">
            <h3 className="text-xl font-black text-white mb-3">
              ⚠️ Reset Non-Labour Bonus
            </h3>
            <p className="text-slate-400 text-sm mb-2">
              This will DELETE the saved bonus records for{' '}
              <span className="text-white font-bold">
                {MONTHS[month-1]} {year}
              </span>{' '}
              and un-mark all processed entries.
            </p>
            <p className="text-red-400 text-xs mb-6 font-semibold">
              ⚠️ Only do this if bonuses have NOT yet been paid out.
            </p>
            <div className="flex gap-3">
              <button onClick={doReset}
                className="flex-1 bg-red-600 hover:bg-red-700 text-white
                           py-2.5 rounded-xl font-bold text-sm
                           transition-all active:scale-95">
                Yes, Reset
              </button>
              <button onClick={()=>setShowResetConfirm(false)}
                className="flex-1 border border-slate-600 text-slate-300
                           py-2.5 rounded-xl font-bold text-sm
                           hover:bg-slate-800 transition-all active:scale-95">
                Cancel
              </button>
            </div>
          </div>
        </div>
      )}

      <ConfirmModal {...confirmModal} onCancel={closeConfirm}/>
    </div>
  );
};

export default NonLabourPayment;
