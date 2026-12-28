import {
  Activity,
  AlertTriangle,
  ArrowRight,
  CalendarCheck,
  Droplet,
  HeartPulse,
  Pill,
  Plus,
  ShoppingCart,
} from 'lucide-react';
import { Translations } from '../i18n';
import { HealthDatabase, NavRoute } from '../types';
import {
  classifyBloodPressure,
  classifyBloodSugar,
  formatDateTime,
  getDaysUntilPurchase,
  isLowStock,
  isSameDay,
  needsPurchaseSoon,
} from '../utils/health';

interface HomeScreenProps {
  db: HealthDatabase;
  t: Translations;
  locale: string;
  onNavigate: (route: NavRoute) => void;
  onQuickAddBp: () => void;
  onQuickAddBs: () => void;
}

export function HomeScreen({
  db,
  t,
  locale,
  onNavigate,
  onQuickAddBp,
  onQuickAddBs,
}: HomeScreenProps) {
  const lastBp = db.bloodPressure[0] ?? null;
  const lastBs = db.bloodSugar[0] ?? null;
  const todayIntakes = db.medicationIntake.filter((i) => isSameDay(i.scheduledTime, Date.now()));
  const takenCount = todayIntakes.filter((i) => i.isTaken).length;

  const lowStockMeds = db.settings.lowStockAlertEnabled
    ? db.medications.filter(isLowStock)
    : [];
  const purchaseMeds = db.settings.purchaseReminderEnabled
    ? db.medications.filter(needsPurchaseSoon)
    : [];

  return (
    <div className="space-y-5">
      {/* Alerts */}
      {(lowStockMeds.length > 0 || purchaseMeds.length > 0) && (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
          {lowStockMeds.length > 0 && (
            <button
              type="button"
              onClick={() => onNavigate('medications')}
              className="text-left rounded-2xl border border-amber-300/80 dark:border-amber-700/70 bg-amber-50/90 dark:bg-amber-950/40 p-4 flex items-start gap-3 hover:border-amber-400 transition-colors"
            >
              <div className="p-2 rounded-xl bg-amber-200/70 dark:bg-amber-900/60 text-amber-800 dark:text-amber-300">
                <AlertTriangle className="w-5 h-5" />
              </div>
              <div className="flex-1 min-w-0">
                <p className="font-semibold text-sm text-amber-950 dark:text-amber-200">
                  {t.homeLowStockAlert} ({lowStockMeds.length})
                </p>
                <p className="text-xs text-amber-800 dark:text-amber-300/90 mt-0.5 truncate">
                  {lowStockMeds.map((m) => `${m.name} (${m.stockQuantity})`).join(', ')}
                </p>
              </div>
              <ArrowRight className="w-4 h-4 text-amber-700 dark:text-amber-300 mt-1 shrink-0" />
            </button>
          )}
          {purchaseMeds.length > 0 && (
            <button
              type="button"
              onClick={() => onNavigate('medications')}
              className="text-left rounded-2xl border border-rose-300/80 dark:border-rose-700/70 bg-rose-50/90 dark:bg-rose-950/40 p-4 flex items-start gap-3 hover:border-rose-400 transition-colors"
            >
              <div className="p-2 rounded-xl bg-rose-200/70 dark:bg-rose-900/60 text-rose-800 dark:text-rose-300">
                <ShoppingCart className="w-5 h-5" />
              </div>
              <div className="flex-1 min-w-0">
                <p className="font-semibold text-sm text-rose-950 dark:text-rose-200">
                  {t.homePurchaseNeeded} ({purchaseMeds.length})
                </p>
                <p className="text-xs text-rose-800 dark:text-rose-300/90 mt-0.5 truncate">
                  {purchaseMeds
                    .map((m) => {
                      const d = getDaysUntilPurchase(m);
                      return `${m.name} (${d <= 0 ? t.medTimeToBuy : `${d}d`})`;
                    })
                    .join(', ')}
                </p>
              </div>
              <ArrowRight className="w-4 h-4 text-rose-700 dark:text-rose-300 mt-1 shrink-0" />
            </button>
          )}
        </div>
      )}

      {/* Primary reading cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        <div className="rounded-2xl bg-white dark:bg-[#1e1b29] border border-slate-200/90 dark:border-slate-700/70 p-5 shadow-sm">
          <div className="flex items-center justify-between mb-3">
            <div className="flex items-center gap-2 text-sm font-medium text-slate-600 dark:text-slate-300">
              <HeartPulse className="w-4 h-4 text-[#6200EE] dark:text-[#BB86FC]" />
              {t.homeLastBp}
            </div>
            {lastBp && (
              <span
                className={`text-xs font-medium px-2.5 py-0.5 rounded-full ${
                  classifyBloodPressure(lastBp.systolic, lastBp.diastolic).className
                }`}
              >
                {classifyBloodPressure(lastBp.systolic, lastBp.diastolic).label}
              </span>
            )}
          </div>
          {lastBp ? (
            <div>
              <div className="flex items-baseline gap-2">
                <span className="text-3xl font-bold tracking-tight tabular-nums text-slate-900 dark:text-white">
                  {lastBp.systolic}/{lastBp.diastolic}
                </span>
                <span className="text-sm text-slate-500 dark:text-slate-400">mmHg</span>
              </div>
              <div className="mt-2 flex items-center justify-between text-xs text-slate-500 dark:text-slate-400">
                <span className="flex items-center gap-1">
                  <Activity className="w-3.5 h-3.5 text-rose-500" />
                  {t.homePulse}: <strong className="text-slate-700 dark:text-slate-200">{lastBp.pulse}</strong> bpm
                </span>
                <span>{formatDateTime(lastBp.timestamp, locale)}</span>
              </div>
            </div>
          ) : (
            <p className="text-sm text-slate-500 dark:text-slate-400 py-2">
              {t.homeNoMeasurements}
            </p>
          )}
        </div>

        <div className="rounded-2xl bg-white dark:bg-[#1e1b29] border border-slate-200/90 dark:border-slate-700/70 p-5 shadow-sm">
          <div className="flex items-center justify-between mb-3">
            <div className="flex items-center gap-2 text-sm font-medium text-slate-600 dark:text-slate-300">
              <Droplet className="w-4 h-4 text-[#018786] dark:text-[#03DAC5]" />
              {t.homeLastBs}
            </div>
            {lastBs && (
              <span
                className={`text-xs font-medium px-2.5 py-0.5 rounded-full ${
                  classifyBloodSugar(lastBs.glucoseLevel).className
                }`}
              >
                {classifyBloodSugar(lastBs.glucoseLevel).label}
              </span>
            )}
          </div>
          {lastBs ? (
            <div>
              <div className="flex items-baseline gap-2">
                <span className="text-3xl font-bold tracking-tight tabular-nums text-slate-900 dark:text-white">
                  {lastBs.glucoseLevel.toFixed(1)}
                </span>
                <span className="text-sm text-slate-500 dark:text-slate-400">{t.bsGlucoseUnit}</span>
              </div>
              <div className="mt-2 flex items-center justify-between text-xs text-slate-500 dark:text-slate-400">
                <span>
                  {lastBs.measurementType === 'FASTING'
                    ? t.bsFasting
                    : lastBs.measurementType === 'BEFORE_MEAL'
                    ? t.bsBeforeMeal
                    : lastBs.measurementType === 'AFTER_MEAL'
                    ? t.bsAfterMeal
                    : t.bsRandom}
                </span>
                <span>{formatDateTime(lastBs.timestamp, locale)}</span>
              </div>
            </div>
          ) : (
            <p className="text-sm text-slate-500 dark:text-slate-400 py-2">
              {t.homeNoMeasurements}
            </p>
          )}
        </div>
      </div>

      {/* Quick Actions */}
      <section>
        <h2 className="text-sm font-semibold text-slate-600 dark:text-slate-300 mb-3">
          {t.homeQuickActions}
        </h2>
        <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
          <button
            type="button"
            onClick={onQuickAddBp}
            className="flex flex-col items-center justify-center gap-2 rounded-2xl bg-[#6200EE] hover:bg-[#5000C8] dark:bg-[#7c3aed] dark:hover:bg-[#6d28d9] text-white p-4 font-medium text-sm shadow-sm transition-colors"
          >
            <Plus className="w-5 h-5" />
            <span>{t.homeAddBp}</span>
          </button>
          <button
            type="button"
            onClick={onQuickAddBs}
            className="flex flex-col items-center justify-center gap-2 rounded-2xl bg-[#018786] hover:bg-[#016e6d] dark:bg-[#0d9488] dark:hover:bg-[#0f766e] text-white p-4 font-medium text-sm shadow-sm transition-colors"
          >
            <Droplet className="w-5 h-5" />
            <span>{t.homeAddBs}</span>
          </button>
          <button
            type="button"
            onClick={() => onNavigate('today')}
            className="flex flex-col items-center justify-center gap-2 rounded-2xl bg-white dark:bg-[#1e1b29] hover:bg-slate-50 dark:hover:bg-slate-800/80 border border-slate-200 dark:border-slate-700/70 text-slate-800 dark:text-slate-100 p-4 font-medium text-sm shadow-sm transition-colors"
          >
            <CalendarCheck className="w-5 h-5 text-[#6200EE] dark:text-[#BB86FC]" />
            <span>{t.navToday}</span>
          </button>
          <button
            type="button"
            onClick={() => onNavigate('medications')}
            className="flex flex-col items-center justify-center gap-2 rounded-2xl bg-white dark:bg-[#1e1b29] hover:bg-slate-50 dark:hover:bg-slate-800/80 border border-slate-200 dark:border-slate-700/70 text-slate-800 dark:text-slate-100 p-4 font-medium text-sm shadow-sm transition-colors"
          >
            <Pill className="w-5 h-5 text-[#018786] dark:text-[#03DAC5]" />
            <span>{t.homeManageMeds}</span>
          </button>
        </div>
      </section>

      {/* Quick Stats */}
      <section>
        <h2 className="text-sm font-semibold text-slate-600 dark:text-slate-300 mb-3">
          {t.homeQuickStats}
        </h2>
        <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
          <button
            type="button"
            onClick={() => onNavigate('medications')}
            className="text-left rounded-2xl bg-white dark:bg-[#1e1b29] border border-slate-200 dark:border-slate-700/70 p-4 hover:border-[#6200EE]/40 transition-colors"
          >
            <p className="text-xs text-slate-500 dark:text-slate-400">{t.homeMedications}</p>
            <p className="text-2xl font-bold tabular-nums mt-1">{db.medications.length}</p>
            {lowStockMeds.length > 0 && (
              <p className="text-xs text-amber-600 dark:text-amber-400 mt-1">
                {lowStockMeds.length} {t.homeLowStock}
              </p>
            )}
          </button>
          <button
            type="button"
            onClick={() => onNavigate('today')}
            className="text-left rounded-2xl bg-white dark:bg-[#1e1b29] border border-slate-200 dark:border-slate-700/70 p-4 hover:border-[#6200EE]/40 transition-colors"
          >
            <p className="text-xs text-slate-500 dark:text-slate-400">{t.navToday}</p>
            <p className="text-2xl font-bold tabular-nums mt-1">
              {takenCount}/{todayIntakes.length}
            </p>
            <p className="text-xs text-slate-500 dark:text-slate-400 mt-1">{t.todayTaken}</p>
          </button>
          <button
            type="button"
            onClick={() => onNavigate('blood_pressure')}
            className="text-left rounded-2xl bg-white dark:bg-[#1e1b29] border border-slate-200 dark:border-slate-700/70 p-4 hover:border-[#6200EE]/40 transition-colors"
          >
            <p className="text-xs text-slate-500 dark:text-slate-400">{t.navBloodPressure}</p>
            <p className="text-2xl font-bold tabular-nums mt-1">{db.bloodPressure.length}</p>
            <p className="text-xs text-slate-500 dark:text-slate-400 mt-1">{t.commonTotal}</p>
          </button>
          <button
            type="button"
            onClick={() => onNavigate('blood_sugar')}
            className="text-left rounded-2xl bg-white dark:bg-[#1e1b29] border border-slate-200 dark:border-slate-700/70 p-4 hover:border-[#6200EE]/40 transition-colors"
          >
            <p className="text-xs text-slate-500 dark:text-slate-400">{t.navBloodSugar}</p>
            <p className="text-2xl font-bold tabular-nums mt-1">{db.bloodSugar.length}</p>
            <p className="text-xs text-slate-500 dark:text-slate-400 mt-1">{t.commonTotal}</p>
          </button>
        </div>
      </section>
    </div>
  );
}
