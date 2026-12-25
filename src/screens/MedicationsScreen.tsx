import { useState } from 'react';
import {
  AlertTriangle,
  Bell,
  Edit3,
  Minus,
  Pill,
  Plus,
  ShoppingCart,
  Trash2,
} from 'lucide-react';
import { Modal } from '../components/Modal';
import { Translations } from '../i18n';
import { Medication } from '../types';
import {
  getDaysUntilPurchase,
  isLowStock,
  needsPurchaseSoon,
} from '../utils/health';

interface MedicationsScreenProps {
  medications: Medication[];
  t: Translations;
  onAdd: (med: Omit<Medication, 'id'>) => void;
  onUpdate: (med: Medication) => void;
  onDelete: (id: number) => void;
  onAdjustStock: (id: number, delta: number) => void;
  onRecordPurchase: (id: number) => void;
  onNotify: (msg: string) => void;
}

function defaultTimesForCount(count: number): string[] {
  const presets: Record<number, string[]> = {
    1: ['08:00'],
    2: ['08:00', '20:00'],
    3: ['08:00', '14:00', '20:00'],
    4: ['08:00', '12:00', '16:00', '20:00'],
    5: ['08:00', '11:00', '14:00', '17:00', '20:00'],
    6: ['07:00', '10:00', '13:00', '16:00', '19:00', '22:00'],
  };
  return presets[count] ?? presets[1];
}

export function MedicationsScreen({
  medications,
  t,
  onAdd,
  onUpdate,
  onDelete,
  onAdjustStock,
  onRecordPurchase,
  onNotify,
}: MedicationsScreenProps) {
  const [formOpen, setFormOpen] = useState(false);
  const [editing, setEditing] = useState<Medication | null>(null);
  const [deleteTarget, setDeleteTarget] = useState<Medication | null>(null);

  const [name, setName] = useState('');
  const [dosage, setDosage] = useState('');
  const [timesPerDay, setTimesPerDay] = useState(1);
  const [stockQuantity, setStockQuantity] = useState('30');
  const [minStockThreshold, setMinStockThreshold] = useState('5');
  const [purchaseIntervalDays, setPurchaseIntervalDays] = useState('30');
  const [reminderEnabled, setReminderEnabled] = useState(true);
  const [reminderTimes, setReminderTimes] = useState<string[]>(['08:00']);
  const [error, setError] = useState('');

  const openNew = () => {
    setEditing(null);
    setName('');
    setDosage('');
    setTimesPerDay(1);
    setStockQuantity('30');
    setMinStockThreshold('5');
    setPurchaseIntervalDays('30');
    setReminderEnabled(true);
    setReminderTimes(['08:00']);
    setError('');
    setFormOpen(true);
  };

  const openEdit = (med: Medication) => {
    setEditing(med);
    setName(med.name);
    setDosage(med.dosage);
    setTimesPerDay(med.timesPerDay);
    setStockQuantity(String(med.stockQuantity));
    setMinStockThreshold(String(med.minStockThreshold));
    setPurchaseIntervalDays(String(med.purchaseIntervalDays));
    setReminderEnabled(med.reminderEnabled);
    setReminderTimes(
      med.reminderTimes.length > 0 ? [...med.reminderTimes] : defaultTimesForCount(med.timesPerDay)
    );
    setError('');
    setFormOpen(true);
  };

  const handleTimesCountChange = (count: number) => {
    const clamped = Math.max(1, Math.min(6, count));
    setTimesPerDay(clamped);
    setReminderTimes((prev) => {
      const base = defaultTimesForCount(clamped);
      return base.map((def, idx) => prev[idx] ?? def);
    });
  };

  const handleSave = (e: React.FormEvent) => {
    e.preventDefault();
    if (!name.trim()) {
      setError('Medication name is required.');
      return;
    }
    const payload = {
      name: name.trim(),
      dosage: dosage.trim(),
      timesPerDay,
      stockQuantity: Math.max(0, Math.round(Number(stockQuantity) || 0)),
      minStockThreshold: Math.max(0, Math.round(Number(minStockThreshold) || 0)),
      lastPurchaseDate: editing ? editing.lastPurchaseDate : Date.now(),
      purchaseIntervalDays: Math.max(0, Math.round(Number(purchaseIntervalDays) || 0)),
      reminderEnabled,
      reminderTimes: reminderTimes.slice(0, timesPerDay),
    };
    if (editing) {
      onUpdate({ ...editing, ...payload });
    } else {
      onAdd(payload);
    }
    setFormOpen(false);
    onNotify(`${editing ? t.commonSave : t.medAdd}: ${payload.name}`);
  };

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <p className="text-sm text-slate-600 dark:text-slate-300">
          {medications.length} {t.homeMedications.toLowerCase()}
        </p>
        <button
          type="button"
          onClick={openNew}
          className="px-4 py-2.5 rounded-xl bg-[#6200EE] hover:bg-[#5000C8] dark:bg-[#7c3aed] text-white text-sm font-medium shadow-sm flex items-center gap-1.5"
        >
          <Plus className="w-4 h-4" />
          {t.medAdd}
        </button>
      </div>

      {medications.length === 0 ? (
        <div className="rounded-2xl border border-dashed border-slate-300 dark:border-slate-700 p-10 text-center text-sm text-slate-500 dark:text-slate-400">
          <Pill className="w-8 h-8 mx-auto mb-2 opacity-50" />
          <p>{t.medNoData}</p>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {medications.map((med) => {
            const low = isLowStock(med);
            const buySoon = needsPurchaseSoon(med);
            const daysLeft = getDaysUntilPurchase(med);
            const stockTarget = Math.max(med.minStockThreshold * 4, med.stockQuantity, 10);
            const pct = Math.min(100, Math.round((med.stockQuantity / stockTarget) * 100));

            return (
              <div
                key={med.id}
                className={`rounded-2xl bg-white dark:bg-[#1e1b29] border p-5 shadow-sm flex flex-col gap-3.5 ${
                  low
                    ? 'border-amber-300 dark:border-amber-700/70'
                    : buySoon
                    ? 'border-rose-300 dark:border-rose-700/70'
                    : 'border-slate-200 dark:border-slate-700/70'
                }`}
              >
                <div className="flex items-start justify-between gap-2">
                  <div>
                    <h3 className="font-semibold text-base">{med.name}</h3>
                    <p className="text-xs text-slate-500 dark:text-slate-400 mt-0.5">
                      {med.dosage || '—'} · {med.timesPerDay}× / day
                    </p>
                  </div>
                  <div className="flex items-center gap-1">
                    <button
                      type="button"
                      onClick={() => openEdit(med)}
                      aria-label={t.commonEdit}
                      className="p-2 rounded-lg text-slate-500 hover:bg-slate-100 dark:hover:bg-slate-800"
                    >
                      <Edit3 className="w-4 h-4" />
                    </button>
                    <button
                      type="button"
                      onClick={() => setDeleteTarget(med)}
                      aria-label={t.commonDelete}
                      className="p-2 rounded-lg text-slate-500 hover:bg-rose-50 hover:text-rose-600 dark:hover:bg-rose-950/40"
                    >
                      <Trash2 className="w-4 h-4" />
                    </button>
                  </div>
                </div>

                {/* Alerts badges */}
                {(low || buySoon) && (
                  <div className="flex flex-wrap gap-2">
                    {low && (
                      <span className="inline-flex items-center gap-1 text-xs font-medium px-2.5 py-1 rounded-full bg-amber-100 text-amber-800 dark:bg-amber-900/40 dark:text-amber-300">
                        <AlertTriangle className="w-3.5 h-3.5" />
                        {t.homeLowStockAlert}
                      </span>
                    )}
                    {buySoon && (
                      <span className="inline-flex items-center gap-1 text-xs font-medium px-2.5 py-1 rounded-full bg-rose-100 text-rose-800 dark:bg-rose-900/40 dark:text-rose-300">
                        <ShoppingCart className="w-3.5 h-3.5" />
                        {daysLeft <= 0 ? t.medTimeToBuy : `${t.medPurchaseIn} ${daysLeft}d`}
                      </span>
                    )}
                  </div>
                )}

                {/* Stock bar + controls */}
                <div className="space-y-2">
                  <div className="flex items-center justify-between text-xs">
                    <span className="text-slate-600 dark:text-slate-300 font-medium">
                      {t.medInStock}: <strong className="text-slate-900 dark:text-white">{med.stockQuantity}</strong> {t.medRemaining}
                    </span>
                    <div className="flex items-center gap-1">
                      <button
                        type="button"
                        onClick={() => onAdjustStock(med.id, -1)}
                        aria-label="Decrease stock"
                        className="w-7 h-7 rounded-lg bg-slate-100 dark:bg-slate-800 flex items-center justify-center hover:bg-slate-200 dark:hover:bg-slate-700"
                      >
                        <Minus className="w-3.5 h-3.5" />
                      </button>
                      <button
                        type="button"
                        onClick={() => onAdjustStock(med.id, 1)}
                        aria-label="Increase stock"
                        className="w-7 h-7 rounded-lg bg-slate-100 dark:bg-slate-800 flex items-center justify-center hover:bg-slate-200 dark:hover:bg-slate-700"
                      >
                        <Plus className="w-3.5 h-3.5" />
                      </button>
                    </div>
                  </div>
                  <div className="h-2 rounded-full bg-slate-100 dark:bg-slate-800 overflow-hidden">
                    <div
                      className={`h-full rounded-full transition-all ${
                        low ? 'bg-amber-500' : 'bg-[#018786] dark:bg-[#03DAC5]'
                      }`}
                      style={{ width: `${pct}%` }}
                    />
                  </div>
                </div>

                {/* Purchase interval & reminder chips */}
                <div className="flex items-center justify-between gap-2 flex-wrap pt-1 border-t border-slate-100 dark:border-slate-800">
                  <div className="flex items-center gap-1.5 flex-wrap text-xs text-slate-500 dark:text-slate-400">
                    {med.reminderEnabled && med.reminderTimes.length > 0 && (
                      <span className="inline-flex items-center gap-1 text-[#6200EE] dark:text-[#BB86FC] font-medium">
                        <Bell className="w-3.5 h-3.5" />
                        {med.reminderTimes.join(', ')}
                      </span>
                    )}
                    {med.purchaseIntervalDays > 0 && !buySoon && (
                      <span>
                        {t.medPurchaseIn} {daysLeft}d
                      </span>
                    )}
                  </div>
                  <button
                    type="button"
                    onClick={() => {
                      onRecordPurchase(med.id);
                      onNotify(`${t.medRefill}: ${med.name}`);
                    }}
                    className="text-xs font-medium px-2.5 py-1 rounded-lg bg-slate-100 hover:bg-[#018786]/15 hover:text-[#018786] dark:bg-slate-800 dark:hover:bg-[#03DAC5]/20 dark:hover:text-[#03DAC5] transition-colors flex items-center gap-1"
                  >
                    <ShoppingCart className="w-3.5 h-3.5" />
                    {t.medRefill}
                  </button>
                </div>
              </div>
            );
          })}
        </div>
      )}

      {/* Add / Edit Medication Modal */}
      <Modal
        open={formOpen}
        title={editing ? t.medEdit : t.medAdd}
        onClose={() => setFormOpen(false)}
      >
        <form onSubmit={handleSave} className="space-y-4">
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            <div>
              <label className="block text-sm font-medium mb-1">{t.medName}</label>
              <input
                type="text"
                required
                value={name}
                onChange={(e) => setName(e.target.value)}
                placeholder={t.medNameHint}
                className="w-full rounded-xl border border-slate-300 dark:border-slate-600 bg-slate-50 dark:bg-slate-900/60 px-3.5 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-[#6200EE]/50"
              />
            </div>
            <div>
              <label className="block text-sm font-medium mb-1">{t.medDosage}</label>
              <input
                type="text"
                value={dosage}
                onChange={(e) => setDosage(e.target.value)}
                placeholder={t.medDosageHint}
                className="w-full rounded-xl border border-slate-300 dark:border-slate-600 bg-slate-50 dark:bg-slate-900/60 px-3.5 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-[#6200EE]/50"
              />
            </div>
          </div>

          <div className="rounded-xl bg-slate-50 dark:bg-slate-900/50 p-3.5 space-y-3">
            <p className="text-xs font-semibold text-slate-600 dark:text-slate-300 uppercase tracking-wider">
              {t.medStock}
            </p>
            <div className="grid grid-cols-3 gap-2.5">
              <div>
                <label className="block text-xs text-slate-600 dark:text-slate-400 mb-1">
                  {t.medCurrentStock}
                </label>
                <input
                  type="number"
                  min={0}
                  value={stockQuantity}
                  onChange={(e) => setStockQuantity(e.target.value)}
                  className="w-full rounded-xl border border-slate-300 dark:border-slate-600 bg-white dark:bg-slate-900 px-3 py-2 text-sm tabular-nums"
                />
              </div>
              <div>
                <label className="block text-xs text-slate-600 dark:text-slate-400 mb-1">
                  {t.medLowThreshold}
                </label>
                <input
                  type="number"
                  min={0}
                  value={minStockThreshold}
                  onChange={(e) => setMinStockThreshold(e.target.value)}
                  className="w-full rounded-xl border border-slate-300 dark:border-slate-600 bg-white dark:bg-slate-900 px-3 py-2 text-sm tabular-nums"
                />
              </div>
              <div>
                <label className="block text-xs text-slate-600 dark:text-slate-400 mb-1">
                  {t.medPurchaseInterval}
                </label>
                <input
                  type="number"
                  min={0}
                  value={purchaseIntervalDays}
                  onChange={(e) => setPurchaseIntervalDays(e.target.value)}
                  className="w-full rounded-xl border border-slate-300 dark:border-slate-600 bg-white dark:bg-slate-900 px-3 py-2 text-sm tabular-nums"
                />
              </div>
            </div>
          </div>

          <div className="rounded-xl bg-slate-50 dark:bg-slate-900/50 p-3.5 space-y-3">
            <div className="flex items-center justify-between">
              <span className="text-sm font-medium">{t.medEnableReminders}</span>
              <button
                type="button"
                role="switch"
                aria-checked={reminderEnabled}
                onClick={() => setReminderEnabled((v) => !v)}
                className={`relative w-11 h-6 rounded-full transition-colors ${
                  reminderEnabled ? 'bg-[#6200EE] dark:bg-[#BB86FC]' : 'bg-slate-300 dark:bg-slate-700'
                }`}
              >
                <span
                  className={`block w-5 h-5 rounded-full bg-white shadow transform transition-transform ${
                    reminderEnabled ? 'translate-x-5.5' : 'translate-x-0.5'
                  }`}
                />
              </button>
            </div>

            {reminderEnabled && (
              <>
                <div className="flex items-center justify-between">
                  <span className="text-xs text-slate-600 dark:text-slate-400">{t.medTimesPerDay}</span>
                  <div className="flex items-center gap-2">
                    <button
                      type="button"
                      onClick={() => handleTimesCountChange(timesPerDay - 1)}
                      className="w-7 h-7 rounded-lg border border-slate-300 dark:border-slate-600 flex items-center justify-center"
                    >
                      <Minus className="w-3.5 h-3.5" />
                    </button>
                    <span className="w-5 text-center text-sm font-semibold tabular-nums">{timesPerDay}</span>
                    <button
                      type="button"
                      onClick={() => handleTimesCountChange(timesPerDay + 1)}
                      className="w-7 h-7 rounded-lg border border-slate-300 dark:border-slate-600 flex items-center justify-center"
                    >
                      <Plus className="w-3.5 h-3.5" />
                    </button>
                  </div>
                </div>
                <div className="grid grid-cols-2 sm:grid-cols-3 gap-2">
                  {reminderTimes.slice(0, timesPerDay).map((time, idx) => (
                    <div key={idx}>
                      <label className="block text-[11px] text-slate-500 mb-0.5">
                        {t.medReminderTime} {idx + 1}
                      </label>
                      <input
                        type="time"
                        value={time}
                        onChange={(e) => {
                          const next = [...reminderTimes];
                          next[idx] = e.target.value;
                          setReminderTimes(next);
                        }}
                        className="w-full rounded-lg border border-slate-300 dark:border-slate-600 bg-white dark:bg-slate-900 px-2.5 py-1.5 text-sm tabular-nums"
                      />
                    </div>
                  ))}
                </div>
              </>
            )}
          </div>

          {error && <p className="text-xs text-rose-600 dark:text-rose-400">{error}</p>}

          <div className="flex justify-end gap-2 pt-2">
            <button
              type="button"
              onClick={() => setFormOpen(false)}
              className="px-4 py-2 rounded-xl text-sm font-medium text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800"
            >
              {t.commonCancel}
            </button>
            <button
              type="submit"
              className="px-5 py-2 rounded-xl text-sm font-medium bg-[#6200EE] hover:bg-[#5000C8] dark:bg-[#7c3aed] text-white"
            >
              {t.commonSave}
            </button>
          </div>
        </form>
      </Modal>

      {/* Delete Confirm Modal */}
      <Modal
        open={Boolean(deleteTarget)}
        title={t.commonDelete}
        onClose={() => setDeleteTarget(null)}
        maxWidth="max-w-sm"
      >
        <p className="text-sm text-slate-700 dark:text-slate-300">
          {deleteTarget?.name}
        </p>
        <p className="text-xs text-rose-600 dark:text-rose-400 mt-1">{t.bpCannotUndo}</p>
        <div className="flex justify-end gap-2 mt-5">
          <button
            type="button"
            onClick={() => setDeleteTarget(null)}
            className="px-4 py-2 rounded-xl text-sm font-medium text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800"
          >
            {t.commonCancel}
          </button>
          <button
            type="button"
            onClick={() => {
              if (deleteTarget) onDelete(deleteTarget.id);
              setDeleteTarget(null);
            }}
            className="px-4 py-2 rounded-xl text-sm font-medium bg-rose-600 hover:bg-rose-700 text-white"
          >
            {t.commonDelete}
          </button>
        </div>
      </Modal>
    </div>
  );
}
