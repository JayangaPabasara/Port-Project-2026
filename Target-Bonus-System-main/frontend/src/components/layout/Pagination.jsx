import React from 'react';
import { ChevronLeft, ChevronRight } from 'lucide-react';

/**
 * Props:
 *   currentPage  number — 1-based current page
 *   totalItems   number — total number of items (before slicing)
 *   pageSize     number — items per page (default 10)
 *   onPageChange fn(newPage) — called when page changes
 */
const Pagination = ({ currentPage, totalItems, pageSize = 10, onPageChange }) => {
  const totalPages = Math.ceil(totalItems / pageSize);
  if (totalPages <= 1) return null;

  const pages = [];
  const delta = 2;
  for (let i = 1; i <= totalPages; i++) {
    if (i === 1 || i === totalPages ||
        (i >= currentPage - delta && i <= currentPage + delta)) {
      pages.push(i);
    }
  }

  // Insert ellipsis gaps
  const withGaps = [];
  let prev = 0;
  for (const p of pages) {
    if (p - prev > 1) withGaps.push('...');
    withGaps.push(p);
    prev = p;
  }

  return (
    <div className="flex items-center justify-between px-2 py-4 mt-2">
      <p className="text-xs text-slate-500 font-medium">
        Showing{' '}
        <span className="text-slate-300 font-bold">
          {Math.min((currentPage - 1) * pageSize + 1, totalItems)}–
          {Math.min(currentPage * pageSize, totalItems)}
        </span>{' '}
        of <span className="text-slate-300 font-bold">{totalItems}</span>
      </p>

      <div className="flex items-center gap-1">
        <button
          onClick={() => onPageChange(currentPage - 1)}
          disabled={currentPage === 1}
          className="p-1.5 rounded-lg text-slate-400 hover:text-white hover:bg-slate-800 transition-all disabled:opacity-30 disabled:cursor-not-allowed"
        >
          <ChevronLeft size={16} />
        </button>

        {withGaps.map((p, i) =>
          p === '...' ? (
            <span key={`gap-${i}`} className="px-2 text-slate-600 text-sm">…</span>
          ) : (
            <button
              key={p}
              onClick={() => onPageChange(p)}
              className={`min-w-[32px] h-8 rounded-lg text-sm font-bold transition-all
                ${p === currentPage
                  ? 'bg-gradient-to-r from-cyan-500 to-blue-600 text-white shadow-lg'
                  : 'text-slate-400 hover:text-white hover:bg-slate-800'
                }`}
            >
              {p}
            </button>
          )
        )}

        <button
          onClick={() => onPageChange(currentPage + 1)}
          disabled={currentPage === totalPages}
          className="p-1.5 rounded-lg text-slate-400 hover:text-white hover:bg-slate-800 transition-all disabled:opacity-30 disabled:cursor-not-allowed"
        >
          <ChevronRight size={16} />
        </button>
      </div>
    </div>
  );
};

export default Pagination;
