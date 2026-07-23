import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../utils/axiosConfig';
import { FileText, Download, Calendar, CheckCircle, AlertCircle, Loader } from 'lucide-react';

const BonusReport = () => {
  const navigate = useNavigate();
  const [user, setUser] = useState(JSON.parse(localStorage.getItem('user')));
  const [month, setMonth] = useState(new Date().getMonth() + 1);
  const [year, setYear] = useState(new Date().getFullYear());
  const [reportData, setReportData] = useState(null);
  const [loading, setLoading] = useState(false);
  const [downloading, setDownloading] = useState(false);
  const [message, setMessage] = useState({ type: '', text: '' });

  const monthNames = [
    'January', 'February', 'March', 'April', 'May', 'June',
    'July', 'August', 'September', 'October', 'November', 'December'
  ];

  const handlePreview = async () => {
    setLoading(true);
    setMessage({ type: '', text: '' });
    try {
      const response = await api.get('/api/reports/monthly-preview', {
        params: { month, year }
      });
      setReportData(response.data);
      setMessage({ type: 'success', text: 'Report preview loaded successfully!' });
    } catch (error) {
      console.error('Error fetching report preview:', error);
      setMessage({ type: 'error', text: 'Error loading report preview' });
    } finally {
      setLoading(false);
    }
  };

  const handleDownloadPDF = async () => {
    setDownloading(true);
    setMessage({ type: '', text: '' });
    try {
      const response = await api.get('/api/reports/monthly-final', {
        params: { month, year },
        responseType: 'blob'
      });
      
      const blob = new Blob([response.data], { type: 'application/pdf' });
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = `Monthly_Bonus_Report_${month}_${year}.pdf`;
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      window.URL.revokeObjectURL(url);
      
      setMessage({ type: 'success', text: 'PDF downloaded successfully!' });
    } catch (error) {
      console.error('Error downloading PDF:', error);
      setMessage({ type: 'error', text: 'Error downloading PDF report' });
    } finally {
      setDownloading(false);
    }
  };

  return (
    <div className="min-h-screen bg-[#020617] text-slate-300">
      <div className="max-w-7xl mx-auto px-4 py-12">
        
        {/* CORRECTED HEADER STYLE */}
        <h1 className="text-4xl font-black uppercase italic tracking-tighter text-white mb-10">
          <span className="text-transparent bg-clip-text bg-gradient-to-r from-cyan-400 to-purple-500">Final Monthly</span> Bonus Report
        </h1>

        {message.text && (
          <div className={`mb-6 p-4 rounded-xl flex items-center gap-3 ${
            message.type === 'success' 
              ? 'bg-green-500/10 border border-green-500/30 text-green-400' 
              : 'bg-red-500/10 border border-red-500/30 text-red-400'
          }`}>
            {message.type === 'success' ? <CheckCircle size={20} /> : <AlertCircle size={20} />}
            <span className="font-semibold">{message.text}</span>
          </div>
        )}

        {/* Report Parameters */}
        <div className="bg-[#0f172a] p-8 rounded-3xl border border-slate-800 mb-10 shadow-2xl">
          <h2 className="text-cyan-400 font-bold mb-6 flex items-center gap-2 uppercase tracking-widest text-sm">
            <Calendar size={18}/> Select Report Period
          </h2>
          
          <div className="grid grid-cols-1 md:grid-cols-4 gap-6">
            <div>
              <label className="block text-slate-400 text-xs font-bold mb-2 uppercase tracking-widest">Month</label>
              <select 
                value={month} 
                onChange={(e) => setMonth(parseInt(e.target.value))}
                className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 outline-none focus:border-cyan-500 transition-all text-white"
              >
                {monthNames.map((name, idx) => (
                  <option key={idx} value={idx + 1}>{name}</option>
                ))}
              </select>
            </div>
            
            <div>
              <label className="block text-slate-400 text-xs font-bold mb-2 uppercase tracking-widest">Year</label>
              <input 
                type="number" 
                value={year}
                onChange={(e) => setYear(parseInt(e.target.value))}
                className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 outline-none focus:border-cyan-500 transition-all text-white"
              />
            </div>
            
            <div className="md:col-span-2 flex items-center gap-4 pt-4">
              <button 
                onClick={handlePreview}
                disabled={loading}
                className="w-fit bg-gradient-to-r from-cyan-500 to-blue-600 px-10 py-2.5 rounded-full font-semibold text-white text-sm tracking-wide shadow-lg shadow-cyan-500/30 hover:shadow-cyan-500/50 hover:-translate-y-0.5 transition-all active:scale-95 disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center gap-2"
              >
                {loading ? <Loader size={18} className="animate-spin" /> : <FileText size={18} />}
                {loading ? 'LOADING...' : 'PREVIEW REPORT'}
              </button>
              
              <button 
                onClick={handleDownloadPDF}
                disabled={downloading}
                className="w-fit border border-slate-600 px-10 py-2.5 rounded-full font-semibold text-slate-300 text-sm tracking-wide hover:bg-slate-800 hover:text-white hover:border-slate-500 transition-all active:scale-95 disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center gap-2"
              >
                {downloading ? <Loader size={18} className="animate-spin" /> : <Download size={18} />}
                {downloading ? 'DOWNLOADING...' : 'DOWNLOAD PDF'}
              </button>
            </div>
          </div>
        </div>

        {/* Preview Table */}
        {reportData && (
          <div className="bg-[#0f172a] p-8 rounded-3xl border border-slate-800 shadow-2xl">
            <div className="flex items-center justify-between mb-6">
              <h2 className="text-cyan-400 font-bold uppercase tracking-widest text-sm">
                Report Preview - {monthNames[month - 1]} {year}
              </h2>
              <div className="text-right">
                <p className="text-slate-400 text-xs uppercase font-bold">Total Employees</p>
                <p className="text-white text-2xl font-black">{reportData.totalEmployees}</p>
              </div>
            </div>

            <div className="overflow-x-auto">
              <table className="w-full text-left border-collapse text-sm">
                <thead className="bg-slate-800 text-cyan-400 text-xs font-black uppercase tracking-widest">
                  <tr>
                    <th className="px-4 py-3">Employee ID</th>
                    <th className="px-4 py-3">Name</th>
                    <th className="px-4 py-3">Designation</th>
                    <th className="px-4 py-3">Vessel No</th>
                    <th className="px-4 py-3 text-center">Hours</th>
                    <th className="px-4 py-3 text-right">Slab 1</th>
                    <th className="px-4 py-3 text-right">Slab 2</th>
                    <th className="px-4 py-3 text-right">Final Total</th>
                    <th className="px-4 py-3 text-center">Type</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-800">
                  {reportData.employees && reportData.employees.length > 0 ? (
                    reportData.employees.map((emp, idx) => (
                      <tr key={idx} className="hover:bg-white/5 transition-colors">
                        <td className="px-4 py-3 font-mono text-purple-400 font-bold">{emp.employeeId}</td>
                        <td className="px-4 py-3 text-white">{emp.employeeName}</td>
                        <td className="px-4 py-3 text-slate-400">{emp.designation}</td>
                        <td className="px-4 py-3 text-slate-400">{emp.vesselNo}</td>
                        <td className="px-4 py-3 text-center text-slate-300">{emp.hoursWorked?.toFixed(2)}</td>
                        <td className="px-4 py-3 text-right text-green-400 font-semibold">
                          Rs. {emp.slab1Payment?.toFixed(2)}
                        </td>
                        <td className="px-4 py-3 text-right text-blue-400 font-semibold">
                          Rs. {emp.slab2Payment?.toFixed(2)}
                        </td>
                        <td className="px-4 py-3 text-right text-cyan-400 font-bold">
                          Rs. {emp.finalTotalPayment?.toFixed(2)}
                        </td>
                        <td className="px-4 py-3 text-center">
                          <span className={`px-2 py-1 rounded-full text-xs font-bold ${
                            emp.type === 'Labour' 
                              ? 'bg-blue-500/10 text-blue-500' 
                              : 'bg-purple-500/10 text-purple-500'
                          }`}>
                            {emp.type}
                          </span>
                        </td>
                      </tr>
                    ))
                  ) : (
                    <tr>
                      <td colSpan="9" className="px-4 py-8 text-center text-slate-500 italic">
                        No records found for this period
                      </td>
                    </tr>
                  )}
                  
                  {reportData.employees && reportData.employees.length > 0 && (
                    <tr className="bg-yellow-500/10 border-t-2 border-yellow-500">
                      <td colSpan="7" className="px-4 py-4 text-right font-black text-yellow-500 uppercase tracking-widest">
                        GRAND TOTAL
                      </td>
                      <td className="px-4 py-4 text-right font-black text-yellow-500 text-lg">
                        Rs. {reportData.grandTotal?.toFixed(2)}
                      </td>
                      <td></td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default BonusReport;