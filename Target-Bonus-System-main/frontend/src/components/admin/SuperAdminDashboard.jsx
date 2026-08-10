import React, { useState, useEffect } from 'react';
import { toast } from 'react-toastify';
import api from '../../utils/axiosConfig';
import useCurrentUser from '../../utils/useCurrentUser';
import { UserPlus, UserCog, Trash2, Edit3, X, Eye, EyeOff, Copy, Check, ShieldCheck, ShieldOff } from 'lucide-react';
import ConfirmModal from '../layout/ConfirmModal';
import Pagination from '../layout/Pagination';

const PAGE_SIZE = 10;

const SuperAdminDashboard = () => {
  const { user: currentUser } = useCurrentUser();
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [openDialog, setOpenDialog] = useState(false);
  const [editingUser, setEditingUser] = useState(null);
  const [formData, setFormData] = useState({ username: '', password: '', role: 'PAYMENT_OFFICER', fullName: '' });
  const [currentPage, setCurrentPage] = useState(1);
  const [togglingId, setTogglingId] = useState(null);
  const [confirmModal, setConfirmModal] = useState({
    open: false, title: '', message: '', onConfirm: null,
    variant: 'danger', icon: 'delete', confirmText: 'Delete', cancelText: 'Cancel'
  });

  const openConfirm = ({ title, message, variant = 'danger', icon = 'delete',
                         confirmText = 'Delete', onConfirm }) => {
    setConfirmModal({ open: true, title, message, variant, icon, confirmText, cancelText: 'Cancel', onConfirm });
  };
  const closeConfirm = () => setConfirmModal((m) => ({ ...m, open: false }));

  // Data Entry user creation
  const [payOffices, setPayOffices] = useState([]);
  const [deForm, setDeForm] = useState({ fullName: '', payOffice: '', username: '', password: '' });
  const [deUserIdPreview, setDeUserIdPreview] = useState('');
  const [deShowPassword, setDeShowPassword] = useState(false);
  const [deError, setDeError] = useState('');
  const [deSubmitting, setDeSubmitting] = useState(false);
  const [credentialsCard, setCredentialsCard] = useState(null);
  const [copiedField, setCopiedField] = useState('');

  useEffect(() => { fetchUsers(); fetchPayOffices(); }, []);

  const fetchUsers = async () => {
    try { const res = await api.get('/api/users'); setUsers(res.data); setCurrentPage(1); }
    catch { toast.error('Failed to fetch system users'); }
    finally { setLoading(false); }
  };

  const fetchPayOffices = async () => {
    try { const res = await api.get('/api/public/pay-offices'); setPayOffices(res.data || []); }
    catch { /* degrade gracefully — optional dropdown data */ }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editingUser) {
        const updateData = { username: formData.username, role: formData.role, fullName: formData.fullName };
        if (formData.password) updateData.password = formData.password;
        await api.put(`/api/users/${editingUser.id}`, updateData);
        toast.success('Updated successfully');
      } else {
        await api.post('/api/auth/signup', formData);
        toast.success('Registered successfully');
      }
      setOpenDialog(false); fetchUsers();
    } catch (err) { toast.error(err.response?.data?.message || 'Transaction failed'); }
  };

  const handleToggleAccess = async (u) => {
    const nextEnabled = !u.enabled;
    setTogglingId(u.id);
    try {
      await api.put(`/api/admin/users/${u.id}/access`, { enabled: nextEnabled });
      toast.success(nextEnabled ? 'Access granted.' : 'Access denied.');
      fetchUsers();
    } catch (err) {
      toast.error(err.response?.data?.error || err.response?.data?.message || 'Failed to update access.');
    } finally {
      setTogglingId(null);
    }
  };

  const handleDelete = (id) => {
    openConfirm({
      title: 'Terminate User',
      message: 'This user account will be permanently removed and lose all system access. This action cannot be undone.',
      icon: 'delete',
      variant: 'danger',
      confirmText: 'Terminate',
      onConfirm: async () => {
        closeConfirm();
        try { await api.delete(`/api/users/${id}`); toast.success('Deleted'); fetchUsers(); }
        catch { toast.error('Deletion failed'); }
      },
    });
  };

  const pagedUsers = users.slice((currentPage - 1) * PAGE_SIZE, currentPage * PAGE_SIZE);

  const roleBadge = (role) => {
    const map = {
      ADMIN: 'text-cyan-400 bg-cyan-500/10 border-cyan-500/20',
      PAYMENT_OFFICER: 'text-purple-400 bg-purple-500/10 border-purple-500/20',
      DATA_ENTRY: 'text-blue-400 bg-blue-500/10 border-blue-500/20',
    };
    return map[role] || 'text-slate-500 bg-slate-500/10 border-slate-500/20';
  };

  // ── Data Entry user creation ─────────────────────────────────────────
  const handleDePayOfficeChange = async (value) => {
    setDeForm((prev) => ({ ...prev, payOffice: value }));
    setDeUserIdPreview('');
    if (!value) return;
    try {
      const res = await api.get('/api/users/next-user-id', { params: { payOffice: value } });
      setDeUserIdPreview(res.data?.userId || '');
    } catch {
      setDeUserIdPreview('');
    }
  };

  const handleDeSubmit = async (e) => {
    e.preventDefault();
    setDeError('');
    if (!deForm.fullName.trim() || !deForm.payOffice || !deForm.username.trim() || !deForm.password) {
      setDeError('All fields are required.');
      return;
    }
    setDeSubmitting(true);
    try {
      const res = await api.post('/api/users/create-data-entry', deForm);
      setCredentialsCard(res.data);
      setDeForm({ fullName: '', payOffice: '', username: '', password: '' });
      setDeUserIdPreview('');
      setDeShowPassword(false);
      fetchUsers();
    } catch (err) {
      setDeError(err.response?.data?.message || err.response?.data || 'Failed to create data entry user.');
    } finally {
      setDeSubmitting(false);
    }
  };

  const copyToClipboard = (field, value) => {
    navigator.clipboard?.writeText(String(value));
    setCopiedField(field);
    setTimeout(() => setCopiedField(''), 1500);
  };

  if (loading) return <div className="min-h-screen bg-[#020617] flex items-center justify-center text-cyan-500 font-black tracking-widest uppercase">Loading...</div>;

  return (
    <div className="min-h-screen bg-[#020617] text-slate-300">
      <div className="max-w-7xl mx-auto px-4 py-12">
        <header className="mb-12 flex flex-col md:flex-row md:items-end justify-between gap-6">
          <div>
            <h1 className="text-4xl font-black text-white italic uppercase tracking-tighter">
              User <span className="text-transparent bg-clip-text bg-gradient-to-r from-cyan-400 to-purple-500">Management</span>
            </h1>
            <p className="text-slate-500 font-medium">Control system access and manage administrative credentials.</p>
          </div>
          <button onClick={() => { setEditingUser(null); setFormData({ username: '', password: '', role: 'PAYMENT_OFFICER', fullName: '' }); setOpenDialog(true); }}
            className="w-fit bg-gradient-to-r from-cyan-500 to-blue-600 px-6 py-2.5 rounded-full font-semibold text-white text-xs tracking-wide shadow-lg hover:-translate-y-0.5 transition-all active:scale-95 flex items-center gap-2">
            <UserPlus size={18} /> Register New User
          </button>
        </header>

        {/* Data Entry user creation form */}
        <div className="bg-[#0f172a] rounded-[2.5rem] border border-slate-800 overflow-hidden shadow-2xl mb-10">
          <div className="p-8 border-b border-slate-800 bg-slate-800/30 flex items-center gap-3">
            <UserPlus className="text-cyan-500" />
            <h2 className="text-xl font-bold text-white uppercase italic tracking-tighter">Create Data Entry User</h2>
          </div>
          <form onSubmit={handleDeSubmit} className="p-8 space-y-6">
            {deError && <div className="p-4 bg-red-500/10 border border-red-500/50 text-red-400 rounded-xl text-xs font-bold">⚠️ {deError}</div>}
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div className="space-y-2">
                <label className="text-[10px] font-black uppercase text-slate-500 tracking-widest ml-1">Full Name</label>
                <input
                  value={deForm.fullName}
                  onChange={(e) => setDeForm((p) => ({ ...p, fullName: e.target.value }))}
                  placeholder="e.g. K.M. Nimal"
                  className="w-full bg-[#020617] border border-slate-700 rounded-2xl px-5 py-4 focus:border-cyan-500 outline-none text-white font-bold"
                />
              </div>
              <div className="space-y-2">
                <label className="text-[10px] font-black uppercase text-slate-500 tracking-widest ml-1">Pay Office</label>
                <select
                  value={deForm.payOffice}
                  onChange={(e) => handleDePayOfficeChange(e.target.value)}
                  className="w-full bg-[#020617] border border-slate-700 rounded-2xl px-5 py-4 focus:border-cyan-500 outline-none text-slate-300 font-bold"
                >
                  <option value="">Select pay office</option>
                  {payOffices.map((o) => <option key={o.id} value={o.name}>{o.name}</option>)}
                </select>
              </div>
            </div>
            <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
              <div className="space-y-2">
                <label className="text-[10px] font-black uppercase text-slate-500 tracking-widest ml-1">User ID (auto-generated)</label>
                <input
                  readOnly value={deUserIdPreview} placeholder="Select pay office"
                  className="w-full bg-slate-900 border border-slate-800 rounded-2xl px-5 py-4 text-cyan-400 font-black cursor-not-allowed"
                />
              </div>
              <div className="space-y-2">
                <label className="text-[10px] font-black uppercase text-slate-500 tracking-widest ml-1">Username</label>
                <input
                  value={deForm.username}
                  onChange={(e) => setDeForm((p) => ({ ...p, username: e.target.value }))}
                  placeholder="e.g. bq_nimal"
                  className="w-full bg-[#020617] border border-slate-700 rounded-2xl px-5 py-4 focus:border-cyan-500 outline-none text-white font-bold"
                />
              </div>
              <div className="space-y-2">
                <label className="text-[10px] font-black uppercase text-slate-500 tracking-widest ml-1">Password</label>
                <div className="relative">
                  <input
                    type={deShowPassword ? 'text' : 'password'}
                    value={deForm.password}
                    onChange={(e) => setDeForm((p) => ({ ...p, password: e.target.value }))}
                    className="w-full bg-[#020617] border border-slate-700 rounded-2xl px-5 py-4 pr-12 focus:border-cyan-500 outline-none text-white font-bold"
                  />
                  <button
                    type="button"
                    onClick={() => setDeShowPassword((s) => !s)}
                    className="absolute right-4 top-1/2 -translate-y-1/2 text-slate-500 hover:text-white transition-colors"
                  >
                    {deShowPassword ? <EyeOff size={18} /> : <Eye size={18} />}
                  </button>
                </div>
              </div>
            </div>
            <button
              type="submit"
              disabled={deSubmitting}
              className="bg-gradient-to-r from-cyan-500 to-blue-600 px-8 py-2.5 rounded-full font-semibold text-white text-sm tracking-wide shadow-lg hover:-translate-y-0.5 transition-all active:scale-95 disabled:opacity-50"
            >
              {deSubmitting ? 'Creating...' : 'Create Data Entry User'}
            </button>
          </form>
        </div>

        {/* Credentials card */}
        {credentialsCard && (
          <div className="bg-gradient-to-br from-green-500/10 to-cyan-500/10 border border-green-500/40 rounded-[2.5rem] p-8 mb-10 shadow-2xl">
            <div className="flex items-center justify-between mb-6">
              <div className="flex items-center gap-3">
                <ShieldCheck className="text-green-400" size={24} />
                <h3 className="text-xl font-black text-white uppercase italic tracking-tighter">Data Entry User Created</h3>
              </div>
              <button onClick={() => setCredentialsCard(null)} className="text-slate-400 hover:text-white transition-colors text-xs font-bold uppercase tracking-widest border border-slate-700 rounded-full px-4 py-1.5 hover:border-slate-500">
                Dismiss
              </button>
            </div>
            <p className="text-amber-400 text-xs font-semibold mb-6">⚠️ This password is shown only once. Note it down and communicate it to the user securely.</p>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              {[
                ['Full Name', credentialsCard.fullName],
                ['User ID', credentialsCard.userId],
                ['Username', credentialsCard.username],
                ['Password', credentialsCard.plainPassword],
                ['Pay Office', credentialsCard.payOffice],
              ].map(([label, value]) => (
                <div key={label} className="bg-[#020617]/60 border border-slate-800 rounded-2xl px-5 py-4 flex items-center justify-between gap-3">
                  <div>
                    <p className="text-[10px] font-black uppercase text-slate-500 tracking-widest">{label}</p>
                    <p className="text-white font-bold">{value}</p>
                  </div>
                  <button
                    onClick={() => copyToClipboard(label, value)}
                    className="p-2 text-slate-400 hover:text-cyan-400 transition-colors"
                    title={`Copy ${label}`}
                  >
                    {copiedField === label ? <Check size={16} className="text-green-400" /> : <Copy size={16} />}
                  </button>
                </div>
              ))}
            </div>
          </div>
        )}

        <div className="bg-[#0f172a] rounded-[2.5rem] border border-slate-800 overflow-hidden shadow-2xl">
          <div className="p-8 border-b border-slate-800 bg-slate-800/30 flex items-center gap-3">
            <UserCog className="text-cyan-500" />
            <h2 className="text-xl font-bold text-white uppercase italic tracking-tighter">User Registry</h2>
          </div>
          <div className="overflow-x-auto">
            <table className="w-full text-left">
              <thead className="bg-slate-800/50 text-cyan-400 text-[10px] font-black uppercase tracking-widest">
                <tr>
                  <th className="px-8 py-4">ID</th>
                  <th className="px-8 py-4">Full Name</th>
                  <th className="px-8 py-4">Username</th>
                  <th className="px-8 py-4">User ID</th>
                  <th className="px-8 py-4">Role</th>
                  <th className="px-8 py-4">Pay Office</th>
                  <th className="px-8 py-4">Status</th>
                  <th className="px-8 py-4 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800/50">
                {pagedUsers.map((u) => {
                  const isSelf = currentUser?.id != null && currentUser.id === u.id;
                  const canToggleAccess = u.role !== 'ADMIN' && !isSelf;
                  return (
                  <tr key={u.id} className="hover:bg-white/5 transition-colors group">
                    <td className="px-8 py-5 font-mono text-xs text-slate-500">#{u.id}</td>
                    <td className="px-8 py-5 text-sm text-slate-300">{u.fullName || '—'}</td>
                    <td className="px-8 py-5">
                      <div className="flex items-center gap-3">
                        <div className="w-8 h-8 rounded-full bg-slate-800 flex items-center justify-center text-xs font-black text-cyan-500 border border-slate-700">{u.username.charAt(0).toUpperCase()}</div>
                        <span className="text-white font-bold uppercase text-sm tracking-tight">{u.username}</span>
                      </div>
                    </td>
                    <td className="px-8 py-5 text-sm text-slate-400 font-mono">{u.userId || '—'}</td>
                    <td className="px-8 py-5"><span className={`px-3 py-1 rounded-full text-[9px] font-black uppercase tracking-widest border ${roleBadge(u.role)}`}>{u.role}</span></td>
                    <td className="px-8 py-5 text-sm text-slate-400">{u.payOffice || '—'}</td>
                    <td className="px-8 py-5">
                      <span className={`px-3 py-1 rounded-full text-[9px] font-black uppercase tracking-widest border ${
                        u.enabled
                          ? 'text-green-400 bg-green-500/10 border-green-500/20'
                          : 'text-slate-500 bg-slate-500/10 border-slate-600/40'
                      }`}>
                        {u.enabled ? 'Active' : 'Inactive'}
                      </span>
                    </td>
                    <td className="px-8 py-5 text-right">
                      <div className="flex items-center justify-end gap-2">
                        {canToggleAccess && (
                          <button
                            onClick={() => handleToggleAccess(u)}
                            disabled={togglingId === u.id}
                            className={`p-2 rounded-lg transition-all active:scale-90 disabled:opacity-40 ${
                              u.enabled ? 'text-amber-400 hover:bg-amber-500/10' : 'text-green-400 hover:bg-green-500/10'
                            }`}
                            title={u.enabled ? 'Deny Access' : 'Grant Access'}
                          >
                            {u.enabled ? <ShieldOff size={16} /> : <ShieldCheck size={16} />}
                          </button>
                        )}
                        <button onClick={() => { setEditingUser(u); setFormData({ username: u.username, password: '', role: u.role, fullName: u.fullName || '' }); setOpenDialog(true); }} className="p-2 text-cyan-400 hover:bg-cyan-500/10 rounded-lg transition-all active:scale-90" title="Edit"><Edit3 size={16} /></button>
                        {u.role !== 'ADMIN' && <button onClick={() => handleDelete(u.id)} className="p-2 text-red-500 hover:bg-red-500/10 rounded-lg transition-all active:scale-90" title="Delete"><Trash2 size={16} /></button>}
                      </div>
                    </td>
                  </tr>
                  );
                })}
              </tbody>
            </table>
            <Pagination
              currentPage={currentPage}
              totalItems={users.length}
              pageSize={PAGE_SIZE}
              onPageChange={setCurrentPage}
            />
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
                <label className="text-[10px] font-black uppercase text-slate-500 tracking-widest ml-1">Name</label>
                <input required value={formData.fullName} onChange={(e) => setFormData({ ...formData, fullName: e.target.value })} className="w-full bg-[#020617] border border-slate-700 rounded-2xl px-5 py-4 focus:border-cyan-500 outline-none text-white font-bold" />
              </div>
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
                  <option value="PAYMENT_OFFICER">PAYMENT_OFFICER</option>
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

      <ConfirmModal {...confirmModal} onCancel={closeConfirm} />
    </div>
  );
};

export default SuperAdminDashboard;
