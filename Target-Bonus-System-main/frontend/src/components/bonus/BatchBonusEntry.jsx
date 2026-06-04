import React from 'react';
import { Layers } from 'lucide-react';

/**
 * BatchBonusEntry — placeholder component.
 * TODO: Implement batch labour bonus entry.
 * This requires MassBonusController.java and MassBonusService.java on the backend.
 */
const BatchBonusEntry = () => (
  <div className="min-h-screen bg-[#020617] flex items-center justify-center text-white">
    <div className="text-center max-w-md mx-auto px-6">
      <div className="w-20 h-20 bg-gradient-to-br from-cyan-500/20 to-purple-500/20 border border-cyan-500/30 rounded-3xl flex items-center justify-center mx-auto mb-6">
        <Layers size={36} className="text-cyan-400" />
      </div>
      <h1 className="text-3xl font-black uppercase tracking-tighter mb-4">
        Batch Bonus <span className="text-transparent bg-clip-text bg-gradient-to-r from-cyan-400 to-purple-500">Entry</span>
      </h1>
      <p className="text-slate-400 leading-relaxed mb-6">
        This module will allow bulk entry of labour bonus records for multiple employees at once. Currently under development.
      </p>
      <div className="inline-flex items-center gap-2 px-4 py-2 bg-amber-500/10 border border-amber-500/30 rounded-full text-amber-400 text-xs font-bold uppercase tracking-widest">
        Coming Soon
      </div>
    </div>
  </div>
);

export default BatchBonusEntry;
