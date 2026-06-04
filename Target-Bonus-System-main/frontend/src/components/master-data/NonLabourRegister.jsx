import React, { useEffect, useState } from 'react';
import api from '../../utils/axiosConfig';
import { Save, Edit2, Trash2, AlertCircle, CheckCircle, X } from 'lucide-react';

const NonLabourRegister = () => {
  const [vessels, setVessels] = useState([]);
  const [staffList, setStaffList] = useState([]);
  const [form, setForm] = useState({ computerNo: '', name: '', designation: [], vesselId: '', date: '' });
  const [editingId, setEditingId] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(null);

  const designationOptions = ['SO', 'Foreman', 'Telly Clerk', 'Driver'];

  useEffect(() => {
    loadVessels();
    loadStaff();
  }, []);

  const loadVessels = () =>
    api.get('/api/vessels')
      .then((res) => setVessels(res.data || []))
      .catch(() => setError('Failed to load vessels'));

  const loadStaff = () =>
    api.get('/api/nonlabour-info')
      .then((res) => setStaffList(res.data || []))
      .catch(() => setError('Failed to load staff information'));

  const handleCheckbox = (d) =>
    setForm((prev) => ({
      ...prev,
      designation: prev.designation.includes(d) ? prev.designation.filter((x) => x !== d) : [...prev.designation, d],
    }));

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true); setError(null); setSuccess(null);
    try {
      if (!form.computerNo || !form.name || form.designation.length === 0 || !form.vesselId)
        throw new Error('Please fill all required fields');
      const payload = { computerNo: form.computerNo, name: form.name, designation: form.designation.join(', '), vessel: { id: parseInt(form.vesselId) } };
      if (editingId) {
        await api.put(`/api/nonlabour-info/${editingId}`, payload);
        setSuccess('Staff record updated successfully!');
      } else {
        await api.post('/api/nonlabour-info', payload);
        setSuccess('Staff record created successfully!');
      }
      setForm({ computerNo: '', name: '', designation: [], vesselId: '', date: '' });
      setEditingId(null);
      loadStaff();
      setTimeout(() => setSuccess(null), 3000);
    } catch (err) {
      setError(err.response?.data || err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleEdit = (info) => {
    setForm({ computerNo: info.computerNo, name: info.name, designation: info.designation.split(', '), vesselId: info.vessel.id.toString(), date: info.date || '' });
    setEditingId(info.id);
    setError(null); setSuccess(null);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handleCancelEdit = () => {
    setForm({ computerNo: '', name: '', designation: [], vesselId: '', date: '' });
    setEditingId(null); setError(null); setSuccess(null);
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this staff record? This action cannot be undone.')) return;
    try {
      await api.delete(`/api/nonlabour-info/${id}`);
      setSuccess('Record deleted successfully!');
      loadStaff();
      setTimeout(() => setSuccess(null), 3000);
    } catch (err) {
      setError(err.response?.data || 'Failed to delete record');
    }
  };

  return (
    <div className="min-h-screen bg-[#020617] text-slate-300 font-bold uppercase tracking-tight">
      <div className="max-w-7xl mx-auto px-4 py-10">
        <h1 className="text-3xl font-black italic text-white mb-8 border-b border-slate-800 pb-4 uppercase">
          Non-Labour <span className="text-transparent bg-clip-text bg-gradient-to-r from-cyan-400 to-purple-500">Register</span>
        </h1>

        {success && <div className="mb-6 p-4 bg-green-500/10 border border-green-500/20 rounded-xl text-green-400 text-xs flex items-center gap-2"><CheckCircle size={16} /> {success}</div>}
        {error && <div className="mb-6 p-4 bg-red-500/10 border border-red-500/20 rounded-xl text-red-400 text-xs flex items-center gap-2"><AlertCircle size={16} /> {error}</div>}

        <form onSubmit={handleSubmit} className="bg-[#0f172a] p-8 rounded-[2rem] border border-slate-800 shadow-2xl space-y-6 mb-10">
          <div className="space-y-4">
            <label className="text-[10px] text-slate-500 tracking-widest block">Date *</label>
            <input type="date" name="date" value={form.date} onChange={(e) => setForm({ ...form, date: e.target.value })} required
              style={{ colorScheme: 'dark' }}
              className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white transition-all font-bold" />
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
            <div className="space-y-4">
              <label className="text-[10px] text-slate-500 tracking-widest block">Computer No *</label>
              <input type="text" name="computerNo" value={form.computerNo} onChange={(e) => setForm({ ...form, computerNo: e.target.value })} required placeholder="Enter Computer No" className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white transition-all font-bold" />
            </div>
            <div className="space-y-4">
              <label className="text-[10px] text-slate-500 tracking-widest block">Name *</label>
              <input type="text" name="name" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required placeholder="Enter Full Name" className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white transition-all font-bold" />
            </div>

            <div className="space-y-4 md:col-span-2">
              <label className="text-[10px] text-slate-500 tracking-widest block">Designation *</label>
              <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                {designationOptions.map((d) => (
                  <label key={d} className="flex items-center gap-3 bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 cursor-pointer hover:border-cyan-500 transition-all">
                    <input type="checkbox" checked={form.designation.includes(d)} onChange={() => handleCheckbox(d)} className="accent-cyan-500 h-5 w-5" />
                    <span className="text-sm text-white font-bold">{d}</span>
                  </label>
                ))}
              </div>
            </div>

            <div className="space-y-4 md:col-span-2">
              <label className="text-[10px] text-slate-500 tracking-widest block">Vessel *</label>
              <select name="vesselId" value={form.vesselId} onChange={(e) => setForm({ ...form, vesselId: e.target.value })} required className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white transition-all font-bold">
                <option value="">-- Select Registered Vessel --</option>
                {vessels.map((v) => <option key={v.id} value={v.id}>{v.vesselNumber} - {v.vesselName}</option>)}
              </select>
            </div>
          </div>

          <div className="flex gap-4 pt-4">
            <button type="submit" disabled={loading} className="w-fit bg-gradient-to-r from-cyan-500 to-blue-600 px-8 py-2.5 rounded-full font-semibold text-white text-sm tracking-wide shadow-lg hover:-translate-y-0.5 transition-all active:scale-95 flex items-center gap-2 disabled:opacity-50">
              <Save size={18} /> {loading ? 'Saving...' : (editingId ? 'Update Record' : 'Save Record')}
            </button>
            {editingId && (
              <button type="button" onClick={handleCancelEdit} className="w-fit border border-slate-600 px-8 py-2.5 rounded-full font-semibold text-slate-300 text-sm hover:bg-slate-800 transition-all active:scale-95 flex items-center gap-2">
                <X size={18} /> Cancel
              </button>
            )}
          </div>
        </form>

        <div className="bg-[#0f172a] rounded-[2rem] border border-slate-800 shadow-2xl overflow-hidden">
          <div className="p-6 border-b border-slate-800">
            <h2 className="text-xl font-black text-white uppercase">Registered <span className="text-cyan-400">Staff</span></h2>
          </div>
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead className="bg-[#020617]">
                <tr>
                  {['Computer No', 'Name', 'Designation', 'Vessel', 'Actions'].map((h) => (
                    <th key={h} className={`px-6 py-4 text-[10px] text-slate-500 tracking-widest uppercase ${h === 'Actions' ? 'text-center' : 'text-left'}`}>{h}</th>
                  ))}
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {staffList.map((info) => (
                  <tr key={info.id} className="hover:bg-white/5 transition-colors">
                    <td className="px-6 py-4 text-white font-mono font-bold">{info.computerNo}</td>
                    <td className="px-6 py-4 text-white font-bold">{info.name}</td>
                    <td className="px-6 py-4 text-cyan-400 text-xs font-bold">{info.designation}</td>
                    <td className="px-6 py-4 text-slate-400 text-xs font-bold">{info.vessel.vesselNumber} - {info.vessel.vesselName}</td>
                    <td className="px-6 py-4 text-center">
                      <div className="flex items-center justify-center gap-2">
                        <button onClick={() => handleEdit(info)} className="p-2 text-cyan-400 hover:bg-cyan-500/10 rounded-lg transition-all active:scale-90" title="Edit"><Edit2 size={16} /></button>
                        <button onClick={() => handleDelete(info.id)} className="p-2 text-red-500 hover:bg-red-500/10 rounded-lg transition-all active:scale-90" title="Delete"><Trash2 size={16} /></button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  );
};

export default NonLabourRegister;
