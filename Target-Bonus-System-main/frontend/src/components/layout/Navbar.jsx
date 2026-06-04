import React, { useState, useEffect } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import {
  Clock, LogOut, ChevronDown, Home, Database,
  DollarSign, FileText, Users, Package, Ship,
  Users2, UserCheck, HandCoins, FileChartLine
} from 'lucide-react';

const Navbar = ({ user, onLogout }) => {
  const navigate = useNavigate();
  const location = useLocation();
  const [currentTime, setCurrentTime] = useState(new Date());
  const [openDropdown, setOpenDropdown] = useState(null);
  const [scrolled, setScrolled] = useState(false);

  useEffect(() => {
    const timer = setInterval(() => setCurrentTime(new Date()), 1000);
    return () => clearInterval(timer);
  }, []);

  useEffect(() => {
    const handleScroll = () => setScrolled(window.scrollY > 20);
    window.addEventListener('scroll', handleScroll);
    return () => window.removeEventListener('scroll', handleScroll);
  }, []);

  const getUserDisplayName = () => {
    if (!user) return 'User';
    const roles = user.roles || [];
    if (roles.some(r => r.includes('SUPER_ADMIN'))) return 'Super Admin';
    if (roles.some(r => r.includes('CLERK'))) return 'Clerk';
    return user.username || 'User';
  };

  const menuItems = [
    {
      label: 'Home',
      path: '/home',
      iconComponent: Home,
      roles: ['SUPER_ADMIN', 'CLERK', 'ADMIN'],
    },
    {
      label: 'Master Data',
      iconComponent: Database,
      roles: ['SUPER_ADMIN'],
      submenu: [
        { label: 'Cargo Information', path: '/cargo-information', iconComponent: Package, roles: ['SUPER_ADMIN'] },
        { label: 'Vessel Information', path: '/vessel-information', iconComponent: Ship, roles: ['SUPER_ADMIN'] },
        { label: 'Labour Information', path: '/labour-information', iconComponent: Users2, roles: ['SUPER_ADMIN'] },
        { label: 'Non-Labour Information', path: '/nonlabour-info', iconComponent: UserCheck, roles: ['SUPER_ADMIN', 'ADMIN'] },
      ],
    },
    {
      label: 'Bonus Payment',
      iconComponent: DollarSign,
      roles: ['SUPER_ADMIN', 'ADMIN', 'CLERK'],
      submenu: [
        { label: 'Non-Labour Bonus', path: '/non-labour-information', iconComponent: HandCoins, roles: ['SUPER_ADMIN', 'CLERK'] },
        { label: 'Labour Bonus', path: '/bonus/daily', iconComponent: HandCoins, roles: ['SUPER_ADMIN', 'ADMIN', 'CLERK'] },
      ],
    },
    {
      label: 'Monthly Reports',
      iconComponent: FileText,
      roles: ['SUPER_ADMIN', 'ADMIN', 'CLERK'],
      submenu: [
        { label: 'Non-Labour Report', path: '/bonus/report', iconComponent: FileChartLine, roles: ['SUPER_ADMIN', 'ADMIN', 'CLERK'] },
        { label: 'Labour Report', path: '/bonus/final-report', iconComponent: FileChartLine, roles: ['SUPER_ADMIN', 'ADMIN'] },
      ],
    },
    {
      label: 'User Management',
      iconComponent: Users,
      path: '/super-admin-dashboard',
      roles: ['SUPER_ADMIN'],
    },
  ];

  const normalizeRoles = (roles) => roles.map((r) => r.replace('ROLE_', ''));

  const getVisibleMenu = () => {
    const userRoles = normalizeRoles(user?.roles || []);
    return menuItems.filter((item) =>
      item.roles.some((r) => userRoles.includes(r))
    );
  };

  const isActive = (path) => location.pathname === path;

  const handleMenuClick = (path) => {
    if (path) { navigate(path); setOpenDropdown(null); }
  };

  return (
    <>
      <nav className={`fixed top-0 left-0 right-0 z-[100] transition-all duration-300 ${
        scrolled ? 'bg-[#030712]/90 backdrop-blur-xl border-b border-white/10' : 'bg-[#030712] border-b border-white/10'
      }`}>
        <div className="max-w-[1920px] mx-auto px-6 py-3">
          <div className="flex items-center justify-between gap-8">

            <div className="flex items-center gap-3 cursor-pointer group shrink-0" onClick={() => navigate('/home')}>
              <div className="w-9 h-9 flex items-center justify-center bg-gradient-to-br from-cyan-500 to-purple-600 rounded-lg shadow-lg shadow-cyan-900/20">
                <img src="/SLPA-Logo.png" alt="SLPA Logo" className="w-5 h-auto brightness-200" />
              </div>
              <div className="hidden sm:flex flex-col">
                <span className="text-white font-bold text-sm tracking-tight leading-none">TARGET BONUS</span>
                <span className="text-[9px] text-slate-400 font-medium tracking-widest uppercase">System V2.1</span>
              </div>
            </div>

            <div className="flex items-center gap-2 flex-1">
              {getVisibleMenu().map((item) => {
                const Icon = item.iconComponent;
                return (
                  <div key={item.label} className="relative">
                    <button
                      onClick={() => item.submenu ? setOpenDropdown(openDropdown === item.label ? null : item.label) : handleMenuClick(item.path)}
                      className={`flex items-center gap-2 px-3 py-2 rounded-lg text-sm font-semibold transition-all duration-200 whitespace-nowrap ${
                        isActive(item.path)
                          ? 'bg-gradient-to-r from-cyan-600 to-purple-600 text-white shadow-lg shadow-purple-500/20'
                          : 'text-slate-300 hover:text-white hover:bg-slate-800/50'
                      }`}
                    >
                      <Icon size={16} />
                      <span>{item.label}</span>
                      {item.submenu && (
                        <ChevronDown size={14} className={`transition-transform duration-300 ${openDropdown === item.label ? 'rotate-180' : ''}`} />
                      )}
                    </button>

                    {item.submenu && (
                      <div className={`absolute left-0 top-full mt-1 bg-slate-900/95 backdrop-blur-sm border border-slate-700 rounded-lg shadow-xl overflow-hidden transition-all duration-300 origin-top min-w-max z-50 ${
                        openDropdown === item.label ? 'opacity-100 scale-y-100 visible' : 'opacity-0 scale-y-95 invisible'
                      }`}>
                        {item.submenu.map((sub) => {
                          const userRoles = normalizeRoles(user?.roles || []);
                          if (!sub.roles.some((r) => userRoles.includes(r))) return null;
                          const SubIcon = sub.iconComponent;
                          return (
                            <button
                              key={sub.label}
                              onClick={() => { handleMenuClick(sub.path); setOpenDropdown(null); }}
                              className={`w-full flex items-center gap-3 px-4 py-2.5 text-sm transition-all duration-200 border-b border-slate-700 last:border-b-0 ${
                                isActive(sub.path) ? 'bg-gradient-to-r from-cyan-600/20 to-purple-600/20 text-cyan-300' : 'text-slate-300 hover:bg-slate-800/50 hover:text-white'
                              }`}
                            >
                              <SubIcon size={14} />
                              <span>{sub.label}</span>
                            </button>
                          );
                        })}
                      </div>
                    )}
                  </div>
                );
              })}
            </div>

            <div className="flex items-center gap-4 shrink-0">
              <div className="hidden lg:flex items-center gap-2 text-slate-400 text-xs">
                <Clock size={14} className="text-cyan-400" />
                <span className="font-mono">{currentTime.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}</span>
              </div>
              <div className="flex items-center gap-3 pl-4 border-l border-white/10">
                <div className="text-right hidden sm:block">
                  <p className="text-white text-xs font-bold">{getUserDisplayName()}</p>
                  <span className="text-[9px] text-emerald-500 font-bold">● ONLINE</span>
                </div>
                <button
                  onClick={onLogout}
                  className="p-2 rounded-lg bg-red-500/10 text-red-500 hover:bg-red-500/50 hover:text-white transition-all duration-200"
                  title="Logout"
                >
                  <LogOut size={16} />
                </button>
              </div>
            </div>
          </div>
        </div>
      </nav>
      <div className="h-16" />
    </>
  );
};

export default Navbar;
