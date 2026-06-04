import React, { useEffect, useState } from 'react';
import api from '../../utils/axiosConfig';
import { BarChart2, CalendarRange, Download } from 'lucide-react';

const MonthlyReport = () => {
  const now = new Date();
  const [records, setRecords] = useState([]);
  const [summary, setSummary] = useState(null);
  const [status, setStatus] = useState('');
  const [filters, setFilters] = useState({ employeeId: '', month: now.getMonth() + 1, year: now.getFullYear() });

  const fetchData = async (f) => {
    if (!f.employeeId) { setStatus('Enter an Employee ID to view the report.'); return; }
    setStatus('');
    try {
      const [reportRes, listRes] = await Promise.all([
        api.get('/api/bonus-records/report', { params: f }),
        api.get('/api/bonus-records', { params: f }),
      ]);
      setSummary(reportRes.data);
      setRecords(listRes.data || []);
    } catch { setStatus('Unable to load report'); }
  };

  const handleInput = (e) => {
    const { name, value } = e.target;
    setFilters((p) => ({ ...p, [name]: name === 'employeeId' ? value : Number(value) }));
  };

  return (
    <div className="min-h-screen bg-[#020617] text-white">
      <div className="max-w-6xl mx-auto px-4 py-10">
        <div className="mb-6 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
          <div>
            <p className="text-cyan-400 text-sm font-semibold flex items-center gap-2"><CalendarRange size={16} /> Monthly Bonus Report</p>
            <h1 className="text-3xl font-black">Non-Labour Report</h1>
          </div>
          <button onClick={() => window.print()} className="w-fit flex items-center gap-2 border border-slate-600 px-6 py-2 rounded-full text-sm font-semibold hover:bg-slate-800 hover:text-white transition-all active:scale-95 text-cyan-400">
            <Download size={16} /> Print / Save
          </button>
        </div>

        <div className="bg-[#0f172a] border border-slate-800 rounded-2xl p-6 mb-6 shadow-xl space-y-4">
          <div className="grid grid-cols-1 md:grid-cols-4 gap-3">
            <div className="md:col-span-2">
              <label className="text-xs text-slate-400">Employee ID</label>
              <input name="employeeId" value={filters.employeeId} onChange={handleInput} className="mt-1 w-full bg-[#020617] border border-slate-700 rounded px-3 py-2 focus:border-cyan-500 outline-none" placeholder="EMP001" />
            </div>
            <div>
              <label className="text-xs text-slate-400">Month</label>
              <select name="month" value={filters.month} onChange={handleInput} className="mt-1 w-full bg-[#020617] border border-slate-700 rounded px-3 py-2 focus:border-cyan-500 outline-none">
                {Array.from({ length: 12 }, (_, i) => i + 1).map((m) => <option key={m} value={m}>{m.toString().padStart(2, '0')}</option>)}
              </select>
            </div>
            <div>
              <label className="text-xs text-slate-400">Year</label>
              <select name="year" value={filters.year} onChange={handleInput} className="mt-1 w-full bg-[#020617] border border-slate-700 rounded px-3 py-2 focus:border-cyan-500 outline-none">
                {Array.from({ length: 5 }, (_, i) => now.getFullYear() - 2 + i).map((y) => <option key={y} value={y}>{y}</option>)}
              </select>
            </div>
          </div>
          <button onClick={() => fetchData(filters)} className="w-fit bg-gradient-to-r from-cyan-500 to-blue-600 px-8 py-2.5 rounded-full font-semibold text-white text-sm shadow-lg hover:-translate-y-0.5 transition-all active:scale-95 flex items-center gap-2">
            <BarChart2 size={18} /> Generate Report
          </button>
          {status && <span className="text-red-400 text-sm block mt-2">{status}</span>}
        </div>

        {summary && (
          <div className="bg-[#0f172a] border border-slate-800 rounded-2xl p-6 mb-6 shadow-xl">
            <h2 className="text-xl font-bold mb-3 text-white">Summary</h2>
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4 text-sm">
              <div className="p-4 bg-slate-800/60 rounded-xl border border-slate-700"><p className="text-slate-400">Employee</p><p className="text-lg font-semibold text-white">{summary.employeeId}</p></div>
              <div className="p-4 bg-slate-800/60 rounded-xl border border-slate-700"><p className="text-slate-400">Month</p><p className="text-lg font-semibold text-white">{String(summary.month).padStart(2,'0')}/{summary.year}</p></div>
              <div className="p-4 bg-cyan-900/20 rounded-xl border border-cyan-500/30 text-cyan-300"><p className="text-cyan-200">Total Bonus</p><p className="text-2xl font-black">{Number(summary.totalBonus).toFixed(2)}</p></div>
            </div>
          </div>
        )}

        <div className="bg-[#0f172a] border border-slate-800 rounded-2xl p-6 shadow-xl">
          <div className="flex items-center gap-2 mb-4 text-cyan-400 text-sm"><CalendarRange size={16} /> Monthly Entries</div>
          <div className="overflow-x-auto">
            <table className="min-w-full text-sm">
              <thead className="text-slate-400 border-b border-slate-800">
                <tr>{['Date', 'Target 8H', 'Actual', 'Excess Mins', 'Bonus'].map((h) => <th key={h} className="py-2 text-left">{h}</th>)}</tr>
              </thead>
              <tbody>
                {records.map((rec) => (
                  <tr key={rec.id} className="border-b border-slate-800 text-slate-300 hover:bg-white/5 transition-colors">
                    <td className="py-2">{rec.workDate}</td><td className="py-2">{rec.target8Hrs}</td>
                    <td className="py-2">{rec.actualTonnage}</td><td className="py-2">{rec.excessMins}</td>
                    <td className="py-2 text-cyan-400 font-semibold">{rec.calculatedBonus?.toFixed(2)}</td>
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

export default MonthlyReport;
