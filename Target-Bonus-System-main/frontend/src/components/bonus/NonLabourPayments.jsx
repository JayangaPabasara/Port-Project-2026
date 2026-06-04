import React, { useState, useEffect } from 'react';
import api from '../../utils/axiosConfig';
import useCurrentUser from '../../utils/useCurrentUser';
import { Plus, Edit2, Trash2, AlertCircle, CheckCircle, Calculator } from 'lucide-react';

const NonLabourPayments = () => {
  const { isSuperAdmin } = useCurrentUser();
  const [vessels, setVessels] = useState([]);
  const [employees, setEmployees] = useState([]);
  const [cargos, setCargos] = useState([]);
  const [nonLabours, setNonLabours] = useState([]);
  const [loading, setLoading] = useState(true);
  const [editingId, setEditingId] = useState(null);
  const [showForm, setShowForm] = useState(false);
  const [searchInput, setSearchInput] = useState('');
  const [showEmployeeDropdown, setShowEmployeeDropdown] = useState(false);
  const [searchCargoInput, setSearchCargoInput] = useState('');
  const [showCargoDropdown, setShowCargoDropdown] = useState(false);
  const [formData, setFormData] = useState({ employeeId: '', employeeName: '', chosenCargo: '', role: '', vesselId: '', hoursWorked: '', fullTons: '', slabRate1: '', slabRate2: '', date: '' });
  const [calc, setCalc] = useState({ r1: 0, r2: 0, slab1Bonus: 0, slab2Bonus: 0, totalPayment: 0 });
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    Promise.all([
      api.get('/api/vessels').then((r) => setVessels(r.data)),
      api.get('/api/nonlabour-info/employees').then((r) => setEmployees(r.data)).catch(() => {}),
      api.get('/api/public/cargo-types/active').then((r) => setCargos(r.data)),
      api.get('/api/nonlabours').then((r) => setNonLabours(r.data)).finally(() => setLoading(false)),
    ]).catch(() => setLoading(false));
  }, []);

  useEffect(() => {
    const h = parseFloat(formData.hoursWorked) || 0;
    const f = parseFloat(formData.fullTons) || 0;
    const sr1 = parseFloat(formData.slabRate1) || 0;
    const sr2 = parseFloat(formData.slabRate2) || 0;
    const r1 = h * sr1, r2 = h * sr2;
    const slab1Bonus = r2 - r1, slab2Bonus = f - r2;
    setCalc({ r1, r2, slab1Bonus, slab2Bonus, totalPayment: slab1Bonus * 0.5 + slab2Bonus * 0.75 });
  }, [formData.hoursWorked, formData.fullTons, formData.slabRate1, formData.slabRate2]);

  const fetchNonLabours = () =>
    api.get('/api/nonlabours').then((r) => setNonLabours(r.data));

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!isSuperAdmin()) return;
    try {
      const payload = { ...formData, vesselId: Number(formData.vesselId), hoursWorked: parseFloat(formData.hoursWorked) || 0, fullTons: parseFloat(formData.fullTons) || 0, slabRate1: parseFloat(formData.slabRate1) || 0, slabRate2: parseFloat(formData.slabRate2) || 0, b1: 0.50, b2: 0.75 };
      if (editingId) await api.put(`/api/nonlabours/${editingId}`, payload);
      else await api.post('/api/nonlabours', payload);
      setSuccess('Record saved!');
      fetchNonLabours();
      setFormData({ employeeId: '', employeeName: '', chosenCargo: '', role: '', vesselId: '', hoursWorked: '', fullTons: '', slabRate1: '', slabRate2: '', date: '' });
      setEditingId(null); setShowForm(false);
      setTimeout(() => setSuccess(''), 3000);
    } catch { setError('Failed to save record.'); }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this record?')) return;
    try { await api.delete(`/api/nonlabours/${id}`); setSuccess('Deleted!'); fetchNonLabours(); setTimeout(() => setSuccess(''), 3000); }
    catch { setError('Failed to delete.'); setTimeout(() => setError(''), 3000); }
  };

  const designationOptions = ['SO/FOREMAN', 'TELLY CLERK', 'CARGOSP', 'AUS/SUP', 'DRIVERS'];
  const filteredEmp = employees.filter((e) => e.computerNo?.toLowerCase().includes(searchInput.toLowerCase()) || e.name?.toLowerCase().includes(searchInput.toLowerCase()));
  const filteredCargo = cargos.filter((c) => c.cargoCode?.toLowerCase().includes(searchCargoInput.toLowerCase()) || (c.description || '').toLowerCase().includes(searchCargoInput.toLowerCase()));

  if (loading) return <div className="min-h-screen bg-[#020617] flex items-center justify-center text-cyan-500 font-bold">LOADING...</div>;

  return (
    <div className="min-h-screen bg-[#020617] text-slate-300">
      <div className="max-w-7xl mx-auto px-4 py-12">
        <header className="flex flex-wrap justify-between items-end mb-10 gap-4">
          <div>
            <h1 className="text-4xl font-black uppercase italic text-white tracking-tighter">
              Non-Labour <span className="text-transparent bg-clip-text bg-gradient-to-r from-cyan-400 to-purple-500">Payments</span>
            </h1>
            <p className="text-slate-500">Manage staff information with real-time payment calculations.</p>
          </div>
          {isSuperAdmin() && (
            <button onClick={() => { setEditingId(null); setShowForm(true); }} className="w-fit bg-gradient-to-r from-cyan-500 to-blue-600 px-6 py-2.5 rounded-full font-semibold text-white text-sm shadow-lg hover:-translate-y-0.5 transition-all active:scale-95 flex items-center gap-2">
              <Plus size={18} /> Add New Record
            </button>
          )}
        </header>

        {success && <div className="bg-green-900/20 border border-green-500 rounded-xl p-4 mb-6 text-green-400 flex items-center gap-3"><CheckCircle size={20} /> {success}</div>}
        {error && <div className="bg-red-900/20 border border-red-500 rounded-xl p-4 mb-6 text-red-400 flex items-center gap-3"><AlertCircle size={20} /> {error}</div>}

        {showForm && isSuperAdmin() && (
          <div className="bg-[#0f172a] p-8 rounded-3xl border border-slate-800 shadow-2xl mb-10">
            <h2 className="text-cyan-400 font-bold mb-8 flex items-center gap-2 uppercase tracking-widest"><Plus size={20} /> {editingId ? 'Edit Record' : 'New Entry'}</h2>
            <form onSubmit={handleSubmit} className="grid grid-cols-1 md:grid-cols-2 gap-6">

              {/* Employee search */}
              <div className="relative">
                <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Non-Labour ID *</label>
                <input placeholder="Search..." value={searchInput || formData.employeeId}
                  onChange={(e) => { setSearchInput(e.target.value); if (!editingId) setFormData({ ...formData, employeeId: e.target.value }); }}
                  onFocus={() => setShowEmployeeDropdown(true)}
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white" />
                {showEmployeeDropdown && searchInput && (
                  <div className="absolute top-full left-0 right-0 bg-[#0f172a] border border-slate-700 rounded-xl mt-1 max-h-48 overflow-y-auto z-50 shadow-xl">
                    {filteredEmp.map((emp) => (
                      <button key={emp.id} type="button" onClick={() => { setFormData({ ...formData, employeeId: emp.computerNo, employeeName: emp.name }); setShowEmployeeDropdown(false); setSearchInput(''); }}
                        className="w-full text-left px-4 py-3 hover:bg-cyan-500/10 border-b border-slate-700 text-white transition-colors">
                        <div className="font-semibold text-cyan-400">{emp.computerNo}</div>
                        <div className="text-slate-400 text-sm">{emp.name}</div>
                      </button>
                    ))}
                  </div>
                )}
              </div>

              <div><label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Name *</label><input readOnly value={formData.employeeName} className="w-full bg-slate-900/50 border border-slate-700 rounded-xl px-4 py-3 outline-none text-slate-400 cursor-not-allowed" /></div>

              {/* Cargo search */}
              <div className="relative">
                <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Cargo *</label>
                <input placeholder="Search Cargo..." value={searchCargoInput || formData.chosenCargo}
                  onChange={(e) => { setSearchCargoInput(e.target.value); if (!editingId) setFormData({ ...formData, chosenCargo: e.target.value }); }}
                  onFocus={() => setShowCargoDropdown(true)}
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white" />
                {showCargoDropdown && searchCargoInput && (
                  <div className="absolute top-full left-0 right-0 bg-[#0f172a] border border-slate-700 rounded-xl mt-1 max-h-48 overflow-y-auto z-50 shadow-xl">
                    {filteredCargo.map((c) => (
                      <button key={c.id} type="button" onClick={() => { setFormData({ ...formData, chosenCargo: c.cargoCode }); setShowCargoDropdown(false); setSearchCargoInput(''); }}
                        className="w-full text-left px-4 py-3 hover:bg-cyan-500/10 border-b border-slate-700 text-white transition-colors">
                        <div className="font-semibold text-cyan-400">{c.cargoCode}</div>
                        <div className="text-slate-400 text-sm">{c.description}</div>
                      </button>
                    ))}
                  </div>
                )}
              </div>

              <div><label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Designation *</label>
                <select value={formData.role} onChange={(e) => setFormData({ ...formData, role: e.target.value })} className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white">
                  <option value="">Select Role</option>
                  {designationOptions.map((opt) => <option key={opt} value={opt}>{opt}</option>)}
                </select>
              </div>

              <div><label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Vessel *</label>
                <select value={formData.vesselId} onChange={(e) => setFormData({ ...formData, vesselId: e.target.value })} className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white">
                  <option value="">Select Vessel</option>
                  {vessels.map((v) => <option key={v.id} value={v.id}>{v.vesselName}</option>)}
                </select>
              </div>

              <div><label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Date *</label>
                <input type="date" value={formData.date} onChange={(e) => setFormData({ ...formData, date: e.target.value })}
                  style={{ colorScheme: 'dark' }}
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white font-bold" />
              </div>

              {[['Hours Worked', 'hoursWorked'], ['Full Tons', 'fullTons'], ['Slab Rate 1', 'slabRate1'], ['Slab Rate 2', 'slabRate2']].map(([label, key]) => (
                <div key={key}><label className="text-xs text-slate-400 mb-2 block uppercase font-bold">{label} *</label>
                  <input type="number" step="0.01" value={formData[key]} onChange={(e) => setFormData({ ...formData, [key]: e.target.value })} className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white" placeholder="0.00" />
                </div>
              ))}

              {/* Calculation preview */}
              <div className="md:col-span-2 bg-gradient-to-br from-cyan-900/20 to-purple-900/20 border border-cyan-500/30 rounded-xl p-6">
                <h3 className="text-cyan-400 font-bold mb-4 flex items-center gap-2"><Calculator size={18} /> Calculation Preview</h3>
                <div className="grid grid-cols-2 md:grid-cols-5 gap-4">
                  {[['r1 (H × Sr1)', calc.r1], ['r2 (H × Sr2)', calc.r2], ['Slab 1', calc.slab1Bonus], ['Slab 2', calc.slab2Bonus]].map(([label, val]) => (
                    <div key={label}><p className="text-xs text-slate-400">{label}</p><p className="text-white font-bold">{val.toFixed(2)}</p></div>
                  ))}
                  <div className="bg-cyan-600/20 rounded-lg p-3"><p className="text-xs text-cyan-400">Total Payment</p><p className="text-white font-black text-lg">Rs. {calc.totalPayment.toFixed(2)}</p></div>
                </div>
              </div>

              <div className="md:col-span-2 flex justify-start gap-4 pt-4">
                <button type="submit" className="w-fit bg-gradient-to-r from-cyan-500 to-blue-600 px-8 py-2.5 rounded-full font-semibold text-white text-sm shadow-lg hover:-translate-y-0.5 transition-all active:scale-95">
                  {editingId ? 'Update Record' : 'Submit Entry'}
                </button>
                <button type="button" onClick={() => setShowForm(false)} className="w-fit border border-slate-600 px-8 py-2.5 rounded-full font-semibold text-slate-300 text-sm hover:bg-slate-800 transition-all active:scale-95">Cancel</button>
              </div>
            </form>
          </div>
        )}

        {/* Records table */}
        <div className="bg-[#0f172a] rounded-[2.5rem] border border-slate-800 overflow-hidden shadow-2xl">
          <div className="p-8 border-b border-slate-800 bg-slate-800/30">
            <h2 className="text-xl font-black text-white uppercase italic tracking-tighter">Payment Records</h2>
          </div>
          <div className="overflow-x-auto">
            <table className="w-full text-left">
              <thead className="bg-slate-800/50 text-cyan-400 text-[10px] font-black uppercase tracking-widest">
                <tr><th className="px-6 py-4">ID</th><th className="px-6 py-4">Name</th><th className="px-6 py-4">Role</th><th className="px-6 py-4">Total Payment</th>{isSuperAdmin() && <th className="px-6 py-4 text-center">Actions</th>}</tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {nonLabours.length === 0 ? (
                  <tr><td colSpan="5" className="px-6 py-8 text-center text-slate-500 italic font-medium">No records found. Add a new entry to get started.</td></tr>
                ) : nonLabours.map((nl) => (
                  <tr key={nl.id} className="hover:bg-white/5 transition-colors group">
                    <td className="px-6 py-4 font-mono text-purple-400 font-bold">{nl.employeeId}</td>
                    <td className="px-6 py-4 font-bold text-white">{nl.employeeName}</td>
                    <td className="px-6 py-4 text-xs text-slate-400 font-bold uppercase tracking-wide">{nl.role}</td>
                    <td className="px-6 py-4 font-black text-green-400 text-base">Rs. {nl.totalPayment?.toFixed(2)}</td>
                    {isSuperAdmin() && (
                      <td className="px-6 py-4 text-center">
                        <div className="flex items-center justify-center gap-2">
                          <button onClick={() => { setEditingId(nl.id); setFormData(nl); setShowForm(true); window.scrollTo({ top: 0, behavior: 'smooth' }); }} className="p-2 text-cyan-400 hover:bg-cyan-500/10 rounded-lg transition-all active:scale-90" title="Edit"><Edit2 size={18} /></button>
                          <button onClick={() => handleDelete(nl.id)} className="p-2 text-red-500 hover:bg-red-500/10 rounded-lg transition-all active:scale-90" title="Delete"><Trash2 size={18} /></button>
                        </div>
                      </td>
                    )}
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

export default NonLabourPayments;
