import React, { useState } from 'react';
import { Download, ChevronDown, FileText, FileSpreadsheet, Search, X } from 'lucide-react';

/**
 * Reusable export bar with date range filter + PDF/Excel buttons, and an
 * optional client-side search box.
 *
 * Props:
 *   onExport(format, from, to) — called with 'pdf' or 'excel', from date string, to date string.
 *                                 Always uses the CURRENT from/to range — never the search term.
 *   loading — boolean
 *   label — button label (default "Export")
 *
 *   Date range can be uncontrolled (component manages its own state) or
 *   controlled by a parent that also needs the same from/to to drive a table:
 *   from, to — controlled date values
 *   onFromChange, onToChange — setters; pass these to switch to controlled mode
 *
 *   Optional search box (rendered next to the date range, before Export):
 *   search — current search string
 *   onSearchChange — setter for the search string
 *   searchPlaceholder — placeholder text for the search input
 *
 *   layout — 'flex' (default, original layout) or 'grid': an equal-width,
 *            equal-gap 4-column layout (From Date / To Date / Search / Export)
 *            with the "no range" hints anchored under the From Date and
 *            Export columns instead of trailing the row.
 *   rangeHint — text shown under From Date (grid layout only) while no
 *               range is selected.
 */
const ExportBar = ({
  onExport,
  loading = false,
  label = 'Export',
  from: controlledFrom,
  to: controlledTo,
  onFromChange,
  onToChange,
  search,
  onSearchChange,
  searchPlaceholder = 'Search...',
  layout = 'flex',
  rangeHint = 'Select a From and To date to load records for that range.',
}) => {
  const [internalFrom, setInternalFrom] = useState('');
  const [internalTo, setInternalTo] = useState('');
  const [showMenu, setShowMenu] = useState(false);
  const today = new Date().toISOString().split('T')[0];

  const isControlled = onFromChange !== undefined || onToChange !== undefined;
  const from = isControlled ? (controlledFrom || '') : internalFrom;
  const to = isControlled ? (controlledTo || '') : internalTo;
  const setFrom = onFromChange || setInternalFrom;
  const setTo = onToChange || setInternalTo;

  const showSearch = onSearchChange !== undefined;

  const handleExport = (format) => {
    setShowMenu(false);
    // Always exports the full date-range dataset — the search term never
    // reaches the export request, by design (search is client-side only).
    onExport(format, from || null, to || null);
  };

  if (layout === 'grid') {
    const noRange = !from && !to;
    return (
      <div className={`grid grid-cols-1 gap-4 ${showSearch ? 'md:grid-cols-4' : 'md:grid-cols-3'}`}>
        <div>
          <label className="text-[10px] uppercase font-black tracking-widest
                            text-slate-500 block mb-1">From Date</label>
          <input
            type="date" value={from}
            max={to || today}
            onChange={e => setFrom(e.target.value)}
            className="w-full bg-[#020617] border border-slate-700 rounded-xl px-3 py-2
                       text-white text-sm outline-none focus:border-cyan-500"
            style={{ colorScheme: 'dark' }}
          />
          {noRange && rangeHint && (
            <p className="text-[10px] font-bold text-amber-400/80 mt-1">{rangeHint}</p>
          )}
        </div>

        <div>
          <div className="flex items-center justify-between mb-1">
            <label className="text-[10px] uppercase font-black tracking-widest text-slate-500">To Date</label>
            {(from || to) && (
              <button
                type="button"
                onClick={() => { setFrom(''); setTo(''); }}
                className="text-[10px] font-bold text-slate-500 hover:text-slate-300 transition-colors"
              >
                Clear
              </button>
            )}
          </div>
          <input
            type="date" value={to}
            min={from} max={today}
            onChange={e => setTo(e.target.value)}
            className="w-full bg-[#020617] border border-slate-700 rounded-xl px-3 py-2
                       text-white text-sm outline-none focus:border-cyan-500"
            style={{ colorScheme: 'dark' }}
          />
        </div>

        {showSearch && (
          <div>
            <label className="text-[10px] uppercase font-black tracking-widest
                              text-slate-500 block mb-1">Search</label>
            {/* relative wrapper scoped to just the input so the icon centers
                against the input's own height, not the grid row's stretched
                height (CSS Grid stretches items to the tallest cell in the row) */}
            <div className="relative">
              <Search size={14} className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-500" />
              <input
                type="text"
                value={search || ''}
                onChange={e => onSearchChange(e.target.value)}
                placeholder={searchPlaceholder}
                className="w-full bg-[#020617] border border-slate-700 rounded-xl pl-8 pr-8 py-2
                           text-white text-sm outline-none focus:border-cyan-500"
              />
              {search && (
                <button
                  type="button"
                  onClick={() => onSearchChange('')}
                  className="absolute right-2 top-1/2 -translate-y-1/2 text-slate-500 hover:text-white"
                  title="Clear search"
                >
                  <X size={14} />
                </button>
              )}
            </div>
          </div>
        )}

        <div className="relative">
          <label className="text-[10px] uppercase font-black tracking-widest
                            text-slate-500 block mb-1 invisible">Export</label>
          <button
            type="button"
            onClick={() => setShowMenu(v => !v)}
            disabled={loading}
            className="w-full flex items-center justify-center gap-2 bg-gradient-to-r from-cyan-500 to-blue-600
                       px-5 py-2 rounded-full font-bold text-white text-sm shadow-lg
                       hover:-translate-y-0.5 transition-all active:scale-95
                       disabled:opacity-50"
          >
            <Download size={16} />
            {label}
            <ChevronDown size={14} className={showMenu ? 'rotate-180' : ''} />
          </button>
          {showMenu && (
            <div className="absolute right-0 top-full mt-2 bg-[#0f172a] border
                            border-slate-700 rounded-xl shadow-2xl overflow-hidden
                            z-50 min-w-[180px]">
              <button
                type="button"
                onClick={() => handleExport('pdf')}
                className="w-full px-4 py-3 text-left text-sm text-slate-300
                           hover:bg-slate-800 flex items-center gap-3 transition-colors"
              >
                <FileText size={16} className="text-red-400" />
                Download PDF
              </button>
              <div className="border-t border-slate-800" />
              <button
                type="button"
                onClick={() => handleExport('excel')}
                className="w-full px-4 py-3 text-left text-sm text-slate-300
                           hover:bg-slate-800 flex items-center gap-3 transition-colors"
              >
                <FileSpreadsheet size={16} className="text-green-400" />
                Download Excel
              </button>
            </div>
          )}
          {noRange && (
            <p className="text-[10px] font-bold text-slate-600 italic mt-1">
              No date range = export all records
            </p>
          )}
        </div>
      </div>
    );
  }

  return (
    <div className="flex flex-wrap items-end gap-3">
      <div>
        <label className="text-[10px] uppercase font-black tracking-widest
                          text-slate-500 block mb-1">From Date</label>
        <input
          type="date" value={from}
          max={to || today}
          onChange={e => setFrom(e.target.value)}
          className="bg-[#020617] border border-slate-700 rounded-xl px-3 py-2
                     text-white text-sm outline-none focus:border-cyan-500"
          style={{ colorScheme: 'dark' }}
        />
      </div>
      <div>
        <label className="text-[10px] uppercase font-black tracking-widest
                          text-slate-500 block mb-1">To Date</label>
        <input
          type="date" value={to}
          min={from} max={today}
          onChange={e => setTo(e.target.value)}
          className="bg-[#020617] border border-slate-700 rounded-xl px-3 py-2
                     text-white text-sm outline-none focus:border-cyan-500"
          style={{ colorScheme: 'dark' }}
        />
      </div>
      {(from || to) && (
        <button
          type="button"
          onClick={() => { setFrom(''); setTo(''); }}
          className="text-xs text-slate-500 hover:text-slate-300 pb-2 transition-colors"
        >
          Clear
        </button>
      )}

      {showSearch && (
        <div className="relative">
          <label className="text-[10px] uppercase font-black tracking-widest
                            text-slate-500 block mb-1">Search</label>
          <Search size={14} className="absolute left-3 top-1/2 translate-y-[3px] text-slate-500" />
          <input
            type="text"
            value={search || ''}
            onChange={e => onSearchChange(e.target.value)}
            placeholder={searchPlaceholder}
            className="bg-[#020617] border border-slate-700 rounded-xl pl-8 pr-8 py-2
                       text-white text-sm outline-none focus:border-cyan-500 w-48"
          />
          {search && (
            <button
              type="button"
              onClick={() => onSearchChange('')}
              className="absolute right-2 top-1/2 translate-y-[3px] text-slate-500 hover:text-white"
              title="Clear search"
            >
              <X size={14} />
            </button>
          )}
        </div>
      )}

      <div className="relative">
        <button
          type="button"
          onClick={() => setShowMenu(v => !v)}
          disabled={loading}
          className="flex items-center gap-2 bg-gradient-to-r from-cyan-500 to-blue-600
                     px-5 py-2 rounded-full font-bold text-white text-sm shadow-lg
                     hover:-translate-y-0.5 transition-all active:scale-95
                     disabled:opacity-50"
        >
          <Download size={16} />
          {label}
          <ChevronDown size={14} className={showMenu ? 'rotate-180' : ''} />
        </button>
        {showMenu && (
          <div className="absolute right-0 top-full mt-2 bg-[#0f172a] border
                          border-slate-700 rounded-xl shadow-2xl overflow-hidden
                          z-50 min-w-[180px]">
            <button
              type="button"
              onClick={() => handleExport('pdf')}
              className="w-full px-4 py-3 text-left text-sm text-slate-300
                         hover:bg-slate-800 flex items-center gap-3 transition-colors"
            >
              <FileText size={16} className="text-red-400" />
              Download PDF
            </button>
            <div className="border-t border-slate-800" />
            <button
              type="button"
              onClick={() => handleExport('excel')}
              className="w-full px-4 py-3 text-left text-sm text-slate-300
                         hover:bg-slate-800 flex items-center gap-3 transition-colors"
            >
              <FileSpreadsheet size={16} className="text-green-400" />
              Download Excel
            </button>
          </div>
        )}
      </div>
      {!from && !to && (
        <span className="text-[10px] text-slate-600 italic pb-2">
          No date range = export all records
        </span>
      )}
    </div>
  );
};

export default ExportBar;
