import React, { useState, useEffect, useRef } from 'react';
import { jsPDF } from 'jspdf';
import autoTable from 'jspdf-autotable';
import * as XLSX from 'xlsx';
import {
  Download, ChevronDown, FileText, FileSpreadsheet, RefreshCw
} from 'lucide-react';
import api from '../../utils/axiosConfig';
import useCurrentUser from '../../utils/useCurrentUser';

const MONTHS = [
  'January','February','March','April','May','June',
  'July','August','September','October','November','December'
];

const MonthlyReport = () => {
  const { user } = useCurrentUser();
  const now = new Date();

  const [month, setMonth]         = useState(now.getMonth() + 1);
  const [year, setYear]           = useState(now.getFullYear());
  const [payOffice, setPayOffice] = useState('ALL');
  const [payOffices, setPayOffices] = useState([]);
  const [rows, setRows]           = useState([]);
  const [loading, setLoading]     = useState(false);
  const [status, setStatus]       = useState({ error: '', info: '' });
  const [showFmt, setShowFmt]     = useState(false);
  const fmtRef = useRef(null);

  // Close format dropdown on outside click
  useEffect(() => {
    const h = (e) => {
      if (fmtRef.current && !fmtRef.current.contains(e.target)) setShowFmt(false);
    };
    document.addEventListener('mousedown', h);
    return () => document.removeEventListener('mousedown', h);
  }, []);

  // Load available pay offices when month/year changes
  useEffect(() => {
    api.get('/api/public/labour-payment/report/pay-offices', { params: { month, year } })
      .then(r => setPayOffices(r.data || []))
      .catch(() => setPayOffices([]));
  }, [month, year]);

  const fetchReport = async () => {
    setLoading(true);
    setStatus({ error: '', info: '' });
    setRows([]);
    try {
      const res = await api.get('/api/public/labour-payment/report',
        { params: { month, year, payOffice } });
      const data = res.data || [];
      setRows(data);
      if (data.length === 0) {
        setStatus({
          error: '',
          info: `No processed bonus data for ${MONTHS[month - 1]} ${year}. ` +
                `Calculate the monthly bonus first in Labour Payment.`
        });
      }
    } catch {
      setStatus({ error: 'Failed to load report data.', info: '' });
    } finally {
      setLoading(false);
    }
  };

  // ── Helpers ─────────────────────────────────────────────────────────────
  const reportTitle = () =>
    `${MONTHS[month - 1]} ${year} Target Bonus Payments` +
    `(Labour / Non Labour) - ${payOffice === 'ALL' ? 'ALL' : payOffice}`;

  const printedDate = () =>
    new Date().toLocaleDateString('en-GB');

  const generatedBy = () =>
    user?.userId || user?.username || '';

  const total = rows.reduce((s, r) => s + Number(r.amount || 0), 0);

  // Load logo as data URL for PDF embedding
  const loadLogo = () =>
    new Promise((resolve) => {
      const img = new Image();
      img.crossOrigin = 'anonymous';
      img.onload = () => {
        const c = document.createElement('canvas');
        c.width = img.width; c.height = img.height;
        c.getContext('2d').drawImage(img, 0, 0);
        resolve(c.toDataURL('image/png'));
      };
      img.onerror = () => resolve(null);
      img.src = '/SLPA-Logo.png';
    });

  // ── PDF ─────────────────────────────────────────────────────────────────
  const generatePDF = async () => {
    if (!rows.length) {
      setStatus({ error: 'No data to export. Load the report first.', info: '' });
      return;
    }
    const doc  = new jsPDF({ orientation: 'portrait', unit: 'mm', format: 'a4' });
    const pw   = doc.internal.pageSize.getWidth();
    const ph   = doc.internal.pageSize.getHeight();
    const mL   = 14;
    const mR   = pw - 14;

    // ── Header ────────────────────────────────────────────────────────────
    const logo = await loadLogo();
    if (logo) doc.addImage(logo, 'PNG', mL, 8, 18, 18);

    doc.setFont('helvetica', 'bold');
    doc.setFontSize(10);
    doc.setTextColor(0, 0, 0);
    doc.text('Target Bonus', mL + 21, 15);
    doc.text('System',       mL + 21, 21);
    doc.text('Sri Lanka Ports Authority', mR, 17, { align: 'right' });

    // Topic line above the header rule
    doc.setFont('helvetica', 'bold');
    doc.setFontSize(10);
    doc.text('Target Bonus Conventional Cargo', pw / 2, 28, { align: 'center' });

    // Blue rule below header
    doc.setDrawColor(55, 55, 200);
    doc.setLineWidth(0.5);
    doc.line(mL, 34, mR, 34);

    // Report title
    doc.setFont('helvetica', 'bold');
    doc.setFontSize(10);
    doc.text(reportTitle(), mL, 41);

    // ── Table ─────────────────────────────────────────────────────────────
    // Consistent border config used for BOTH head and body so lines match exactly
    const borderCfg = { lineColor: [120, 120, 120], lineWidth: 0.2 };

    autoTable(doc, {
      startY: 46,
      head: [['#', 'COMPUTER NO', 'SERVICENO', 'AMOUNT', 'NAME', 'PAY OFFICE']],
      body: [
        ...rows.map((r, i) => [
          String(i + 1),
          String(r.empNo),
          r.serviceNo || '',
          Number(r.amount).toFixed(2),
          r.name || '',
          r.payOffice || '',
        ]),
        // Total row
        ['', '', '', total.toFixed(2), 'TOTAL', ''],
      ],

      // ── Apply same border to ALL cells (fixes mismatching borders) ──────
      styles: {
        ...borderCfg,
        fontSize: 8.5,
        cellPadding: 2,
        textColor: [0, 0, 0],
        font: 'helvetica',
        fontStyle: 'normal',
        halign: 'left',
      },
      headStyles: {
        ...borderCfg,               // same lineColor + lineWidth as body
        fillColor: [255, 255, 255],
        textColor: [0, 0, 0],
        fontStyle: 'bold',
        fontSize: 8.5,
        cellPadding: 2,
      },
      alternateRowStyles: {
        fillColor: [248, 248, 248],
      },
      columnStyles: {
        0: { cellWidth: 8,  halign: 'left' },   // #
        1: { cellWidth: 20, halign: 'left' },   // COMPUTER NO
        2: { cellWidth: 32, halign: 'left' },   // SERVICENO
        3: { cellWidth: 24, halign: 'right' },  // AMOUNT
        4: { cellWidth: 0,  halign: 'left' },   // NAME — fill remaining width
        5: { cellWidth: 22, halign: 'left' },   // PAY OFFICE
      },

      // Style total row (last data row)
      didParseCell: (d) => {
        if (d.row.index === rows.length) {
          d.cell.styles.fontStyle = 'bold';
          d.cell.styles.fillColor = [255, 255, 255];
        }
      },

      // Footer on every page
      didDrawPage: () => {
        doc.setDrawColor(55, 55, 200);
        doc.setLineWidth(0.5);
        doc.line(mL, ph - 18, mR, ph - 18);

        doc.setFont('helvetica', 'normal');
        doc.setFontSize(8.5);
        doc.setTextColor(0, 0, 0);
        doc.text(`Printed Date: ${printedDate()}`, mL, ph - 11);
        doc.text(`Generated By: ${generatedBy()}`, mR, ph - 11, { align: 'right' });
      },

      margin: { top: 46, bottom: 25, left: mL, right: 14 },
      tableWidth: 'auto',
    });

    // Page numbers — total page count is only known once autoTable has
    // finished paginating, so stamp "Page X of Y" on every page afterward.
    const totalPages = doc.internal.getNumberOfPages();
    for (let i = 1; i <= totalPages; i++) {
      doc.setPage(i);
      doc.setFont('helvetica', 'normal');
      doc.setFontSize(8.5);
      doc.setTextColor(0, 0, 0);
      doc.text(`Page ${i} of ${totalPages}`, pw / 2, ph - 11, { align: 'center' });
    }

    const fname =
      `Labour and Non-Labour_Report_${MONTHS[month - 1]}_${year}` +
      `${payOffice !== 'ALL' ? '_' + payOffice : ''}.pdf`;
    doc.save(fname);
  };

  // ── Excel ────────────────────────────────────────────────────────────────
  const generateExcel = () => {
    if (!rows.length) {
      setStatus({ error: 'No data to export. Load the report first.', info: '' });
      return;
    }
    const wb = XLSX.utils.book_new();
    const data = [
      ['Sri Lanka Ports Authority', '', '', '', `Printed Date: ${printedDate()}`],
      [reportTitle()],
      [],
      ['#', 'COMPUTER NO', 'SERVICENO', 'AMOUNT', 'NAME', 'PAY OFFICE'],
      ...rows.map((r, i) => [i + 1, r.empNo, r.serviceNo || '', Number(r.amount).toFixed(2), r.name || '', r.payOffice || '']),
      ['', '', '', total.toFixed(2), 'TOTAL', ''],
      [],
      ['', '', '', '', `Generated By: ${generatedBy()}`],
    ];
    const ws = XLSX.utils.aoa_to_sheet(data);
    ws['!cols'] = [{ wch: 6 }, { wch: 12 }, { wch: 18 }, { wch: 14 }, { wch: 30 }, { wch: 14 }];
    ws['!merges'] = [{ s: { r: 1, c: 0 }, e: { r: 1, c: 5 } }];
    XLSX.utils.book_append_sheet(wb, ws, 'Monthly Report');
    const fname =
      `Monthly_Report_${MONTHS[month - 1]}_${year}` +
      `${payOffice !== 'ALL' ? '_' + payOffice : ''}.xlsx`;
    XLSX.writeFile(wb, fname);
  };

  // ── Render ───────────────────────────────────────────────────────────────
  return (
    <div className="min-h-screen bg-[#020617] text-slate-300">
      <div className="max-w-6xl mx-auto px-4 py-12">

        {/* Page title + Generate button */}
        <div className="flex flex-wrap items-end justify-between gap-6 mb-8">
          <div>
            <h1 className="text-4xl font-black uppercase italic tracking-tighter text-white">
              Monthly{' '}
              <span className="text-transparent bg-clip-text bg-gradient-to-r from-cyan-400 to-purple-500">
                Report
              </span>
            </h1>
            <p className="text-slate-500 mt-1">
              Labour &amp; Non-Labour Target Bonus Payment report.
            </p>
          </div>

          {rows.length > 0 && (
            <div className="relative" ref={fmtRef}>
              <button
                onClick={() => setShowFmt(v => !v)}
                className="flex items-center gap-2 bg-gradient-to-r from-cyan-500 to-blue-600 px-6 py-2.5 rounded-full font-semibold text-white text-sm shadow-lg hover:-translate-y-0.5 transition-all active:scale-95"
              >
                <Download size={18} />
                Generate Report
                <ChevronDown
                  size={15}
                  className={`transition-transform duration-200 ${showFmt ? 'rotate-180' : ''}`}
                />
              </button>

              {showFmt && (
                <div className="absolute right-0 top-full mt-2 bg-[#0f172a] border border-slate-700 rounded-xl shadow-2xl overflow-hidden z-50 min-w-[195px]">
                  <button
                    onClick={() => { generatePDF(); setShowFmt(false); }}
                    className="w-full px-4 py-3 text-left text-sm text-slate-300 hover:bg-slate-800 flex items-center gap-3 transition-colors"
                  >
                    <FileText size={16} className="text-red-400" />
                    Download as PDF
                  </button>
                  <div className="border-t border-slate-800" />
                  <button
                    onClick={() => { generateExcel(); setShowFmt(false); }}
                    className="w-full px-4 py-3 text-left text-sm text-slate-300 hover:bg-slate-800 flex items-center gap-3 transition-colors"
                  >
                    <FileSpreadsheet size={16} className="text-green-400" />
                    Download as Excel
                  </button>
                </div>
              )}
            </div>
          )}
        </div>

        {/* Filters */}
        <div className="bg-[#0f172a] border border-slate-800 rounded-3xl p-8 mb-8 shadow-2xl">
          <p className="text-[10px] font-black uppercase tracking-widest text-slate-500 mb-5">
            Filter Report
          </p>
          <div className="grid grid-cols-1 md:grid-cols-4 gap-5">
            <div>
              <label className="text-[10px] uppercase font-black tracking-widest text-slate-500 block mb-2">
                Month
              </label>
              <select
                value={month}
                onChange={e => { setMonth(Number(e.target.value)); setRows([]); }}
                className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white"
              >
                {MONTHS.map((m, i) => (
                  <option key={m} value={i + 1}>{m}</option>
                ))}
              </select>
            </div>

            <div>
              <label className="text-[10px] uppercase font-black tracking-widest text-slate-500 block mb-2">
                Year
              </label>
              <select
                value={year}
                onChange={e => { setYear(Number(e.target.value)); setRows([]); }}
                className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white"
              >
                {Array.from({ length: 6 }, (_, i) => new Date().getFullYear() - 2 + i).map(y => (
                  <option key={y} value={y}>{y}</option>
                ))}
              </select>
            </div>

            <div>
              <label className="text-[10px] uppercase font-black tracking-widest text-slate-500 block mb-2">
                Pay Office
              </label>
              <select
                value={payOffice}
                onChange={e => { setPayOffice(e.target.value); setRows([]); }}
                className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white"
              >
                <option value="ALL">All Offices</option>
                {payOffices.map(po => (
                  <option key={po} value={po}>{po}</option>
                ))}
              </select>
            </div>

            <div className="flex items-end">
              <button
                onClick={fetchReport}
                disabled={loading}
                className="w-full bg-gradient-to-r from-cyan-500 to-blue-600 px-6 py-3 rounded-xl font-bold text-white text-sm shadow-lg hover:-translate-y-0.5 transition-all active:scale-95 disabled:opacity-50 flex items-center justify-center gap-2"
              >
                <RefreshCw size={18} className={loading ? 'animate-spin' : ''} />
                {loading ? 'Loading…' : 'Load Report'}
              </button>
            </div>
          </div>
        </div>

        {/* Status */}
        {status.error && (
          <div className="mb-6 p-4 bg-red-500/10 border border-red-500/30 text-red-400 rounded-xl text-sm font-semibold">
            {status.error}
          </div>
        )}
        {status.info && (
          <div className="mb-6 p-4 bg-amber-500/10 border border-amber-500/30 text-amber-400 rounded-xl text-sm font-semibold">
            {status.info}
          </div>
        )}

        {/* Records table — no preview header/footer, just the data */}
        {rows.length > 0 && (
          <div className="bg-[#0f172a] border border-slate-800 rounded-3xl overflow-hidden shadow-2xl">

            {/* Table meta line */}
            <div className="px-6 py-4 border-b border-slate-800 flex items-center justify-between">
              <p className="text-sm font-bold text-white">{reportTitle()}</p>
              <span className="text-xs text-slate-500 font-medium">
                {rows.length} employee{rows.length !== 1 ? 's' : ''}
              </span>
            </div>

            <div className="overflow-x-auto">
              <table className="w-full text-left">
                <thead className="bg-slate-800/40 border-b border-slate-700">
                  <tr>
                    {['#', 'COMPUTER NO', 'SERVICE NO', 'AMOUNT', 'NAME', 'PAY OFFICE'].map(h => (
                      <th
                        key={h}
                        className="px-6 py-3 text-[10px] font-black uppercase tracking-widest text-cyan-400"
                      >
                        {h}
                      </th>
                    ))}
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-800">
                  {rows.map((r, i) => (
                    <tr key={r.empNo} className="hover:bg-white/5 transition-colors">
                      <td className="px-6 py-3 text-slate-500 text-sm">{i + 1}</td>
                      <td className="px-6 py-3 font-mono text-white text-sm">{r.empNo}</td>
                      <td className="px-6 py-3 text-slate-300 text-sm">{r.serviceNo || '—'}</td>
                      <td className="px-6 py-3 text-right font-bold text-cyan-400 text-sm tabular-nums">
                        {Number(r.amount).toFixed(2)}
                      </td>
                      <td className="px-6 py-3 text-slate-200 text-sm font-medium">{r.name}</td>
                      <td className="px-6 py-3 text-slate-300 text-sm">{r.payOffice || '—'}</td>
                    </tr>
                  ))}
                </tbody>
                <tfoot>
                  <tr className="border-t-2 border-slate-600 bg-slate-800/50">
                    <td className="px-6 py-3 text-slate-400 text-sm font-bold" colSpan={3}>
                      TOTAL
                    </td>
                    <td className="px-6 py-3 text-right font-black text-white text-sm tabular-nums">
                      {total.toFixed(2)}
                    </td>
                    <td colSpan={2} />
                  </tr>
                </tfoot>
              </table>
            </div>
          </div>
        )}

      </div>
    </div>
  );
};

export default MonthlyReport;
