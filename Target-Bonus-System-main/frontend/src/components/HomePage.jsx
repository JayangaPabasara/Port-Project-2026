import React from 'react';
import { useNavigate } from 'react-router-dom';
import { Ship, Users, FileText, Package, CreditCard, Zap, ShieldCheck, ChevronRight, Activity } from 'lucide-react';
import useCurrentUser from '../utils/useCurrentUser';

const HomePage = () => {
  const navigate = useNavigate();
  const { user, isSuperAdmin } = useCurrentUser();
  const superAdmin = isSuperAdmin();

  const adminCards = [
    { title: 'Vessel Information', desc: 'Manage and track vessel dockings and schedules.', icon: <Ship size={28} />, path: '/vessel-information', color: 'from-cyan-500 to-blue-600' },
    { title: 'Labour Information', desc: 'Full access to workforce records and assignments.', icon: <Users size={28} />, path: '/labour-information', color: 'from-blue-500 to-indigo-600' },
    { title: 'Non-Labour Info', desc: 'Specialised staff documentation and management.', icon: <FileText size={28} />, path: '/non-labour-information', color: 'from-indigo-500 to-purple-600' },
    { title: 'Cargo Information', desc: 'Real-time inventory and manifest management.', icon: <Package size={28} />, path: '/cargo-information', color: 'from-purple-500 to-fuchsia-600' },
  ];

  if (!user) return <div className="min-h-screen bg-[#020617] flex items-center justify-center text-cyan-500 font-black tracking-widest uppercase">Initializing...</div>;

  return (
    <div className="min-h-screen bg-[#020617] text-white overflow-x-hidden">
      <main className="relative z-10 max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-16">
        <div className="text-center mb-20">
          <h1 className="text-5xl md:text-7xl font-black mb-6 tracking-tighter uppercase italic">
            Target Bonus{' '}
            <span className="bg-gradient-to-r from-cyan-400 to-purple-500 bg-clip-text text-transparent">System</span>
          </h1>
          <p className="text-xl text-slate-400 max-w-3xl mx-auto font-medium leading-relaxed">
            {superAdmin
              ? 'Comprehensive control center for maritime operations.'
              : 'Authorized clerk portal. Generate monthly bonus payments efficiently.'}
          </p>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-20">
          {superAdmin ? (
            adminCards.map((card, idx) => (
              <div
                key={idx}
                onClick={() => navigate(card.path)}
                className="group relative bg-[#0f172a]/80 backdrop-blur-xl border border-slate-800 p-8 rounded-[2.5rem] cursor-pointer hover:border-cyan-500/50 transition-all duration-500 hover:-translate-y-3 shadow-2xl hover:shadow-cyan-500/10"
              >
                <div className={`w-16 h-16 bg-gradient-to-br ${card.color} rounded-2xl flex items-center justify-center mb-6 shadow-lg group-hover:scale-110 transition-transform duration-500`}>
                  <div className="text-white">{card.icon}</div>
                </div>
                <h3 className="text-xl font-bold text-white mb-3 flex items-center group-hover:text-cyan-400 transition-colors">
                  {card.title} <ChevronRight size={18} className="ml-1 opacity-0 group-hover:opacity-100 transition-all group-hover:translate-x-1" />
                </h3>
                <p className="text-slate-500 text-sm leading-relaxed">{card.desc}</p>
              </div>
            ))
          ) : (
            <div
              onClick={() => navigate('/bonus/daily')}
              className="col-span-full bg-[#0f172a]/80 backdrop-blur-xl border border-slate-800 p-12 rounded-[3rem] cursor-pointer hover:border-cyan-500/50 transition-all duration-500 hover:-translate-y-2 text-center group"
            >
              <div className="w-24 h-24 bg-gradient-to-br from-cyan-500 to-purple-600 rounded-3xl flex items-center justify-center mx-auto mb-8 shadow-2xl shadow-cyan-500/20 group-hover:scale-110 transition-transform">
                <CreditCard size={48} className="text-white" />
              </div>
              <h3 className="text-4xl font-black text-white mb-4 italic uppercase tracking-widest">Daily Bonus Capture</h3>
              <p className="text-slate-400 text-lg max-w-xl mx-auto">Enter daily tonnage, calculate bonuses automatically, and lock edits after the 25th each month.</p>
            </div>
          )}
        </div>

        <div className="bg-gradient-to-r from-[#0f172a] to-[#1e293b] rounded-[3rem] border border-slate-800 p-10 md:p-16 relative overflow-hidden shadow-2xl">
          <h2 className="text-3xl font-black text-white mb-10 flex items-center gap-4 italic uppercase tracking-tighter">
            <Zap className="text-cyan-500 fill-cyan-500" /> System Intelligence
          </h2>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-12">
            <div className="bg-black/20 p-8 rounded-[2rem] border border-white/5 hover:bg-black/40 transition-colors">
              <h3 className="text-lg font-bold text-cyan-400 mb-4 flex items-center gap-2"><ShieldCheck size={20} /> Access Scope</h3>
              <p className="text-slate-300 leading-relaxed font-medium">
                {superAdmin
                  ? 'Your clearance allows full administrative CRUD operations across all maritime and personnel databases.'
                  : 'Your account is authorised for secure payment generation and manifest viewing.'}
              </p>
            </div>
            <div className="bg-black/20 p-8 rounded-[2rem] border border-white/5 hover:bg-black/40 transition-colors">
              <h3 className="text-lg font-bold text-purple-400 mb-4 flex items-center gap-2"><Activity size={20} /> Quick Navigation</h3>
              <p className="text-slate-300 leading-relaxed font-medium">
                Use the navigation bar for rapid switching between modules. Key indicators are accessible via the Dashboard.
              </p>
            </div>
          </div>
        </div>
      </main>
    </div>
  );
};

export default HomePage;
