import React from 'react';
import { Mail } from 'lucide-react';

const DEVELOPERS = [
  { name: 'Jayanga Pabasara', email: 'jayangapabasara71@gmai.com' },
  { name: 'Anjana Sakuntha', email: 'ashakuntha@gmai.com' },
  { name: 'Dhanushka Lakshitha', email: 'dhanushkal0403@gmai.com' },
  { name: 'Tharindu Lakshitha', email: 'tharindunanayakkara678@gmail.com' },
];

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
        </div>

        <div>
          <h4 className="text-sm font-black text-cyan-400 uppercase tracking-widest mb-6">Quick Links</h4>
          <ul className="space-y-3 text-sm font-medium">
            <li><a href="/home" className="text-slate-500 hover:text-white hover:pl-2 transition-all duration-300">Dashboard</a></li>
            <li><a href="/master-files/employee" className="text-slate-500 hover:text-white hover:pl-2 transition-all duration-300">Employee Master File</a></li>
            <li><a href="/master-files/rate-file" className="text-slate-500 hover:text-white hover:pl-2 transition-all duration-300">Rate File</a></li>
            <li><a href="/bonus/daily" className="text-slate-500 hover:text-white hover:pl-2 transition-all duration-300">Bonus Entry</a></li>
            <li><a href="/bonus/report" className="text-slate-500 hover:text-white hover:pl-2 transition-all duration-300">Reports</a></li>
          </ul>
        </div>

        <div>
          <h4 className="text-sm font-black text-cyan-400 uppercase tracking-widest mb-6">Developer Team</h4>
          <ul className="space-y-4 text-sm font-medium">
            {DEVELOPERS.map((dev) => (
              <li key={dev.email}>
                <p className="text-slate-300">{dev.name}</p>
                <a
                  href={`mailto:${dev.email}`}
                  className="flex items-center gap-1.5 text-slate-500 hover:text-white transition-colors"
                >
                  <Mail size={13} />
                  {dev.email}
                </a>
              </li>
            ))}
          </ul>
        </div>
      </div>

      <div className="border-t border-slate-800 mt-12 pt-8 flex flex-col md:flex-row justify-between items-center gap-4">
        <p className="text-slate-600 text-xs font-bold uppercase tracking-wide">
          © 2026 Sri Lanka Ports Authority — Target Bonus System
        </p>
      </div>
    </div>
  </footer>
);

export default Footer;
