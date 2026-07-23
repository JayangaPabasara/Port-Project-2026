import React from 'react';
import { Sun, Moon } from 'lucide-react';
import { useTheme } from '../../utils/ThemeContext';

const ThemeToggle = () => {
  const { isDark, toggleTheme } = useTheme();

  return (
    <button
      onClick={toggleTheme}
      title={isDark ? 'Switch to light mode' : 'Switch to dark mode'}
      className={`
        fixed bottom-6 left-6 z-[999]
        theme-toggle-btn
        w-12 h-12 rounded-full
        flex items-center justify-center
        shadow-2xl
        transition-all duration-300
        active:scale-90
        ${isDark
          ? 'bg-slate-700 hover:bg-slate-600 text-yellow-300 border border-slate-600 hover:border-yellow-400/50 shadow-slate-900'
          : 'bg-white hover:bg-yellow-50 text-yellow-500 border border-slate-200 hover:border-yellow-300 shadow-slate-300'
        }
      `}
      style={{
        boxShadow: isDark
          ? '0 4px 24px rgba(0,0,0,0.6), 0 0 0 1px rgba(100,100,150,0.2)'
          : '0 4px 24px rgba(0,0,0,0.15), 0 0 0 1px rgba(200,200,200,0.5)',
      }}
    >
      {isDark
        ? <Sun size={22} strokeWidth={2} />
        : <Moon size={22} strokeWidth={2} />
      }
    </button>
  );
};

export default ThemeToggle;
