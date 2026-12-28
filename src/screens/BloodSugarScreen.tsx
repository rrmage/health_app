import { useEffect, useMemo, useState } from 'react';
import {
  Droplet,
  Edit3,
  Plus,
  Search,
  Trash2,
  Utensils,
} from 'lucide-react';
import {
  CartesianGrid,
  Line,
  LineChart,
  ReferenceArea,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import { DateTimeField } from '../components/DateTimeField';
import { Modal } from '../components/Modal';
import { Translations } from '../i18n';
import { BloodSugarMeasurement, SugarMeasurementType } from '../types';
import {
  classifyBloodSugar,
  formatDateShort,
  formatDateTime,
} from '../utils/health';

interface BloodSugarScreenProps {
  items: BloodSugarMeasurement[];
  t: Translations;
  locale: string;
  openAddTrigger: number;
  onAdd: (entry: Omit<BloodSugarMeasurement, 'id'>) => void;
  onUpdate: (entry: BloodSugarMeasurement) => void;
  onDelete: (id: number) => void;
  onDeleteOld: (days: number) => number;
  onNotify: (msg: string) => void;
}

const SUGAR_TYPES: SugarMeasurementType[] = ['FASTING', 'BEFORE_MEAL', 'AFTER_MEAL', 'RANDOM'];

export function BloodSugarScreen({
  items,
  t,
  locale,
  openAddTrigger,
  onAdd,
  onUpdate,
  onDelete,
  onDeleteOld,
  onNotify,
}: BloodSugarScreenProps) {
  const [search, setSearch] = useState('');
  const [typeFilter, setTypeFilter] = useState<SugarMeasurementType | 'ALL'>('ALL');
  const [formOpen, setFormOpen] = useState(false);
  const [editing, setEditing] = useState<BloodSugarMeasurement | null>(null);
  const [deleteTarget, setDeleteTarget] = useState<BloodSugarMeasurement | null>(null);
  const [cleanupOpen, setCleanupOpen] = useState(false);
  const [cleanupDays, setCleanupDays] = useState('30');

  const [glucoseLevel, setGlucoseLevel] = useState('5.5');
  const [measurementType, setMeasurementType] = useState<SugarMeasurementType>('FASTING');
  const [timestamp, setTimestamp] = useState(Date.now());
  const [foodNote, setFoodNote] = useState('');
  const [breadUnits, setBreadUnits] = useState('0');
  const [medicationNote, setMedicationNote] = useState('');
  const [note, setNote] = useState('');
  const [error, setError] = useState('');

  const typeLabel = (type: SugarMeasurementType) => {
    switch (type) {
      case 'FASTING':
        return t.bsFasting;
      case 'BEFORE_MEAL':
        return t.bsBeforeMeal;
      case 'AFTER_MEAL':
        return t.bsAfterMeal;
      case 'RANDOM':
        return t.bsRandom;
    }
  };

  const openNew = () => {
    setEditing(null);
    setGlucoseLevel('5.5');
    setMeasurementType('FASTING');
    setTimestamp(Date.now());
    setFoodNote('');
    setBreadUnits('0');
    setMedicationNote('');
    setNote('');
    setError('');
    setFormOpen(true);
  };

  useEffect(() => {
    if (openAddTrigger > 0) openNew();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [openAddTrigger]);

  const openEdit = (s: BloodSugarMeasurement) => {
    setEditing(s);
    setGlucoseLevel(String(s.glucoseLevel));
    setMeasurementType(s.measurementType);
    setTimestamp(s.timestamp);
    setFoodNote(s.foodNote);
    setBreadUnits(String(s.breadUnits));
    setMedicationNote(s.medicationNote);
    setNote(s.note);
    setError('');
    setFormOpen(true);
  };

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase();
    return items.filter((s) => {
      if (typeFilter !== 'ALL' && s.measurementType !== typeFilter) return false;
      if (!q) return true;
      return (
        s.note.toLowerCase().includes(q) ||
        s.foodNote.toLowerCase().includes(q) ||
        s.medicationNote.toLowerCase().includes(q) ||
        String(s.glucoseLevel).includes(q)
      );
    });
  }, [items, search, typeFilter]);

  const chartData = useMemo(() => {
    return [...filtered]
      .slice(0, 20)
      .reverse()
      .map((s) => ({
        date: formatDateShort(s.timestamp, locale),
        glucose: s.glucoseLevel,
      }));
  }, [filtered, locale]);

  const handleSave = (e: React.FormEvent) => {
    e.preventDefault();
    const level = Number(glucoseLevel.replace(',', '.'));
    const xe = Number(breadUnits.replace(',', '.')) || 0;
    if (!Number.isFinite(level) || level < 0.5 || level > 40) {
      setError('Glucose level must be between 0.5 and 40.0 mmol/L.');
      return;
    }
    if (xe < 0 || xe > 50) {
      setError('Bread units must be between 0 and 50.');
      return;
    }
    const payload = {
      glucoseLevel: Math.round(level * 10) / 10,
      measurementType,
      timestamp,
      note: note.trim(),
      medicationNote: medicationNote.trim(),
      foodNote: foodNote.trim(),
      breadUnits: Math.round(xe * 10) / 10,
    };
    if (editing) {
      onUpdate({ ...editing, ...payload });
    } else {
      onAdd(payload);
    }
    setFormOpen(false);
    onNotify(`${editing ? t.commonSave : t.bsAdd}: ${payload.glucoseLevel.toFixed(1)} ${t.bsGlucoseUnit}`);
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
            className="w-full pl-9 pr-3 py-2.5 rounded-xl bg-white dark:bg-[#1e1b29] border border-slate-200 dark:border-slate-700/70 text-sm focus:outline-none focus:ring-2 focus:ring-[#018786]/40"
          />
        </div>
        <div className="flex gap-2">
          {items.length > 0 && (
            <button
              type="button"
              onClick={() => setCleanupOpen(true)}
              className="px-3.5 py-2.5 rounded-xl bg-white dark:bg-[#1e1b29] border border-slate-200 dark:border-slate-700/70 text-sm font-medium text-slate-700 dark:text-slate-200 hover:bg-rose-50 hover:text-rose-700 transition-colors flex items-center gap-1.5"
            >
              <Trash2 className="w-4 h-4" />
              <span className="hidden sm:inline">{t.bpDeleteOld}</span>
            </button>
          )}
          <button
            type="button"
            onClick={openNew}
            className="px-4 py-2.5 rounded-xl bg-[#018786] hover:bg-[#016e6d] dark:bg-[#0d9488] text-white text-sm font-medium shadow-sm transition-colors flex items-center gap-1.5"
          >
            <Plus className="w-4 h-4" />
            {t.bsAdd}
          </button>
        </div>
      </div>

      {/* Type filter */}
      <div className="flex items-center gap-2 overflow-x-auto pb-1">
        {(['ALL', ...SUGAR_TYPES] as const).map((filter) => (
          <button
            key={filter}
            type="button"
            onClick={() => setTypeFilter(filter)}
            className={`px-3.5 py-1.5 rounded-xl text-xs font-medium whitespace-nowrap border transition-colors ${
              typeFilter === filter
                ? 'bg-[#018786] text-white border-[#018786] dark:bg-[#0d9488] dark:border-[#0d9488]'
                : 'bg-white dark:bg-[#1e1b29] border-slate-200 dark:border-slate-700/70 text-slate-600 dark:text-slate-300 hover:bg-slate-50 dark:hover:bg-slate-800'
            }`}
          >
            {filter === 'ALL' ? t.commonAll : typeLabel(filter)}
          </button>
        ))}
        <span className="text-xs text-slate-500 dark:text-slate-400 ml-auto whitespace-nowrap">
          {t.bsNormalRange}
        </span>
      </div>

      {/* Trend Chart */}
      {chartData.length >= 2 && (
        <div className="rounded-2xl bg-white dark:bg-[#1e1b29] border border-slate-200 dark:border-slate-700/70 p-4 shadow-sm">
          <p className="text-xs font-semibold text-slate-500 dark:text-slate-400 uppercase tracking-wider mb-3">
            {t.commonTrend} ({t.bsGlucoseUnit})
          </p>
          <div className="h-52 w-full">
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={chartData} margin={{ top: 5, right: 12, left: -16, bottom: 0 }}>
                <CartesianGrid strokeDasharray="3 3" strokeOpacity={0.2} />
                <ReferenceArea y1={4.0} y2={7.0} fill="#10b981" fillOpacity={0.09} />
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
                  dataKey="glucose"
                  name={t.bsGlucoseLevel}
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
          <Droplet className="w-8 h-8 mx-auto mb-2 opacity-50" />
          <p>{t.bsNoData}</p>
        </div>
      ) : (
        <div className="space-y-2.5">
          {filtered.map((s) => {
            const status = classifyBloodSugar(s.glucoseLevel);
            return (
              <div
                key={s.id}
                className="rounded-2xl bg-white dark:bg-[#1e1b29] border border-slate-200 dark:border-slate-700/70 p-4 flex items-start gap-4 shadow-sm"
              >
                <div className="flex-1 min-w-0">
                  <div className="flex items-center gap-2.5 flex-wrap">
                    <span className="text-xl font-bold tabular-nums">
                      {s.glucoseLevel.toFixed(1)}
                    </span>
                    <span className="text-xs text-slate-500">{t.bsGlucoseUnit}</span>
                    <span className={`text-xs font-medium px-2.5 py-0.5 rounded-full ${status.className}`}>
                      {status.label}
                    </span>
                    <span className="text-xs px-2 py-0.5 rounded-lg bg-slate-100 dark:bg-slate-800 text-slate-600 dark:text-slate-300">
                      {typeLabel(s.measurementType)}
                    </span>
                    {s.breadUnits > 0 && (
                      <span className="text-xs text-amber-700 dark:text-amber-300 flex items-center gap-1">
                        <Utensils className="w-3.5 h-3.5" />
                        {s.breadUnits} XE
                      </span>
                    )}
                  </div>
                  <p className="text-xs text-slate-500 dark:text-slate-400 mt-1">
                    {formatDateTime(s.timestamp, locale)}
                  </p>
                  {(s.foodNote || s.note || s.medicationNote) && (
                    <div className="mt-2 space-y-0.5 text-xs text-slate-600 dark:text-slate-300">
                      {s.foodNote && <p>{s.foodNote}</p>}
                      {s.note && <p>{s.note}</p>}
                      {s.medicationNote && (
                        <p className="text-[#018786] dark:text-[#03DAC5]">{s.medicationNote}</p>
                      )}
                    </div>
                  )}
                </div>
                <div className="flex items-center gap-1 shrink-0">
                  <button
                    type="button"
                    onClick={() => openEdit(s)}
                    aria-label={t.commonEdit}
                    className="p-2 rounded-lg text-slate-500 hover:bg-slate-100 hover:text-slate-800 dark:hover:bg-slate-800 dark:hover:text-white"
                  >
                    <Edit3 className="w-4 h-4" />
                  </button>
                  <button
                    type="button"
                    onClick={() => setDeleteTarget(s)}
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
        title={editing ? t.bsEdit : t.bsAdd}
        onClose={() => setFormOpen(false)}
      >
        <form onSubmit={handleSave} className="space-y-4">
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-1">
                {t.bsGlucoseLevel} ({t.bsGlucoseUnit})
              </label>
              <input
                type="number"
                step="0.1"
                inputMode="decimal"
                required
                value={glucoseLevel}
                onChange={(e) => setGlucoseLevel(e.target.value)}
                placeholder={t.bsGlucoseHint}
                className="w-full rounded-xl border border-slate-300 dark:border-slate-600 bg-slate-50 dark:bg-slate-900/60 px-3.5 py-2.5 text-sm font-semibold tabular-nums focus:outline-none focus:ring-2 focus:ring-[#018786]/50"
              />
              <p className="text-[11px] text-slate-500 mt-1">{t.bsNormalRange}</p>
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-1">
                {t.bsBreadUnits}
              </label>
              <input
                type="number"
                step="0.5"
                min="0"
                inputMode="decimal"
                value={breadUnits}
                onChange={(e) => setBreadUnits(e.target.value)}
                className="w-full rounded-xl border border-slate-300 dark:border-slate-600 bg-slate-50 dark:bg-slate-900/60 px-3.5 py-2.5 text-sm tabular-nums focus:outline-none focus:ring-2 focus:ring-[#018786]/50"
              />
            </div>
          </div>

          <div>
            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-1.5">
              {t.bsMeasurementType}
            </label>
            <div className="grid grid-cols-2 sm:grid-cols-4 gap-2">
              {SUGAR_TYPES.map((type) => (
                <button
                  key={type}
                  type="button"
                  onClick={() => setMeasurementType(type)}
                  className={`px-2.5 py-2 rounded-xl text-xs font-medium border transition-colors ${
                    measurementType === type
                      ? 'bg-[#018786] text-white border-[#018786] dark:bg-[#0d9488]'
                      : 'bg-slate-50 dark:bg-slate-900/60 border-slate-300 dark:border-slate-600 text-slate-700 dark:text-slate-200'
                  }`}
                >
                  {typeLabel(type)}
                </button>
              ))}
            </div>
          </div>

          <DateTimeField label={t.bpMeasurementTime} value={timestamp} onChange={setTimestamp} />

          <div>
            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-1">
              {t.bsFoodNote}
            </label>
            <input
              type="text"
              value={foodNote}
              onChange={(e) => setFoodNote(e.target.value)}
              className="w-full rounded-xl border border-slate-300 dark:border-slate-600 bg-slate-50 dark:bg-slate-900/60 px-3.5 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-[#018786]/50"
            />
          </div>

          <div>
            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-1">
              {t.bsNote}
            </label>
            <input
              type="text"
              value={note}
              onChange={(e) => setNote(e.target.value)}
              placeholder={t.bsNoteHint}
              className="w-full rounded-xl border border-slate-300 dark:border-slate-600 bg-slate-50 dark:bg-slate-900/60 px-3.5 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-[#018786]/50"
            />
          </div>

          <div>
            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-1">
              {t.bsMedNote}
            </label>
            <input
              type="text"
              value={medicationNote}
              onChange={(e) => setMedicationNote(e.target.value)}
              className="w-full rounded-xl border border-slate-300 dark:border-slate-600 bg-slate-50 dark:bg-slate-900/60 px-3.5 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-[#018786]/50"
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
              className="px-5 py-2 rounded-xl text-sm font-medium bg-[#018786] hover:bg-[#016e6d] dark:bg-[#0d9488] text-white"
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
