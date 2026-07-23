import React, { useState } from 'react';
import { Edit2, Trash2, DollarSign, RefreshCw, CheckCircle, AlertCircle } from 'lucide-react';
import api from '../../utils/axiosConfig';
import ConfirmModal from '../layout/ConfirmModal';
import Pagination from '../layout/Pagination';

const PAGE_SIZE = 10;
const MONTHS = [
  'January','February','March','April','May','June',
  'July','August','September','October','November','December'
];
const now = new Date();

const calcBonus = (firstSlab, secondSlab) => {
  const f = parseFloat(firstSlab) || 0;
  const s = parseFloat(secondSlab) || 0;
  return (f * 0.5 + s * 0.75).toFixed(2);
};

const NonLabourPayment = () => {
  const [month, setMonth]         = useState(now.getMonth() + 1);
  const [year, setYear]           = useState(now.getFullYear());
  const [entries, setEntries]     = useState([]);
  const [loading, setLoading]     = useState(false);
  const [loaded, setLoaded]       = useState(false);
  const [currentPage, setCurrentPage] = useState(1);
  const [status, setStatus]       = useState({ success: '', error: '' });

  // Edit state
  const [editingId, setEditingId]     = useState(null);
  const [editFirst, setEditFirst]     = useState('');
  const [editSecond, setEditSecond]   = useState('');
  const editPreview = calcBonus(editFirst, editSecond);

  // Confirm modal
  const [confirmModal, setConfirmModal] = useState({
    open: false, title: '', message: '', onConfirm: null,
    variant: 'danger', icon: 'delete', confirmText: 'Delete', cancelText: 'Cancel'
  });
  const openConfirm = ({ title, message, variant='danger', icon='delete',
                         confirmText='Delete', onConfirm }) =>
    setConfirmModal({ open:true, title, message, variant, icon, confirmText, cancelText:'Cancel', onConfirm });
  const closeConfirm = () => setConfirmModal(m => ({ ...m, open:false }));

  const fetchEntries = async (m = month, y = year) => {
    setLoading(true); setLoaded(true);
    try {
      const res = await api.get('/api/public/data-entry/non-labour-entries',
        { params: { month: m, year: y } });
      setEntries(res.data || []);
      setCurrentPage(1);
    } catch {
      setStatus({ success: '', error: 'Failed to load non-labour entries.' });
    } finally { setLoading(false); }
  };

  const handleApply = () => fetchEntries(month, year);
  const handleReset = () => { setMonth(now.getMonth()+1); setYear(now.getFullYear()); setEntries([]); setLoaded(false); };

  const startEdit = (entry) => {
    setEditingId(entry.id);
    setEditFirst(String(entry.firstSlab));
    setEditSecond(String(entry.secondSlab));
  };
  const cancelEdit = () => { setEditingId(null); setEditFirst(''); setEditSecond(''); };

  const saveEdit = async (id) => {
    setStatus({ success:'', error:'' });
    try {
      await api.put(`/api/non-labour-entries/${id}`, {
        firstSlab: parseFloat(editFirst),
        secondSlab: parseFloat(editSecond),
      });
      setStatus({ success:'Entry updated successfully.', error:'' });
      cancelEdit();
      fetchEntries(month, year);
      setTimeout(() => setStatus(s => ({ ...s, success:'' })), 3000);
    } catch (err) {
      setStatus({ success:'', error: err.response?.data?.error || 'Update failed.' });
    }
  };

  const handleDelete = (entry) => {
    openConfirm({
      title: 'Delete Non-Labour Entry',
      message: `Delete entry for ${entry.empName || 'employee '+entry.empNo} on ${entry.workDate}? This cannot be undone.`,
      icon: 'delete', variant: 'danger', confirmText: 'Delete',
      onConfirm: async () => {
        closeConfirm();
        try {
          await api.delete(`/api/non-labour-entries/${entry.id}`);
          setStatus({ success:'Entry deleted.', error:'' });
          fetchEntries(month, year);
          setTimeout(() => setStatus(s => ({ ...s, success:'' })), 3000);
        } catch (err) {
          setStatus({ success:'', error: err.response?.data?.error || 'Delete failed.' });
        }
      }
    });
  };

  const paged = entries.slice((currentPage-1)*PAGE_SIZE, currentPage*PAGE_SIZE);

  return (
    <div className="min-h-screen bg-[#020617] text-slate-300">
      <div className="max-w-7xl mx-auto px-4 py-12">

        {/* Header */}
        <div className="mb-10">
          <h1 className="text-4xl font-black uppercase italic tracking-tighter text-white">
            Non-Labour{' '}
            <span className="text-transparent bg-clip-text bg-gradient-to-r from-amber-400 to-orange-500">
              Payment
            </span>
          </h1>
          <p className="text-slate-500 mt-1">
            Review and manage non-labour bonus entries.
          </p>
        </div>

        {/* Status messages */}
        {status.success && (
          <div className="mb-6 p-4 bg-green-500/10 border border-green-500/30 text-green-400 rounded-xl text-sm font-semibold flex items-center gap-3">
            <CheckCircle size={18} /> {status.success}
          </div>
        )}
        {status.error && (
          <div className="mb-6 p-4 bg-red-500/10 border border-red-500/30 text-red-400 rounded-xl text-sm font-semibold flex items-center gap-3">
            <AlertCircle size={18} /> {status.error}
          </div>
        )}

        {/* Filter card */}
        <div className="bg-[#0f172a] border border-slate-800 rounded-3xl p-8 mb-8 shadow-2xl">
          <p className="text-[10px] font-black uppercase tracking-widest text-slate-500 mb-5">
            Filter Records
          </p>
          <div className="flex flex-wrap items-end gap-4">
            <div>
              <label className="text-[10px] uppercase font-black tracking-widest text-slate-500 block mb-2">Month</label>
              <select value={month} onChange={e => setMonth(Number(e.target.value))}
                className="bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 text-white outline-none focus:border-cyan-500">
                {MONTHS.map((m,i) => <option key={m} value={i+1}>{m}</option>)}
              </select>
            </div>
            <div>
              <label className="text-[10px] uppercase font-black tracking-widest text-slate-500 block mb-2">Year</label>
              <select value={year} onChange={e => setYear(Number(e.target.value))}
                className="bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 text-white outline-none focus:border-cyan-500">
                {[now.getFullYear()-2, now.getFullYear()-1, now.getFullYear(), now.getFullYear()+1]
                  .map(y => <option key={y} value={y}>{y}</option>)}
              </select>
            </div>
            <button onClick={handleApply} disabled={loading}
              className="bg-gradient-to-r from-cyan-500 to-blue-600 px-6 py-3 rounded-xl font-bold text-white text-sm shadow-lg hover:-translate-y-0.5 transition-all active:scale-95 disabled:opacity-50 flex items-center gap-2">
              <RefreshCw size={16} className={loading ? 'animate-spin' : ''} />
              Apply Filter
            </button>
            <button onClick={handleReset}
              className="border border-slate-600 text-slate-300 px-6 py-3 rounded-xl font-bold text-sm hover:bg-slate-800 transition-all active:scale-95">
              Reset
            </button>
          </div>
        </div>

        {/* Table */}
        {loaded && (
          <div className="bg-[#0f172a] border border-slate-800 rounded-3xl overflow-hidden shadow-2xl">
            <div className="px-6 py-4 border-b border-slate-800 flex items-center justify-between">
              <p className="text-sm font-bold text-white uppercase italic tracking-tight">
                Non-Labour Entries — {MONTHS[month-1]} {year}
              </p>
              <span className="text-xs text-slate-500">{entries.length} record{entries.length!==1?'s':''}</span>
            </div>

            <div className="overflow-x-auto">
              <table className="w-full text-left">
                <thead className="bg-slate-800/40 border-b border-slate-700">
                  <tr>
                    {['EMP NO','SERVICE NO','WORK DATE','BONUS','ACTIONS'].map(h => (
                      <th key={h} className="px-6 py-3 text-[10px] font-black uppercase tracking-widest text-cyan-400">
                        {h}
                      </th>
                    ))}
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-800">
                  {loading ? (
                    <tr><td colSpan={5} className="px-6 py-10 text-center text-slate-500">Loading...</td></tr>
                  ) : paged.length === 0 ? (
                    <tr><td colSpan={5} className="px-6 py-10 text-center text-slate-500 italic">
                      No non-labour entries found for {MONTHS[month-1]} {year}.
                    </td></tr>
                  ) : paged.map(entry => (
                    <React.Fragment key={entry.id}>
                      <tr className="hover:bg-white/5 transition-colors">
                        <td className="px-6 py-4 font-mono font-bold text-white text-sm">{entry.empNo}</td>
                        <td className="px-6 py-4 text-slate-300 text-sm">{entry.serviceToken || '—'}</td>
                        <td className="px-6 py-4 text-slate-300 text-sm">{entry.workDate}</td>
                        <td className="px-6 py-4">
                          <span className="text-cyan-400 font-black text-sm">
                            Rs. {calcBonus(entry.firstSlab, entry.secondSlab)}
                          </span>
                          <p className="text-[10px] text-slate-500 mt-0.5">
                            ({Number(entry.firstSlab).toFixed(2)} × 0.50) + ({Number(entry.secondSlab).toFixed(2)} × 0.75)
                          </p>
                        </td>
                        <td className="px-6 py-4">
                          <div className="flex items-center gap-2">
                            <button onClick={() => startEdit(entry)}
                              className="p-2 text-cyan-400 hover:bg-cyan-500/10 rounded-lg transition-all active:scale-90"
                              title="Edit first & second slab (bonus recalculates automatically)">
                              <Edit2 size={16} />
                            </button>
                            <button onClick={() => handleDelete(entry)}
                              className="p-2 text-red-500 hover:bg-red-500/10 rounded-lg transition-all active:scale-90"
                              title="Delete">
                              <Trash2 size={16} />
                            </button>
                          </div>
                        </td>
                      </tr>

                      {/* Inline edit row */}
                      {editingId === entry.id && (
                        <tr className="bg-cyan-900/10 border-l-2 border-cyan-500/40">
                          <td colSpan={5} className="px-6 py-5">
                            <div className="flex flex-wrap items-end gap-4">
                              <p className="text-xs text-cyan-400 font-bold uppercase tracking-widest w-full mb-1">
                                Edit Slab Values — Bonus recalculates automatically
                              </p>
                              <div>
                                <label className="text-[10px] text-slate-500 uppercase font-bold block mb-1">First Slab</label>
                                <input type="number" step="0.01" value={editFirst}
                                  onChange={e => setEditFirst(e.target.value)}
                                  className="bg-[#020617] border border-slate-700 rounded-lg px-3 py-2 text-white text-sm outline-none focus:border-cyan-500 w-32" />
                              </div>
                              <div>
                                <label className="text-[10px] text-slate-500 uppercase font-bold block mb-1">Second Slab</label>
                                <input type="number" step="0.01" value={editSecond}
                                  onChange={e => setEditSecond(e.target.value)}
                                  className="bg-[#020617] border border-slate-700 rounded-lg px-3 py-2 text-white text-sm outline-none focus:border-cyan-500 w-32" />
                              </div>
                              <div>
                                <p className="text-[10px] text-slate-500 uppercase font-bold mb-1">New Bonus</p>
                                <p className="text-cyan-400 font-black text-lg">Rs. {editPreview}</p>
                              </div>
                              <button onClick={() => saveEdit(entry.id)}
                                className="bg-gradient-to-r from-cyan-500 to-blue-600 px-5 py-2 rounded-lg text-white text-xs font-bold transition-all active:scale-95">
                                Save
                              </button>
                              <button onClick={cancelEdit}
                                className="border border-slate-600 text-slate-400 px-5 py-2 rounded-lg text-xs hover:bg-slate-800 transition-all active:scale-95">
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
              <Pagination currentPage={currentPage} totalItems={entries.length}
                pageSize={PAGE_SIZE} onPageChange={setCurrentPage} />
            </div>
          </div>
        )}

        {!loaded && !loading && (
          <div className="flex flex-col items-center justify-center py-24 text-slate-500">
            <DollarSign size={48} className="mb-4 text-slate-700" />
            <p className="text-lg font-semibold">Select a month and year, then click Apply Filter</p>
          </div>
        )}
      </div>

      <ConfirmModal {...confirmModal} onCancel={closeConfirm} />
    </div>
  );
};

export default NonLabourPayment;
