import React, { useEffect, useState, useRef } from 'react';
import { toast } from 'react-toastify';
import api from '../../utils/axiosConfig';
import useCurrentUser from '../../utils/useCurrentUser';
import { Plus, Trash2, Edit2, Lock, PlusCircle } from 'lucide-react';
import ConfirmModal from '../layout/ConfirmModal';
import Pagination from '../layout/Pagination';
import ExportBar from '../layout/ExportBar';
import InquireBox from '../layout/InquireBox';
import { exportTablePDF, exportTableExcel } from '../../utils/exportUtils';

const PAGE_SIZE = 10;

const todayStr = () => new Date().toISOString().split('T')[0];

// 'D' = Day, 'N' = Night, 'DN' = combined Day & Night shift.
const shiftLabel = (s) => (s === 'D' ? 'Day' : s === 'N' ? 'Night' : 'Day & Night');
const shiftBadgeClass = (s) =>
  s === 'D' ? 'bg-blue-500/20 text-blue-400'
    : s === 'N' ? 'bg-purple-500/20 text-purple-400'
      : 'bg-teal-500/20 text-teal-400';

const emptyForm = {
  vesselNo: '',
  gangHatchNo: '',
  shift: 'D',
  shiftLetter: 'A',
  dateWorked: todayStr(),
  vesselName: '',
  workPoint: '',
  actualStartTime: '08:30',
  actualStopTime: '17:30',
  detention: '',
  cargoCode: '',
  cargoDetails: '',
  tonnage: '',
};

const VesselInformationEntry = () => {
  const { user } = useCurrentUser();
  const [form, setForm] = useState(emptyForm);
  const [payOffices, setPayOffices] = useState([]);
  const [rateFiles, setRateFiles] = useState([]);
  const [entries, setEntries] = useState([]);
  const [loading, setLoading] = useState(true);
  const [tonnageError, setTonnageError] = useState('');
  const [detentionError, setDetentionError] = useState('');

  const [viewMode, setViewMode] = useState('today');
  const [rangeFrom, setRangeFrom] = useState('');
  const [rangeTo, setRangeTo] = useState('');
  const [searchTerm, setSearchTerm] = useState('');
  const [dataEntryLocked, setDataEntryLocked] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [currentPage, setCurrentPage] = useState(1);
  const [showAddOffice, setShowAddOffice] = useState(false);
  const [newOffice, setNewOffice] = useState('');
  const [officeError, setOfficeError] = useState('');
  const vesselNameDebounceRef = useRef(null);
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
    const checkLock = async () => {
      try {
        const res = await api.get('/api/public/system-settings/data-entry-lock');
        setDataEntryLocked(res.data?.locked === true);
      } catch {
        // Ignore — degrade gracefully, do not block the form on a check failure
      }
    };
    checkLock();
    fetchPayOffices();
    fetchRateFiles();
  }, []);

  useEffect(() => {
    if (viewMode === 'today') {
      fetchTodayEntries();
    } else if (rangeFrom && rangeTo) {
      fetchRangeEntries();
    } else {
      setEntries([]);
      setLoading(false);
    }
    setCurrentPage(1);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [viewMode, rangeFrom, rangeTo]);

  useEffect(() => {
    setCurrentPage(1);
  }, [searchTerm]);

  const fetchPayOffices = async () => {
    try {
      const res = await api.get('/api/public/pay-offices');
      setPayOffices(res.data || []);
    } catch (err) {
      console.error('Failed to load pay offices:', err);
      // Do NOT show error for optional dropdown data — degrade gracefully
    }
  };

  const handleAddOffice = async () => {
    setOfficeError('');
    const name = newOffice.trim();
    if (!name) { setOfficeError('Work point name is required'); return; }
    try {
      await api.post('/api/pay-offices', { name });
      await fetchPayOffices();
      setForm((prev) => ({ ...prev, workPoint: name }));
      setShowAddOffice(false);
      setNewOffice('');
    } catch (err) {
      setOfficeError(err.response?.data?.message || 'Work point already exists');
    }
  };

  const fetchRateFiles = async () => {
    try {
      const res = await api.get('/api/public/rate-files');
      setRateFiles(res.data || []);
    } catch (err) {
      console.error('Failed to load rate files:', err);
    }
  };

  const fetchTodayEntries = async () => {
    setLoading(true);
    try {
      const res = await api.get('/api/public/data-entry/vessel-entries-today');
      setEntries(res.data || []);
      setCurrentPage(1);
    } catch (err) {
      // Show an error message but do NOT crash or logout.
      // The axiosConfig interceptor will NOT logout on /api/public/** 401s.
      toast.error("Could not load today's vessel entries. The backend may not be running.");
    } finally {
      setLoading(false);
    }
  };

  const fetchRangeEntries = async () => {
    setLoading(true);
    try {
      const res = await api.get('/api/public/data-entry/vessel-entries-range', {
        params: { from: rangeFrom, to: rangeTo },
      });
      setEntries(res.data || []);
      setCurrentPage(1);
    } catch (err) {
      toast.error('Could not load vessel entries for this date range. The backend may not be running.');
    } finally {
      setLoading(false);
    }
  };

  const refreshEntries = () => {
    if (viewMode === 'today') fetchTodayEntries();
    else if (rangeFrom && rangeTo) fetchRangeEntries();
  };

  const handleChange = (field, value) => {
    setForm((prev) => ({ ...prev, [field]: value }));
  };

  const handleCargoCodeChange = (value) => {
    const rate = rateFiles.find((r) => String(r.cargoCode) === String(value));
    setForm((prev) => ({
      ...prev,
      cargoCode: value,
      cargoDetails: rate ? rate.cargoDetails : prev.cargoDetails,
    }));
  };

  const SHIFT_TIMES = {
    D:  { actualStartTime: '08:30', actualStopTime: '17:30' },
    N:  { actualStartTime: '17:30', actualStopTime: '06:30' },
    DN: { actualStartTime: '08:30', actualStopTime: '06:30' },
  };

  const handleShiftChange = (nextShift) => {
    setForm((prev) => {
      const times = SHIFT_TIMES[nextShift];
      return {
        ...prev,
        shift: nextShift,
        // Auto-fill times — user can still edit them after
        actualStartTime: times.actualStartTime,
        actualStopTime:  times.actualStopTime,
      };
    });
  };

  const fetchVesselName = async (vesselNo) => {
    if (!vesselNo || vesselNo.trim().length < 3) return;
    try {
      const res = await api.get(
        '/api/public/data-entry/vessel-name',
        { params: { vesselNo: vesselNo.trim() } }
      );
      if (res.data?.vesselName && !form.vesselName) {
        // Only auto-fill if vesselName is currently empty
        setForm(prev => ({ ...prev, vesselName: res.data.vesselName }));
      }
    } catch { /* ignore — non-critical */ }
  };

  const resetForm = () => {
    setForm({ ...emptyForm, dateWorked: form.dateWorked });
    setShowAddOffice(false);
    setNewOffice('');
    setOfficeError('');
    setTonnageError('');
    setDetentionError('');
  };

  const handleEdit = (entry) => {
    setEditingId(entry.id);
    setForm({
      vesselNo: entry.vesselNo,
      gangHatchNo: entry.gangHatchNo,
      shift: entry.shift,
      shiftLetter: entry.shiftLetter || 'A',
      dateWorked: entry.dateWorked,
      vesselName: entry.vesselName || '',
      workPoint: entry.workPoint || '',
      actualStartTime: entry.actualStartTime || '',
      actualStopTime: entry.actualStopTime || '',
      detention: entry.detention != null ? String(entry.detention) : '',
      cargoCode: entry.cargoCode != null ? String(entry.cargoCode) : '',
      cargoDetails: entry.cargoDetails || '',
      tonnage: entry.tonnage != null ? String(entry.tonnage) : '',
    });
    setShowAddOffice(false);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handleCancelEdit = () => {
    setEditingId(null);
    setForm({ ...emptyForm, dateWorked: form.dateWorked });
    setShowAddOffice(false);
    setNewOffice('');
    setOfficeError('');
    setTonnageError('');
    setDetentionError('');
  };

  const isDuplicate = () =>
    entries.some(
      (e) =>
        e.id !== editingId &&
        e.vesselNo === form.vesselNo.trim() &&
        e.gangHatchNo === form.gangHatchNo.trim() &&
        e.dateWorked === form.dateWorked &&
        e.shift === form.shift &&
        (e.shiftLetter || 'A') === form.shiftLetter
    );

  const validateTonnage = (value) => {
    const n = parseFloat(value);
    if (value === '' || !Number.isFinite(n) || n <= 0) {
      setTonnageError('Tonnage must be greater than 0.');
      return false;
    }
    setTonnageError('');
    return true;
  };

  const validateDetention = (value) => {
    if (value === '') {
      setDetentionError('');
      return true;
    }
    const n = parseInt(value, 10);
    if (Number.isFinite(n) && n < 0) {
      setDetentionError('Detention cannot be negative.');
      return false;
    }
    setDetentionError('');
    return true;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (dataEntryLocked) {
      toast.error('Data entry is currently locked for monthly processing.');
      return;
    }

    if (!form.vesselNo.trim() || !form.gangHatchNo.trim() || !form.dateWorked || !form.shift) {
      toast.error('Vessel No, Gang/Hatch No, Date Worked and Shift are required.');
      return;
    }

    const tonnageOk = validateTonnage(form.tonnage);
    const detentionOk = validateDetention(form.detention);
    if (!tonnageOk || !detentionOk) {
      return;
    }

    if (isDuplicate()) {
      toast.error('This vessel/hatch/shift already entered today.');
      return;
    }

    const payload = {
      vesselNo: form.vesselNo.trim(),
      gangHatchNo: form.gangHatchNo.trim(),
      dateWorked: form.dateWorked,
      shift: form.shift,
      shiftLetter: form.shiftLetter,
      vesselName: form.vesselName.trim() || null,
      workPoint: form.workPoint || null,
      actualStartTime: form.actualStartTime || null,
      actualStopTime: form.actualStopTime || null,
      detention: form.detention !== '' ? parseInt(form.detention, 10) : null,
      cargoCode: form.cargoCode !== '' ? parseInt(form.cargoCode, 10) : null,
      cargoDetails: form.cargoDetails.trim() || null,
      tonnage: form.tonnage !== '' ? parseFloat(form.tonnage) : null,
    };

    try {
      if (editingId) {
        await api.put(`/api/vessel-entries/${editingId}`, payload);
        toast.success('Vessel entry updated!');
        setEditingId(null);
      } else {
        await api.post('/api/vessel-entries', payload);
        toast.success('Vessel entry added successfully!');
      }
      resetForm();
      refreshEntries();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to save vessel entry.');
    }
  };

  const handleDelete = (id) => {
    openConfirm({
      title: 'Delete Vessel Entry',
      message: 'This vessel entry will be permanently removed. This action cannot be undone.',
      icon: 'delete',
      variant: 'danger',
      confirmText: 'Delete',
      onConfirm: async () => {
        closeConfirm();
        try {
          await api.delete(`/api/vessel-entries/${id}`);
          toast.success('Vessel entry deleted.');
          refreshEntries();
        } catch (err) {
          toast.error(err.response?.data?.message || 'Failed to delete vessel entry.');
        }
      },
    });
  };

  // Client-side only — never sent to the export request.
  const filteredEntries = searchTerm.trim()
    ? entries.filter((e) =>
        (e.vesselNo || '').toLowerCase().includes(searchTerm.trim().toLowerCase()))
    : entries;

  const pagedEntries = filteredEntries.slice((currentPage - 1) * PAGE_SIZE, currentPage * PAGE_SIZE);

  return (
    <div className="min-h-screen bg-[#020617] text-slate-300">
      <div className="max-w-7xl mx-auto px-4 py-12">
        <header className="mb-10">
          <h1 className="text-4xl font-black uppercase italic text-white tracking-tighter">
            Vessel{' '}
            <span className="text-transparent bg-clip-text bg-gradient-to-r from-cyan-400 to-purple-500">
              Information
            </span>
          </h1>
          <p className="text-slate-500">Enter daily vessel, hatch and shift details.</p>
        </header>

        {dataEntryLocked && (
          <div className="bg-amber-900/20 border border-amber-500 rounded-xl p-4 mb-6 text-amber-400 flex items-center gap-3 font-semibold">
            <Lock size={20} /> Data Entry is currently locked for monthly processing. Please contact your administrator.
          </div>
        )}

        {/* Form */}
        <div className="bg-[#0f172a] p-8 rounded-3xl border border-slate-800 shadow-2xl mb-10">
          <h2 className="text-cyan-400 font-bold mb-6 flex items-center gap-2 uppercase tracking-widest text-sm">
            {editingId ? <Edit2 size={20} /> : <Plus size={20} />} {editingId ? 'Edit Vessel Entry' : 'Add Vessel Entry'}
          </h2>
          <form onSubmit={handleSubmit} className="space-y-6">

            {/* Row 1: Vessel No, Hatch, Shift */}
            <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
              <div>
                <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Vessel No. *</label>
                <input
                  type="text" maxLength={7} value={form.vesselNo}
                  onChange={(e) => {
                    handleChange('vesselNo', e.target.value);
                    // Clear existing timeout
                    if (vesselNameDebounceRef.current)
                      clearTimeout(vesselNameDebounceRef.current);
                    // Debounce: look up vessel name 600ms after user stops typing
                    vesselNameDebounceRef.current = setTimeout(() => {
                      fetchVesselName(e.target.value);
                    }, 600);
                  }}
                  onBlur={(e) => fetchVesselName(e.target.value)}
                  placeholder="e.g. 25-4419"
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white"
                />
              </div>
              <div>
                <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Gang/Hatch No *</label>
                <input
                  type="text" maxLength={10} value={form.gangHatchNo}
                  onChange={(e) => handleChange('gangHatchNo', e.target.value)}
                  placeholder="e.g. 04"
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white"
                />
              </div>
              <div>
                <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Shift *</label>
                <div className="grid grid-cols-2 gap-3">
                  <select
                    value={form.shift}
                    onChange={(e) => handleShiftChange(e.target.value)}
                    className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white font-bold"
                  >
                    <option value="D">Day</option>
                    <option value="N">Night</option>
                    <option value="DN">Day & Night</option>
                  </select>
                  <select
                    value={form.shiftLetter}
                    onChange={(e) => handleChange('shiftLetter', e.target.value)}
                    className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white font-bold"
                  >
                    <option value="A">A</option>
                    <option value="B">B</option>
                  </select>
                </div>
                <span className="text-slate-500 text-xs font-bold mt-2 block">
                  → {form.shiftLetter}-{shiftLabel(form.shift)}
                </span>
              </div>
            </div>

            {/* Row 2: Date, Vessel Name, Work Point */}
            <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
              <div>
                <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Date Worked * (mm/dd/yyyy)</label>
                <input
                  type="date" value={form.dateWorked}
                  onChange={(e) => handleChange('dateWorked', e.target.value)}
                  max={new Date().toISOString().split('T')[0]}
                  style={{ colorScheme: 'dark' }}
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white font-bold"
                />
              </div>
              <div>
                <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Vessel Name</label>
                <input
                  type="text" maxLength={20} value={form.vesselName}
                  onChange={(e) => handleChange('vesselName', e.target.value)}
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white"
                />
              </div>
              <div>
                <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Work Point</label>
                <div className="flex items-center gap-2">
                  <select
                    value={form.workPoint}
                    onChange={(e) => handleChange('workPoint', e.target.value)}
                    className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white"
                  >
                    <option value="">Select Work Point</option>
                    {payOffices.map((o) => <option key={o.id} value={o.name}>{o.name}</option>)}
                  </select>
                  <button
                    type="button"
                    onClick={() => setShowAddOffice((v) => !v)}
                    title="Add work point"
                    className="shrink-0 p-3 rounded-xl bg-cyan-500/10 text-cyan-400 hover:bg-cyan-500/20 border border-cyan-500/30 transition-all active:scale-90"
                  >
                    <PlusCircle size={18} />
                  </button>
                </div>
                {showAddOffice && (
                  <div className="mt-3 flex items-center gap-2 bg-[#020617] border border-slate-700 rounded-xl p-3">
                    <input
                      type="text"
                      maxLength={5}
                      placeholder="New work point code (max 5)"
                      value={newOffice}
                      onChange={(e) => setNewOffice(e.target.value)}
                      className="flex-1 bg-transparent border border-slate-700 rounded-lg px-3 py-2 focus:border-cyan-500 outline-none text-white font-bold text-sm"
                    />
                    <button
                      type="button"
                      onClick={handleAddOffice}
                      className="bg-gradient-to-r from-cyan-500 to-blue-600 px-4 py-2 rounded-lg font-semibold text-white text-xs tracking-wide shadow-lg active:scale-95 transition-all"
                    >
                      Add
                    </button>
                  </div>
                )}
                {officeError && (
                  <p className="text-xs text-red-400 font-semibold mt-1">{officeError}</p>
                )}
              </div>
            </div>

            {/* Row 3: Start Time, Stop Time */}
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Actual Start Time</label>
                <input
                  type="time" value={form.actualStartTime}
                  onChange={(e) => handleChange('actualStartTime', e.target.value)}
                  style={{ colorScheme: 'dark' }}
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white"
                />
              </div>
              <div>
                <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Actual Stop Time</label>
                <input
                  type="time" value={form.actualStopTime}
                  onChange={(e) => handleChange('actualStopTime', e.target.value)}
                  style={{ colorScheme: 'dark' }}
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white"
                />
              </div>
            </div>

            {/* Row 4: Detention, Cargo Code, Cargo Details */}
            <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
              <div>
                <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Detention</label>
                <input
                  type="number" min="0" value={form.detention}
                  onChange={(e) => { handleChange('detention', e.target.value); if (detentionError) validateDetention(e.target.value); }}
                  onBlur={(e) => validateDetention(e.target.value)}
                  onWheel={(e) => e.currentTarget.blur()}
                  placeholder="e.g. 30, 230, 4"
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white"
                />
                <p className="text-[10px] text-slate-500 mt-1">30=30min | 230=2h30m | 4=4hrs</p>
                {detentionError && (
                  <p className="text-[10px] text-red-400 mt-1">{detentionError}</p>
                )}
              </div>
              <div>
                <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Cargo Code</label>
                <select
                  value={form.cargoCode}
                  onChange={(e) => handleCargoCodeChange(e.target.value)}
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white"
                >
                  <option value="">Select cargo</option>
                  {rateFiles.map((r) => (
                    <option key={r.cargoCode} value={r.cargoCode}>
                      {r.cargoCode} - {r.cargoDetails}
                    </option>
                  ))}
                </select>
              </div>
              <div>
                <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Cargo Details</label>
                <input
                  type="text" maxLength={20} value={form.cargoDetails}
                  onChange={(e) => handleChange('cargoDetails', e.target.value)}
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white"
                />
              </div>
            </div>

            {/* Row 5: Tonnage */}
            <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
              <div>
                <label className="text-xs text-slate-400 mb-2 block uppercase font-bold">Tonnage (Tons)</label>
                <input
                  type="number" step="0.01" min="0" value={form.tonnage}
                  onChange={(e) => { handleChange('tonnage', e.target.value); if (tonnageError) validateTonnage(e.target.value); }}
                  onBlur={(e) => validateTonnage(e.target.value)}
                  onWheel={(e) => e.currentTarget.blur()}
                  placeholder="0.00"
                  className="w-full bg-[#020617] border border-slate-700 rounded-xl px-4 py-3 focus:border-cyan-500 outline-none text-white"
                />
                {tonnageError && (
                  <p className="text-[10px] text-red-400 mt-1">{tonnageError}</p>
                )}
              </div>
            </div>

            <div className="flex justify-start gap-4 pt-2">
              <button
                type="submit"
                disabled={dataEntryLocked}
                className="w-fit bg-gradient-to-r from-cyan-500 to-blue-600 px-8 py-2.5 rounded-full font-semibold text-white text-sm tracking-wide shadow-lg shadow-cyan-500/30 hover:shadow-cyan-500/50 hover:-translate-y-0.5 transition-all active:scale-95 disabled:opacity-40 disabled:cursor-not-allowed disabled:hover:translate-y-0"
              >
                {dataEntryLocked ? 'Locked' : editingId ? 'Update Entry' : 'Add Vessel Entry'}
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

        {/* View mode toggle */}
        <div className="flex flex-wrap items-end gap-4 mb-6">
          <div className="flex gap-3">
            <button
              type="button"
              onClick={() => setViewMode('today')}
              className={`px-6 py-2.5 rounded-full font-semibold text-sm tracking-wide transition-all active:scale-95 ${
                viewMode === 'today'
                  ? 'bg-gradient-to-r from-cyan-500 to-blue-600 text-white shadow-lg shadow-cyan-500/30'
                  : 'border border-slate-600 text-slate-300 hover:bg-slate-800 hover:text-white hover:border-slate-500'
              }`}
            >
              Today
            </button>
            <button
              type="button"
              onClick={() => setViewMode('month')}
              className={`px-6 py-2.5 rounded-full font-semibold text-sm tracking-wide transition-all active:scale-95 ${
                viewMode === 'month'
                  ? 'bg-gradient-to-r from-cyan-500 to-blue-600 text-white shadow-lg shadow-cyan-500/30'
                  : 'border border-slate-600 text-slate-300 hover:bg-slate-800 hover:text-white hover:border-slate-500'
              }`}
            >
              This Month
            </button>
          </div>
        </div>

        {/* Inquire: date range + search + export — drives the records table below */}
        {viewMode === 'month' && (
          <InquireBox>
            <ExportBar
              label="Export Vessel Records"
              from={rangeFrom}
              to={rangeTo}
              onFromChange={setRangeFrom}
              onToChange={setRangeTo}
              search={searchTerm}
              onSearchChange={setSearchTerm}
              searchPlaceholder="Search vessel no..."
              onExport={async (format, from, to) => {
                try {
                  const params = {};
                  if (from) params.from = from;
                  if (to) params.to = to;
                  const res = await api.get('/api/public/export/vessel-entries', { params });
                  const columns = [
                    'Vessel No', 'Hatch No', 'Date Worked', 'Shift',
                    'Vessel Name', 'Work Point', 'Start', 'Stop',
                    'Detention', 'Cargo', 'Cargo Details', 'Tonnage', 'Entry Date',
                  ];
                  const rows = res.data.map((e) => [
                    e.vesselNo, e.gangHatchNo, e.dateWorked, e.shift,
                    e.vesselName || '', e.workPoint || '', e.startTime || '', e.stopTime || '',
                    e.detention || '0', e.cargoCode || '', e.cargoDetails || '',
                    e.tonnage || '0', e.enteredDate || '',
                  ]);
                  const subtitle = from || to
                    ? `Entry Date: From ${from || 'beginning'} To ${to || 'now'} (filtered by created date)`
                    : 'All Vessel Records';
                  const opts = {
                    title: 'Vessel Information Records',
                    subtitle, columns, rows,
                    filename: `Vessel_Records_${from || 'all'}`,
                    generatedBy: user?.userId || user?.username || '',
                  };
                  if (format === 'pdf') await exportTablePDF(opts);
                  else exportTableExcel(opts);
                } catch (e) { console.error(e); }
              }}
            />
            {!rangeFrom && !rangeTo && (
              <p className="text-[11px] text-amber-400/80 mt-3">
                Select a From and To date to load records for that range.
              </p>
            )}
          </InquireBox>
        )}

        {/* Entries table */}
        <div className="bg-[#0f172a] rounded-[2.5rem] border border-slate-800 overflow-hidden shadow-2xl">
          <div className="p-8 border-b border-slate-800 bg-slate-800/30">
            <h2 className="text-xl font-black text-white uppercase italic tracking-tighter">
              {viewMode === 'today' ? "Today's Vessel Entries" : "Vessel Entries"}
            </h2>
          </div>
          <div className="overflow-x-auto">
            <table className="w-full text-left">
              <thead className="bg-slate-800/50 text-cyan-400 text-[10px] font-black uppercase tracking-widest">
                <tr>
                  <th className="px-6 py-4">Vessel No</th>
                  <th className="px-6 py-4">Hatch</th>
                  <th className="px-6 py-4">Date</th>
                  <th className="px-6 py-4">Shift</th>
                  <th className="px-6 py-4">Vessel Name</th>
                  <th className="px-6 py-4">Work Point</th>
                  <th className="px-6 py-4">Start</th>
                  <th className="px-6 py-4">Stop</th>
                  <th className="px-6 py-4">Detention</th>
                  <th className="px-6 py-4">Cargo</th>
                  <th className="px-6 py-4">Tonnage</th>
                  <th className="px-6 py-4 text-center">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {loading ? (
                  <tr><td colSpan="12" className="px-6 py-8 text-center text-slate-500">Loading...</td></tr>
                ) : viewMode === 'month' && (!rangeFrom || !rangeTo) ? (
                  <tr><td colSpan="12" className="px-6 py-8 text-center text-slate-500 italic">
                    Select a From and To date in the Inquire box above to view records.
                  </td></tr>
                ) : filteredEntries.length === 0 ? (
                  <tr><td colSpan="12" className="px-6 py-8 text-center text-slate-500 italic">
                    {viewMode === 'today'
                      ? 'No vessel entries recorded today.'
                      : entries.length === 0
                        ? 'No vessel entries recorded for this date range.'
                        : 'No vessel entries match your search.'}
                  </td></tr>
                ) : (
                  pagedEntries.map((entry) => (
                    <tr key={entry.id} className="hover:bg-white/5 transition-colors">
                      <td className="px-6 py-4 font-bold text-white text-sm">{entry.vesselNo}</td>
                      <td className="px-6 py-4 text-sm">{entry.gangHatchNo}</td>
                      <td className="px-6 py-4 text-sm">{entry.dateWorked}</td>
                      <td className="px-6 py-4 text-sm">
                        <div className="flex items-center gap-2">
                          <span className={`px-2 py-1 rounded-md text-[10px] font-black uppercase ${shiftBadgeClass(entry.shift)}`}>
                            {shiftLabel(entry.shift)}
                          </span>
                          <span className={`px-2 py-1 rounded-md text-[10px] font-black ${
                            (entry.shiftLetter || 'A') === 'A'
                              ? 'bg-amber-500/20 text-amber-400'
                              : 'bg-emerald-500/20 text-emerald-400'
                          }`}>
                            {entry.shiftLetter || 'A'}
                          </span>
                        </div>
                      </td>
                      <td className="px-6 py-4 text-sm">{entry.vesselName || '—'}</td>
                      <td className="px-6 py-4 text-sm">{entry.workPoint || '—'}</td>
                      <td className="px-6 py-4 text-sm">{entry.actualStartTime || '—'}</td>
                      <td className="px-6 py-4 text-sm">{entry.actualStopTime || '—'}</td>
                      <td className="px-6 py-4 text-sm">{entry.detention ?? '—'}</td>
                      <td className="px-6 py-4 text-sm font-semibold text-cyan-400">
                        {entry.cargoCode != null ? `${entry.cargoCode} - ${entry.cargoDetails || ''}` : '—'}
                      </td>
                      <td className="px-6 py-4 text-sm">
                        {entry.tonnage != null ? Number(entry.tonnage).toFixed(2) : '—'}
                      </td>
                      <td className="px-6 py-4 text-center">
                        <div className="flex items-center justify-center gap-1">
                          <button
                            onClick={() => handleEdit(entry)}
                            className="p-2 text-cyan-400 hover:bg-cyan-500/10 rounded-lg transition-all active:scale-90"
                            title="Edit"
                          >
                            <Edit2 size={18} />
                          </button>
                          <button
                            onClick={() => handleDelete(entry.id)}
                            className="p-2 text-red-500 hover:bg-red-500/10 rounded-lg transition-all active:scale-90"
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
      </div>

      <ConfirmModal {...confirmModal} onCancel={closeConfirm} />
    </div>
  );
};

export default VesselInformationEntry;