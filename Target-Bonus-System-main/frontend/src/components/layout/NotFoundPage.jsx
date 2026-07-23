import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Home, ArrowLeft, Compass } from 'lucide-react';

const NotFoundPage = () => {
  const navigate = useNavigate();
  const [countdown, setCountdown] = useState(10);

  // Auto-redirect to home after 10 seconds
  useEffect(() => {
    const timer = setInterval(() => {
      setCountdown(c => {
        if (c <= 1) { clearInterval(timer); navigate('/home'); return 0; }
        return c - 1;
      });
    }, 1000);
    return () => clearInterval(timer);
  }, [navigate]);

  return (
    <div className="min-h-screen bg-[#020617] flex items-center justify-center px-4">
      <div className="text-center max-w-lg">

        {/* Animated compass icon */}
        <div className="relative mx-auto mb-8 w-28 h-28">
          <div className="absolute inset-0 rounded-full border-2 border-cyan-500/20
                          animate-ping" style={{ animationDuration: '2s' }} />
          <div className="absolute inset-2 rounded-full border border-cyan-500/30" />
          <div className="absolute inset-0 flex items-center justify-center">
            <Compass
              size={52}
              className="text-cyan-400"
              style={{ animation: 'spin 8s linear infinite' }}
            />
          </div>
        </div>

        {/* 404 number */}
        <div className="relative mb-2">
          <h1 className="text-[120px] font-black leading-none text-transparent
                          bg-clip-text bg-gradient-to-br from-slate-700 to-slate-800
                          select-none">
            404
          </h1>
          <h1 className="text-[120px] font-black leading-none text-transparent
                          bg-clip-text bg-gradient-to-br from-cyan-500/30 to-blue-600/30
                          absolute inset-0 blur-sm select-none">
            404
          </h1>
        </div>

        {/* Message */}
        <h2 className="text-2xl font-black uppercase tracking-tighter text-white mb-3">
          Page Not Found
        </h2>
        <p className="text-slate-500 leading-relaxed mb-8">
          The page you're looking for doesn't exist or has been moved.
          You'll be redirected to the home page in{' '}
          <span className="text-cyan-400 font-bold">{countdown}</span> seconds.
        </p>

        {/* Countdown ring */}
        <div className="flex items-center justify-center gap-2 mb-8">
          {Array.from({ length: 10 }, (_, i) => (
            <div key={i}
              className={`w-2 h-2 rounded-full transition-all duration-500 ${
                i < countdown ? 'bg-cyan-500 scale-110' : 'bg-slate-700 scale-90'
              }`} />
          ))}
        </div>

        {/* Action buttons */}
        <div className="flex items-center justify-center gap-4">
          <button onClick={() => navigate(-1)}
            className="flex items-center gap-2 border border-slate-700 text-slate-300
                       px-5 py-2.5 rounded-full font-semibold text-sm
                       hover:bg-slate-800 hover:text-white transition-all active:scale-95">
            <ArrowLeft size={16} /> Go Back
          </button>
          <button onClick={() => navigate('/home')}
            className="flex items-center gap-2 bg-gradient-to-r from-cyan-500 to-blue-600
                       text-white px-5 py-2.5 rounded-full font-semibold text-sm
                       shadow-lg shadow-cyan-500/30 hover:-translate-y-0.5
                       transition-all active:scale-95">
            <Home size={16} /> Go Home
          </button>
        </div>
      </div>

      {/* Floating particles */}
      {[...Array(6)].map((_, i) => (
        <div key={i}
          className="absolute rounded-full bg-cyan-500/5 border border-cyan-500/10"
          style={{
            width: `${60 + i * 40}px`,
            height: `${60 + i * 40}px`,
            top: `${10 + i * 12}%`,
            left: `${5 + i * 15}%`,
            animation: `pulse ${2 + i * 0.5}s ease-in-out infinite alternate`,
            opacity: 0.4 - i * 0.05,
          }}
        />
      ))}
    </div>
  );
};

export default NotFoundPage;
