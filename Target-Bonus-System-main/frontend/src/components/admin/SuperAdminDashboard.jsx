import React, { useState, useEffect } from 'react';
import api from '../../utils/axiosConfig';
import { Users, UserPlus, UserCog, Trash2, Edit3, X } from 'lucide-react';

const SuperAdminDashboard = () => {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [openDialog, setOpenDialog] = useState(false);
  const [editingUser, setEditingUser] = useState(null);
  const [formData, setFormData] = useState({ username: '', password: '', role: 'CLERK' });
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => { fetchUsers(); }, []);

  const fetchUsers = async () => {
    try { const res = await api.get('/api/users'); setUsers(res.data); }
    catch { setError('Failed to fetch system users'); }
    finally { setLoading(false); }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editingUser) {
        const updateData = { username: formData.username, role: formData.role };
        if (formData.password) updateData.password = formData.password;
        await api.put(`/api/users/${editingUser.id}`, updateData);
        setSuccess('Updated successfully');
      } else {
        await api.post('/api/auth/signup', formData);
        setSuccess('Registered successfully');
      }
      setOpenDialog(false); fetchUsers(); setTimeout(() => setSuccess(''), 3000);
    } catch (err) { setError(err.response?.data?.message || 'Transaction failed'); }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Terminate this user?')) return;
    try { await api.delete(`/api/users/${id}`); setSuccess('Deleted'); fetchUsers(); }
    catch { setError('Deletion failed'); }
  };

  const roleBadge = (role) => {
    const map = { SUPER_ADMIN: 'text-cyan-400 bg-cyan-500/10 border-cyan-500/20', ADMIN: 'text-purple-400 bg-purple-500/10 border-purple-500/20', CLERK: 'text-blue-400 bg-blue-500/10 border-blue-500/20' };
    return map[role] || 'text-slate-500 bg-slate-500/10 border-slate-500/20';
  };

  if (loading) return <div className="min-h-screen bg-[#020617] flex items-center justify-center text-cyan-500 font-black tracking-widest uppercase">Loading...</div>;

  return (
    <div className="min-h-screen bg-[#020617] text-slate-300">
      <div className="max-w-7xl mx-auto px-4 py-12">
        <header className="mb-12 flex flex-col md:flex-row md:items-end justify-between gap-6">
          <div>
            <h1 className="text-4xl font-black text-white italic uppercase tracking-tighter">
              Identity <span className="text-transparent bg-clip-text bg-gradient-to-r from-cyan-400 to-purple-500">Management</span>
            </h1>
            <p className="text-slate-500 font-medium">Control system access and manage administrative credentials.</p>
          </div>
          <button onClick={() => { setEditingUser(null); setFormData({ username: '', password: '', role: 'CLERK' }); setOpenDialog(true); }}
            className="w-fit bg-gradient-to-r from-cyan-500 to-blue-600 px-6 py-2.5 rounded-full font-semibold text-white text-xs tracking-wide shadow-lg hover:-translate-y-0.5 transition-all active:scale-95 flex items-center gap-2">
            <UserPlus size={18} /> Register New User
          </button>
        </header>

        {success && <div className="mb-6 p-4 bg-green-500/10 border border-green-500/50 text-green-400 rounded-xl text-xs font-bold tracking-widest uppercase">✅ {success}</div>}
        {error && <div className="mb-6 p-4 bg-red-500/10 border border-red-500/50 text-red-400 rounded-xl text-xs font-bold">⚠️ {error}</div>}

        <div className="bg-[#0f172a] rounded-[2.5rem] border border-slate-800 overflow-hidden shadow-2xl">
          <div className="p-8 border-b border-slate-800 bg-slate-800/30 flex items-center gap-3">
            <UserCog className="text-cyan-500" />
            <h2 className="text-xl font-bold text-white uppercase italic tracking-tighter">User Registry</h2>
          </div>
          <div className="overflow-x-auto">
            <table className="w-full text-left">
              <thead className="bg-slate-800/50 text-cyan-400 text-[10px] font-black uppercase tracking-widest">
                <tr><th className="px-8 py-4">ID</th><th className="px-8 py-4">Username</th><th className="px-8 py-4">Role</th><th className="px-8 py-4 text-right">Actions</th></tr>
              </thead>
              <tbody className="divide-y divide-slate-800/50">
                {users.map((u) => (
                  <tr key={u.id} className="hover:bg-white/5 transition-colors group">
                    <td className="px-8 py-5 font-mono text-xs text-slate-500">#{u.id}</td>
                    <td className="px-8 py-5">
                      <div className="flex items-center gap-3">
                        <div className="w-8 h-8 rounded-full bg-slate-800 flex items-center justify-center text-xs font-black text-cyan-500 border border-slate-700">{u.username.charAt(0).toUpperCase()}</div>
                        <span className="text-white font-bold uppercase text-sm tracking-tight">{u.username}</span>
                      </div>
                    </td>
                    <td className="px-8 py-5"><span className={`px-3 py-1 rounded-full text-[9px] font-black uppercase tracking-widest border ${roleBadge(u.role)}`}>{u.role}</span></td>
                    <td className="px-8 py-5 text-right">
                      <div className="flex items-center justify-end gap-2">
                        <button onClick={() => { setEditingUser(u); setFormData({ username: u.username, password: '', role: u.role }); setOpenDialog(true); }} className="p-2 text-cyan-400 hover:bg-cyan-500/10 rounded-lg transition-all active:scale-90" title="Edit"><Edit3 size={16} /></button>
                        {u.role !== 'SUPER_ADMIN' && <button onClick={() => handleDelete(u.id)} className="p-2 text-red-500 hover:bg-red-500/10 rounded-lg transition-all active:scale-90" title="Delete"><Trash2 size={16} /></button>}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>

      {/* Custom modal — no MUI dependency */}
      {openDialog && (
        <div className="fixed inset-0 z-[150] flex items-center justify-center p-4 bg-[#020617]/90 backdrop-blur-sm">
          <div className="bg-[#0f172a] border border-slate-800 w-full max-w-md rounded-[3rem] p-10 shadow-2xl shadow-cyan-500/10">
            <div className="flex justify-between items-center mb-8">
              <h2 className="text-2xl font-black text-white italic uppercase tracking-tighter">
                {editingUser ? 'Update' : 'Register'} <span className="text-cyan-500">Personnel</span>
              </h2>
              <button onClick={() => setOpenDialog(false)} className="text-slate-500 hover:text-white transition-colors"><X size={24} /></button>
            </div>
            <form onSubmit={handleSubmit} className="space-y-6">
              <div className="space-y-2">
                <label className="text-[10px] font-black uppercase text-slate-500 tracking-widest ml-1">Username</label>
                <input required value={formData.username} onChange={(e) => setFormData({ ...formData, username: e.target.value })} className="w-full bg-[#020617] border border-slate-700 rounded-2xl px-5 py-4 focus:border-cyan-500 outline-none text-white font-bold" />
              </div>
              <div className="space-y-2">
                <label className="text-[10px] font-black uppercase text-slate-500 tracking-widest ml-1">Password {editingUser && <span className="text-slate-600">(leave blank to keep current)</span>}</label>
                <input type="password" required={!editingUser} value={formData.password} onChange={(e) => setFormData({ ...formData, password: e.target.value })} className="w-full bg-[#020617] border border-slate-700 rounded-2xl px-5 py-4 focus:border-cyan-500 outline-none text-white font-bold" />
              </div>
              <div className="space-y-2">
                <label className="text-[10px] font-black uppercase text-slate-500 tracking-widest ml-1">Role</label>
                <select value={formData.role} onChange={(e) => setFormData({ ...formData, role: e.target.value })} className="w-full bg-[#020617] border border-slate-700 rounded-2xl px-5 py-4 focus:border-cyan-500 outline-none text-slate-400 font-black">
                  <option value="CLERK">CLERK</option>
                  <option value="ADMIN">ADMIN</option>
                </select>
              </div>
              <button type="submit" className="w-full bg-gradient-to-r from-cyan-500 to-blue-600 py-3 rounded-full font-semibold text-white text-sm tracking-wide shadow-lg hover:-translate-y-0.5 transition-all active:scale-95 mt-4">
                {editingUser ? 'Confirm Update' : 'Initialize Account'}
              </button>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default SuperAdminDashboard;
