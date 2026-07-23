import React, { useEffect, useState } from 'react';
import api from '../../utils/axiosConfig';
import { CheckCircle, AlertCircle, Send, Edit3, Trash2, X } from 'lucide-react';
import ConfirmModal from '../layout/ConfirmModal';
import Pagination from '../layout/Pagination';

const PAGE_SIZE = 10;

const emptyForm = { title: '', message: '' };

const InquiryPage = () => {
  const [inquiries, setInquiries] = useState([]);
  const [loading, setLoading] = useState(true);
  const [form, setForm] = useState(emptyForm);
  const [editingId, setEditingId] = useState(null);
  const [status, setStatus] = useState({ success: '', error: '' });
  const [submitting, setSubmitting] = useState(false);
  const [currentPage, setCurrentPage] = useState(1);
  const [confirmModal, setConfirmModal] = useState({
    open: false, title: '', message: '', onConfirm: null,
    variant: 'danger', icon: 'delete', confirmText: 'Delete', cancelText: 'Cancel'
  });

  const openConfirm = ({ title, message, variant = 'danger', icon = 'delete',
                         confirmText = 'Delete', onConfirm }) => {
    setConfirmModal({ open: true, title, message, variant, icon, confirmText, cancelText: 'Cancel', onConfirm });
  };
  const closeConfirm = () => setConfirmModal((m) => ({ ...m, open: false }));

  useEffect(() => { fetchMyInquiries(); }, []);

  const fetchMyInquiries = async () => {
    setLoading(true);
    try {
      const res = await api.get('/api/inquiries/my');
      setInquiries(res.data || []);
      setCurrentPage(1);
    } catch {
      setStatus((p) => ({ ...p, error: 'Failed to load your inquiries.' }));
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setStatus({ success: '', error: '' });
    if (!form.title.trim() || !form.message.trim()) {
      setStatus({ success: '', error: 'Title and message are required.' });
      return;
    }
    setSubmitting(true);
    try {
      if (editingId) {
        await api.put(`/api/inquiries/${editingId}`, form);
        setStatus({ success: 'Inquiry updated.', error: '' });
      } else {
        await api.post('/api/inquiries', form);
        setStatus({ success: 'Inquiry submitted.', error: '' });
      }
      setForm(emptyForm);
      setEditingId(null);
      fetchMyInquiries();
      setTimeout(() => setStatus((p) => ({ ...p, success: '' })), 3000);
    } catch (err) {
      setStatus({ success: '', error: err.response?.data?.message || err.response?.data || 'Failed to submit inquiry.' });
    } finally {
      setSubmitting(false);
    }
  };

  const startEdit = (inq) => {
    setEditingId(inq.id);
    setForm({ title: inq.title, message: inq.message });
  };

  const cancelEdit = () => {
    setEditingId(null);
    setForm(emptyForm);
  };

  const handleDelete = (id) => {
    openConfirm({
      title: 'Delete Inquiry',
      message: 'This inquiry will be permanently removed. This action cannot be undone.',
      icon: 'delete',
      variant: 'danger',
      confirmText: 'Delete',
      onConfirm: async () => {
        closeConfirm();
        setStatus({ success: '', error: '' });
        try {
          await api.delete(`/api/inquiries/${id}`);
          setStatus({ success: 'Inquiry deleted.', error: '' });
          if (editingId === id) cancelEdit();
          fetchMyInquiries();
          setTimeout(() => setStatus((p) => ({ ...p, success: '' })), 3000);
        } catch (err) {
          setStatus({ success: '', error: err.response?.data?.message || 'Failed to delete inquiry.' });
        }
      },
    });
  };

  const pagedInquiries = inquiries.slice((currentPage - 1) * PAGE_SIZE, currentPage * PAGE_SIZE);

  return (
    <div className="min-h-screen bg-[#020617] text-slate-300">
      <div className="max-w-5xl mx-auto px-4 py-12">
        <header className="mb-10">
          <h1 className="text-4xl font-black uppercase italic text-white tracking-tighter">
            My <span className="text-transparent bg-clip-text bg-gradient-to-r from-cyan-400 to-purple-500">Inquiries</span>
          </h1>
          <p className="text-slate-500">Send a question or issue to the administrator and track its status.</p>
        </header>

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

        <div className="bg-[#0f172a] p-8 rounded-3xl border border-slate-800 shadow-2xl mb-10">
          <div className="flex items-center justify-between mb-6">
            <h2 className="text-cyan-400 font-bold flex items-center gap-2 uppercase tracking-widest text-sm">
              <Send size={18} /> {editingId ? 'Edit Inquiry' : 'Submit New Inquiry'}
            </h2>
            {editingId && (
              <button onClick={cancelEdit} className="text-slate-500 hover:text-white text-xs font-bold flex items-center gap-1">
                <X size={14} /> Cancel edit
              </button>
            )}
          </div>
          <form onSubmit={handleSubmit} className="space-y-6">
            <div>
              <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Title</label>
              <input
                type="text" maxLength={100} value={form.title}
                onChange={(e) => setForm((p) => ({ ...p, title: e.target.value }))}
                placeholder="Short summary of your question"
                className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white"
              />
            </div>
            <div>
              <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Message</label>
              <textarea
                maxLength={1000} rows={4} value={form.message}
                onChange={(e) => setForm((p) => ({ ...p, message: e.target.value }))}
                placeholder="Describe your question or issue in detail"
                className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white resize-none"
              />
              <p className="text-[10px] text-slate-500 mt-1 text-right">{form.message.length}/1000</p>
            </div>
            <button
              type="submit"
              disabled={submitting}
              className="w-fit bg-gradient-to-r from-cyan-500 to-blue-600 px-8 py-2.5 rounded-full font-semibold text-white text-sm tracking-wide shadow-lg shadow-cyan-500/30 hover:shadow-cyan-500/50 hover:-translate-y-0.5 transition-all active:scale-95 disabled:opacity-50"
            >
              {submitting ? 'Submitting...' : editingId ? 'Save Changes' : 'Submit Inquiry'}
            </button>
          </form>
        </div>

        <div className="bg-[#0f172a] rounded-[2.5rem] border border-slate-800 overflow-hidden shadow-2xl">
          <div className="p-8 border-b border-slate-800 bg-slate-800/30">
            <h2 className="text-xl font-black text-white uppercase italic tracking-tighter">My Inquiries</h2>
          </div>
          <div className="overflow-x-auto">
            <table className="w-full text-left">
              <thead className="bg-slate-800/50 text-cyan-400 text-[10px] font-black uppercase tracking-widest">
                <tr>
                  <th className="px-6 py-4">#</th>
                  <th className="px-6 py-4">Title</th>
                  <th className="px-6 py-4">Message</th>
                  <th className="px-6 py-4">Status</th>
                  <th className="px-6 py-4">Sent At</th>
                  <th className="px-6 py-4 text-center">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {loading ? (
                  <tr><td colSpan="6" className="px-6 py-8 text-center text-slate-500">Loading...</td></tr>
                ) : inquiries.length === 0 ? (
                  <tr><td colSpan="6" className="px-6 py-8 text-center text-slate-500 italic">No inquiries submitted yet.</td></tr>
                ) : (
                  pagedInquiries.map((inq, idx) => (
                    <React.Fragment key={inq.id}>
                      <tr className="hover:bg-white/5 transition-colors">
                        <td className="px-6 py-4 text-sm text-slate-500">{(currentPage - 1) * PAGE_SIZE + idx + 1}</td>
                        <td className="px-6 py-4 font-bold text-white text-sm">{inq.title}</td>
                        <td className="px-6 py-4 text-sm text-slate-400 max-w-xs truncate">{inq.message}</td>
                        <td className="px-6 py-4">
                          <span className={`px-2.5 py-1 rounded-full text-[9px] font-black uppercase tracking-widest border ${
                            inq.status === 'OPEN'
                              ? 'text-amber-400 bg-amber-500/10 border-amber-500/30'
                              : 'text-green-400 bg-green-500/10 border-green-500/30'
                          }`}>
                            {inq.status}
                          </span>
                        </td>
                        <td className="px-6 py-4 text-sm text-slate-500">{new Date(inq.createdAt).toLocaleString()}</td>
                        <td className="px-6 py-4 text-center">
                          {inq.status === 'OPEN' ? (
                            <div className="flex items-center justify-center gap-2">
                              <button onClick={() => startEdit(inq)} className="p-2 text-cyan-400 hover:bg-cyan-500/10 rounded-lg transition-all active:scale-90" title="Edit"><Edit3 size={16} /></button>
                              <button onClick={() => handleDelete(inq.id)} className="p-2 text-red-500 hover:bg-red-500/10 rounded-lg transition-all active:scale-90" title="Delete"><Trash2 size={16} /></button>
                            </div>
                          ) : (
                            <span className="text-slate-600 text-xs">—</span>
                          )}
                        </td>
                      </tr>
                      {inq.status === 'RESOLVED' && inq.resolverNote && (
                        <tr>
                          <td colSpan="6" className="px-6 pb-4 -mt-2">
                            <div className="text-[11px] text-emerald-400 bg-emerald-500/5 border border-emerald-500/20 rounded-lg px-4 py-2">
                              Resolution: {inq.resolverNote}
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
              currentPage={currentPage}
              totalItems={inquiries.length}
              pageSize={PAGE_SIZE}
              onPageChange={setCurrentPage}
            />
          </div>
        </div>
      </div>

      <ConfirmModal {...confirmModal} onCancel={closeConfirm} />
    </div>
  );
};

export default InquiryPage;
