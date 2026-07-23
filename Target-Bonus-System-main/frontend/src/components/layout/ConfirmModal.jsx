import React from 'react';
import { AlertTriangle, Trash2, RefreshCw, Lock } from 'lucide-react';

/**
 * Reusable confirmation modal. Replaces all window.confirm() calls.
 *
 * Props:
 *   open        boolean — show/hide
 *   title       string  — modal heading
 *   message     string  — body text
 *   confirmText string  — label for the confirm button (default: "Confirm")
 *   cancelText  string  — label for the cancel button  (default: "Cancel")
 *   variant     string  — "danger" (red) | "warning" (amber) | "info" (cyan)
 *   icon        string  — "delete" | "reset" | "lock" | "default"
 *   onConfirm   fn      — called when user clicks confirm
 *   onCancel    fn      — called when user clicks cancel or backdrop
 */
const ConfirmModal = ({
  open,
  title = 'Are you sure?',
  message = '',
  confirmText = 'Confirm',
  cancelText = 'Cancel',
  variant = 'danger',
  icon = 'default',
  onConfirm,
  onCancel,
}) => {
  if (!open) return null;

  const iconMap = {
    delete:  <Trash2   size={28} />,
    reset:   <RefreshCw size={28} />,
    lock:    <Lock     size={28} />,
    default: <AlertTriangle size={28} />,
  };

  const variantStyles = {
    danger:  { border: 'border-red-500/40',   icon: 'bg-red-500/15 text-red-400',    btn: 'bg-red-600 hover:bg-red-700' },
    warning: { border: 'border-amber-500/40', icon: 'bg-amber-500/15 text-amber-400', btn: 'bg-amber-600 hover:bg-amber-700' },
    info:    { border: 'border-cyan-500/40',  icon: 'bg-cyan-500/15 text-cyan-400',   btn: 'bg-cyan-600 hover:bg-cyan-700' },
  };

  const s = variantStyles[variant] || variantStyles.danger;

  return (
    <div
      className="fixed inset-0 z-[200] flex items-center justify-center p-4 bg-black/75 backdrop-blur-sm"
      onClick={onCancel}
    >
      <div
        className={`bg-[#0f172a] border ${s.border} rounded-2xl p-8 max-w-sm w-full shadow-2xl`}
        onClick={(e) => e.stopPropagation()}
      >
        <div className={`w-14 h-14 rounded-2xl flex items-center justify-center mb-5 ${s.icon}`}>
          {iconMap[icon] || iconMap.default}
        </div>

        <h3 className="text-lg font-black text-white mb-2">{title}</h3>
        {message && <p className="text-slate-400 text-sm mb-6 leading-relaxed">{message}</p>}

        <div className="flex gap-3 mt-6">
          <button
            onClick={onConfirm}
            className={`flex-1 ${s.btn} text-white py-2.5 rounded-xl font-bold text-sm transition-all active:scale-95`}
          >
            {confirmText}
          </button>
          <button
            onClick={onCancel}
            className="flex-1 border border-slate-700 text-slate-300 py-2.5 rounded-xl font-bold text-sm hover:bg-slate-800 transition-all active:scale-95"
          >
            {cancelText}
          </button>
        </div>
      </div>
    </div>
  );
};

export default ConfirmModal;
