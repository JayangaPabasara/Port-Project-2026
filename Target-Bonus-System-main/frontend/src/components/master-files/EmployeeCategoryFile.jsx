import React, { useState, useEffect } from 'react';
import api from '../../utils/axiosConfig';
import useCurrentUser from '../../utils/useCurrentUser';
import { Plus, Edit2, Trash2 } from 'lucide-react';
import ConfirmModal from '../layout/ConfirmModal';
import Pagination from '../layout/Pagination';

const PAGE_SIZE = 10;

const EmployeeCategoryFile = () => {
  const { isAdmin } = useCurrentUser();
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [editingId, setEditingId] = useState(null);
  const [formData, setFormData] = useState({ empCat: '', designation: '' });
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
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

  useEffect(() => { fetchCategories(); }, []);

  const fetchCategories = async () => {
    try {
      // FIX: use /api/public/employee-categories (no auth required for read)
      // Previously called /api/employee-categories (protected) which caused
      // a 401 on page load triggering the axios logout interceptor.
      const res = await api.get('/api/public/employee-categories');
      setCategories(res.data);
      setCurrentPage(1);
    } catch (err) {
      // Show error in UI — do NOT rely on axios interceptor to silently handle this
      setError('Failed to load categories. Please refresh the page.');
      console.error('Failed to load employee categories:', err);
    } finally {
      setLoading(false);
    }
  };

  const resetForm = () => {
    setFormData({ empCat: '', designation: '' });
    setEditingId(null);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(''); setSuccess('');
    if (!isAdmin()) { setError('Unauthorised'); return; }
    try {
      const payload = {
        empCat: parseInt(formData.empCat, 10),
        designation: formData.designation.trim(),
      };
      if (editingId) {
        // Write operations still use the protected endpoint — correct
        await api.put(`/api/employee-categories/${editingId}`, payload);
        setSuccess('Category updated successfully!');
      } else {
        await api.post('/api/employee-categories', payload);
        setSuccess('Category added successfully!');
      }
      resetForm(); fetchCategories();
      setTimeout(() => setSuccess(''), 3000);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to save record.');
    }
  };

  const handleEdit = (c) => {
    setEditingId(c.empCat);
    setFormData({ empCat: c.empCat.toString(), designation: c.designation || '' });
  };

  const handleDelete = (empCat) => {
    if (!isAdmin()) return;
    openConfirm({
      title: 'Delete Category',
      message: 'This employee category will be permanently removed. This action cannot be undone.',
      icon: 'delete',
      variant: 'danger',
      confirmText: 'Delete',
      onConfirm: async () => {
        closeConfirm();
        try {
          await api.delete(`/api/employee-categories/${empCat}`);
          setSuccess('Deleted!');
          fetchCategories();
        } catch (err) {
          setError(err.response?.data?.message || 'Failed to delete');
        }
      },
    });
  };

  const pagedCategories = categories.slice((currentPage - 1) * PAGE_SIZE, currentPage * PAGE_SIZE);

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
            Employee Category{' '}
            <span className="text-transparent bg-clip-text bg-gradient-to-r from-cyan-400 to-purple-500">
              File
            </span>
          </h1>
          <p className="text-slate-500 font-medium">Define employee category codes and designations.</p>
        </header>

        {success && (
          <div className="mb-6 p-4 bg-green-500/10 border border-green-500/30 text-green-400 rounded-xl font-semibold">
            {success}
          </div>
        )}
        {error && (
          <div className="mb-6 p-4 bg-red-500/10 border border-red-500/30 text-red-400 rounded-xl font-semibold">
            {error}
          </div>
        )}

        {isAdmin() && (
          <section className="bg-[#0f172a] rounded-3xl p-8 mb-10 border border-slate-800 shadow-2xl">
            <h2 className="text-xl font-bold mb-6 text-cyan-400 flex items-center gap-2 uppercase tracking-widest text-sm">
              <Plus size={20} /> {editingId ? 'Edit Category' : 'Add New Category'}
            </h2>
            <form onSubmit={handleSubmit} className="grid grid-cols-1 md:grid-cols-3 gap-6">
              <div className="space-y-2">
                <label className="text-[10px] uppercase font-black tracking-widest text-slate-500">Emp. Cat</label>
                <input
                  type="number"
                  name="empCat"
                  required
                  disabled={!!editingId}
                  max={99}
                  min={0}
                  value={formData.empCat}
                  onChange={(e) => setFormData({ ...formData, empCat: e.target.value })}
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none transition-all text-white font-bold disabled:opacity-50 disabled:cursor-not-allowed"
                />
              </div>
              <div className="space-y-2">
                <label className="text-[10px] uppercase font-black tracking-widest text-slate-500">Designation</label>
                <input
                  type="text"
                  name="designation"
                  required
                  maxLength={20}
                  value={formData.designation}
                  onChange={(e) => setFormData({ ...formData, designation: e.target.value })}
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none transition-all text-white font-bold"
                />
              </div>
              <div className="flex items-end gap-3 pt-2">
                <button
                  type="submit"
                  className="w-fit bg-gradient-to-r from-cyan-500 to-blue-600 px-8 py-2.5 rounded-full font-semibold text-white text-sm tracking-wide shadow-lg shadow-cyan-500/30 hover:shadow-cyan-500/50 hover:-translate-y-0.5 transition-all active:scale-95"
                >
                  {editingId ? 'Update Category' : 'Save Category'}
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
                <th className="px-6 py-4">Emp. Cat</th>
                <th className="px-6 py-4">Designation</th>
                <th className="px-6 py-4 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800">
              {pagedCategories.map((c) => (
                <tr key={c.empCat} className="hover:bg-white/5 transition-colors group">
                  <td className="px-6 py-4 font-bold text-white">{c.empCat}</td>
                  <td className="px-6 py-4 font-medium text-slate-300">{c.designation}</td>
                  <td className="px-6 py-4 text-right">
                    <div className="flex items-center justify-end gap-2">
                      <button
                        onClick={() => handleEdit(c)}
                        className="p-2 text-cyan-400 hover:bg-cyan-500/10 rounded-lg transition-all active:scale-90"
                        title="Edit"
                      >
                        <Edit2 size={16} />
                      </button>
                      <button
                        onClick={() => handleDelete(c.empCat)}
                        className="p-2 text-red-500 hover:bg-red-500/10 rounded-lg transition-all active:scale-90"
                        title="Delete"
                      >
                        <Trash2 size={16} />
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
              {categories.length === 0 && (
                <tr>
                  <td colSpan={3} className="px-6 py-8 text-center text-slate-500 font-medium">
                    No categories found. Add a category above to get started.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
          <Pagination
            currentPage={currentPage}
            totalItems={categories.length}
            pageSize={PAGE_SIZE}
            onPageChange={setCurrentPage}
          />
        </div>
      </div>

      <ConfirmModal {...confirmModal} onCancel={closeConfirm} />
    </div>
  );
};

export default EmployeeCategoryFile;