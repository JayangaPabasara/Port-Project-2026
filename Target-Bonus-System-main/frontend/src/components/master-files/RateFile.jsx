import React, { useState, useEffect } from 'react';
import { toast } from 'react-toastify';
import api from '../../utils/axiosConfig';
import useCurrentUser from '../../utils/useCurrentUser';
import { Plus, Edit2, Trash2 } from 'lucide-react';
import ConfirmModal from '../layout/ConfirmModal';
import Pagination from '../layout/Pagination';

const PAGE_SIZE = 10;

const RateFile = () => {
  const { isAdmin } = useCurrentUser();
  const [rates, setRates] = useState([]);
  const [loading, setLoading] = useState(true);
  const [editingId, setEditingId] = useState(null);
  const [formData, setFormData] = useState({ cargoCode: '', cargoDetails: '', target1: '', target2: '' });
  const [currentPage, setCurrentPage] = useState(1);

  // Bonus slab multipliers — admin-editable, applied to the summed First/Second
  // slab in every labour + non-labour bonus calculation.
  const [slab1Rate, setSlab1Rate] = useState('');
  const [slab2Rate, setSlab2Rate] = useState('');
  const [savingRates, setSavingRates] = useState(false);
  const [rateError, setRateError] = useState('');

  const [confirmModal, setConfirmModal] = useState({
    open: false, title: '', message: '', onConfirm: null,
    variant: 'danger', icon: 'delete', confirmText: 'Delete', cancelText: 'Cancel'
  });

  const openConfirm = ({ title, message, variant = 'danger', icon = 'delete',
                         confirmText = 'Delete', onConfirm }) => {
    setConfirmModal({ open: true, title, message, variant, icon, confirmText, cancelText: 'Cancel', onConfirm });
  };
  const closeConfirm = () => setConfirmModal((m) => ({ ...m, open: false }));

  useEffect(() => { fetchRates(); fetchBonusRates(); }, []);

  const fetchBonusRates = async () => {
    try {
      const res = await api.get('/api/public/bonus-rates');
      setSlab1Rate(res.data?.slab1Rate ?? '');
      setSlab2Rate(res.data?.slab2Rate ?? '');
    } catch (err) {
      console.error('Failed to load bonus slab rates:', err);
      // Do NOT show error for optional preload — degrade gracefully
    }
  };

  const handleUpdateRates = async (e) => {
    e.preventDefault();
    setRateError('');
    if (!isAdmin()) { toast.error('Unauthorised'); return; }
    setSavingRates(true);
    try {
      const res = await api.put('/api/bonus-rates', { slab1Rate, slab2Rate });
      setSlab1Rate(res.data.slab1Rate);
      setSlab2Rate(res.data.slab2Rate);
      toast.success('Bonus slab rates updated!');
    } catch (err) {
      setRateError(err.response?.data?.error || 'Failed to update slab rates.');
    } finally {
      setSavingRates(false);
    }
  };

  const fetchRates = async () => {
    try {
      // FIX: use /api/public/rate-files (no auth required for read)
      // Previously called /api/rate-files (protected) which caused
      // a 401 on page load triggering the axios logout interceptor.
      const res = await api.get('/api/public/rate-files');
      setRates(res.data);
      setCurrentPage(1);
    } catch (err) {
      toast.error('Failed to load rate records. Please refresh the page.');
      console.error('Failed to load rate files:', err);
    } finally {
      setLoading(false);
    }
  };

  const resetForm = () => {
    setFormData({ cargoCode: '', cargoDetails: '', target1: '', target2: '' });
    setEditingId(null);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!isAdmin()) { toast.error('Unauthorised'); return; }
    try {
      const payload = {
        cargoCode: parseInt(formData.cargoCode, 10),
        cargoDetails: formData.cargoDetails.trim(),
        target1: formData.target1 !== '' ? parseFloat(formData.target1) : null,
        target2: formData.target2 !== '' ? parseFloat(formData.target2) : null,
      };
      if (editingId) {
        // Write operations still use the protected endpoint — correct
        await api.put(`/api/rate-files/${editingId}`, payload);
        toast.success('Rate updated successfully!');
      } else {
        await api.post('/api/rate-files', payload);
        toast.success('Rate added successfully!');
      }
      resetForm(); fetchRates();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to save record.');
    }
  };

  const handleEdit = (r) => {
    setEditingId(r.cargoCode);
    setFormData({
      cargoCode: r.cargoCode.toString(),
      cargoDetails: r.cargoDetails || '',
      target1: r.target1 != null ? r.target1.toString() : '',
      target2: r.target2 != null ? r.target2.toString() : '',
    });
  };

  const handleDelete = (cargoCode) => {
    if (!isAdmin()) return;
    openConfirm({
      title: 'Delete Rate Record',
      message: 'This rate record will be permanently removed. This action cannot be undone.',
      icon: 'delete',
      variant: 'danger',
      confirmText: 'Delete',
      onConfirm: async () => {
        closeConfirm();
        try {
          await api.delete(`/api/rate-files/${cargoCode}`);
          toast.success('Deleted!');
          fetchRates();
        } catch (err) {
          toast.error(err.response?.data?.message || 'Failed to delete');
        }
      },
    });
  };

  const pagedRates = rates.slice((currentPage - 1) * PAGE_SIZE, currentPage * PAGE_SIZE);

  if (loading) return (
    <div className="min-h-screen bg-[#020617] flex items-center justify-center text-cyan-500 font-bold uppercase tracking-widest">
      Loading...
    </div>
  );

  return (
    <div className="min-h-screen bg-[#020617] text-slate-200">
      <div className="max-w-7xl mx-auto px-4 py-12">
        <header className="mb-10">
          <h1 className="text-4xl font-black uppercase tracking-tighter italic text-white mb-2">
            Rate{' '}
            <span className="text-transparent bg-clip-text bg-gradient-to-r from-cyan-400 to-purple-500">
              File
            </span>
          </h1>
          <p className="text-slate-500 font-medium">Define cargo target rates used for bonus calculation.</p>
        </header>

        {isAdmin() && (
          <section className="bg-[#0f172a] rounded-3xl p-8 mb-10 border border-slate-800 shadow-2xl">
            <h2 className="text-xl font-bold mb-2 text-cyan-400 flex items-center gap-2 uppercase tracking-widest text-sm">
              Bonus Slab Rates
            </h2>
            <p className="text-slate-500 text-xs mb-6">
              Multipliers applied to summed First/Second slabs. Changing these changes all future bonus calculations.
            </p>
            <form onSubmit={handleUpdateRates} className="grid grid-cols-1 md:grid-cols-4 gap-6">
              <div className="space-y-2">
                <label className="text-[10px] uppercase font-black tracking-widest text-slate-500">First Slab Rate</label>
                <input
                  type="number"
                  step="0.01"
                  min="0"
                  required
                  value={slab1Rate}
                  onChange={(e) => setSlab1Rate(e.target.value)}
                  onWheel={(e) => e.currentTarget.blur()}
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none transition-all text-white font-bold"
                />
              </div>
              <div className="space-y-2">
                <label className="text-[10px] uppercase font-black tracking-widest text-slate-500">Second Slab Rate</label>
                <input
                  type="number"
                  step="0.01"
                  min="0"
                  required
                  value={slab2Rate}
                  onChange={(e) => setSlab2Rate(e.target.value)}
                  onWheel={(e) => e.currentTarget.blur()}
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none transition-all text-white font-bold"
                />
              </div>
              <div className="flex items-end gap-3 md:col-span-2">
                <button
                  type="submit"
                  disabled={savingRates}
                  className="w-fit bg-gradient-to-r from-cyan-500 to-blue-600 px-8 py-2.5 rounded-full font-semibold text-white text-sm tracking-wide shadow-lg shadow-cyan-500/30 hover:shadow-cyan-500/50 hover:-translate-y-0.5 transition-all active:scale-95 disabled:opacity-50"
                >
                  {savingRates ? 'Updating...' : 'Update Rates'}
                </button>
              </div>
              {rateError && (
                <p className="text-xs text-red-400 font-semibold md:col-span-4">{rateError}</p>
              )}
            </form>
          </section>
        )}

        {isAdmin() && (
          <section className="bg-[#0f172a] rounded-3xl p-8 mb-10 border border-slate-800 shadow-2xl">
            <h2 className="text-xl font-bold mb-6 text-cyan-400 flex items-center gap-2 uppercase tracking-widest text-sm">
              <Plus size={20} /> {editingId ? 'Edit Rate' : 'Add New Rate'}
            </h2>
            <form onSubmit={handleSubmit} className="grid grid-cols-1 md:grid-cols-4 gap-6">
              <div className="space-y-2">
                <label className="text-[10px] uppercase font-black tracking-widest text-slate-500">Cargo Code</label>
                <input
                  type="number"
                  required
                  disabled={!!editingId}
                  max={99}
                  min={0}
                  value={formData.cargoCode}
                  onChange={(e) => setFormData({ ...formData, cargoCode: e.target.value })}
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none transition-all text-white font-bold disabled:opacity-50 disabled:cursor-not-allowed"
                />
              </div>
              <div className="space-y-2">
                <label className="text-[10px] uppercase font-black tracking-widest text-slate-500">Cargo Details</label>
                <input
                  type="text"
                  required
                  maxLength={30}
                  value={formData.cargoDetails}
                  onChange={(e) => setFormData({ ...formData, cargoDetails: e.target.value })}
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none transition-all text-white font-bold"
                />
              </div>
              <div className="space-y-2">
                <label className="text-[10px] uppercase font-black tracking-widest text-slate-500">Target 1</label>
                <input
                  type="number"
                  step="0.01"
                  value={formData.target1}
                  onChange={(e) => setFormData({ ...formData, target1: e.target.value })}
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none transition-all text-white font-bold"
                />
              </div>
              <div className="space-y-2">
                <label className="text-[10px] uppercase font-black tracking-widest text-slate-500">Target 2</label>
                <input
                  type="number"
                  step="0.01"
                  value={formData.target2}
                  onChange={(e) => setFormData({ ...formData, target2: e.target.value })}
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none transition-all text-white font-bold"
                />
              </div>
              <div className="flex items-end gap-3 pt-2 md:col-span-4">
                <button
                  type="submit"
                  className="w-fit bg-gradient-to-r from-cyan-500 to-blue-600 px-8 py-2.5 rounded-full font-semibold text-white text-sm tracking-wide shadow-lg shadow-cyan-500/30 hover:shadow-cyan-500/50 hover:-translate-y-0.5 transition-all active:scale-95"
                >
                  {editingId ? 'Update Rate' : 'Save Rate'}
                </button>
                {editingId && (
                  <button
                    type="button"
                    onClick={resetForm}
                    className="px-6 py-2.5 rounded-full font-semibold text-slate-300 text-sm border border-slate-700 hover:bg-slate-800 transition-all active:scale-95"
                  >
                    Cancel
                  </button>
                )}
              </div>
            </form>
          </section>
        )}

        <div className="bg-[#0f172a] rounded-3xl border border-slate-800 overflow-hidden shadow-2xl">
          <table className="w-full text-left">
            <thead className="bg-slate-800/50 text-cyan-400 text-[10px] uppercase font-black tracking-widest">
              <tr>
                <th className="px-6 py-4">Cargo Code</th>
                <th className="px-6 py-4">Cargo Details</th>
                <th className="px-6 py-4">Target 1</th>
                <th className="px-6 py-4">Target 2</th>
                <th className="px-6 py-4 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800">
              {pagedRates.map((r) => (
                <tr key={r.cargoCode} className="hover:bg-white/5 transition-colors group">
                  <td className="px-6 py-4 font-bold text-white">{r.cargoCode}</td>
                  <td className="px-6 py-4 font-medium text-slate-300">{r.cargoDetails}</td>
                  <td className="px-6 py-4 text-cyan-400 font-bold">
                    {r.target1 != null ? Number(r.target1).toFixed(2) : '—'}
                  </td>
                  <td className="px-6 py-4 text-cyan-400 font-bold">
                    {r.target2 != null ? Number(r.target2).toFixed(2) : '—'}
                  </td>
                  <td className="px-6 py-4 text-right">
                    <div className="flex items-center justify-end gap-2">
                      <button
                        onClick={() => handleEdit(r)}
                        className="p-2 text-cyan-400 hover:bg-cyan-500/10 rounded-lg transition-all active:scale-90"
                        title="Edit"
                      >
                        <Edit2 size={16} />
                      </button>
                      <button
                        onClick={() => handleDelete(r.cargoCode)}
                        className="p-2 text-red-500 hover:bg-red-500/10 rounded-lg transition-all active:scale-90"
                        title="Delete"
                      >
                        <Trash2 size={16} />
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
              {rates.length === 0 && (
                <tr>
                  <td colSpan={5} className="px-6 py-8 text-center text-slate-500 font-medium">
                    No rate records found. Add a rate above to get started.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
          <Pagination
            currentPage={currentPage}
            totalItems={rates.length}
            pageSize={PAGE_SIZE}
            onPageChange={setCurrentPage}
          />
        </div>
      </div>

      <ConfirmModal {...confirmModal} onCancel={closeConfirm} />
    </div>
  );
};

export default RateFile;