import React, { useState, useEffect } from 'react';
import api from '../../utils/axiosConfig';
import useCurrentUser from '../../utils/useCurrentUser';
import { Edit, Trash } from 'lucide-react';

const LabourInformation = () => {
  const { isSuperAdmin } = useCurrentUser();
  const [labours, setLabours] = useState([]);
  const [vessels, setVessels] = useState([]);
  const [loading, setLoading] = useState(true);
  const [editingId, setEditingId] = useState(null);
  const [formData, setFormData] = useState({ employeeId: '', name: '', role: '', vesselId: '' });

  useEffect(() => { fetchVessels(); fetchLabours(); }, []);

  const fetchVessels = async () => {
    try { const res = await api.get('/api/vessels'); setVessels(res.data); } catch {}
  };
  const fetchLabours = async () => {
    try { const res = await api.get('/api/labours'); setLabours(res.data); } catch {}
    finally { setLoading(false); }
  };

  const handleEdit = (labour) => {
    setFormData({ employeeId: labour.employeeId, name: labour.employeeName, role: labour.role, vesselId: '' });
    setEditingId(labour.id);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handleCancel = () => {
    setFormData({ employeeId: '', name: '', role: '', vesselId: '' });
    setEditingId(null);
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this labour record?')) return;
    try { await api.delete(`/api/labours/${id}`); fetchLabours(); }
    catch (e) { console.error('Delete error:', e); }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!isSuperAdmin()) return;
    try {
      const selected = vessels.find((v) => v.id.toString() === formData.vesselId);
      const payload = {
        employeeId: formData.employeeId,
        employeeName: formData.name,
        role: formData.role,
        workingVessel: selected ? `${selected.vesselNumber} - ${selected.vesselName}` : 'N/A',
      };
      if (editingId) await api.put(`/api/labours/${editingId}`, payload);
      else await api.post('/api/labours', payload);
      fetchLabours(); handleCancel();
    } catch (e) { console.error('Submit error:', e); }
  };

  if (loading) return <div className="min-h-screen bg-[#020617] flex items-center justify-center text-cyan-500">Loading...</div>;

  return (
    <div className="min-h-screen bg-[#020617] text-slate-300">
      <div className="max-w-7xl mx-auto px-6 py-12">
        <h1 className="text-4xl font-black uppercase italic text-white mb-10">
          Labour <span className="text-transparent bg-clip-text bg-gradient-to-r from-cyan-400 to-purple-500">Register</span>
        </h1>

        {isSuperAdmin() && (
          <div className="bg-[#0f172a] p-8 rounded-3xl border border-slate-800 shadow-2xl mb-12">
            <h2 className="text-xs font-black uppercase text-cyan-500 tracking-widest mb-6">
              {editingId ? 'Update Personnel' : 'Enlist Personnel'}
            </h2>
            <form onSubmit={handleSubmit} className="grid grid-cols-1 md:grid-cols-4 gap-6">
              <input placeholder="Worker ID" value={formData.employeeId} onChange={(e) => setFormData({ ...formData, employeeId: e.target.value })} required className="bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none transition-all text-white" />
              <input placeholder="Worker Name" value={formData.name} onChange={(e) => setFormData({ ...formData, name: e.target.value })} required className="bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none transition-all text-white" />
              <input placeholder="Role / Designation" value={formData.role} onChange={(e) => setFormData({ ...formData, role: e.target.value })} required className="bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none transition-all text-white" />
              <select value={formData.vesselId} onChange={(e) => setFormData({ ...formData, vesselId: e.target.value })} required className="bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-slate-500 transition-all">
                <option value="">Select Vessel</option>
                {vessels.map((v) => <option key={v.id} value={v.id}>{v.vesselNumber}</option>)}
              </select>
              <div className="md:col-span-4 flex gap-4 pt-2">
                <button type="submit" className="w-fit bg-gradient-to-r from-cyan-500 to-blue-600 px-8 py-2.5 rounded-full font-semibold text-white text-sm tracking-wide shadow-lg hover:-translate-y-0.5 transition-all active:scale-95">
                  {editingId ? 'Update Record' : 'Enlist Personnel'}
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
          <table className="w-full text-left">
            <thead className="bg-slate-800/50 text-cyan-400 text-[10px] font-black uppercase tracking-widest">
              <tr>
                <th className="px-6 py-4">ID Code</th><th className="px-6 py-4">Full Name</th>
                <th className="px-6 py-4">Role</th><th className="px-6 py-4">Current Station</th>
                <th className="px-6 py-4 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800">
              {labours.map((l) => (
                <tr key={l.id} className="hover:bg-white/5 transition-all group">
                  <td className="px-6 py-4 font-mono text-cyan-400 font-bold">{l.employeeId}</td>
                  <td className="px-6 py-4 text-white uppercase text-sm font-black">{l.employeeName}</td>
                  <td className="px-6 py-4 text-slate-400 text-xs tracking-wide">{l.role}</td>
                  <td className="px-6 py-4 italic text-slate-500 text-sm">{l.workingVessel}</td>
                  <td className="px-6 py-4 text-right">
                    <div className="flex items-center justify-end gap-2">
                      <button onClick={() => handleEdit(l)} className="p-2 text-cyan-400 hover:bg-cyan-500/10 rounded-lg transition-all active:scale-90" title="Edit"><Edit size={16} /></button>
                      <button onClick={() => handleDelete(l.id)} className="p-2 text-red-500 hover:bg-red-500/10 rounded-lg transition-all active:scale-90" title="Delete"><Trash size={16} /></button>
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

export default LabourInformation;
