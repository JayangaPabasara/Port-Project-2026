import React from 'react';

/**
 * Dark-theme bordered card used to group the date-range filter, search box,
 * and export controls above a records table — matches the styling of the
 * other filter/form cards in the app.
 *
 * className — optional extra classes (e.g. spacing) appended for a specific
 * call site, without affecting the other pages that reuse this component.
 */
const InquireBox = ({ children, className = '' }) => (
  <div className={`bg-[#0f172a] p-8 rounded-3xl border border-slate-800 shadow-2xl mb-6 ${className}`}>
    <h2 className="text-cyan-400 font-bold mb-6 uppercase tracking-widest text-sm">
      Inquire
    </h2>
    {children}
  </div>
);

export default InquireBox;
