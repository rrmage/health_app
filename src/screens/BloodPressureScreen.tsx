import { useEffect, useMemo, useState } from 'react';
import {
  Activity,
  Edit3,
  HeartPulse,
  Plus,
  Search,
  Trash2,
} from 'lucide-react';
import {
  CartesianGrid,
  Line,
  LineChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import { DateTimeField } from '../components/DateTimeField';
import { Modal } from '../components/Modal';
import { Translations } from '../i18n';
import { BloodPressureMeasurement } from '../types';
import {
  classifyBloodPressure,
  formatDateShort,
  formatDateTime,
} from '../utils/health';

interface BloodPressureScreenProps {
  items: BloodPressureMeasurement[];
  t: Translations;
  locale: string;
  openAddTrigger: number;
  onAdd: (entry: Omit<BloodPressureMeasurement, 'id'>) => void;
  onUpdate: (entry: BloodPressureMeasurement) => void;
  onDelete: (id: number) => void;
  onDeleteOld: (days: number) => number;
  onNotify: (msg: string) => void;
}

export function BloodPressureScreen({
  items,
  t,
  locale,
  openAddTrigger,
  onAdd,
  onUpdate,
  onDelete,
  onDeleteOld,
  onNotify,
}: BloodPressureScreenProps) {
  const [search, setSearch] = useState('');
  const [editing, setEditing] = useState<BloodPressureMeasurement | null>(null);
  const [formOpen, setFormOpen] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState<BloodPressureMeasurement | null>(null);
  const [cleanupOpen, setCleanupOpen] = useState(false);
  const [cleanupDays, setCleanupDays] = useState('30');

  const [systolic, setSystolic] = useState('120');
  const [diastolic, setDiastolic] = useState('80');
  const [pulse, setPulse] = useState('72');
  const [timestamp, setTimestamp] = useState(Date.now());
  const [note, setNote] = useState('');
  const [medicationNote, setMedicationNote] = useState('');
  const [error, setError] = useState('');

  const openNew = () => {
    setEditing(null);
    setSystolic('120');
    setDiastolic('80');
    setPulse('72');
    setTimestamp(Date.now());
    setNote('');
    setMedicationNote('');
    setError('');
    setFormOpen(true);
  };

  useEffect(() => {
    if (openAddTrigger > 0) openNew();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [openAddTrigger]);

  const openEdit = (m: BloodPressureMeasurement) => {
    setEditing(m);
    setSystolic(String(m.systolic));
    setDiastolic(String(m.diastolic));
    setPulse(String(m.pulse));
    setTimestamp(m.timestamp);
    setNote(m.note);
    setMedicationNote(m.medicationNote);
    setError('');
    setFormOpen(true);
  };

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase();
    if (!q) return items;
    return items.filter(
      (m) =>
        m.note.toLowerCase().includes(q) ||
        m.medicationNote.toLowerCase().includes(q) ||
        `${m.systolic}/${m.diastolic}`.includes(q)
    );
  }, [items, search]);

  const chartData = useMemo(() => {
    return [...items]
      .slice(0, 20)
      .reverse()
      .map((m) => ({
        date: formatDateShort(m.timestamp, locale),
        systolic: m.systolic,
        diastolic: m.diastolic,
        pulse: m.pulse,
      }));
  }, [items, locale]);

  const handleSave = (e: React.FormEvent) => {
    e.preventDefault();
    const sys = Number(systolic);
    const dia = Number(diastolic);
    const pul = Number(pulse);
    if (!Number.isFinite(sys) || sys < 50 || sys > 300) {
      setError('Systolic must be between 50 and 300 mmHg.');
      return;
    }
    if (!Number.isFinite(dia) || dia < 30 || dia > 200) {
      setError('Diastolic must be between 30 and 200 mmHg.');
      return;
    }
    if (!Number.isFinite(pul) || pul < 30 || pul > 250) {
      setError('Pulse must be between 30 and 250 bpm.');
      return;
    }

    if (editing) {
      onUpdate({
        ...editing,
        systolic: Math.round(sys),
        diastolic: Math.round(dia),
        pulse: Math.round(pul),
        timestamp,
        note: note.trim(),
        medicationNote: medicationNote.trim(),
      });
    } else {
      onAdd({
        systolic: Math.round(sys),
        diastolic: Math.round(dia),
        pulse: Math.round(pul),
        timestamp,
        note: note.trim(),
        medicationNote: medicationNote.trim(),
      });
    }
    setFormOpen(false);
    onNotify(editing ? `${t.commonSave}: ${sys}/${dia}` : `${t.bpAdd}: ${sys}/${dia}`);
  };

  return (
    <div className="space-y-4">
      {/* Toolbar */}
      <div className="flex flex-col sm:flex-row gap-2.5">
        <div className="relative flex-1">
          <Search className="w-4 h-4 text-slate-400 absolute left-3.5 top-1/2 -translate-y-1/2" />
          <input
            type="text"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder={t.commonSearch}
            className="w-full pl-9 pr-3 py-2.5 rounded-xl bg-white dark:bg-[#1e1b29] border border-slate-200 dark:border-slate-700/70 text-sm focus:outline-none focus:ring-2 focus:ring-[#6200EE]/40"
          />
        </div>
        <div className="flex gap-2">
          {items.length > 0 && (
            <button
              type="button"
              onClick={() => setCleanupOpen(true)}
              className="px-3.5 py-2.5 rounded-xl bg-white dark:bg-[#1e1b29] border border-slate-200 dark:border-slate-700/70 text-sm font-medium text-slate-700 dark:text-slate-200 hover:bg-rose-50 hover:text-rose-700 hover:border-rose-200 dark:hover:bg-rose-950/30 dark:hover:text-rose-300 transition-colors flex items-center gap-1.5"
            >
              <Trash2 className="w-4 h-4" />
              <span className="hidden sm:inline">{t.bpDeleteOld}</span>
            </button>
          )}
          <button
            type="button"
            onClick={openNew}
            className="px-4 py-2.5 rounded-xl bg-[#6200EE] hover:bg-[#5000C8] dark:bg-[#7c3aed] text-white text-sm font-medium shadow-sm transition-colors flex items-center gap-1.5"
          >
            <Plus className="w-4 h-4" />
            {t.bpAdd}
          </button>
        </div>
      </div>

      {/* Trend Chart */}
      {chartData.length >= 2 && (
        <div className="rounded-2xl bg-white dark:bg-[#1e1b29] border border-slate-200 dark:border-slate-700/70 p-4 shadow-sm">
          <p className="text-xs font-semibold text-slate-500 dark:text-slate-400 uppercase tracking-wider mb-3">
            {t.commonTrend} (mmHg)
          </p>
          <div className="h-52 w-full">
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={chartData} margin={{ top: 5, right: 12, left: -16, bottom: 0 }}>
                <CartesianGrid strokeDasharray="3 3" strokeOpacity={0.2} />
                <XAxis dataKey="date" tick={{ fontSize: 11 }} />
                <YAxis domain={['auto', 'auto']} tick={{ fontSize: 11 }} />
                <Tooltip
                  contentStyle={{
                    borderRadius: 12,
                    border: '1px solid rgba(148,163,184,0.3)',
                    fontSize: 12,
                  }}
                />
                <Line
                  type="monotone"
                  dataKey="systolic"
                  name={t.bpSystolic}
                  stroke="#6200EE"
                  strokeWidth={2.5}
                  dot={{ r: 3 }}
                />
                <Line
                  type="monotone"
                  dataKey="diastolic"
                  name={t.bpDiastolic}
                  stroke="#018786"
                  strokeWidth={2.5}
                  dot={{ r: 3 }}
                />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </div>
      )}

      {/* List */}
      {filtered.length === 0 ? (
        <div className="rounded-2xl border border-dashed border-slate-300 dark:border-slate-700 p-10 text-center text-sm text-slate-500 dark:text-slate-400">
          <HeartPulse className="w-8 h-8 mx-auto mb-2 opacity-50" />
          <p>{t.bpNoData}</p>
        </div>
      ) : (
        <div className="space-y-2.5">
          {filtered.map((m) => {
            const status = classifyBloodPressure(m.systolic, m.diastolic);
            return (
              <div
                key={m.id}
                className="rounded-2xl bg-white dark:bg-[#1e1b29] border border-slate-200 dark:border-slate-700/70 p-4 flex items-start gap-4 shadow-sm"
              >
                <div className="flex-1 min-w-0">
                  <div className="flex items-center gap-2.5 flex-wrap">
                    <span className="text-xl font-bold tabular-nums">
                      {m.systolic}/{m.diastolic}
                    </span>
                    <span className="text-xs text-slate-500">mmHg</span>
                    <span className={`text-xs font-medium px-2.5 py-0.5 rounded-full ${status.className}`}>
                      {status.label}
                    </span>
                    <span className="flex items-center gap-1 text-xs text-slate-600 dark:text-slate-300">
                      <Activity className="w-3.5 h-3.5 text-rose-500" />
                      {m.pulse} bpm
                    </span>
                  </div>
                  <p className="text-xs text-slate-500 dark:text-slate-400 mt-1">
                    {formatDateTime(m.timestamp, locale)}
                  </p>
                  {(m.note || m.medicationNote) && (
                    <div className="mt-2 space-y-0.5 text-xs text-slate-600 dark:text-slate-300">
                      {m.note && <p>{m.note}</p>}
                      {m.medicationNote && (
                        <p className="text-[#6200EE] dark:text-[#BB86FC]">{m.medicationNote}</p>
                      )}
                    </div>
                  )}
                </div>
                <div className="flex items-center gap-1 shrink-0">
                  <button
                    type="button"
                    onClick={() => openEdit(m)}
                    aria-label={t.commonEdit}
                    className="p-2 rounded-lg text-slate-500 hover:bg-slate-100 hover:text-slate-800 dark:hover:bg-slate-800 dark:hover:text-white"
                  >
                    <Edit3 className="w-4 h-4" />
                  </button>
                  <button
                    type="button"
                    onClick={() => setDeleteTarget(m)}
                    aria-label={t.commonDelete}
                    className="p-2 rounded-lg text-slate-500 hover:bg-rose-50 hover:text-rose-600 dark:hover:bg-rose-950/40 dark:hover:text-rose-400"
                  >
                    <Trash2 className="w-4 h-4" />
                  </button>
                </div>
              </div>
            );
          })}
        </div>
      )}

      {/* Add / Edit Modal */}
      <Modal
        open={formOpen}
        title={editing ? t.bpEdit : t.bpAdd}
        onClose={() => setFormOpen(false)}
      >
        <form onSubmit={handleSave} className="space-y-4">
          <div className="grid grid-cols-3 gap-3">
            <div>
              <label className="block text-xs font-medium text-slate-600 dark:text-slate-300 mb-1">
                {t.bpSystolic}
              </label>
              <input
                type="number"
                inputMode="numeric"
                required
                value={systolic}
                onChange={(e) => setSystolic(e.target.value)}
                className="w-full rounded-xl border border-slate-300 dark:border-slate-600 bg-slate-50 dark:bg-slate-900/60 px-3 py-2.5 text-sm font-semibold tabular-nums focus:outline-none focus:ring-2 focus:ring-[#6200EE]/50"
              />
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-600 dark:text-slate-300 mb-1">
                {t.bpDiastolic}
              </label>
              <input
                type="number"
                inputMode="numeric"
                required
                value={diastolic}
                onChange={(e) => setDiastolic(e.target.value)}
                className="w-full rounded-xl border border-slate-300 dark:border-slate-600 bg-slate-50 dark:bg-slate-900/60 px-3 py-2.5 text-sm font-semibold tabular-nums focus:outline-none focus:ring-2 focus:ring-[#6200EE]/50"
              />
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-600 dark:text-slate-300 mb-1">
                {t.bpPulse}
              </label>
              <input
                type="number"
                inputMode="numeric"
                required
                value={pulse}
                onChange={(e) => setPulse(e.target.value)}
                className="w-full rounded-xl border border-slate-300 dark:border-slate-600 bg-slate-50 dark:bg-slate-900/60 px-3 py-2.5 text-sm font-semibold tabular-nums focus:outline-none focus:ring-2 focus:ring-[#6200EE]/50"
              />
            </div>
          </div>

          <DateTimeField label={t.bpMeasurementTime} value={timestamp} onChange={setTimestamp} />

          <div>
            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-1">
              {t.bpNote}
            </label>
            <input
              type="text"
              value={note}
              onChange={(e) => setNote(e.target.value)}
              placeholder={t.bpNoteHint}
              className="w-full rounded-xl border border-slate-300 dark:border-slate-600 bg-slate-50 dark:bg-slate-900/60 px-3.5 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-[#6200EE]/50"
            />
          </div>

          <div>
            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-1">
              {t.bpMedNote}
            </label>
            <input
              type="text"
              value={medicationNote}
              onChange={(e) => setMedicationNote(e.target.value)}
              className="w-full rounded-xl border border-slate-300 dark:border-slate-600 bg-slate-50 dark:bg-slate-900/60 px-3.5 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-[#6200EE]/50"
            />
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
        <p className="text-sm text-slate-700 dark:text-slate-300">{t.bpDeleteConfirm}</p>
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

      {/* Delete Old Records Modal */}
      <Modal
        open={cleanupOpen}
        title={t.bpDeleteOld}
        onClose={() => setCleanupOpen(false)}
        maxWidth="max-w-sm"
      >
        <p className="text-sm text-slate-700 dark:text-slate-300 mb-3">{t.bpDeleteDays}</p>
        <div className="flex items-center gap-2">
          <input
            type="number"
            min={1}
            value={cleanupDays}
            onChange={(e) => setCleanupDays(e.target.value)}
            className="w-28 rounded-xl border border-slate-300 dark:border-slate-600 bg-slate-50 dark:bg-slate-900/60 px-3 py-2 text-sm tabular-nums"
          />
          <span className="text-sm text-slate-600 dark:text-slate-300">{t.bpDays}</span>
        </div>
        <p className="text-xs text-rose-600 dark:text-rose-400 mt-2">{t.bpCannotUndo}</p>
        <div className="flex justify-end gap-2 mt-5">
          <button
            type="button"
            onClick={() => setCleanupOpen(false)}
            className="px-4 py-2 rounded-xl text-sm font-medium text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800"
          >
            {t.commonCancel}
          </button>
          <button
            type="button"
            onClick={() => {
              const days = Math.max(1, Number(cleanupDays) || 30);
              const removed = onDeleteOld(days);
              setCleanupOpen(false);
              onNotify(`${removed} record(s) deleted`);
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
