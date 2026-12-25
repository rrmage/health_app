import { CheckCircle2, Circle, Droplet, HeartPulse, Pill, Plus, RotateCcw } from 'lucide-react';
import { Translations } from '../i18n';
import { HealthDatabase } from '../types';
import { formatTime, isSameDay } from '../utils/health';

interface TodayScreenProps {
  db: HealthDatabase;
  t: Translations;
  locale: string;
  onToggleIntake: (id: number) => void;
  onLogManualIntake: (medicationId: number) => void;
  onQuickAddBp: () => void;
  onQuickAddBs: () => void;
}

export function TodayScreen({
  db,
  t,
  locale,
  onToggleIntake,
  onLogManualIntake,
  onQuickAddBp,
  onQuickAddBs,
}: TodayScreenProps) {
  const now = Date.now();
  const todayIntakes = db.medicationIntake
    .filter((i) => isSameDay(i.scheduledTime, now))
    .sort((a, b) => a.scheduledTime - b.scheduledTime);

  const takenCount = todayIntakes.filter((i) => i.isTaken).length;
  const pct = todayIntakes.length > 0 ? Math.round((takenCount / todayIntakes.length) * 100) : 0;

  const todayBp = db.bloodPressure.filter((m) => isSameDay(m.timestamp, now));
  const todayBs = db.bloodSugar.filter((m) => isSameDay(m.timestamp, now));

  return (
    <div className="space-y-5">
      {/* Progress card */}
      <div className="rounded-2xl bg-white dark:bg-[#1e1b29] border border-slate-200 dark:border-slate-700/70 p-5 shadow-sm">
        <div className="flex items-center justify-between gap-4 mb-3">
          <div>
            <h2 className="font-semibold text-base">{t.todayMedSchedule}</h2>
            <p className="text-xs text-slate-500 dark:text-slate-400 mt-0.5">
              {new Intl.DateTimeFormat(locale, {
                weekday: 'long',
                month: 'long',
                day: 'numeric',
              }).format(new Date())}
            </p>
          </div>
          <div className="text-right">
            <span className="text-2xl font-bold tabular-nums text-[#6200EE] dark:text-[#BB86FC]">
              {takenCount}/{todayIntakes.length}
            </span>
            <p className="text-xs text-slate-500 dark:text-slate-400">{pct}% {t.todayTaken}</p>
          </div>
        </div>
        <div className="h-2 w-full rounded-full bg-slate-100 dark:bg-slate-800 overflow-hidden">
          <div
            className="h-full rounded-full bg-[#6200EE] dark:bg-[#BB86FC] transition-all duration-300"
            style={{ width: `${pct}%` }}
          />
        </div>
      </div>

      {/* Scheduled Doses */}
      <div className="space-y-2.5">
        {todayIntakes.length === 0 ? (
          <div className="rounded-2xl border border-dashed border-slate-300 dark:border-slate-700 p-8 text-center text-sm text-slate-500 dark:text-slate-400">
            <Pill className="w-8 h-8 mx-auto mb-2 opacity-50" />
            <p>{t.todayNoScheduled}</p>
          </div>
        ) : (
          todayIntakes.map((intake) => (
            <div
              key={intake.id}
              className={`rounded-2xl border p-4 flex items-center gap-3.5 transition-colors ${
                intake.isTaken
                  ? 'bg-emerald-50/70 dark:bg-emerald-950/25 border-emerald-200 dark:border-emerald-800/60'
                  : 'bg-white dark:bg-[#1e1b29] border-slate-200 dark:border-slate-700/70'
              }`}
            >
              <button
                type="button"
                onClick={() => onToggleIntake(intake.id)}
                className="shrink-0 focus:outline-none"
                aria-label={intake.isTaken ? t.todayUndo : t.todayMarkTaken}
              >
                {intake.isTaken ? (
                  <CheckCircle2 className="w-6 h-6 text-emerald-600 dark:text-emerald-400" />
                ) : (
                  <Circle className="w-6 h-6 text-slate-300 dark:text-slate-600 hover:text-[#6200EE] dark:hover:text-[#BB86FC]" />
                )}
              </button>
              <div className="flex-1 min-w-0">
                <div className="flex items-center gap-2 flex-wrap">
                  <p
                    className={`font-semibold text-sm ${
                      intake.isTaken ? 'line-through text-slate-500 dark:text-slate-400' : ''
                    }`}
                  >
                    {intake.medicationName}
                  </p>
                  {intake.dosage && (
                    <span className="text-xs px-2 py-0.5 rounded-full bg-slate-100 dark:bg-slate-800 text-slate-600 dark:text-slate-300">
                      {intake.dosage}
                    </span>
                  )}
                </div>
                <p className="text-xs text-slate-500 dark:text-slate-400 mt-0.5">
                  {formatTime(intake.scheduledTime, locale)}
                  {intake.isTaken && intake.takenTime && (
                    <span className="ml-2 text-emerald-700 dark:text-emerald-400">
                      · {t.todayTaken} {formatTime(intake.takenTime, locale)}
                    </span>
                  )}
                </p>
              </div>
              <button
                type="button"
                onClick={() => onToggleIntake(intake.id)}
                className={`text-xs font-medium px-3 py-1.5 rounded-xl flex items-center gap-1 transition-colors ${
                  intake.isTaken
                    ? 'bg-white dark:bg-slate-800 border border-slate-200 dark:border-slate-700 text-slate-600 dark:text-slate-300 hover:bg-slate-50'
                    : 'bg-[#6200EE] hover:bg-[#5000C8] dark:bg-[#7c3aed] text-white'
                }`}
              >
                {intake.isTaken ? (
                  <>
                    <RotateCcw className="w-3.5 h-3.5" />
                    {t.todayUndo}
                  </>
                ) : (
                  t.todayMarkTaken
                )}
              </button>
            </div>
          ))
        )}
      </div>

      {/* Quick manual dose logging */}
      {db.medications.length > 0 && (
        <div className="rounded-2xl bg-white dark:bg-[#1e1b29] border border-slate-200 dark:border-slate-700/70 p-4">
          <p className="text-xs font-semibold text-slate-500 dark:text-slate-400 uppercase tracking-wider mb-2.5">
            + {t.medTitle}
          </p>
          <div className="flex flex-wrap gap-2">
            {db.medications.map((med) => (
              <button
                key={med.id}
                type="button"
                onClick={() => onLogManualIntake(med.id)}
                className="text-xs font-medium px-3 py-1.5 rounded-xl bg-slate-100 hover:bg-[#6200EE]/10 hover:text-[#6200EE] dark:bg-slate-800 dark:hover:bg-[#BB86FC]/20 dark:hover:text-[#BB86FC] transition-colors flex items-center gap-1.5"
              >
                <Plus className="w-3.5 h-3.5" />
                {med.name} {med.dosage && `(${med.dosage})`}
              </button>
            ))}
          </div>
        </div>
      )}

      {/* Today's measurements */}
      <div className="rounded-2xl bg-white dark:bg-[#1e1b29] border border-slate-200 dark:border-slate-700/70 p-5">
        <h3 className="font-semibold text-sm mb-3">{t.todayMeasurements}</h3>
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
          <div className="rounded-xl bg-slate-50 dark:bg-slate-900/50 p-3.5">
            <div className="flex items-center justify-between mb-2">
              <span className="flex items-center gap-1.5 text-xs font-medium text-slate-600 dark:text-slate-300">
                <HeartPulse className="w-4 h-4 text-[#6200EE] dark:text-[#BB86FC]" />
                {t.navBloodPressure}
              </span>
              <button
                type="button"
                onClick={onQuickAddBp}
                className="text-xs font-medium text-[#6200EE] dark:text-[#BB86FC] hover:underline"
              >
                + {t.commonAdd}
              </button>
            </div>
            {todayBp.length === 0 ? (
              <p className="text-xs text-slate-500">{t.bpNoData}</p>
            ) : (
              <ul className="space-y-1.5">
                {todayBp.map((m) => (
                  <li key={m.id} className="flex items-center justify-between text-sm tabular-nums">
                    <span className="font-semibold">
                      {m.systolic}/{m.diastolic} <span className="text-xs font-normal text-slate-500">· {m.pulse} bpm</span>
                    </span>
                    <span className="text-xs text-slate-500">{formatTime(m.timestamp, locale)}</span>
                  </li>
                ))}
              </ul>
            )}
          </div>

          <div className="rounded-xl bg-slate-50 dark:bg-slate-900/50 p-3.5">
            <div className="flex items-center justify-between mb-2">
              <span className="flex items-center gap-1.5 text-xs font-medium text-slate-600 dark:text-slate-300">
                <Droplet className="w-4 h-4 text-[#018786] dark:text-[#03DAC5]" />
                {t.navBloodSugar}
              </span>
              <button
                type="button"
                onClick={onQuickAddBs}
                className="text-xs font-medium text-[#018786] dark:text-[#03DAC5] hover:underline"
              >
                + {t.commonAdd}
              </button>
            </div>
            {todayBs.length === 0 ? (
              <p className="text-xs text-slate-500">{t.bsNoData}</p>
            ) : (
              <ul className="space-y-1.5">
                {todayBs.map((s) => (
                  <li key={s.id} className="flex items-center justify-between text-sm tabular-nums">
                    <span className="font-semibold">
                      {s.glucoseLevel.toFixed(1)} <span className="text-xs font-normal text-slate-500">{t.bsGlucoseUnit}</span>
                    </span>
                    <span className="text-xs text-slate-500">{formatTime(s.timestamp, locale)}</span>
                  </li>
                ))}
              </ul>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
