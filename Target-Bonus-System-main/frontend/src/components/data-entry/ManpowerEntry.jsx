import React, { useEffect, useMemo, useRef, useState } from 'react';
import { toast } from 'react-toastify';
import api from '../../utils/axiosConfig';
import useCurrentUser from '../../utils/useCurrentUser';
import { Plus, Trash2, Edit2, X, Search, Lock } from 'lucide-react';
import ConfirmModal from '../layout/ConfirmModal';
import Pagination from '../layout/Pagination';
import ExportBar from '../layout/ExportBar';
import InquireBox from '../layout/InquireBox';
import { exportTablePDF, exportTableExcel } from '../../utils/exportUtils';
import { LABEL_CLASS, FIELD_ERROR_CLASS, PageKicker } from '../../utils/formStyles';

const PAGE_SIZE = 10;

const todayStr = () => new Date().toISOString().split('T')[0];
const todayMonth = () => new Date().getMonth() + 1;
const todayYear = () => new Date().getFullYear();
const MONTH_NAMES = [
  'January', 'February', 'March', 'April', 'May', 'June',
  'July', 'August', 'September', 'October', 'November', 'December',
];
const YEAR_OPTIONS = Array.from({ length: 6 }, (_, i) => new Date().getFullYear() - 2 + i);

// 'D' = Day, 'N' = Night, 'DN' = combined Day & Night shift.
const shiftLabel = (s) => (s === 'D' ? 'Day' : s === 'N' ? 'Night' : 'Day & Night');
const shiftBadgeClass = (s) =>
  s === 'D' ? 'bg-blue-500/20 text-blue-400'
    : s === 'N' ? 'bg-purple-500/20 text-purple-400'
      : 'bg-teal-500/20 text-teal-400';

const ManpowerEntry = () => {
  useCurrentUser();
  const [activeTab, setActiveTab] = useState('labor');

  return (
    <div className="min-h-screen bg-[#020617] text-slate-300">
      <div className="max-w-7xl mx-auto px-4 py-12">
        <header className="mb-10">
          <PageKicker />
          <h1 className="text-4xl font-black uppercase italic text-white tracking-tighter">
            Manpower <span className="text-transparent bg-clip-text bg-gradient-to-r from-cyan-400 to-purple-500">Entry</span>
          </h1>
          <p className="text-slate-500">Assign labour and non-labour manpower to vessel shifts.</p>
        </header>

        {/* Sliding pill tab toggle — matches the hand-drawn sketch */}
        <div className="flex items-center justify-center mb-10">
          <div className="relative inline-flex bg-slate-800/80 rounded-full p-1
                          border border-slate-700/60 shadow-inner">

            {/* Sliding highlight thumb */}
            <div
              className="absolute top-1 bottom-1 rounded-full
                         bg-gradient-to-r from-cyan-500 to-blue-600
                         shadow-lg shadow-cyan-500/40
                         transition-all duration-300 ease-in-out"
              style={{
                left:  activeTab === 'labor' ? '4px' : '50%',
                right: activeTab === 'labor' ? '50%' : '4px',
              }}
            />

            {/* Labor side */}
            <button
              onClick={() => setActiveTab('labor')}
              className={`relative z-10 px-8 py-2.5 rounded-full font-bold text-sm
                          tracking-wide transition-colors duration-200 select-none
                          ${activeTab === 'labor' ? 'text-white' : 'text-slate-400 hover:text-slate-200'}`}
            >
              Labor
            </button>

            {/* Non-Labor side */}
            <button
              onClick={() => setActiveTab('non-labor')}
              className={`relative z-10 px-8 py-2.5 rounded-full font-bold text-sm
                          tracking-wide transition-colors duration-200 select-none
                          ${activeTab === 'non-labor' ? 'text-white' : 'text-slate-400 hover:text-slate-200'}`}
            >
              Non-Labor
            </button>

          </div>
        </div>

        {activeTab === 'labor' ? <LaborTab /> : <NonLaborTab />}
      </div>
    </div>
  );
};

const getHeaderDefaults = () => ({
  vesselNo: '',
  workDate: todayStr(),
  shift: 'D',
});

const entryEmptyForm = {
  firstSlab: '',
  secondSlab: '',
};

const NonLaborTab = () => {
  const { user } = useCurrentUser();
  // `header` (vesselNo/workDate/shift) is shared across a whole batch of
  // employees and persists across saves — see headerLocked below.
  const [header, setHeader] = useState(getHeaderDefaults);
  const [headerLocked, setHeaderLocked] = useState(false);
  const [entryForm, setEntryForm] = useState(entryEmptyForm);
  const [selectedEmployee, setSelectedEmployee] = useState(null);
  const [searchQuery, setSearchQuery] = useState('');
  const [searchResults, setSearchResults] = useState([]);
  const [showResults, setShowResults] = useState(false);
  const debounceRef = useRef(null);

  const [shiftError, setShiftError] = useState('');

  const [editingId, setEditingId] = useState(null);
  // Snapshot of the batch header, taken when an edit starts so Cancel/Save
  // can restore it (editing temporarily unlocks + overwrites the header).
  const preEditHeaderRef = useRef(null);
  const preEditLockedRef = useRef(false);

  const [rangeFrom, setRangeFrom] = useState('');
  const [rangeTo, setRangeTo] = useState('');
  const [searchTerm, setSearchTerm] = useState('');
  const [entries, setEntries] = useState([]);
  const [loading, setLoading] = useState(false);
  const [currentPage, setCurrentPage] = useState(1);

  const [confirmModal, setConfirmModal] = useState({
    open: false, title: '', message: '', onConfirm: null,
    variant: 'danger', icon: 'delete', confirmText: 'Delete', cancelText: 'Cancel'
  });

  const openConfirm = ({ title, message, variant = 'danger', icon = 'delete',
                         confirmText = 'Delete', onConfirm }) => {
    setConfirmModal({ open: true, title, message, variant, icon, confirmText, cancelText: 'Cancel', onConfirm });
  };
  const closeConfirm = () => setConfirmModal((m) => ({ ...m, open: false }));

  useEffect(() => {
    if (debounceRef.current) clearTimeout(debounceRef.current);
    if (searchQuery.trim().length < 2) {
      setSearchResults([]);
      return;
    }
    debounceRef.current = setTimeout(() => {
      searchEmployees(searchQuery.trim());
    }, 300);
    return () => clearTimeout(debounceRef.current);
  }, [searchQuery]);

  useEffect(() => {
    if (rangeFrom && rangeTo) {
      fetchRangeEntries();
    } else {
      setEntries([]);
    }
    setCurrentPage(1);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [rangeFrom, rangeTo]);

  useEffect(() => {
    setCurrentPage(1);
  }, [searchTerm]);

  const searchEmployees = async (q) => {
    try {
      const res = await api.get('/api/public/data-entry/employee-search', { params: { q } });
      setSearchResults(res.data || []);
      setShowResults(true);
    } catch (err) {
      toast.error('Employee search failed.');
    }
  };

  const handleSelectEmployee = (emp) => {
    setSelectedEmployee(emp);
    setSearchQuery('');
    setSearchResults([]);
    setShowResults(false);
  };

  const clearSelectedEmployee = () => {
    setSelectedEmployee(null);
  };

  const handleHeaderChange = (field, value) => {
    setHeader((prev) => ({ ...prev, [field]: value }));
  };

  const handleEntryChange = (field, value) => {
    setEntryForm((prev) => ({ ...prev, [field]: value }));
  };

  // Clears only the per-employee fields — the batch header (vessel/date/
  // shift) is left untouched so the next employee can be added immediately.
  const resetEmployeeSection = () => {
    setEntryForm(entryEmptyForm);
    setSelectedEmployee(null);
    setSearchQuery('');
    setSearchResults([]);
    setShiftError('');
  };

  // "Reset Header" — starts a fresh batch: clears + unlocks the header and
  // clears the employee section too.
  const resetHeader = () => {
    setHeader(getHeaderDefaults());
    setHeaderLocked(false);
    resetEmployeeSection();
  };

  const restoreBatchHeader = () => {
    if (preEditHeaderRef.current) {
      setHeader(preEditHeaderRef.current);
      setHeaderLocked(preEditLockedRef.current);
    }
    preEditHeaderRef.current = null;
  };

  const fetchRangeEntries = async () => {
    setLoading(true);
    try {
      const res = await api.get('/api/public/data-entry/non-labour-entries-range', {
        params: { from: rangeFrom, to: rangeTo },
      });
      setEntries(res.data || []);
      setCurrentPage(1);
    } catch (err) {
      toast.error('Could not load non-labour entries for this date range. The backend may not be running.');
    } finally {
      setLoading(false);
    }
  };

  const handleEdit = (entry) => {
    // Remember the current batch header so Cancel/Save-while-editing can
    // restore it — editing this row temporarily unlocks + overwrites it.
    preEditHeaderRef.current = header;
    preEditLockedRef.current = headerLocked;

    setEditingId(entry.id);
    setHeaderLocked(false);
    setHeader({
      vesselNo: entry.vesselNo || '',
      workDate: entry.workDate,
      shift: entry.shift || 'D',
    });
    setEntryForm({
      firstSlab: entry.firstSlab != null ? String(entry.firstSlab) : '',
      secondSlab: entry.secondSlab != null ? String(entry.secondSlab) : '',
    });
    setSelectedEmployee({ empNo: entry.empNo, name: entry.empName });
    setSearchQuery('');
    setSearchResults([]);
    setShiftError('');
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handleCancelEdit = () => {
    setEditingId(null);
    restoreBatchHeader();
    resetEmployeeSection();
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setShiftError('');

    if (!header.workDate || !header.shift) {
      toast.error('Work Date and Shift are required in the Header.');
      return;
    }
    if (!selectedEmployee) {
      toast.error('Please select an employee.');
      return;
    }
    if (entryForm.firstSlab === '' || entryForm.secondSlab === '') {
      toast.error('First Slab and Second Slab are required.');
      return;
    }

    const payload = {
      empNo: selectedEmployee.empNo,
      workDate: header.workDate,
      shift: header.shift,
      vesselNo: header.vesselNo || null,
      firstSlab: parseFloat(entryForm.firstSlab),
      secondSlab: parseFloat(entryForm.secondSlab),
    };

    try {
      if (editingId) {
        await api.put(`/api/non-labour-entries/${editingId}`, payload);
        toast.success('Non-Labour entry updated!');
        setEditingId(null);
        restoreBatchHeader();
      } else {
        await api.post('/api/non-labour-entries', payload);
        toast.success('Non-Labour entry added successfully!');
        setHeaderLocked(true);
      }
      resetEmployeeSection();
      if (rangeFrom && rangeTo) fetchRangeEntries();
    } catch (err) {
      const message = err.response?.data?.error || 'Failed to save non-labour entry.';
      // Shift D/N/DN conflicts are a field-level problem — surface them next
      // to the Shift dropdown instead of (or in addition to) the toast.
      if (/day & night|day\/night/i.test(message)) {
        setShiftError(message);
      } else {
        toast.error(message);
      }
    }
  };

  const handleDelete = (id) => {
    openConfirm({
      title: 'Delete Non-Labour Entry',
      message: 'This entry will be permanently removed. This action cannot be undone.',
      icon: 'delete',
      variant: 'danger',
      confirmText: 'Delete',
      onConfirm: async () => {
        closeConfirm();
        try {
          await api.delete(`/api/non-labour-entries/${id}`);
          toast.success('Non-Labour entry deleted.');
          if (rangeFrom && rangeTo) fetchRangeEntries();
        } catch (err) {
          toast.error(err.response?.data?.error || 'Failed to delete non-labour entry.');
        }
      },
    });
  };

  // Client-side only — never sent to the export request.
  const filteredEntries = (searchTerm.trim()
    ? entries.filter((e) => String(e.empNo || '').includes(searchTerm.trim()))
    : entries
  ).slice().sort((a, b) => (a.workDate || '').localeCompare(b.workDate || ''));

  const pagedEntries = filteredEntries.slice((currentPage - 1) * PAGE_SIZE, currentPage * PAGE_SIZE);

  const headerInputClass = headerLocked
    ? 'w-full bg-slate-900/50 border border-slate-700 rounded-xl px-4 py-3 text-slate-400 cursor-not-allowed outline-none font-bold'
    : 'w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 text-white focus:border-cyan-500 outline-none font-bold';

  return (
    <div>
      {/* Form */}
      <div className="bg-[#0f172a] p-8 rounded-3xl border border-slate-800 shadow-2xl mb-10">
        <h2 className="text-cyan-400 font-bold mb-6 flex items-center gap-2 uppercase tracking-widest text-sm">
          {editingId ? <Edit2 size={20} /> : <Plus size={20} />} {editingId ? 'Edit Non-Labour Entry' : 'Add Non-Labour Entry'}
        </h2>
        <form onSubmit={handleSubmit} className="space-y-6">

          {/* Section 1 — Header: shared vessel/date/shift for this batch */}
          <div className="border border-slate-800 rounded-2xl p-6 space-y-6">
            <h3 className="text-xs text-cyan-400 font-black mb-2 flex items-center gap-2 uppercase tracking-widest">
              {headerLocked && <Lock size={13} />} Header
            </h3>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label className={LABEL_CLASS}>
                  Vessel No.
                </label>
                <input
                  type="text"
                  value={header.vesselNo || ''}
                  onChange={(e) => handleHeaderChange('vesselNo', e.target.value)}
                  disabled={headerLocked}
                  placeholder="e.g. 25-4419"
                  maxLength={20}
                  className={headerInputClass}
                />
              </div>

              <div>
                <label className={LABEL_CLASS}>Work Date * (MM/DD/YYYY)</label>
                <input
                  type="date" value={header.workDate}
                  onChange={(e) => handleHeaderChange('workDate', e.target.value)}
                  disabled={headerLocked}
                  max={new Date().toISOString().split('T')[0]}
                  style={{ colorScheme: 'dark' }}
                  className={headerInputClass}
                />
              </div>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label className={LABEL_CLASS}>Shift *</label>
                <select
                  value={header.shift}
                  onChange={(e) => { handleHeaderChange('shift', e.target.value); setShiftError(''); }}
                  disabled={headerLocked}
                  className={headerInputClass}
                >
                  <option value="D">Day</option>
                  <option value="N">Night</option>
                  <option value="DN">Day & Night</option>
                </select>
                {shiftError && (
                  <p className={FIELD_ERROR_CLASS}>{shiftError}</p>
                )}
              </div>
            </div>
          </div>

          {/* Section 2 — Employee Details: one row per employee, header stays fixed */}
          <div className="border border-slate-800 rounded-2xl p-6 space-y-6">
            <h3 className="text-xs text-cyan-400 font-black mb-2 uppercase tracking-widest">
              Employee Details
            </h3>

            <div className="relative">
              <label className={LABEL_CLASS}>Computer No. *</label>
              {selectedEmployee ? (
                <div className="flex items-center gap-3 bg-[#020617] border border-cyan-500/40 rounded-xl px-4 py-3">
                  <span className="text-cyan-400 font-black text-sm">{selectedEmployee.empNo}</span>
                  <span className="text-white font-semibold text-sm">{selectedEmployee.name}</span>
                  {selectedEmployee.designation && (
                    <span className="text-slate-500 text-xs">({selectedEmployee.designation})</span>
                  )}
                  <button
                    type="button"
                    onClick={clearSelectedEmployee}
                    className="ml-auto p-1 text-slate-400 hover:text-white transition-all"
                    title="Clear selection"
                  >
                    <X size={16} />
                  </button>
                </div>
              ) : (
                <div className="relative">
                  <div className="relative">
                    <Search size={16} className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-500" />
                    <input
                      type="text"
                      value={searchQuery}
                      onChange={(e) => setSearchQuery(e.target.value)}
                      onFocus={() => searchResults.length > 0 && setShowResults(true)}
                      placeholder="Type computer number or name (min. 2 characters)..."
                      className="w-full bg-[#020617] border border-slate-700 rounded-xl pl-11 pr-4 py-3 focus:border-cyan-500 outline-none text-white"
                    />
                  </div>
                  {showResults && searchResults.length > 0 && (
                    <div className="absolute z-20 mt-1 w-full max-h-64 overflow-y-auto bg-[#0f172a] border border-slate-700 rounded-xl shadow-2xl">
                      {searchResults.map((emp) => (
                        <button
                          type="button"
                          key={emp.empNo}
                          onClick={() => handleSelectEmployee(emp)}
                          className="w-full text-left px-4 py-3 hover:bg-slate-800 transition-all border-b border-slate-800 last:border-b-0 flex items-center gap-3"
                        >
                          <span className="text-cyan-400 font-black text-sm">[{emp.empNo}]</span>
                          <span className="text-white font-semibold text-sm">{emp.name}</span>
                          {emp.designation && <span className="text-slate-500 text-xs ml-auto">{emp.designation}</span>}
                        </button>
                      ))}
                    </div>
                  )}
                </div>
              )}
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label className={LABEL_CLASS}>First Slab *</label>
                <input
                  type="number" step="0.01" value={entryForm.firstSlab}
                  onChange={(e) => handleEntryChange('firstSlab', e.target.value)}
                  onWheel={(e) => e.target.blur()}
                  placeholder="e.g. 24.00"
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white"
                />
              </div>
              <div>
                <label className={LABEL_CLASS}>Second Slab *</label>
                <input
                  type="number" step="0.01" value={entryForm.secondSlab}
                  onChange={(e) => handleEntryChange('secondSlab', e.target.value)}
                  onWheel={(e) => e.target.blur()}
                  placeholder="e.g. 409.50"
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white"
                />
              </div>
            </div>
          </div>

          <div className="flex justify-start gap-4 pt-2">
            <button
              type="submit"
              className="w-fit bg-gradient-to-r from-cyan-500 to-blue-600 px-8 py-2.5 rounded-full font-semibold text-white text-sm tracking-wide shadow-lg shadow-cyan-500/30 hover:shadow-cyan-500/50 hover:-translate-y-0.5 transition-all active:scale-95"
            >
              {editingId ? 'Update Entry' : 'Add Entry'}
            </button>
            <button
              type="button"
              onClick={resetHeader}
              className="w-fit border border-slate-600 text-slate-300 px-8 py-2.5 rounded-full font-semibold text-sm tracking-wide hover:bg-slate-800 hover:text-white transition-all active:scale-95"
            >
              Reset Header
            </button>
            {editingId && (
              <button
                type="button"
                onClick={handleCancelEdit}
                className="w-fit border border-slate-600 text-slate-300 px-8 py-2.5 rounded-full font-semibold text-sm tracking-wide hover:bg-slate-800 hover:text-white transition-all active:scale-95"
              >
                Cancel Edit
              </button>
            )}
          </div>
        </form>
      </div>

      {/* Inquire: date range + search + export — drives the records table below */}
      <InquireBox>
        <ExportBar
          layout="grid"
          label="Export Non-Labour Records"
          from={rangeFrom}
          to={rangeTo}
          onFromChange={setRangeFrom}
          onToChange={setRangeTo}
          search={searchTerm}
          onSearchChange={setSearchTerm}
          searchPlaceholder="Search by computer no..."
          onExport={async (format, from, to) => {
            try {
              const params = {};
              if (from) params.from = from;
              if (to) params.to = to;
              const res = await api.get('/api/public/export/non-labour-entries', { params });
              const columns = [
                'Computer No', 'Emp Name', 'Vessel No', 'Work Date', 'Shift',
                'First Slab', 'Second Slab', 'Entry Date',
              ];
              const rows = res.data.map((e) => [
                String(e.empNo), e.empName || '', e.vesselNo || '—',
                e.workDate, e.shift || '',
                e.firstSlab, e.secondSlab, e.enteredDate || '',
              ]);
              const subtitle = from || to
                ? `Entry Date: From ${from || 'start'} To ${to || 'now'}`
                : 'All Non-Labour Records';
              const opts = {
                title: 'Non-Labour Manpower Records',
                subtitle, columns, rows,
                filename: `NonLabour_Records_${from || 'all'}`,
                generatedBy: user?.userId || user?.username || '',
              };
              if (format === 'pdf') await exportTablePDF(opts);
              else exportTableExcel(opts);
            } catch (e) { console.error(e); }
          }}
        />
      </InquireBox>

      {/* Entries table */}
      <div className="bg-[#0f172a] rounded-[2.5rem] border border-slate-800 overflow-hidden shadow-2xl">
        <div className="p-8 border-b border-slate-800 bg-slate-800/30">
          <h2 className="text-xl font-black text-white uppercase italic tracking-tighter">
            Non-Labour Entries
          </h2>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full text-left">
            <thead className="bg-slate-800/50 text-cyan-400 text-[10px] font-black uppercase tracking-widest">
              <tr>
                <th className="px-6 py-4">Computer No</th>
                <th className="px-6 py-4">Service No</th>
                <th className="px-6 py-4">Emp Name</th>
                <th className="px-6 py-4">Work Date</th>
                <th className="px-6 py-4">Shift</th>
                <th className="px-6 py-4">Vessel No</th>
                <th className="px-6 py-4">First Slab</th>
                <th className="px-6 py-4">Second Slab</th>
                <th className="px-6 py-4 text-center">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800">
              {!rangeFrom || !rangeTo ? (
                <tr><td colSpan="9" className="px-6 py-8 text-center text-slate-500 italic">
                  Select a From and To date in the Inquire box above to view records.
                </td></tr>
              ) : loading ? (
                <tr><td colSpan="9" className="px-6 py-8 text-center text-slate-500">Loading...</td></tr>
              ) : filteredEntries.length === 0 ? (
                <tr><td colSpan="9" className="px-6 py-8 text-center text-slate-500 italic">
                  {entries.length === 0
                    ? 'No non-labour entries recorded for this date range.'
                    : 'No non-labour entries match your search.'}
                </td></tr>
              ) : (
                pagedEntries.map((entry) => (
                  <tr key={entry.id} className="hover:bg-white/5 transition-colors">
                    <td className="px-6 py-4 font-bold text-white text-sm">{entry.empNo}</td>
                    <td className="px-6 py-4 text-sm">{entry.serviceToken || '—'}</td>
                    <td className="px-6 py-4 text-sm">{entry.empName || '—'}</td>
                    <td className="px-6 py-4 text-sm">{entry.workDate}</td>
                    <td className="px-6 py-4 text-sm">
                      <span className={`px-2 py-1 rounded-md text-[10px] font-black uppercase ${shiftBadgeClass(entry.shift)}`}>
                        {shiftLabel(entry.shift)}
                      </span>
                    </td>
                    <td className="px-6 py-4 text-sm">{entry.vesselNo || '—'}</td>
                    <td className="px-6 py-4 text-sm">{Number(entry.firstSlab).toFixed(2)}</td>
                    <td className="px-6 py-4 text-sm">{Number(entry.secondSlab).toFixed(2)}</td>
                    <td className="px-6 py-4 text-center">
                      <div className="flex items-center justify-center gap-1">
                        <button
                          onClick={() => handleEdit(entry)}
                          disabled={entry.processedFlag === 'P'}
                          className="p-2 text-cyan-400 hover:bg-cyan-500/10 rounded-lg transition-all active:scale-90 disabled:opacity-30 disabled:cursor-not-allowed"
                          title="Edit"
                        >
                          <Edit2 size={18} />
                        </button>
                        <button
                          onClick={() => handleDelete(entry.id)}
                          disabled={entry.processedFlag === 'P'}
                          className="p-2 text-red-500 hover:bg-red-500/10 rounded-lg transition-all active:scale-90 disabled:opacity-30 disabled:cursor-not-allowed"
                          title="Delete"
                        >
                          <Trash2 size={18} />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
          <Pagination
            currentPage={currentPage}
            totalItems={filteredEntries.length}
            pageSize={PAGE_SIZE}
            onPageChange={setCurrentPage}
          />
        </div>
      </div>

      <ConfirmModal {...confirmModal} onCancel={closeConfirm} />
    </div>
  );
};

const LaborTab = () => {
  const { user } = useCurrentUser();
  const [roster, setRoster] = useState([]);
  const [loadingRoster, setLoadingRoster] = useState(false);

  const [form, setForm] = useState({
    vesselNo: '',
    gangHatchNo: '',
    dateWorked: todayStr(),
    shift: '',
    shiftLetter: 'A',
  });

  const [selectedEmployee, setSelectedEmployee] = useState(null);
  const [searchQuery, setSearchQuery] = useState('');
  const [searchResults, setSearchResults] = useState([]);
  const [showResults, setShowResults] = useState(false);
  const [employeeNotFoundMsg, setEmployeeNotFoundMsg] = useState('');
  const [tokenNo, setTokenNo] = useState('');
  const debounceRef = useRef(null);

  const [monthlyRecords, setMonthlyRecords] = useState([]);
  const [loadingMonthly, setLoadingMonthly] = useState(false);
  const [monthlySearchTerm, setMonthlySearchTerm] = useState('');

  // Vessel No/Hatch/Shift selects below are populated from whichever
  // month+year is selected here — self-contained, independent of the
  // separate date range in the Inquire box further down (which only
  // drives the Monthly View table + export).
  const [rosterMonth, setRosterMonth] = useState(todayMonth());
  const [rosterYear, setRosterYear] = useState(todayYear());
  const [rangeFrom, setRangeFrom] = useState('');
  const [rangeTo, setRangeTo] = useState('');
  const [monthVesselEntries, setMonthVesselEntries] = useState([]);
  const [dataEntryLocked, setDataEntryLocked] = useState(false);

  const [monthlyPage, setMonthlyPage] = useState(1);
  const [editingEntryId, setEditingEntryId] = useState(null);
  const [editEmpSearch, setEditEmpSearch] = useState('');
  const [editEmpNo, setEditEmpNo] = useState(null);
  const [editEmpName, setEditEmpName] = useState('');
  const [editTokenNo, setEditTokenNo] = useState('');
  const [editSearchResults, setEditSearchResults] = useState([]);
  const editDebounceRef = useRef(null);

  const [confirmModal, setConfirmModal] = useState({
    open: false, title: '', message: '', onConfirm: null,
    variant: 'danger', icon: 'delete', confirmText: 'Delete', cancelText: 'Cancel'
  });

  const openConfirm = ({ title, message, variant = 'danger', icon = 'delete',
                         confirmText = 'Delete', onConfirm }) => {
    setConfirmModal({ open: true, title, message, variant, icon, confirmText, cancelText: 'Cancel', onConfirm });
  };
  const closeConfirm = () => setConfirmModal((m) => ({ ...m, open: false }));

  useEffect(() => {
    fetchRosterVesselEntries(rosterMonth, rosterYear);
    setForm((prev) => ({ ...prev, vesselNo: '', gangHatchNo: '', shift: '' }));
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [rosterMonth, rosterYear]);

  // Monthly View records table — driven by the same shared date range.
  useEffect(() => {
    if (rangeFrom && rangeTo) {
      fetchRangeMonthlyRecords();
    } else {
      setMonthlyRecords([]);
    }
    setMonthlyPage(1);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [rangeFrom, rangeTo]);

  useEffect(() => {
    setMonthlyPage(1);
  }, [monthlySearchTerm]);

  useEffect(() => {
    const checkLock = async () => {
      try {
        const res = await api.get('/api/public/system-settings/data-entry-lock');
        setDataEntryLocked(res.data?.locked === true);
      } catch {
        // Ignore — degrade gracefully, do not block the form on a check failure
      }
    };
    checkLock();
  }, []);

  const displayedVesselNos = useMemo(() => {
    return Array.from(new Set(monthVesselEntries.map((e) => e.vesselNo))).sort();
  }, [monthVesselEntries]);

  const displayedHatches = useMemo(() => {
    if (!form.vesselNo || !form.dateWorked) return [];
    return Array.from(new Set(
      monthVesselEntries
        .filter((e) => e.vesselNo === form.vesselNo && e.dateWorked === form.dateWorked)
        .map((e) => e.gangHatchNo)
    )).sort();
  }, [form.vesselNo, form.dateWorked, monthVesselEntries]);

  const displayedShifts = useMemo(() => {
    if (!form.vesselNo || !form.dateWorked || !form.gangHatchNo) return [];
    return Array.from(new Set(
      monthVesselEntries
        .filter((e) =>
          e.vesselNo === form.vesselNo &&
          e.dateWorked === form.dateWorked &&
          e.gangHatchNo === form.gangHatchNo)
        .map((e) => e.shift)
    )).sort();
  }, [form.vesselNo, form.dateWorked, form.gangHatchNo, monthVesselEntries]);

  useEffect(() => {
    if (form.vesselNo && form.gangHatchNo && form.dateWorked && form.shift) {
      fetchRoster();
    } else {
      setRoster([]);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [form.vesselNo, form.gangHatchNo, form.dateWorked, form.shift, form.shiftLetter]);

  useEffect(() => {
    if (debounceRef.current) clearTimeout(debounceRef.current);
    if (searchQuery.trim().length < 2) {
      setSearchResults([]);
      setEmployeeNotFoundMsg('');
      return;
    }
    debounceRef.current = setTimeout(() => {
      searchEmployees(searchQuery.trim());
    }, 300);
    return () => clearTimeout(debounceRef.current);
  }, [searchQuery]);

  useEffect(() => {
    if (editDebounceRef.current) clearTimeout(editDebounceRef.current);
    if (editEmpSearch.trim().length < 2) {
      setEditSearchResults([]);
      return;
    }
    editDebounceRef.current = setTimeout(async () => {
      try {
        const res = await api.get('/api/public/data-entry/employee-search', { params: { q: editEmpSearch.trim() } });
        setEditSearchResults(res.data || []);
      } catch (err) {
        toast.error('Employee search failed.');
      }
    }, 300);
    return () => clearTimeout(editDebounceRef.current);
  }, [editEmpSearch]);

  // Vessel entries for the whole selected month/year — feeds the Vessel
  // No/Hatch/Shift cascading selects above, independent of the Inquire
  // box's own date range (which only drives the Monthly View table).
  const fetchRosterVesselEntries = async (month, year) => {
    try {
      const from = `${year}-${String(month).padStart(2, '0')}-01`;
      const lastDay = new Date(year, month, 0).getDate();
      const to = `${year}-${String(month).padStart(2, '0')}-${String(lastDay).padStart(2, '0')}`;
      const res = await api.get('/api/public/data-entry/vessel-entries-range', {
        params: { from, to },
      });
      setMonthVesselEntries(res.data || []);
    } catch (err) {
      toast.error('Failed to load vessel entries for this month.');
    }
  };

  const fetchRoster = async () => {
    setLoadingRoster(true);
    try {
      const res = await api.get('/api/manpower-entries/by-shift', {
        params: {
          vesselNo: form.vesselNo,
          gangHatchNo: form.gangHatchNo,
          dateWorked: form.dateWorked,
          shift: form.shift,
          shiftLetter: form.shiftLetter,
        },
      });
      setRoster(res.data || []);
    } catch (err) {
      toast.error('Failed to load roster.');
    } finally {
      setLoadingRoster(false);
    }
  };

  const fetchRangeMonthlyRecords = async () => {
    setLoadingMonthly(true);
    try {
      const res = await api.get('/api/public/data-entry/manpower-entries-range', {
        params: { from: rangeFrom, to: rangeTo },
      });
      setMonthlyRecords(res.data || []);
      setMonthlyPage(1);
    } catch (err) {
      toast.error('Failed to load records for this date range.');
    } finally {
      setLoadingMonthly(false);
    }
  };

  const searchEmployees = async (q) => {
    try {
      const res = await api.get('/api/public/data-entry/employee-search', { params: { q } });
      const results = res.data || [];
      setSearchResults(results);
      setShowResults(true);
      setEmployeeNotFoundMsg(
        results.length === 0 ? 'This employee does not exist. Please contact the Administrator.' : ''
      );
    } catch (err) {
      toast.error('Employee search failed.');
    }
  };

  const handleVesselChange = (value) => {
    setForm((prev) => ({ ...prev, vesselNo: value, gangHatchNo: '', shift: '' }));
  };

  const handleHatchChange = (value) => {
    setForm((prev) => ({ ...prev, gangHatchNo: value, shift: '' }));
  };

  const handleDateChange = (value) => {
    setForm((prev) => ({
      ...prev,
      dateWorked: value,
      // Hatch/shift options are date-dependent — clear stale picks.
      gangHatchNo: '',
      shift: '',
    }));
  };

  const handleSelectEmployee = (emp) => {
    setSelectedEmployee(emp);
    setSearchQuery('');
    setSearchResults([]);
    setShowResults(false);
    setEmployeeNotFoundMsg('');
    setTokenNo(emp.serviceToken || '');
  };

  const clearSelectedEmployee = () => {
    setSelectedEmployee(null);
    setTokenNo('');
  };

  const resetEmployeeSearch = () => {
    setSelectedEmployee(null);
    setSearchQuery('');
    setSearchResults([]);
    setEmployeeNotFoundMsg('');
    setTokenNo('');
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (dataEntryLocked) {
      toast.error('Data entry is currently locked for monthly processing.');
      return;
    }

    if (!form.vesselNo || !form.gangHatchNo || !form.dateWorked || !form.shift) {
      toast.error('Vessel, Hatch, Date and Shift are all required.');
      return;
    }
    if (!selectedEmployee) {
      toast.error('Please select an employee.');
      return;
    }

    const payload = {
      vesselNo: form.vesselNo,
      gangHatchNo: form.gangHatchNo,
      dateWorked: form.dateWorked,
      shift: form.shift,
      shiftLetter: form.shiftLetter,
      empNo: selectedEmployee.empNo,
      tokenNo: tokenNo.trim() || null,
    };

    try {
      await api.post('/api/manpower-entries', payload);
      toast.success('Employee added to roster!');
      resetEmployeeSearch();
      fetchRoster();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to add to roster.');
    }
  };

  const handleDelete = (id, onSuccess = fetchRoster) => {
    openConfirm({
      title: 'Remove Employee',
      message: 'This employee will be removed from the shift roster. This action cannot be undone.',
      icon: 'delete',
      variant: 'danger',
      confirmText: 'Remove',
      onConfirm: async () => {
        closeConfirm();
        try {
          await api.delete(`/api/manpower-entries/${id}`);
          toast.success('Removed from roster.');
          onSuccess();
        } catch (err) {
          toast.error(err.response?.data?.message || 'Failed to remove entry.');
        }
      },
    });
  };

  const startEditEntry = (entry) => {
    setEditingEntryId(entry.id);
    setEditEmpNo(entry.empNo);
    setEditEmpName(entry.employeeName || '');
    setEditTokenNo(entry.tokenNo || '');
    setEditEmpSearch('');
    setEditSearchResults([]);
  };

  const cancelEditEntry = () => {
    setEditingEntryId(null);
    setEditEmpNo(null);
    setEditEmpName('');
    setEditTokenNo('');
    setEditEmpSearch('');
    setEditSearchResults([]);
  };

  const handleEditEntry = async (entry) => {
    if (!editEmpNo) {
      toast.error('Please select an employee.');
      return;
    }
    try {
      await api.put(`/api/manpower-entries/${entry.id}`, {
        vesselNo: entry.vesselNo,
        gangHatchNo: entry.gangHatchNo,
        dateWorked: entry.dateWorked,
        shift: entry.shift,
        empNo: editEmpNo,
        tokenNo: editTokenNo.trim() || null,
      });
      cancelEditEntry();
      if (rangeFrom && rangeTo) fetchRangeMonthlyRecords();
      toast.success('Employee updated.');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Update failed.');
    }
  };

  // Client-side only — never sent to the export request. Matches either the
  // computer no. or the vessel no. so one search box covers both.
  const filteredMonthlyRecords = (monthlySearchTerm.trim()
    ? monthlyRecords.filter((e) => {
        const term = monthlySearchTerm.trim().toLowerCase();
        return String(e.empNo || '').includes(term) ||
          (e.vesselNo || '').toLowerCase().includes(term);
      })
    : monthlyRecords
  ).slice().sort((a, b) => (a.dateWorked || '').localeCompare(b.dateWorked || ''));

  const pagedMonthlyRecords = filteredMonthlyRecords.slice(
    (monthlyPage - 1) * PAGE_SIZE,
    monthlyPage * PAGE_SIZE
  );

  return (
    <div>
      {dataEntryLocked && (
        <div className="bg-amber-900/20 border border-amber-500 rounded-xl p-4 mb-6 text-amber-400 flex items-center gap-3 font-semibold">
          <Lock size={20} /> Data Entry is currently locked for monthly processing. Please contact your administrator.
        </div>
      )}

      <div className="bg-[#0f172a] p-8 rounded-3xl border border-slate-800 shadow-2xl mb-10">
        <h2 className="text-cyan-400 font-bold mb-6 flex items-center gap-2 uppercase tracking-widest">
          <Plus size={20} /> Add to Roster
        </h2>
        <div className="flex flex-wrap items-end gap-3 mb-6">
          <div>
            <label className={LABEL_CLASS}>Month</label>
            <select
              value={rosterMonth}
              onChange={(e) => setRosterMonth(Number(e.target.value))}
              className="bg-[#020617] border border-slate-700 rounded-xl px-4 py-2.5 focus:border-cyan-500 outline-none text-white font-bold"
            >
              {MONTH_NAMES.map((m, i) => (
                <option key={m} value={i + 1}>{m}</option>
              ))}
            </select>
          </div>
          <div>
            <label className={LABEL_CLASS}>Year</label>
            <select
              value={rosterYear}
              onChange={(e) => setRosterYear(Number(e.target.value))}
              className="bg-[#020617] border border-slate-700 rounded-xl px-4 py-2.5 focus:border-cyan-500 outline-none text-white font-bold"
            >
              {YEAR_OPTIONS.map((y) => (
                <option key={y} value={y}>{y}</option>
              ))}
            </select>
          </div>
        </div>
        <form onSubmit={handleSubmit} className="space-y-6">
          {/* Header: vessel/date/hatch/shift/gang letter for this roster entry */}
          <div className="border border-slate-800 rounded-2xl p-6 space-y-6">
            <h3 className="text-xs text-cyan-400 font-black mb-2 uppercase tracking-widest">
              Header
            </h3>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label className={LABEL_CLASS}>Vessel No. *</label>
                <select
                  value={form.vesselNo}
                  onChange={(e) => handleVesselChange(e.target.value)}
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white"
                >
                  <option value="">Select vessel</option>
                  {displayedVesselNos.map((v) => (
                    <option key={v} value={v}>{v}</option>
                  ))}
                </select>
                {displayedVesselNos.length === 0 && (
                  <p className="text-[10px] text-amber-400 mt-1">
                    No vessels entered for {MONTH_NAMES[rosterMonth - 1]} {rosterYear} — add one in
                    Vessel Information first, or pick a different month/year above.
                  </p>
                )}
              </div>
              <div>
                <label className={LABEL_CLASS}>Date Work * (MM/DD/YYYY)</label>
                <input
                  type="date"
                  value={form.dateWorked}
                  onChange={(e) => handleDateChange(e.target.value)}
                  max={new Date().toISOString().split('T')[0]}
                  style={{ colorScheme: 'dark' }}
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white font-bold"
                />
              </div>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
              <div>
                <label className={LABEL_CLASS}>
                  Gang/Hatch No * {form.vesselNo ? '(shown for the Date Worked below)' : ''}
                </label>
                <select
                  value={form.gangHatchNo}
                  onChange={(e) => handleHatchChange(e.target.value)}
                  disabled={!form.vesselNo || !form.dateWorked}
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  <option value="">Select hatch</option>
                  {displayedHatches.map((h) => (
                    <option key={h} value={h}>{h}</option>
                  ))}
                </select>
              </div>
              <div>
                <label className={LABEL_CLASS}>Shift *</label>
                <select
                  value={form.shift}
                  onChange={(e) => setForm((prev) => ({ ...prev, shift: e.target.value }))}
                  disabled={!form.gangHatchNo}
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  <option value="">Select shift</option>
                  {displayedShifts.map((s) => (
                    <option key={s} value={s}>{shiftLabel(s)}</option>
                  ))}
                </select>
              </div>
              <div>
                <label className={LABEL_CLASS}>
                  Gang Letter
                </label>
                <select
                  value={form.shiftLetter}
                  onChange={(e) => setForm((prev) => ({ ...prev, shiftLetter: e.target.value }))}
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white font-bold"
                >
                  <option value="A">A</option>
                  <option value="B">B</option>
                </select>
              </div>
            </div>
          </div>

          <div className="relative">
            <label className={LABEL_CLASS}>Computer No.</label>
            {selectedEmployee ? (
              <div className="flex items-center gap-3 bg-[#020617] border border-cyan-500/40 rounded-xl px-4 py-3">
                <span className="text-cyan-400 font-black text-sm">{selectedEmployee.empNo}</span>
                <span className="text-white font-semibold text-sm">{selectedEmployee.name}</span>
                {selectedEmployee.designation && (
                  <span className="text-slate-500 text-xs">({selectedEmployee.designation})</span>
                )}
                <button
                  type="button"
                  onClick={clearSelectedEmployee}
                  className="ml-auto p-1 text-slate-400 hover:text-white transition-all"
                  title="Clear selection"
                >
                  <X size={16} />
                </button>
              </div>
            ) : (
              <div className="relative">
                <div className="relative">
                  <Search size={16} className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-500" />
                  <input
                    type="text"
                    value={searchQuery}
                    onChange={(e) => setSearchQuery(e.target.value)}
                    onFocus={() => searchResults.length > 0 && setShowResults(true)}
                    placeholder="Type computer number or name (min. 2 characters)..."
                    className="w-full bg-[#020617] border border-slate-700 rounded-xl pl-11 pr-4 py-3 focus:border-cyan-500 outline-none text-white"
                  />
                </div>
                {showResults && searchResults.length > 0 && (
                  <div className="absolute z-20 mt-1 w-full max-h-64 overflow-y-auto bg-[#0f172a] border border-slate-700 rounded-xl shadow-2xl">
                    {searchResults.map((emp) => (
                      <button
                        type="button"
                        key={emp.empNo}
                        onClick={() => handleSelectEmployee(emp)}
                        className="w-full text-left px-4 py-3 hover:bg-slate-800 transition-all border-b border-slate-800 last:border-b-0 flex items-center gap-3"
                      >
                        <span className="text-cyan-400 font-black text-sm">[{emp.empNo}]</span>
                        <span className="text-white font-semibold text-sm">{emp.name}</span>
                        {emp.designation && <span className="text-slate-500 text-xs ml-auto">{emp.designation}</span>}
                      </button>
                    ))}
                  </div>
                )}
                {employeeNotFoundMsg && (
                  <p className={FIELD_ERROR_CLASS}>{employeeNotFoundMsg}</p>
                )}
              </div>
            )}
          </div>

          <div>
            <label className={LABEL_CLASS}>Token No.</label>
            <input
              type="text"
              value={tokenNo}
              placeholder="Auto-filled from employee record"
              readOnly
              className={`w-full border rounded-xl px-4 py-3 outline-none transition-all ${
                selectedEmployee
                  ? 'bg-slate-900/50 border-slate-600 cursor-not-allowed text-slate-400'
                  : 'bg-[#020617] border-slate-700 text-white focus:border-cyan-500'
              }`}
            />
          </div>

          <div className="flex justify-start gap-4 pt-2">
            <button
              type="submit"
              disabled={dataEntryLocked}
              className="w-fit bg-gradient-to-r from-cyan-500 to-blue-600 px-8 py-2.5 rounded-full font-semibold text-white text-sm tracking-wide shadow-lg shadow-cyan-500/30 hover:shadow-cyan-500/50 hover:-translate-y-0.5 transition-all active:scale-95 disabled:opacity-40 disabled:cursor-not-allowed disabled:hover:translate-y-0"
            >
              {dataEntryLocked ? 'Locked' : 'Add to Roster'}
            </button>
          </div>
        </form>
      </div>

      <div className="bg-[#0f172a] rounded-[2.5rem] border border-slate-800 overflow-hidden shadow-2xl">
        <div className="p-8 border-b border-slate-800 bg-slate-800/30">
          <h2 className="text-xl font-black text-white uppercase italic tracking-tighter">Shift Roster</h2>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full text-left">
            <thead className="bg-slate-800/50 text-cyan-400 text-[10px] font-black uppercase tracking-widest">
              <tr>
                <th className="px-6 py-4">#</th>
                <th className="px-6 py-4">Computer No</th>
                <th className="px-6 py-4">Name</th>
                <th className="px-6 py-4">Token No</th>
                <th className="px-6 py-4 text-center">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800">
              {!form.vesselNo || !form.gangHatchNo || !form.shift ? (
                <tr>
                  <td colSpan="5" className="px-6 py-8 text-center text-slate-500 italic">
                    Select vessel, hatch and shift to view the roster.
                  </td>
                </tr>
              ) : loadingRoster ? (
                <tr>
                  <td colSpan="5" className="px-6 py-8 text-center text-slate-500">Loading...</td>
                </tr>
              ) : roster.length === 0 ? (
                <tr>
                  <td colSpan="5" className="px-6 py-8 text-center text-slate-500 italic">
                    No employees registered for this shift yet.
                  </td>
                </tr>
              ) : (
                roster.map((entry, idx) => (
                  <tr key={entry.id} className="hover:bg-white/5 transition-colors">
                    <td className="px-6 py-4 text-sm text-slate-500">{idx + 1}</td>
                    <td className="px-6 py-4 font-bold text-white text-sm">{entry.empNo}</td>
                    <td className="px-6 py-4 text-sm">{entry.employeeName || '—'}</td>
                    <td className="px-6 py-4 text-sm">{entry.tokenNo || '—'}</td>
                    <td className="px-6 py-4 text-center">
                      <button
                        onClick={() => handleDelete(entry.id)}
                        className="p-2 text-red-500 hover:bg-red-500/10 rounded-lg transition-all active:scale-90"
                        title="Delete"
                      >
                        <Trash2 size={18} />
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* Inquire: date range + search + export — drives the Monthly View
          table below only (the roster picker above has its own Month/Year
          selector and is independent of this range). */}
      <InquireBox className="mt-10">
        <ExportBar
          layout="grid"
          label="Export Labour Records"
          from={rangeFrom}
          to={rangeTo}
          onFromChange={setRangeFrom}
          onToChange={setRangeTo}
          search={monthlySearchTerm}
          onSearchChange={setMonthlySearchTerm}
          searchPlaceholder="Search computer no or vessel no..."
          onExport={async (format, from, to) => {
            try {
              const params = {};
              if (from) params.from = from;
              if (to) params.to = to;
              const res = await api.get('/api/public/export/manpower-entries', { params });
              const columns = [
                'Vessel No', 'Hatch No', 'Date Worked', 'Shift',
                'Computer No', 'Emp Name', 'Token No', 'Status', 'Entry Date',
              ];
              const rows = res.data.map((e) => [
                e.vesselNo, e.gangHatchNo, e.dateWorked, e.shift,
                String(e.empNo), e.empName || '', e.tokenNo || '',
                e.status || '—', e.enteredDate || '',
              ]);
              const subtitle = from || to
                ? `Entry Date: From ${from || 'start'} To ${to || 'now'}`
                : 'All Labour Manpower Records';
              const opts = {
                title: 'Labour Manpower Records',
                subtitle, columns, rows,
                filename: `Labour_Manpower_${from || 'all'}`,
                generatedBy: user?.userId || user?.username || '',
              };
              if (format === 'pdf') await exportTablePDF(opts);
              else exportTableExcel(opts);
            } catch (e) { console.error(e); }
          }}
        />
      </InquireBox>

      {/* Monthly view */}
      <div className="bg-[#0f172a] rounded-[2.5rem] border border-slate-800 overflow-hidden shadow-2xl">
        <div className="p-8 border-b border-slate-800 bg-slate-800/30">
          <h2 className="text-xl font-black text-white uppercase italic tracking-tighter">Monthly View</h2>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full text-left">
            <thead className="bg-slate-800/50 text-cyan-400 text-[10px] font-black uppercase tracking-widest">
              <tr>
                <th className="px-6 py-4">Vessel No</th>
                <th className="px-6 py-4">Hatch</th>
                <th className="px-6 py-4">Work Date</th>
                <th className="px-6 py-4">Shift</th>
                <th className="px-6 py-4">Computer No</th>
                <th className="px-6 py-4">Name</th>
                <th className="px-6 py-4">Token No</th>
                <th className="px-6 py-4">Pay Office</th>
                <th className="px-6 py-4 text-center">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800">
              {!rangeFrom || !rangeTo ? (
                <tr>
                  <td colSpan="9" className="px-6 py-8 text-center text-slate-500 italic">
                    Select a From and To date in the Inquire box above to view records.
                  </td>
                </tr>
              ) : loadingMonthly ? (
                <tr>
                  <td colSpan="9" className="px-6 py-8 text-center text-slate-500">Loading...</td>
                </tr>
              ) : filteredMonthlyRecords.length === 0 ? (
                <tr>
                  <td colSpan="9" className="px-6 py-8 text-center text-slate-500 italic">
                    {monthlyRecords.length === 0
                      ? 'No manpower entries recorded for this date range.'
                      : 'No manpower entries match your search.'}
                  </td>
                </tr>
              ) : (
                pagedMonthlyRecords.map((entry) => (
                  <React.Fragment key={entry.id}>
                    <tr className="hover:bg-white/5 transition-colors">
                      <td className="px-6 py-4 font-bold text-white text-sm">{entry.vesselNo}</td>
                      <td className="px-6 py-4 text-sm">{entry.gangHatchNo}</td>
                      <td className="px-6 py-4 text-sm">{entry.dateWorked}</td>
                      <td className="px-6 py-4 text-sm">
                        <span className={`px-2 py-1 rounded-md text-[10px] font-black uppercase ${shiftBadgeClass(entry.shift)}`}>
                          {shiftLabel(entry.shift)} ({entry.shiftLetter || 'A'})
                        </span>
                      </td>
                      <td className="px-6 py-4 text-sm">{entry.empNo}</td>
                      <td className="px-6 py-4 text-sm">{entry.employeeName || '—'}</td>
                      <td className="px-6 py-4 text-sm">{entry.tokenNo || '—'}</td>
                      <td className="px-6 py-4 text-sm">{entry.payOffice || '—'}</td>
                      <td className="px-6 py-4 text-center">
                        <div className="flex items-center justify-center gap-1">
                          <button
                            onClick={() => startEditEntry(entry)}
                            className="p-2 text-cyan-400 hover:bg-cyan-500/10 rounded-lg transition-all active:scale-90"
                            title="Edit"
                          >
                            <Edit2 size={16} />
                          </button>
                          <button
                            onClick={() => handleDelete(entry.id, fetchRangeMonthlyRecords)}
                            className="p-2 text-red-500 hover:bg-red-500/10 rounded-lg transition-all active:scale-90"
                            title="Delete"
                          >
                            <Trash2 size={18} />
                          </button>
                        </div>
                      </td>
                    </tr>
                    {editingEntryId === entry.id && (
                      <tr className="bg-cyan-900/10">
                        <td colSpan={9} className="px-6 py-4">
                          <div className="flex flex-wrap items-center gap-3">
                            <span className="text-xs text-slate-400 font-bold uppercase">Change Employee:</span>
                            {editEmpNo && (
                              <span className="flex items-center gap-2 bg-[#020617] border border-cyan-500/40 rounded-lg px-3 py-1.5">
                                <span className="text-cyan-400 font-black text-xs">{editEmpNo}</span>
                                <span className="text-white text-xs">{editEmpName}</span>
                              </span>
                            )}
                            <div className="relative flex-1 max-w-xs">
                              <input
                                value={editEmpSearch}
                                onChange={(e) => setEditEmpSearch(e.target.value)}
                                placeholder="Search employee..."
                                className="w-full bg-[#020617] border border-slate-700 rounded-lg px-3 py-2 text-white text-sm focus:border-cyan-500 outline-none"
                              />
                              {editSearchResults.length > 0 && (
                                <div className="absolute z-20 mt-1 w-full max-h-56 overflow-y-auto bg-[#0f172a] border border-slate-700 rounded-xl shadow-2xl">
                                  {editSearchResults.map((emp) => (
                                    <button
                                      type="button"
                                      key={emp.empNo}
                                      onClick={() => {
                                        setEditEmpNo(emp.empNo);
                                        setEditEmpName(emp.name);
                                        setEditTokenNo(emp.serviceToken || '');
                                        setEditEmpSearch('');
                                        setEditSearchResults([]);
                                      }}
                                      className="w-full text-left px-3 py-2 hover:bg-slate-800 transition-all border-b border-slate-800 last:border-b-0 flex items-center gap-2"
                                    >
                                      <span className="text-cyan-400 font-black text-xs">[{emp.empNo}]</span>
                                      <span className="text-white text-xs">{emp.name}</span>
                                    </button>
                                  ))}
                                </div>
                              )}
                            </div>
                            <span className="text-xs text-slate-400 font-bold uppercase">Token No:</span>
                            <input
                              value={editTokenNo}
                              readOnly
                              placeholder="Auto-filled from employee record"
                              className="w-32 bg-slate-900/50 border border-slate-600 rounded-lg px-3 py-2 text-slate-400 text-sm cursor-not-allowed outline-none"
                            />
                            <button
                              onClick={() => handleEditEntry(entry)}
                              className="bg-gradient-to-r from-cyan-500 to-blue-600 px-4 py-2 rounded-lg text-white text-xs font-bold"
                            >
                              Save
                            </button>
                            <button
                              onClick={cancelEditEntry}
                              className="border border-slate-600 text-slate-400 px-4 py-2 rounded-lg text-xs hover:bg-slate-800"
                            >
                              Cancel
                            </button>
                          </div>
                        </td>
                      </tr>
                    )}
                  </React.Fragment>
                ))
              )}
            </tbody>
          </table>
          <Pagination
            currentPage={monthlyPage}
            totalItems={filteredMonthlyRecords.length}
            pageSize={PAGE_SIZE}
            onPageChange={setMonthlyPage}
          />
        </div>
      </div>

      <ConfirmModal {...confirmModal} onCancel={closeConfirm} />
    </div>
  );
};

export default ManpowerEntry;
