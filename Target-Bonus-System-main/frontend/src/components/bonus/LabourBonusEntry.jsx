import React, { useEffect, useState } from 'react';
import api from '../../utils/axiosConfig';
import { CheckCircle, Edit2, Trash2, Loader2, Calendar, ClipboardList, Sparkles, Gauge, BarChart3 } from 'lucide-react';

const LabourBonusEntry = () => {
  const today = new Date();
  const [loading, setLoading] = useState(true);
  const [records, setRecords] = useState([]);
  const [editingId, setEditingId] = useState(null);
  const [status, setStatus] = useState({ success: '', error: '' });
  const [filters, setFilters] = useState({ month: today.getMonth() + 1, year: today.getFullYear() });
  const [cargoTypes, setCargoTypes] = useState([]);
  const [calculationResult, setCalculationResult] = useState(null);
  const [formData, setFormData] = useState({ employeeId: '', workDate: '', target8Hrs: '', actualTonnage: '', excessMins: '', cargoId: '' });

  const totalBonus = records.reduce((sum, rec) => sum + Number(rec.calculatedBonus || 0), 0);
  const latestDate = records.reduce((latest, rec) => {
    const d = rec?.workDate ? new Date(rec.workDate) : null;
    if (d && d.getTime() > latest.getTime()) return d;
    return latest;
  }, new Date(0));
  const latestDateDisplay = latestDate.getTime() === 0 ? '—' : latestDate.toISOString().split('T')[0];

  useEffect(() => {
    fetchCargoTypes();
    fetchRecords(filters.month, filters.year);
  }, [filters.month, filters.year]);

  const fetchRecords = async (month, year) => {
    setLoading(true);
    try {
      const res = await api.get('/api/bonus-records', { params: { month, year } });
      setRecords(res.data || []);
    } catch {
      setStatus({ success: '', error: 'Failed to load records' });
    } finally {
      setLoading(false);
    }
  };

  const fetchCargoTypes = async () => {
    try {
      const res = await api.get('/api/public/cargo-types/active');
      setCargoTypes(res.data || []);
    } catch (e) { console.error('Failed to load cargo types', e); }
  };

  const resetForm = () => {
    setFormData({ employeeId: '', workDate: '', target8Hrs: '', actualTonnage: '', excessMins: '', cargoId: '' });
    setCalculationResult(null);
    setEditingId(null);
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setStatus({ success: '', error: '' });
    const targetVal = Number(formData.target8Hrs);
    const actualVal = Number(formData.actualTonnage);
    const excessVal = parseInt(formData.excessMins, 10) || 0;
    if (!formData.employeeId.trim() || !formData.workDate || targetVal <= 0 || actualVal <= 0) {
      setStatus({ success: '', error: 'Please fill all required fields with valid values.' });
      return;
    }
    const payload = { employeeId: formData.employeeId.trim(), workDate: formData.workDate, target8Hrs: targetVal, actualTonnage: actualVal, excessMins: excessVal };
    try {
      const url = editingId ? `/api/bonus-records/${editingId}` : '/api/bonus-records';
      const method = editingId ? api.put : api.post;
      const res = await method(url, payload);
      setStatus({ success: `Saved. Calculated bonus: ${res.data.calculatedBonus || res.data.calculated_bonus}`, error: '' });
      fetchRecords(filters.month, filters.year);
      resetForm();
    } catch (err) {
      setStatus({ success: '', error: err.response?.data || 'Unable to save record' });
    }
  };

  const handleCalculate = async () => {
    setStatus({ success: '', error: '' });
    if (!formData.cargoId) { setStatus({ success: '', error: 'Please select a cargo type to calculate bonus.' }); return; }
    const targetVal = Number(formData.target8Hrs);
    const actualVal = Number(formData.actualTonnage);
    const excessVal = Number(formData.excessMins);
    if (targetVal <= 0) { setStatus({ success: '', error: 'Please enter valid target and tonnage.' }); return; }
    const payload = { employeeId: formData.employeeId || 'TEMP', workDate: formData.workDate || today.toISOString().split('T')[0], targetPer8Hrs: targetVal, actualTonnage: actualVal, excessMinutes: excessVal, cargoId: Number(formData.cargoId) };
    try {
      const res = await api.post('/api/bonus/calculate', payload);
      setCalculationResult(res.data);
      setStatus({ success: 'Bonus calculated successfully.', error: '' });
    } catch (err) {
      setStatus({ success: '', error: err.response?.data?.message || 'Calculation failed. Check inputs.' });
    }
  };

  const handleEdit = (rec) => {
    setEditingId(rec.id);
    setFormData({ employeeId: rec.employeeId, workDate: rec.workDate, target8Hrs: rec.target8Hrs, actualTonnage: rec.actualTonnage, excessMins: rec.excessMins, cargoId: '' });
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this record?')) return;
    try { await api.delete(`/api/bonus-records/${id}`); fetchRecords(filters.month, filters.year); }
    catch { setStatus({ success: '', error: 'Delete failed' }); }
  };

  const isEditable = (rec) => new Date(rec.workDate).getDate() <= 25 && new Date().getDate() <= 25;

  const monthOptions = Array.from({ length: 12 }, (_, i) => i + 1);
  const yearOptions = Array.from({ length: 5 }, (_, i) => today.getFullYear() - 2 + i);

  return (
    <div className="min-h-screen bg-slate-950 text-white">
      <div className="max-w-6xl mx-auto px-4 py-10 space-y-8">

        {/* Header */}
        <div className="relative overflow-hidden rounded-3xl border border-slate-800 bg-gradient-to-r from-slate-900 via-slate-900 to-slate-950 p-6 shadow-2xl">
          <div className="relative flex flex-col gap-4 md:flex-row md:items-center md:justify-between">
            <div>
              <p className="text-pink-300 text-xs font-semibold flex items-center gap-2 uppercase tracking-wide"><ClipboardList size={16} /> Daily Bonus Entry</p>
              <h1 className="text-3xl md:text-4xl font-black tracking-tight flex items-center gap-2">Bonus Control Desk <Sparkles className="text-pink-400" size={24} /></h1>
              <p className="text-slate-300 text-sm mt-1">Entries are editable only until the 25th of each month.</p>
            </div>
            <div className="flex items-center gap-2 bg-slate-800/70 border border-slate-700 rounded-xl px-3 py-2 text-sm">
              <Calendar size={16} className="text-pink-300" />
              <select className="bg-transparent focus:outline-none" value={filters.month} onChange={(e) => setFilters((p) => ({ ...p, month: Number(e.target.value) }))}>
                {monthOptions.map((m) => <option key={m} value={m}>{m.toString().padStart(2, '0')}</option>)}
              </select>
              <span className="text-slate-500">|</span>
              <select className="bg-transparent focus:outline-none" value={filters.year} onChange={(e) => setFilters((p) => ({ ...p, year: Number(e.target.value) }))}>
                {yearOptions.map((y) => <option key={y} value={y}>{y}</option>)}
              </select>
            </div>
          </div>
        </div>

        {/* Stats */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          {[
            { label: 'Total Bonus', value: totalBonus.toFixed(2), sub: `For ${String(filters.month).padStart(2,'0')}/${filters.year}`, icon: <Gauge size={16} className="text-pink-400" /> },
            { label: 'Entries', value: records.length, sub: 'Editable until day 25', icon: <BarChart3 size={16} className="text-cyan-300" /> },
            { label: 'Last Updated', value: latestDateDisplay, sub: 'Based on saved records', icon: <Calendar size={16} className="text-emerald-300" /> },
          ].map(({ label, value, sub, icon }) => (
            <div key={label} className="rounded-2xl border border-slate-800 bg-slate-900/80 p-4 shadow-lg">
              <div className="flex items-center justify-between text-slate-400 text-xs uppercase font-semibold tracking-wide"><span>{label}</span>{icon}</div>
              <p className="text-3xl font-black text-white mt-2">{value}</p>
              <p className="text-slate-500 text-xs">{sub}</p>
            </div>
          ))}
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          <form onSubmit={handleSubmit} className="lg:col-span-2 bg-slate-900 border border-slate-800 rounded-3xl p-6 shadow-2xl space-y-5">
            <div className="flex items-center justify-between">
              <div><p className="text-xs text-pink-300 font-semibold uppercase">Capture</p><h2 className="text-xl font-bold">Daily Record</h2></div>
              <span className="text-[11px] px-3 py-1 rounded-full bg-slate-800 border border-slate-700 text-slate-300">Cutoff: 25th</span>
            </div>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div><label className="text-xs text-slate-400">Employee ID</label><input name="employeeId" value={formData.employeeId} onChange={handleChange} className="mt-1 w-full bg-slate-800 border border-slate-700 rounded px-3 py-2 text-white" placeholder="EMP001" required /></div>
              <div><label className="text-xs text-slate-400">Work Date (≤25th)</label><input type="date" name="workDate" value={formData.workDate} onChange={handleChange} style={{ colorScheme: 'dark' }} className="mt-1 w-full bg-slate-800 border border-slate-700 rounded px-3 py-2 text-white" max={`${filters.year}-${String(filters.month).padStart(2,'0')}-25`} required /></div>
              <div><label className="text-xs text-slate-400">Cargo Type</label>
                <select name="cargoId" value={formData.cargoId} onChange={handleChange} className="mt-1 w-full bg-slate-800 border border-slate-700 rounded px-3 py-2 text-white" required>
                  <option value="">Select Cargo...</option>
                  {cargoTypes.map((c) => <option key={c.id} value={c.id}>{c.cargoCode} - {c.description}</option>)}
                </select>
              </div>
              <div><label className="text-xs text-slate-400">Target (8 Hrs)</label><input type="number" step="0.001" name="target8Hrs" value={formData.target8Hrs} onChange={handleChange} className="mt-1 w-full bg-slate-800 border border-slate-700 rounded px-3 py-2 text-white" placeholder="e.g. 120" required /></div>
              <div><label className="text-xs text-slate-400">Actual Tonnage</label><input type="number" step="0.001" name="actualTonnage" value={formData.actualTonnage} onChange={handleChange} className="mt-1 w-full bg-slate-800 border border-slate-700 rounded px-3 py-2 text-white" placeholder="e.g. 150" required /></div>
              <div><label className="text-xs text-slate-400">Excess Minutes Worked</label><input type="number" name="excessMins" value={formData.excessMins} onChange={handleChange} className="mt-1 w-full bg-slate-800 border border-slate-700 rounded px-3 py-2 text-white" placeholder="e.g. 45" min="0" required /></div>
            </div>
            <div className="flex flex-wrap gap-4 items-center pt-4">
              <button type="submit" className="w-fit bg-gradient-to-r from-cyan-500 to-blue-600 px-8 py-2.5 rounded-full font-semibold text-white text-sm shadow-lg hover:-translate-y-0.5 transition-all active:scale-95 flex items-center gap-2">
                <CheckCircle size={18} /> {editingId ? 'Update Record' : 'Save Record'}
              </button>
              <button type="button" onClick={handleCalculate} className="w-fit border border-slate-600 px-8 py-2.5 rounded-full font-semibold text-slate-300 text-sm hover:bg-slate-800 transition-all active:scale-95 flex items-center gap-2">
                <Sparkles size={18} className="text-yellow-400" /> Calculate Bonus
              </button>
              {editingId && <button type="button" onClick={resetForm} className="text-slate-400 hover:text-white text-xs font-semibold uppercase tracking-widest transition-colors">Cancel edit</button>}
            </div>

            {calculationResult && (
              <div className="mt-4 p-4 rounded-xl bg-slate-800/50 border border-slate-700">
                <h4 className="text-sm font-semibold text-emerald-400 mb-2">Calculation Result</h4>
                <div className="grid grid-cols-2 md:grid-cols-4 gap-4 text-sm">
                  {[['Total Bonus', calculationResult.totalBonus], ['Bonus Tonnage', calculationResult.bonusTonnage], ['Slab 1 Qty', calculationResult.slab1Qty], ['Slab 2 Qty', calculationResult.slab2Qty]].map(([label, val]) => (
                    <div key={label}><span className="text-slate-400 text-xs block">{label}</span><span className="font-bold text-white">{val}</span></div>
                  ))}
                </div>
              </div>
            )}

            <div className="flex flex-wrap gap-3 items-center">
              {status.success && <span className="text-emerald-400 text-sm">{status.success}</span>}
              {status.error && <span className="text-red-400 text-sm">{status.error}</span>}
            </div>
          </form>

          <div className="bg-slate-900 border border-slate-800 rounded-3xl p-6 shadow-2xl space-y-3">
            <p className="text-xs font-semibold text-slate-400 uppercase">Guidance</p>
            <ul className="space-y-2 text-sm text-slate-300 list-disc list-inside">
              <li>Work dates beyond the 25th are locked.</li>
              <li>Select Cargo Type (required for bonus logic).</li>
              <li>Use 'Calculate Bonus' to preview amount.</li>
              <li>All tonnage and target fields require positive numbers.</li>
            </ul>
          </div>
        </div>

        {/* Records table */}
        <div className="bg-slate-900 border border-slate-800 rounded-3xl p-6 shadow-2xl">
          <div className="flex items-center gap-2 mb-4 text-slate-300 text-sm"><Calendar size={16} /> Records for {String(filters.month).padStart(2,'0')}/{filters.year}</div>
          {loading ? (
            <div className="flex items-center gap-2 text-slate-400"><Loader2 className="animate-spin" size={18} /> Loading...</div>
          ) : (
            <div className="overflow-x-auto">
              <table className="min-w-full text-sm">
                <thead className="text-slate-400">
                  <tr className="border-b border-slate-800">
                    {['Employee', 'Date', 'Target 8H', 'Actual', 'Excess Mins', 'Bonus', 'Actions'].map((h) => <th key={h} className="py-2 text-left">{h}</th>)}
                  </tr>
                </thead>
                <tbody>
                  {records.length === 0 && <tr><td colSpan="7" className="py-4 text-center text-slate-500">No records for this month.</td></tr>}
                  {records.map((rec) => (
                    <tr key={rec.id} className="border-b border-slate-800">
                      <td className="py-2">{rec.employeeId}</td>
                      <td className="py-2">{rec.workDate}</td>
                      <td className="py-2">{rec.target8Hrs}</td>
                      <td className="py-2">{rec.actualTonnage}</td>
                      <td className="py-2">{rec.excessMins}</td>
                      <td className="py-2 font-semibold text-emerald-400">{rec.calculatedBonus?.toFixed?.(2) ?? rec.calculatedBonus}</td>
                      <td className="py-3 px-2">
                        <div className="flex items-center gap-2">
                          <button onClick={() => handleEdit(rec)} disabled={!isEditable(rec)} className={`p-2 rounded-lg transition-all active:scale-90 ${isEditable(rec) ? 'text-cyan-400 hover:bg-cyan-400/10' : 'text-slate-600 cursor-not-allowed'}`} title="Edit"><Edit2 size={16} /></button>
                          <button onClick={() => handleDelete(rec.id)} disabled={!isEditable(rec)} className={`p-2 rounded-lg transition-all active:scale-90 ${isEditable(rec) ? 'text-red-500 hover:bg-red-500/10' : 'text-red-900/40 cursor-not-allowed'}`} title="Delete"><Trash2 size={16} /></button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default LabourBonusEntry;
