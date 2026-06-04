import React from 'react';
import { Github, Mail, Phone, GraduationCap } from 'lucide-react';

const Footer = () => (
  <footer className="bg-[#020617] border-t border-slate-800 text-slate-300 mt-16 relative z-50">
    <div className="max-w-[1600px] mx-auto px-6 py-12">
      <div className="grid grid-cols-1 md:grid-cols-4 gap-12">

        <div className="col-span-1 md:col-span-2">
          <div className="flex items-center mb-6">
            <div className="text-4xl mr-3 filter drop-shadow-lg">🚢</div>
            <h3 className="text-2xl font-black italic uppercase tracking-tighter text-white">
              Target Bonus{' '}
              <span className="text-transparent bg-clip-text bg-gradient-to-r from-cyan-400 to-purple-500">System</span>
            </h3>
          </div>
          <p className="text-slate-500 text-sm leading-relaxed mb-6 max-w-md font-medium">
            Streamlining cargo management and bonus calculations for maritime operations.
          </p>
          <div className="flex flex-wrap gap-3">
            <a href="tel:+94713608886" className="flex items-center gap-2 bg-slate-800/50 hover:bg-cyan-900/30 border border-slate-700 hover:border-cyan-500/50 px-3 py-1.5 rounded-lg text-xs font-bold text-slate-400 hover:text-cyan-400 transition-all">
              <Phone size={14} /> +94 71 360 8886
            </a>
            <a href="mailto:info.thamindu@gmail.com" className="flex items-center gap-2 bg-slate-800/50 hover:bg-purple-900/30 border border-slate-700 hover:border-purple-500/50 px-3 py-1.5 rounded-lg text-xs font-bold text-slate-400 hover:text-purple-400 transition-all">
              <Mail size={14} /> info.thamindu@gmail.com
            </a>
            <a href="https://github.com/Thamindu2000" target="_blank" rel="noopener noreferrer" className="flex items-center gap-2 bg-slate-800/50 hover:bg-white/10 border border-slate-700 hover:border-white/50 px-3 py-1.5 rounded-lg text-xs font-bold text-slate-400 hover:text-white transition-all">
              <Github size={14} /> Thamindu2000
            </a>
          </div>
        </div>

        <div>
          <h4 className="text-sm font-black text-cyan-400 uppercase tracking-widest mb-6">Quick Links</h4>
          <ul className="space-y-3 text-sm font-medium">
            <li><a href="/home" className="text-slate-500 hover:text-white hover:pl-2 transition-all duration-300">Dashboard</a></li>
            <li><a href="/cargo-information" className="text-slate-500 hover:text-white hover:pl-2 transition-all duration-300">Cargo Registry</a></li>
            <li><a href="/vessel-information" className="text-slate-500 hover:text-white hover:pl-2 transition-all duration-300">Vessel Registry</a></li>
            <li><a href="/bonus/daily" className="text-slate-500 hover:text-white hover:pl-2 transition-all duration-300">Bonus Entry</a></li>
            <li><a href="/bonus/report" className="text-slate-500 hover:text-white hover:pl-2 transition-all duration-300">Reports</a></li>
          </ul>
        </div>

        <div>
          <h4 className="text-sm font-black text-purple-400 uppercase tracking-widest mb-6">Development Team</h4>
          <div className="bg-slate-800/30 p-4 rounded-2xl border border-slate-800">
            <div className="flex items-center gap-3 mb-3">
              <div className="p-2 bg-gradient-to-br from-cyan-500 to-purple-600 rounded-lg text-white shadow-lg">
                <GraduationCap size={20} />
              </div>
              <div>
                <p className="text-[10px] text-slate-400 font-bold uppercase tracking-wider">Undergraduates</p>
                <p className="text-xs font-black text-white">KIU UNIVERSITY</p>
              </div>
            </div>
            <div className="space-y-2 mt-4">
              <div className="text-sm font-bold text-slate-300 border-l-2 border-cyan-500 pl-3">Thamindu Jayawardana</div>
              <div className="text-sm font-bold text-slate-300 border-l-2 border-purple-500 pl-3">Yamesha Maurya</div>
            </div>
          </div>
        </div>
      </div>

      <div className="border-t border-slate-800 mt-12 pt-8 flex flex-col md:flex-row justify-between items-center gap-4">
        <p className="text-slate-600 text-xs font-bold uppercase tracking-wide">
          © 2026 Target Bonus System. All rights reserved.
        </p>
        <div className="flex items-center">
          <span className="text-slate-600 text-xs font-bold uppercase tracking-wide mr-3">Designed & Developed by</span>
          <div className="flex items-center bg-slate-900 px-4 py-2 rounded-full border border-slate-800 hover:border-slate-600 transition-colors">
            <div className="w-2 h-2 bg-gradient-to-r from-cyan-500 to-purple-600 rounded-full mr-2 shadow-[0_0_10px_rgba(6,182,212,0.5)] animate-pulse" />
            <span className="text-slate-300 text-xs font-bold">Thamindu & Yamesha</span>
          </div>
        </div>
      </div>
    </div>
  </footer>
);

export default Footer;
