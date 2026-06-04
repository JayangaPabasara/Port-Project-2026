import React, { useState, useEffect } from 'react';
import api from '../../utils/axiosConfig';
import useCurrentUser from '../../utils/useCurrentUser';
import { Package, Trash2, Edit2, CheckCircle, AlertCircle } from 'lucide-react';

const CargoInformation = () => {
  const { isSuperAdmin } = useCurrentUser();
  const [cargos, setCargos] = useState([]);
  const [loading, setLoading] = useState(true);
  const [editingId, setEditingId] = useState(null);
  const [formData, setFormData] = useState({ cargoCode: '', description: '', employeeGroup: 'LABOUR' });
  const [message, setMessage] = useState({ type: '', text: '' });

  useEffect(() => { fetchCargos(); }, []);

  const fetchCargos = async () => {
    try {
      const res = await api.get('/api/admin/cargo-types');
      setCargos(res.data || []);
    } catch (e) {
      console.error('Error fetching cargos:', e);
    } finally {
      setLoading(false);
    }
  };

  const handleEdit = (cargo) => {
    setFormData({ cargoCode: cargo.cargoCode, description: cargo.description || '', employeeGroup: cargo.employeeGroup || 'LABOUR' });
    setEditingId(cargo.id);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handleCancel = () => {
    setFormData({ cargoCode: '', description: '', employeeGroup: 'LABOUR' });
    setEditingId(null);
  };

  const handleDelete = async (cargoId) => {
    if (!window.confirm('Delete this cargo record?')) return;
    try {
      await api.delete(`/api/admin/cargo-types/${cargoId}`);
      fetchCargos();
    } catch {
      setMessage({ type: 'error', text: 'Error deleting cargo' });
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!isSuperAdmin()) return;
    setMessage({ type: '', text: '' });
    try {
      const payload = { cargoCode: formData.cargoCode.trim(), description: formData.description.trim(), employeeGroup: formData.employeeGroup };
      if (editingId) {
        await api.put(`/api/admin/cargo-types/${editingId}`, payload);
        setMessage({ type: 'success', text: 'Cargo type updated successfully!' });
      } else {
        await api.post('/api/admin/cargo-types', payload);
        setMessage({ type: 'success', text: 'Cargo type created successfully!' });
      }
      setFormData({ cargoCode: '', description: '', employeeGroup: 'LABOUR' });
      setEditingId(null);
      setTimeout(() => { fetchCargos(); setMessage({ type: '', text: '' }); }, 2000);
    } catch (err) {
      setMessage({ type: 'error', text: err.response?.data?.message || 'Error saving cargo' });
    }
  };

  if (loading) return <div className="min-h-screen bg-[#020617] flex items-center justify-center text-cyan-500 tracking-tighter uppercase font-black">Fetching Cargo Stats...</div>;

  return (
    <div className="min-h-screen bg-[#020617] text-slate-300">
      <div className="max-w-7xl mx-auto px-4 py-12">
        <h1 className="text-4xl font-black uppercase italic tracking-tighter text-white mb-10">
          <span className="text-transparent bg-clip-text bg-gradient-to-r from-cyan-400 to-purple-500 italic">Cargo</span> Registry
        </h1>

        {message.text && (
          <div className={`mb-6 p-4 rounded-xl flex items-center gap-3 ${message.type === 'success' ? 'bg-green-500/10 border border-green-500/30 text-green-400' : 'bg-red-500/10 border border-red-500/30 text-red-400'}`}>
            {message.type === 'success' ? <CheckCircle size={20} /> : <AlertCircle size={20} />}
            <span className="font-semibold">{message.text}</span>
          </div>
        )}

        {isSuperAdmin() && (
          <div className="bg-[#0f172a] p-8 rounded-3xl border border-slate-800 mb-10 shadow-2xl">
            <h2 className="text-cyan-400 font-bold mb-6 flex items-center gap-2 uppercase tracking-widest text-sm">
              <Package size={18} /> {editingId ? 'Edit Cargo Type' : 'New Cargo Type'}
            </h2>
            <form onSubmit={handleSubmit} className="grid grid-cols-1 md:grid-cols-3 gap-6">
              <input placeholder="Cargo Code" value={formData.cargoCode} onChange={(e) => setFormData({ ...formData, cargoCode: e.target.value })} required disabled={!!editingId} className="bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 outline-none focus:border-cyan-500 transition-all disabled:opacity-50 text-white" />
              <input placeholder="Description" value={formData.description} onChange={(e) => setFormData({ ...formData, description: e.target.value })} required className="bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 outline-none focus:border-cyan-500 transition-all text-white" />
              <select value={formData.employeeGroup} onChange={(e) => setFormData({ ...formData, employeeGroup: e.target.value })} className="bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 outline-none focus:border-cyan-500 text-slate-400">
                <option value="LABOUR">Labour</option>
                <option value="NON_LABOUR">Non-Labour</option>
              </select>
              <div className="md:col-span-3 flex gap-4 pt-2">
                <button type="submit" className="w-fit bg-gradient-to-r from-cyan-500 to-blue-600 px-8 py-2.5 rounded-full font-semibold text-white text-sm tracking-wide shadow-lg shadow-cyan-500/30 hover:shadow-cyan-500/50 hover:-translate-y-0.5 transition-all active:scale-95">
                  {editingId ? 'Update Cargo' : 'Add Cargo'}
                </button>
                {editingId && (
                  <button type="button" onClick={handleCancel} className="w-fit border border-slate-600 px-8 py-2.5 rounded-full font-semibold text-slate-300 text-sm hover:bg-slate-800 transition-all active:scale-95">
                    Cancel
                  </button>
                )}
              </div>
            </form>
          </div>
        )}

        <div className="bg-[#0f172a] rounded-3xl border border-slate-800 overflow-hidden shadow-2xl">
          <table className="w-full text-left border-collapse">
            <thead className="bg-slate-800 text-cyan-400 text-xs font-black uppercase tracking-widest">
              <tr>
                <th className="px-6 py-4">Cargo Code</th>
                <th className="px-6 py-4">Description</th>
                <th className="px-6 py-4">Employee Group</th>
                <th className="px-6 py-4">Active</th>
                <th className="px-6 py-4 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800">
              {cargos.map((cargo) => (
                <tr key={cargo.id} className="hover:bg-white/5 transition-colors">
                  <td className="px-6 py-4 font-mono text-cyan-400 font-bold">{cargo.cargoCode}</td>
                  <td className="px-6 py-4 text-white font-medium">{cargo.description}</td>
                  <td className="px-6 py-4 text-center text-slate-300">{cargo.employeeGroup || '-'}</td>
                  <td className="px-6 py-4 text-center text-slate-300">{cargo.isActive ? 'Yes' : 'No'}</td>
                  <td className="px-6 py-4 text-right">
                    <div className="flex items-center justify-end gap-2">
                      <button onClick={() => handleEdit(cargo)} className="p-2 text-cyan-400 hover:bg-cyan-400/10 rounded-lg transition-all active:scale-90" title="Edit"><Edit2 size={16} /></button>
                      <button onClick={() => handleDelete(cargo.id)} className="p-2 text-red-500 hover:bg-red-500/10 rounded-lg transition-all active:scale-90" title="Delete"><Trash2 size={16} /></button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};

export default CargoInformation;
