import React, { useState, useEffect } from 'react';
import { toast } from 'react-toastify';
import api from '../../utils/axiosConfig';
import useCurrentUser from '../../utils/useCurrentUser';
import { Plus, Edit2, Trash2, PlusCircle } from 'lucide-react';
import ConfirmModal from '../layout/ConfirmModal';
import Pagination from '../layout/Pagination';
import ExportBar from '../layout/ExportBar';
import { exportTablePDF, exportTableExcel } from '../../utils/exportUtils';
import { FIELD_ERROR_CLASS_SM } from '../../utils/formStyles';

const PAGE_SIZE = 10;

const EmployeeMasterFile = () => {
  const { isAdmin, user } = useCurrentUser();
  const [employees, setEmployees] = useState([]);
  const [categories, setCategories] = useState([]);
  const [payOffices, setPayOffices] = useState([]);
  const [loading, setLoading] = useState(true);
  const [editingId, setEditingId] = useState(null);
  const [formData, setFormData] = useState({ empNo: '', name: '', empCategory: '', serviceToken: '', payOffice: '' });
  const [empNoError, setEmpNoError] = useState('');
  const [showAddOffice, setShowAddOffice] = useState(false);
  const [newOffice, setNewOffice] = useState('');
  const [officeError, setOfficeError] = useState('');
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

  useEffect(() => { fetchEmployees(); fetchCategories(); fetchPayOffices(); }, []);

  const fetchEmployees = async () => {
    try {
      // FIX: use /api/public/employees (no auth required for read)
      // Previously called /api/employees (protected) which caused
      // a 401 on page load triggering the axios logout interceptor.
      const res = await api.get('/api/public/employees');
      setEmployees(res.data);
      setCurrentPage(1);
    } catch (err) {
      toast.error('Failed to load employees. Please refresh the page.');
      console.error('Failed to load employees:', err);
    } finally {
      setLoading(false);
    }
  };

  const fetchCategories = async () => {
    try {
      const res = await api.get('/api/public/employee-categories');
      setCategories(res.data);
    } catch { /* ignore — non-critical dropdown */ }
  };

  const fetchPayOffices = async () => {
    try {
      const res = await api.get('/api/public/pay-offices');
      setPayOffices(res.data);
    } catch { /* ignore — non-critical dropdown */ }
  };

  const resetForm = () => {
    setFormData({ empNo: '', name: '', empCategory: '', serviceToken: '', payOffice: '' });
    setEditingId(null);
    setEmpNoError('');
    setShowAddOffice(false);
    setNewOffice('');
    setOfficeError('');
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setEmpNoError('');
    if (!isAdmin()) { toast.error('Unauthorised'); return; }

    const empNoTrimmed = formData.empNo.toString().trim();
    if (!empNoTrimmed) {
      setEmpNoError('Computer No is required.');
      return;
    }
    if (!/^\d+$/.test(empNoTrimmed)) {
      setEmpNoError('Computer No must be numeric.');
      return;
    }

    try {
      const payload = {
        empNo: parseInt(empNoTrimmed, 10),
        name: formData.name.trim(),
        empCategory: formData.empCategory !== '' ? parseInt(formData.empCategory, 10) : null,
        serviceToken: formData.serviceToken.trim(),
        payOffice: formData.payOffice || null,
      };
      // Write operations use the protected endpoint — correct
      if (editingId) {
        await api.put(`/api/employees/${editingId}`, payload);
        toast.success('Employee updated successfully!');
      } else {
        await api.post('/api/employees', payload);
        toast.success('Employee added successfully!');
      }
      resetForm(); fetchEmployees();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to save record.');
    }
  };

  const handleEdit = (emp) => {
    setEditingId(emp.empNo);
    setFormData({
      empNo: emp.empNo.toString(),
      name: emp.name || '',
      empCategory: emp.empCategory != null ? emp.empCategory.toString() : '',
      serviceToken: emp.serviceToken || '',
      payOffice: emp.payOffice || '',
    });
    setShowAddOffice(false);
  };

  const handleDelete = (empNo) => {
    if (!isAdmin()) return;
    openConfirm({
      title: 'Delete Employee',
      message: 'This employee record will be permanently removed. This action cannot be undone.',
      icon: 'delete',
      variant: 'danger',
      confirmText: 'Delete',
      onConfirm: async () => {
        closeConfirm();
        try {
          await api.delete(`/api/employees/${empNo}`);
          toast.success('Deleted!');
          fetchEmployees();
        } catch (err) {
          toast.error(err.response?.data?.message || 'Failed to delete');
        }
      },
    });
  };

  const handleAddOffice = async () => {
    setOfficeError('');
    const name = newOffice.trim();
    if (!name) { setOfficeError('Office name is required'); return; }
    try {
      await api.post('/api/pay-offices', { name });
      await fetchPayOffices();
      setFormData((prev) => ({ ...prev, payOffice: name }));
      setShowAddOffice(false);
      setNewOffice('');
    } catch (err) {
      setOfficeError(err.response?.data?.message || 'Office already exists');
    }
  };

  const categoryLabel = (empCat) => {
    const cat = categories.find((c) => c.empCat === empCat);
    return cat ? `${cat.empCat} - ${cat.designation}` : empCat;
  };

  const pagedEmployees = employees.slice((currentPage - 1) * PAGE_SIZE, currentPage * PAGE_SIZE);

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
            Employee{' '}
            <span className="text-transparent bg-clip-text bg-gradient-to-r from-cyan-400 to-purple-500">
              Master File
            </span>
          </h1>
          <p className="text-slate-500 font-medium">Register and manage labour and non-labour employees.</p>
        </header>

        {isAdmin() && (
          <section className="bg-[#0f172a] rounded-3xl p-8 mb-10 border border-slate-800 shadow-2xl">
            <h2 className="text-xl font-bold mb-6 text-cyan-400 flex items-center gap-2 uppercase tracking-widest text-sm">
              <Plus size={20} /> {editingId ? 'Edit Employee' : 'Register New Employee'}
            </h2>
            <form onSubmit={handleSubmit} className="grid grid-cols-1 md:grid-cols-3 gap-6">
              <div className="space-y-2">
                <label className="text-[10px] uppercase font-black tracking-widest text-slate-500">Computer No</label>
                <input
                  type="number"
                  required
                  max={999999}
                  min={0}
                  value={formData.empNo}
                  onChange={(e) => { setFormData({ ...formData, empNo: e.target.value }); setEmpNoError(''); }}
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none transition-all text-white font-bold"
                />
                {empNoError && (
                  <p className={FIELD_ERROR_CLASS_SM}>{empNoError}</p>
                )}
              </div>
              <div className="space-y-2">
                <label className="text-[10px] uppercase font-black tracking-widest text-slate-500">Name</label>
                <input
                  type="text"
                  required
                  maxLength={20}
                  value={formData.name}
                  onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none transition-all text-white font-bold"
                />
              </div>
              <div className="space-y-2">
                <label className="text-[10px] uppercase font-black tracking-widest text-slate-500">Emp. Category</label>
                {categories.length === 0 ? (
                  <p className="text-xs text-amber-400 font-semibold px-1 py-3">
                    No categories found — add from Employee Category File
                  </p>
                ) : (
                  <select
                    required
                    value={formData.empCategory}
                    onChange={(e) => setFormData({ ...formData, empCategory: e.target.value })}
                    className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none transition-all text-white font-bold"
                  >
                    <option value="">Select category</option>
                    {categories.map((c) => (
                      <option key={c.empCat} value={c.empCat}>
                        {c.empCat} - {c.designation}
                      </option>
                    ))}
                  </select>
                )}
              </div>
              <div className="space-y-2">
                <label className="text-[10px] uppercase font-black tracking-widest text-slate-500">Service/Token</label>
                <input
                  type="text"
                  maxLength={10}
                  value={formData.serviceToken}
                  onChange={(e) => setFormData({ ...formData, serviceToken: e.target.value })}
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none transition-all text-white font-bold"
                />
              </div>
              <div className="space-y-2 md:col-span-2">
                <label className="text-[10px] uppercase font-black tracking-widest text-slate-500">Pay Office</label>
                <div className="flex items-center gap-2">
                  <select
                    value={formData.payOffice}
                    onChange={(e) => setFormData({ ...formData, payOffice: e.target.value })}
                    className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none transition-all text-white font-bold"
                  >
                    <option value="">Select office</option>
                    {payOffices.map((o) => (
                      <option key={o.id} value={o.name}>{o.name}</option>
                    ))}
                  </select>
                  <button
                    type="button"
                    onClick={() => setShowAddOffice((v) => !v)}
                    title="Add pay office"
                    className="shrink-0 p-3 rounded-xl bg-cyan-500/10 text-cyan-400 hover:bg-cyan-500/20 border border-cyan-500/30 transition-all active:scale-90"
                  >
                    <PlusCircle size={18} />
                  </button>
                </div>
                {showAddOffice && (
                  <div className="mt-3 flex items-center gap-2 bg-[#020617] border border-slate-700 rounded-xl p-3">
                    <input
                      type="text"
                      maxLength={5}
                      placeholder="New office code (max 5)"
                      value={newOffice}
                      onChange={(e) => setNewOffice(e.target.value)}
                      className="flex-1 bg-transparent border border-slate-700 rounded-lg px-3 py-2 focus:border-cyan-500 outline-none text-white font-bold text-sm"
                    />
                    <button
                      type="button"
                      onClick={handleAddOffice}
                      className="bg-gradient-to-r from-cyan-500 to-blue-600 px-4 py-2 rounded-lg font-semibold text-white text-xs tracking-wide shadow-lg active:scale-95 transition-all"
                    >
                      Add
                    </button>
                  </div>
                )}
                {officeError && (
                  <p className={FIELD_ERROR_CLASS_SM}>{officeError}</p>
                )}
              </div>
              <div className="flex items-end gap-3 pt-2">
                <button
                  type="submit"
                  className="w-fit bg-gradient-to-r from-cyan-500 to-blue-600 px-8 py-2.5 rounded-full font-semibold text-white text-sm tracking-wide shadow-lg shadow-cyan-500/30 hover:shadow-cyan-500/50 hover:-translate-y-0.5 transition-all active:scale-95"
                >
                  {editingId ? 'Update Employee' : 'Save Employee'}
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

        <div className="flex justify-end mb-4">
          <ExportBar
            label="Export Employees"
            onExport={async (format, from, to) => {
              try {
                const params = {};
                if (from) params.from = from;
                if (to) params.to = to;
                const res = await api.get('/api/public/export/employees', { params });
                const rows = res.data.map((e) => [
                  String(e.empNo), e.name || '', String(e.empCategory || ''),
                  e.serviceToken || '', e.payOffice || '',
                ]);
                const columns = ['Computer No', 'Name', 'Category', 'Service Token', 'Pay Office'];
                const subtitle = from || to
                  ? `From ${from || 'beginning'} To ${to || 'now'}`
                  : 'All Records';
                const opts = {
                  title: 'Employee Master File',
                  subtitle,
                  columns, rows,
                  orientation: 'portrait',
                  filename: `Employee_Master_File_${from || 'all'}_${to || 'records'}`,
                  generatedBy: user?.userId || user?.username || '',
                };
                if (format === 'pdf') await exportTablePDF(opts);
                else exportTableExcel(opts);
              } catch (e) { console.error(e); }
            }}
          />
        </div>

        <div className="bg-[#0f172a] rounded-3xl border border-slate-800 overflow-hidden shadow-2xl">
          <table className="w-full text-left">
            <thead className="bg-slate-800/50 text-cyan-400 text-[10px] uppercase font-black tracking-widest">
              <tr>
                <th className="px-6 py-4">Computer No</th>
                <th className="px-6 py-4">Name</th>
                <th className="px-6 py-4">Category</th>
                <th className="px-6 py-4">Service/Token</th>
                <th className="px-6 py-4">Pay Office</th>
                <th className="px-6 py-4 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800">
              {pagedEmployees.map((emp) => (
                <tr key={emp.empNo} className="hover:bg-white/5 transition-colors group">
                  <td className="px-6 py-4 font-bold text-white">{emp.empNo}</td>
                  <td className="px-6 py-4 font-medium text-slate-300">{emp.name}</td>
                  <td className="px-6 py-4 text-cyan-400 font-bold text-xs">
                    {emp.empCategory != null ? categoryLabel(emp.empCategory) : '—'}
                  </td>
                  <td className="px-6 py-4 text-slate-400 text-xs font-bold">{emp.serviceToken || '—'}</td>
                  <td className="px-6 py-4 text-slate-400 text-xs font-bold">{emp.payOffice || '—'}</td>
                  <td className="px-6 py-4 text-right">
                    <div className="flex items-center justify-end gap-2">
                      <button
                        onClick={() => handleEdit(emp)}
                        className="p-2 text-cyan-400 hover:bg-cyan-500/10 rounded-lg transition-all active:scale-90"
                        title="Edit"
                      >
                        <Edit2 size={16} />
                      </button>
                      <button
                        onClick={() => handleDelete(emp.empNo)}
                        className="p-2 text-red-500 hover:bg-red-500/10 rounded-lg transition-all active:scale-90"
                        title="Delete"
                      >
                        <Trash2 size={16} />
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
              {employees.length === 0 && (
                <tr>
                  <td colSpan={6} className="px-6 py-8 text-center text-slate-500 font-medium">
                    No employees found. Register an employee above to get started.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
          <Pagination
            currentPage={currentPage}
            totalItems={employees.length}
            pageSize={PAGE_SIZE}
            onPageChange={setCurrentPage}
          />
        </div>
      </div>

      <ConfirmModal {...confirmModal} onCancel={closeConfirm} />
    </div>
  );
};

export default EmployeeMasterFile;