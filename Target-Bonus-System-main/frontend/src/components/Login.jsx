import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../utils/axiosConfig';
import { Lock, User, LogIn, Eye, EyeOff } from 'lucide-react';

const Login = ({ setUser }) => {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  // Picks up the "session expired" message axiosConfig.js stashes before
  // its full-page redirect to /login (a normal toast wouldn't survive that reload).
  useEffect(() => {
    const flash = sessionStorage.getItem('flashMessage');
    if (flash) {
      setError(flash);
      sessionStorage.removeItem('flashMessage');
    }
  }, []);

  const handleLogin = async (e) => {
    e.preventDefault();
    setError('');
    try {
      const response = await api.post('/api/auth/signin', {
        username: username.trim(),
        password,
      });
      const token = response.data.token || response.data.accessToken;
      if (!token) { setError('Login failed: missing token'); return; }
      localStorage.setItem('token', token);
      const userData = { ...response.data, token };
      localStorage.setItem('user', JSON.stringify(userData));
      setUser(userData);
      navigate('/home');
    } catch (err) {
      setError(err.response?.data?.message || 'Invalid credentials');
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center px-4 relative overflow-hidden bg-[#020617]">
      <div className="absolute inset-0 z-0 bg-gradient-to-br from-cyan-900/20 to-purple-900/20 opacity-30" />
      <div className="bg-[#0f172a]/80 backdrop-blur-xl rounded-[2.5rem] shadow-2xl p-10 w-full max-w-md border border-slate-800 relative z-10 shadow-cyan-500/10">
        <div className="text-center mb-10">
          <div className="bg-white p-2 rounded-xl w-fit mx-auto mb-4 shadow-lg">
            <img src="/SLPA-Logo.png" alt="SLPA Logo" className="h-10 w-auto" />
          </div>
          <h1 className="text-3xl font-black text-white italic uppercase tracking-tighter">
            Target Bonus{' '}
            <span className="text-transparent bg-clip-text bg-gradient-to-r from-cyan-400 to-purple-500">System</span>
          </h1>
          <p className="text-slate-400 text-xs font-bold uppercase tracking-widest mt-2">Authorized Personnel Only</p>
        </div>

        <form onSubmit={handleLogin} className="space-y-6">
          <div className="group">
            <label className="block text-[10px] font-black text-slate-500 uppercase tracking-widest mb-2 ml-1 transition-colors group-focus-within:text-cyan-400">
              Username
            </label>
            <div className="relative">
              <User className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-500 group-focus-within:text-cyan-400 transition-colors" size={18} />
              <input
                type="text" required value={username}
                onChange={(e) => setUsername(e.target.value)}
                className="w-full pl-12 pr-4 py-4 bg-[#020617]/50 border border-slate-700 rounded-2xl focus:border-cyan-500 outline-none transition-all text-white placeholder-slate-600 font-medium"
                placeholder="Enter username"
              />
            </div>
          </div>

          <div className="group">
            <label className="block text-[10px] font-black text-slate-500 uppercase tracking-widest mb-2 ml-1 transition-colors group-focus-within:text-cyan-400">
              Password
            </label>
            <div className="relative">
              <Lock className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-500 group-focus-within:text-cyan-400 transition-colors" size={18} />
              <input
                type={showPassword ? 'text' : 'password'}
                required value={password}
                onChange={(e) => setPassword(e.target.value)}
                className="w-full pl-12 pr-12 py-4 bg-[#020617]/50 border border-slate-700 rounded-2xl focus:border-cyan-500 outline-none transition-all text-white placeholder-slate-600 font-medium"
                placeholder="Enter password"
              />
              <button
                type="button"
                onClick={() => setShowPassword(!showPassword)}
                className="absolute right-4 top-1/2 -translate-y-1/2 text-slate-500 hover:text-white transition-colors cursor-pointer"
              >
                {showPassword ? <EyeOff size={20} /> : <Eye size={20} />}
              </button>
            </div>
          </div>

          {error && (
            <div className="bg-red-500/10 border border-red-500/50 text-red-400 p-4 rounded-xl text-xs font-bold animate-pulse">
              ⚠️ {error}
            </div>
          )}

          <div className="flex justify-center pt-4">
            <button
              type="submit"
              className="w-fit bg-gradient-to-r from-cyan-500 to-blue-600 text-white px-10 py-3 rounded-full font-semibold uppercase tracking-widest shadow-lg shadow-cyan-500/20 hover:shadow-cyan-500/40 hover:-translate-y-0.5 transition-all active:scale-95 flex items-center gap-2"
            >
              <LogIn size={20} /> Initialize Session
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default Login;
