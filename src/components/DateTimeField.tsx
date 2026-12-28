import { CalendarClock } from 'lucide-react';
import { fromDateTimeLocalValue, toDateTimeLocalValue } from '../utils/health';

interface DateTimeFieldProps {
  label: string;
  value: number;
  onChange: (timestamp: number) => void;
}

export function DateTimeField({ label, value, onChange }: DateTimeFieldProps) {
  return (
    <div>
      <label className="flex items-center gap-1.5 text-sm font-medium text-slate-700 dark:text-slate-300 mb-1.5">
        <CalendarClock className="w-4 h-4 text-[#6200EE] dark:text-[#BB86FC]" />
        {label}
      </label>
      <input
        type="datetime-local"
        value={toDateTimeLocalValue(value)}
        onChange={(e) => onChange(fromDateTimeLocalValue(e.target.value))}
        className="w-full rounded-xl border border-slate-300 dark:border-slate-600 bg-slate-50 dark:bg-slate-900/60 px-3.5 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-[#6200EE]/50 dark:focus:ring-[#BB86FC]/50"
      />
    </div>
  );
}
