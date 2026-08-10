// Shared className tokens so field labels, hints and inline validation
// errors stay visually consistent across all data-entry forms.

// Standard field label used across Vessel/Manpower entry forms.
export const LABEL_CLASS = 'text-xs text-slate-400 mb-2 block uppercase font-bold';

// Smaller label variant used in EmployeeMasterFile / MonthlyReport filters.
export const LABEL_CLASS_SM = 'text-[10px] uppercase font-black tracking-widest text-slate-500 mb-2 block';

// Inline field-level validation error — bold, same size as the field's label.
export const fieldErrorClass = (labelSizeClass = 'text-xs') =>
  `${labelSizeClass} font-bold text-red-400 mt-1`;

export const FIELD_ERROR_CLASS = fieldErrorClass('text-xs');
export const FIELD_ERROR_CLASS_SM = fieldErrorClass('text-[10px]');

// Zero-pads a single-digit numeric gang/hatch value ("8" -> "08"). Any
// value containing a letter, or already 2+ chars, is returned unchanged.
export const normalizeHatch = (value) => {
  const v = (value ?? '').toString().trim();
  return /^[0-9]$/.test(v) ? `0${v}` : v;
};

// Section title placed above every data-entry form's "ADD ... ENTRY" heading.
export const PageKicker = ({ children = 'Target Bonus For Conventional Cargo' }) => (
  <p className="text-sm font-black uppercase tracking-widest text-cyan-400 mb-3">
    {children}
  </p>
);
