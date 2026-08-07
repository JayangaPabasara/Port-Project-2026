import React, { useEffect, useState } from 'react';
import { toast } from 'react-toastify';
import api from '../../utils/axiosConfig';
import {
  Ship, Coins, UserCheck, Users, Lock, Unlock, MessageSquare,
  ChevronDown, ChevronUp,
} from 'lucide-react';
import {
  BarChart, Bar, LineChart, Line, XAxis, YAxis, CartesianGrid,
  Tooltip, ResponsiveContainer,
} from 'recharts';
import ConfirmModal from '../layout/ConfirmModal';
import Pagination from '../layout/Pagination';

const CYAN = '#22d3ee';
const PURPLE = '#a78bfa';
const PAGE_SIZE = 10;

const StatCard = ({ icon: Icon, label, value, title, tip }) => (
  <div
    className="bg-[#0f172a] border border-slate-800 rounded-3xl p-6 flex flex-col gap-3 shadow-xl"
    title={title}
  >
    <div className="flex items-center gap-4">
      <div className="w-12 h-12 rounded-2xl bg-gradient-to-br from-cyan-500 to-purple-600 flex items-center justify-center shrink-0 shadow-lg shadow-cyan-900/30">
        <Icon size={22} className="text-white" />
      </div>
      <div>
        <p className="text-[10px] font-black uppercase text-slate-500 tracking-widest">{label}</p>
        <p className="text-2xl font-black text-white">{value}</p>
      </div>
    </div>
    {tip && <p className="text-xs text-slate-500 italic">{tip}</p>}
  </div>
);

const ChartTooltip = ({ active, payload, label }) => {
  if (!active || !payload || !payload.length) return null;
  return (
    <div className="bg-[#0f172a] border border-slate-700 rounded-xl px-4 py-2.5 shadow-2xl">
      <p className="text-[10px] font-black uppercase text-slate-500 tracking-widest mb-1">{label}</p>
      <p className="text-white font-bold text-sm">{payload[0].value} entries</p>
    </div>
  );
};

const AdminDashboard = () => {
  const [stats, setStats] = useState(null);
  const [monthly, setMonthly] = useState([]);
  const [daily, setDaily] = useState([]);
  const [locked, setLocked] = useState(false);
  const [lockLoading, setLockLoading] = useState(false);
  const [inquiries, setInquiries] = useState([]);
  const [inquiryFilter, setInquiryFilter] = useState('ALL');
  const [expandedId, setExpandedId] = useState(null);
  const [resolvingId, setResolvingId] = useState(null);
  const [resolverNote, setResolverNote] = useState('');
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

  useEffect(() => {
    fetchStats();
    fetchCharts();
    fetchLock();
    fetchInquiries();
  }, []);

  const fetchStats = async () => {
    try { const res = await api.get('/api/admin/dashboard/stats'); setStats(res.data); }
    catch { toast.error('Failed to load dashboard stats.'); }
  };

  const fetchCharts = async () => {
    try {
      const [m, d] = await Promise.all([
        api.get('/api/admin/dashboard/monthly-vessels'),
        api.get('/api/admin/dashboard/daily-vessels'),
      ]);
      setMonthly(m.data || []);
      setDaily(d.data || []);
    } catch {
      toast.error('Failed to load dashboard charts.');
    }
  };

  const fetchLock = async () => {
    try { const res = await api.get('/api/public/system-settings/data-entry-lock'); setLocked(res.data?.locked === true); }
    catch { /* ignore */ }
  };

  const fetchInquiries = async () => {
    try { const res = await api.get('/api/admin/dashboard/inquiries'); setInquiries(res.data || []); setCurrentPage(1); }
    catch { toast.error('Failed to load inquiries.'); }
  };

  const toggleLock = () => {
    const next = !locked;
    const verb = next ? 'Lock' : 'Unlock';
    openConfirm({
      title: `${verb} Data Entry`,
      message: `Are you sure you want to ${verb.toUpperCase()} data entry? This affects Vessel Information and Manpower forms only.`,
      icon: 'lock',
      variant: 'warning',
      confirmText: verb,
      onConfirm: async () => {
        closeConfirm();
        setLockLoading(true);
        try {
          const res = await api.put('/api/system-settings/data-entry-lock', { locked: next });
          setLocked(res.data?.locked === true);
        } catch {
          toast.error('Failed to update data entry lock.');
        } finally {
          setLockLoading(false);
        }
      },
    });
  };

  const resolveInquiry = async (id) => {
    try {
      await api.put(`/api/inquiries/${id}/resolve`, { resolverNote });
      setResolvingId(null);
      setResolverNote('');
      fetchInquiries();
      fetchStats();
    } catch {
      toast.error('Failed to resolve inquiry.');
    }
  };

  const filteredInquiries = inquiries.filter((i) => inquiryFilter === 'ALL' || i.status === inquiryFilter);
  const pagedInquiries = filteredInquiries.slice((currentPage - 1) * PAGE_SIZE, currentPage * PAGE_SIZE);

  return (
    <div className="min-h-screen bg-[#020617] text-slate-300">
      <div className="max-w-7xl mx-auto px-4 py-12">
        <header className="mb-10">
          <h1 className="text-4xl font-black uppercase italic text-white tracking-tighter">
            Admin <span className="text-transparent bg-clip-text bg-gradient-to-r from-cyan-400 to-purple-500">Dashboard</span>
          </h1>
          <p className="text-slate-500">System overview, activity trends and operational controls.</p>
        </header>

        {/* Stats */}
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6 mb-10">
          <StatCard
            icon={Ship}
            label="Today's Vessel Entries"
            value={stats?.todayVesselEntries ?? '—'}
            title="Number of vessel records entered into the system today"
            tip="Vessel entries recorded today (by entry date)"
          />
          <StatCard
            icon={Coins}
            label="Total Bonus Paid (Rs.)"
            value={stats ? Number(stats.totalBonusPaid).toLocaleString() : '—'}
            title="Combined total of all Labour and Non-Labour bonus payments calculated so far"
            tip="Sum of all Labour + Non-Labour bonus payments (Rs.)"
          />
          <StatCard
            icon={UserCheck}
            label="Bonus Paid Employees"
            value={stats?.totalBonusPaidEmployees ?? '—'}
            title="Total unique employees who have received at least one bonus payment"
            tip="Distinct employees across Labour and Non-Labour payments"
          />
          <StatCard
            icon={Users}
            label="Total Employees"
            value={stats?.totalEmployees ?? '—'}
            title="Total number of employees registered in the Employee Master File"
            tip="All employees in the system"
          />
        </div>

        {/* Charts */}
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-10">
          <div className="bg-[#0f172a] border border-slate-800 rounded-3xl p-6 shadow-xl">
            <h2 className="text-cyan-400 font-bold mb-6 uppercase tracking-widest text-xs">Monthly Vessel Entries (Last 6 Months)</h2>
            <ResponsiveContainer width="100%" height={260}>
              <BarChart data={monthly} margin={{ top: 4, right: 8, left: -16, bottom: 0 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" vertical={false} />
                <XAxis dataKey="month" stroke="#64748b" fontSize={11} tickLine={false} axisLine={false} />
                <YAxis stroke="#64748b" fontSize={11} tickLine={false} axisLine={false} allowDecimals={false} />
                <Tooltip content={<ChartTooltip />} cursor={{ fill: '#1e293b', opacity: 0.4 }} />
                <Bar dataKey="count" fill={CYAN} radius={[4, 4, 0, 0]} maxBarSize={36} />
              </BarChart>
            </ResponsiveContainer>
          </div>
          <div className="bg-[#0f172a] border border-slate-800 rounded-3xl p-6 shadow-xl">
            <h2 className="text-cyan-400 font-bold mb-6 uppercase tracking-widest text-xs">Daily Vessel Entries This Month</h2>
            <ResponsiveContainer width="100%" height={260}>
              <LineChart data={daily} margin={{ top: 4, right: 8, left: -16, bottom: 0 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" vertical={false} />
                <XAxis dataKey="day" stroke="#64748b" fontSize={11} tickLine={false} axisLine={false} />
                <YAxis stroke="#64748b" fontSize={11} tickLine={false} axisLine={false} allowDecimals={false} />
                <Tooltip content={<ChartTooltip />} cursor={{ stroke: '#334155' }} />
                <Line type="monotone" dataKey="count" stroke={PURPLE} strokeWidth={2} dot={{ r: 3, fill: PURPLE }} activeDot={{ r: 5 }} />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* Data entry lock */}
        <div className={`rounded-3xl p-8 mb-10 border shadow-xl ${locked ? 'bg-red-500/5 border-red-500/40' : 'bg-green-500/5 border-green-500/40'}`}>
          <div className="flex flex-col md:flex-row md:items-center justify-between gap-6">
            <div className="flex items-center gap-4">
              <div className={`w-12 h-12 rounded-2xl flex items-center justify-center ${locked ? 'bg-red-500/20 text-red-400' : 'bg-green-500/20 text-green-400'}`}>
                {locked ? <Lock size={22} /> : <Unlock size={22} />}
              </div>
              <div>
                <h3 className="text-lg font-black text-white uppercase italic tracking-tighter">
                  Data Entry is {locked ? <span className="text-red-400">LOCKED 🔴</span> : <span className="text-green-400">OPEN 🟢</span>}
                </h3>
                <p className="text-slate-500 text-sm max-w-xl">
                  Locking disables new submissions on Vessel Information and Manpower forms only.
                  Master Files remain unaffected. Existing records stay viewable either way.
                </p>
              </div>
            </div>
            <button
              onClick={toggleLock}
              disabled={lockLoading}
              className={`px-8 py-3 rounded-full font-bold text-sm uppercase tracking-wide transition-all active:scale-95 disabled:opacity-50 ${
                locked
                  ? 'bg-gradient-to-r from-green-500 to-emerald-600 text-white shadow-lg shadow-green-500/30'
                  : 'bg-gradient-to-r from-red-500 to-rose-600 text-white shadow-lg shadow-red-500/30'
              }`}
            >
              {lockLoading ? 'Updating...' : locked ? 'Unlock Data Entry' : 'Lock Data Entry'}
            </button>
          </div>
        </div>

        {/* Inquiries */}
        <div className="bg-[#0f172a] rounded-[2.5rem] border border-slate-800 overflow-hidden shadow-2xl">
          <div className="p-8 border-b border-slate-800 bg-slate-800/30 flex flex-wrap items-center justify-between gap-4">
            <div className="flex items-center gap-3">
              <MessageSquare className="text-cyan-500" />
              <h2 className="text-xl font-black text-white uppercase italic tracking-tighter">Inquiries</h2>
            </div>
            <div className="flex gap-2">
              {['ALL', 'OPEN', 'RESOLVED'].map((f) => (
                <button
                  key={f}
                  onClick={() => { setInquiryFilter(f); setCurrentPage(1); }}
                  className={`px-4 py-1.5 rounded-full text-[10px] font-black uppercase tracking-widest transition-all ${
                    inquiryFilter === f
                      ? 'bg-gradient-to-r from-cyan-500 to-blue-600 text-white'
                      : 'border border-slate-700 text-slate-400 hover:text-white hover:border-slate-500'
                  }`}
                >
                  {f}
                </button>
              ))}
            </div>
          </div>
          <div className="divide-y divide-slate-800">
            {filteredInquiries.length === 0 ? (
              <p className="px-8 py-10 text-center text-slate-500 italic">No inquiries found.</p>
            ) : (
              pagedInquiries.map((inq) => {
                const isExpanded = expandedId === inq.id;
                const truncated = inq.message.length > 100 && !isExpanded;
                return (
                  <div key={inq.id} className="px-8 py-6">
                    <div className="flex items-start justify-between gap-4">
                      <div className="flex-1 min-w-0">
                        <div className="flex items-center gap-3 mb-1">
                          <h3 className="text-white font-bold">{inq.title}</h3>
                          <span className={`px-2.5 py-0.5 rounded-full text-[9px] font-black uppercase tracking-widest border ${
                            inq.status === 'OPEN'
                              ? 'text-amber-400 bg-amber-500/10 border-amber-500/30'
                              : 'text-green-400 bg-green-500/10 border-green-500/30'
                          }`}>
                            {inq.status}
                          </span>
                        </div>
                        <p className="text-slate-400 text-sm">
                          {truncated ? `${inq.message.slice(0, 100)}...` : inq.message}
                        </p>
                        {inq.message.length > 100 && (
                          <button
                            onClick={() => setExpandedId(isExpanded ? null : inq.id)}
                            className="text-cyan-400 text-xs font-bold mt-1 flex items-center gap-1 hover:text-cyan-300"
                          >
                            {isExpanded ? <>Less <ChevronUp size={12} /></> : <>More <ChevronDown size={12} /></>}
                          </button>
                        )}
                        <p className="text-[11px] text-slate-500 mt-2">
                          From <span className="text-slate-300 font-semibold">{inq.createdByUserId || '—'} · {inq.createdByName || inq.createdByUsername}</span>
                          {' · '}{new Date(inq.createdAt).toLocaleString()}
                        </p>
                        {inq.status === 'RESOLVED' && inq.resolverNote && (
                          <p className="text-[11px] text-emerald-400 mt-2 bg-emerald-500/5 border border-emerald-500/20 rounded-lg px-3 py-2">
                            Resolution: {inq.resolverNote}
                          </p>
                        )}
                      </div>
                      {inq.status === 'OPEN' && (
                        <div className="shrink-0">
                          {resolvingId === inq.id ? (
                            <div className="flex items-center gap-2">
                              <input
                                autoFocus
                                value={resolverNote}
                                onChange={(e) => setResolverNote(e.target.value)}
                                placeholder="Resolution note..."
                                className="bg-[#020617] border border-slate-700 rounded-xl px-3 py-2 text-xs text-white outline-none focus:border-cyan-500 w-52"
                              />
                              <button onClick={() => resolveInquiry(inq.id)} className="bg-gradient-to-r from-cyan-500 to-blue-600 px-4 py-2 rounded-xl text-xs font-bold text-white">Save</button>
                              <button onClick={() => { setResolvingId(null); setResolverNote(''); }} className="text-slate-500 hover:text-white text-xs">Cancel</button>
                            </div>
                          ) : (
                            <button
                              onClick={() => { setResolvingId(inq.id); setResolverNote(''); }}
                              className="px-4 py-2 rounded-full text-xs font-bold uppercase tracking-wide border border-cyan-500/40 text-cyan-400 hover:bg-cyan-500/10 transition-all"
                            >
                              Resolve
                            </button>
                          )}
                        </div>
                      )}
                    </div>
                  </div>
                );
              })
            )}
          </div>
          <div className="px-4">
            <Pagination
              currentPage={currentPage}
              totalItems={filteredInquiries.length}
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

export default AdminDashboard;
