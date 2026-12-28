import { Medication, NotificationSound } from '../types';

export function formatDateTime(ts: number, locale = 'en'): string {
  try {
    return new Intl.DateTimeFormat(locale, {
      month: 'short',
      day: 'numeric',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    }).format(new Date(ts));
  } catch {
    return new Date(ts).toLocaleString();
  }
}

export function formatDateShort(ts: number, locale = 'en'): string {
  try {
    return new Intl.DateTimeFormat(locale, {
      month: 'short',
      day: 'numeric',
    }).format(new Date(ts));
  } catch {
    return new Date(ts).toLocaleDateString();
  }
}

export function formatTime(ts: number, locale = 'en'): string {
  try {
    return new Intl.DateTimeFormat(locale, {
      hour: '2-digit',
      minute: '2-digit',
    }).format(new Date(ts));
  } catch {
    return new Date(ts).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  }
}

export function toDateTimeLocalValue(ts: number): string {
  const d = new Date(ts);
  const pad = (n: number) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
}

export function fromDateTimeLocalValue(val: string): number {
  const parsed = new Date(val).getTime();
  return Number.isNaN(parsed) ? Date.now() : parsed;
}

export function isSameDay(a: number, b: number): boolean {
  const da = new Date(a);
  const db = new Date(b);
  return (
    da.getFullYear() === db.getFullYear() &&
    da.getMonth() === db.getMonth() &&
    da.getDate() === db.getDate()
  );
}

export function getScheduledTimestampForToday(hhmm: string): number {
  const [hStr, mStr] = hhmm.split(':');
  const h = Number(hStr);
  const m = Number(mStr);
  const d = new Date();
  d.setHours(Number.isFinite(h) ? h : 8, Number.isFinite(m) ? m : 0, 0, 0);
  return d.getTime();
}

export interface StatusBadge {
  label: string;
  key: 'low' | 'normal' | 'elevated' | 'high';
  className: string;
}

export function classifyBloodPressure(systolic: number, diastolic: number): StatusBadge {
  if (systolic < 90 || diastolic < 60) {
    return {
      key: 'low',
      label: 'Low',
      className: 'bg-sky-100 text-sky-800 dark:bg-sky-900/40 dark:text-sky-300',
    };
  }
  if (systolic < 120 && diastolic < 80) {
    return {
      key: 'normal',
      label: 'Normal',
      className: 'bg-emerald-100 text-emerald-800 dark:bg-emerald-900/40 dark:text-emerald-300',
    };
  }
  if (systolic < 130 && diastolic < 80) {
    return {
      key: 'elevated',
      label: 'Elevated',
      className: 'bg-amber-100 text-amber-800 dark:bg-amber-900/40 dark:text-amber-300',
    };
  }
  if (systolic < 140 || diastolic < 90) {
    return {
      key: 'high',
      label: 'High (S1)',
      className: 'bg-orange-100 text-orange-800 dark:bg-orange-900/40 dark:text-orange-300',
    };
  }
  return {
    key: 'high',
    label: 'High (S2)',
    className: 'bg-rose-100 text-rose-800 dark:bg-rose-900/40 dark:text-rose-300',
  };
}

export function classifyBloodSugar(level: number): StatusBadge {
  if (level < 4.0) {
    return {
      key: 'low',
      label: 'Low',
      className: 'bg-sky-100 text-sky-800 dark:bg-sky-900/40 dark:text-sky-300',
    };
  }
  if (level <= 7.0) {
    return {
      key: 'normal',
      label: 'Normal',
      className: 'bg-emerald-100 text-emerald-800 dark:bg-emerald-900/40 dark:text-emerald-300',
    };
  }
  if (level <= 10.0) {
    return {
      key: 'elevated',
      label: 'Elevated',
      className: 'bg-amber-100 text-amber-800 dark:bg-amber-900/40 dark:text-amber-300',
    };
  }
  return {
    key: 'high',
    label: 'High',
    className: 'bg-rose-100 text-rose-800 dark:bg-rose-900/40 dark:text-rose-300',
  };
}

export function getDaysUntilPurchase(med: Medication): number {
  if (med.purchaseIntervalDays <= 0) return Infinity;
  const elapsedMs = Date.now() - med.lastPurchaseDate;
  const elapsedDays = Math.floor(elapsedMs / (1000 * 60 * 60 * 24));
  return med.purchaseIntervalDays - elapsedDays;
}

export function isLowStock(med: Medication): boolean {
  return med.stockQuantity <= med.minStockThreshold;
}

export function needsPurchaseSoon(med: Medication): boolean {
  if (med.purchaseIntervalDays <= 0) return false;
  return getDaysUntilPurchase(med) <= 5;
}

export function playNotificationPreview(sound: NotificationSound): void {
  if (sound === 'silent') return;
  try {
    const AudioCtx = window.AudioContext || (window as unknown as { webkitAudioContext: typeof AudioContext }).webkitAudioContext;
    if (!AudioCtx) return;
    const ctx = new AudioCtx();
    const osc = ctx.createOscillator();
    const gain = ctx.createGain();
    osc.connect(gain);
    gain.connect(ctx.destination);

    if (sound === 'chime') {
      osc.type = 'sine';
      osc.frequency.setValueAtTime(523.25, ctx.currentTime);
      osc.frequency.setValueAtTime(659.25, ctx.currentTime + 0.12);
      osc.frequency.setValueAtTime(783.99, ctx.currentTime + 0.24);
      gain.gain.setValueAtTime(0.12, ctx.currentTime);
      gain.gain.exponentialRampToValueAtTime(0.001, ctx.currentTime + 0.55);
      osc.start(ctx.currentTime);
      osc.stop(ctx.currentTime + 0.55);
    } else {
      osc.type = 'triangle';
      osc.frequency.setValueAtTime(660, ctx.currentTime);
      osc.frequency.setValueAtTime(880, ctx.currentTime + 0.15);
      gain.gain.setValueAtTime(0.12, ctx.currentTime);
      gain.gain.exponentialRampToValueAtTime(0.001, ctx.currentTime + 0.4);
      osc.start(ctx.currentTime);
      osc.stop(ctx.currentTime + 0.4);
    }
  } catch {
    // Ignore audio errors if blocked by browser autoplay policy
  }
}

export function downloadTextFile(filename: string, content: string, mime = 'application/xml;charset=utf-8'): void {
  const blob = new Blob([content], { type: mime });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  document.body.removeChild(a);
  URL.revokeObjectURL(url);
}
