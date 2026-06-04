import React, { useState, useEffect } from 'react';
import api from '../../utils/axiosConfig';
import useCurrentUser from '../../utils/useCurrentUser';
import { Plus, Edit2, Trash2 } from 'lucide-react';

const VesselInformation = () => {
  const { isSuperAdmin } = useCurrentUser();
  const [vessels, setVessels] = useState([]);
  const [loading, setLoading] = useState(true);
  const [editingId, setEditingId] = useState(null);
  const [formData, setFormData] = useState({ vesselNumber: '', vesselName: '', arrivalDate: '', departureDate: '', totalWeight: '' });
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => { fetchVessels(); }, []);

  const fetchVessels = async () => {
    try {
      const res = await api.get('/api/vessels');
      setVessels(res.data);
    } catch { /* handled by axios interceptor */ }
    finally { setLoading(false); }
  };

  const resetForm = () => {
    setFormData({ vesselNumber: '', vesselName: '', arrivalDate: '', departureDate: '', totalWeight: '' });
    setEditingId(null);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(''); setSuccess('');
    if (!isSuperAdmin()) { setError('Unauthorised'); return; }
    try {
      const payload = {
        vesselNumber: formData.vesselNumber.trim(),
        vesselName: formData.vesselName.trim(),
        arrivalDate: formData.arrivalDate,
        departureDate: formData.departureDate || null,
        totalWeight: formData.totalWeight ? parseFloat(formData.totalWeight) : null,
      };
      if (editingId) {
        await api.put(`/api/vessels/${editingId}`, payload);
        setSuccess('Vessel updated successfully!');
      } else {
        await api.post('/api/vessels', payload);
        setSuccess('Vessel added successfully!');
      }
      resetForm(); fetchVessels();
      setTimeout(() => setSuccess(''), 3000);
    } catch { setError('Failed to save record.'); }
  };

  const handleEdit = (v) => {
    setEditingId(v.id);
    setFormData({ vesselNumber: v.vesselNumber || '', vesselName: v.vesselName || '', arrivalDate: v.arrivalDate || '', departureDate: v.departureDate || '', totalWeight: v.totalWeight ? v.totalWeight.toString() : '' });
  };

  const handleDelete = async (id) => {
    if (!isSuperAdmin() || !window.confirm('Delete this vessel?')) return;
    try { await api.delete(`/api/vessels/${id}`); setSuccess('Deleted!'); fetchVessels(); }
    catch { setError('Failed to delete'); }
  };

  if (loading) return <div className="min-h-screen bg-[#020617] flex items-center justify-center text-cyan-500 font-bold uppercase tracking-widest">Loading...</div>;

  return (
    <div className="min-h-screen bg-[#020617] text-slate-200">
      <div className="max-w-7xl mx-auto px-4 py-12">
        <header className="mb-10">
          <h1 className="text-4xl font-black uppercase tracking-tighter italic text-white mb-2">
            Vessel <span className="text-transparent bg-clip-text bg-gradient-to-r from-cyan-400 to-purple-500">Registry</span>
          </h1>
          <p className="text-slate-500 font-medium">Add and manage vessel records in the secure dock.</p>
        </header>

        {success && <div className="mb-6 p-4 bg-green-500/10 border border-green-500/30 text-green-400 rounded-xl font-semibold">{success}</div>}
        {error && <div className="mb-6 p-4 bg-red-500/10 border border-red-500/30 text-red-400 rounded-xl font-semibold">{error}</div>}

        {isSuperAdmin() && (
          <section className="bg-[#0f172a] rounded-3xl p-8 mb-10 border border-slate-800 shadow-2xl">
            <h2 className="text-xl font-bold mb-6 text-cyan-400 flex items-center gap-2 uppercase tracking-widest text-sm">
              <Plus size={20} /> {editingId ? 'Edit Vessel' : 'Register New Vessel'}
            </h2>
            <form onSubmit={handleSubmit} className="grid grid-cols-1 md:grid-cols-3 gap-6">
              {[
                { label: 'Vessel Number', name: 'vesselNumber', required: true },
                { label: 'Vessel Name', name: 'vesselName', required: true },
                { label: 'Total Weight', name: 'totalWeight', type: 'number' },
              ].map(({ label, name, type = 'text', required }) => (
                <div key={name} className="space-y-2">
                  <label className="text-[10px] uppercase font-black tracking-widest text-slate-500">{label}</label>
                  <input type={type} name={name} required={required} value={formData[name]} onChange={(e) => setFormData({ ...formData, [name]: e.target.value })} className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none transition-all text-white font-bold" />
                </div>
              ))}
              {[
                { label: 'Arrival Date', name: 'arrivalDate', required: true },
                { label: 'Departure Date', name: 'departureDate' },
              ].map(({ label, name, required }) => (
                <div key={name} className="space-y-2">
                  <label className="text-[10px] uppercase font-black tracking-widest text-slate-500">{label}</label>
                  <input type="date" name={name} required={required} value={formData[name]} onChange={(e) => setFormData({ ...formData, [name]: e.target.value })}
                    style={{ colorScheme: 'dark' }}
                    className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white transition-all font-bold" />
                </div>
              ))}
              <div className="flex items-end pt-2">
                <button type="submit" className="w-fit bg-gradient-to-r from-cyan-500 to-blue-600 px-8 py-2.5 rounded-full font-semibold text-white text-sm tracking-wide shadow-lg shadow-cyan-500/30 hover:shadow-cyan-500/50 hover:-translate-y-0.5 transition-all active:scale-95">
                  {editingId ? 'Update Vessel' : 'Save Vessel'}
                </button>
              </div>
            </form>
          </section>
        )}

        <div className="bg-[#0f172a] rounded-3xl border border-slate-800 overflow-hidden shadow-2xl">
          <table className="w-full text-left">
            <thead className="bg-slate-800/50 text-cyan-400 text-[10px] uppercase font-black tracking-widest">
              <tr>
                <th className="px-6 py-4">ID</th><th className="px-6 py-4">Number</th><th className="px-6 py-4">Name</th>
                <th className="px-6 py-4">Weight</th><th className="px-6 py-4">Arrival</th><th className="px-6 py-4 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800">
              {vessels.map((v) => (
                <tr key={v.id} className="hover:bg-white/5 transition-colors group">
                  <td className="px-6 py-4 text-slate-500 font-mono text-xs font-bold">{v.id}</td>
                  <td className="px-6 py-4 font-bold text-white">{v.vesselNumber}</td>
                  <td className="px-6 py-4 font-medium text-slate-300">{v.vesselName}</td>
                  <td className="px-6 py-4"><span className="text-cyan-400 font-bold">{v.totalWeight?.toFixed(2)}</span> <span className="text-[10px] text-slate-500 uppercase font-bold">Tons</span></td>
                  <td className="px-6 py-4 text-xs text-slate-400 font-bold">{v.arrivalDate}</td>
                  <td className="px-6 py-4 text-right">
                    <div className="flex items-center justify-end gap-2">
                      <button onClick={() => handleEdit(v)} className="p-2 text-cyan-400 hover:bg-cyan-500/10 rounded-lg transition-all active:scale-90" title="Edit"><Edit2 size={16} /></button>
                      <button onClick={() => handleDelete(v.id)} className="p-2 text-red-500 hover:bg-red-500/10 rounded-lg transition-all active:scale-90" title="Delete"><Trash2 size={16} /></button>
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

export default VesselInformation;
