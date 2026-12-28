import { useEffect, useState } from 'react';
import {
  CalendarCheck,
  Droplet,
  HeartPulse,
  Home,
  Pill,
  Settings,
} from 'lucide-react';
import { useHealthStore } from './data/store';
import { TRANSLATIONS } from './i18n';
import { BloodPressureScreen } from './screens/BloodPressureScreen';
import { BloodSugarScreen } from './screens/BloodSugarScreen';
import { HomeScreen } from './screens/HomeScreen';
import { MedicationsScreen } from './screens/MedicationsScreen';
import { SettingsScreen } from './screens/SettingsScreen';
import { TodayScreen } from './screens/TodayScreen';
import { NavRoute } from './types';

export function App() {
  const store = useHealthStore();
  const { db } = store;
  const t = TRANSLATIONS[db.settings.languageCode] ?? TRANSLATIONS.en;

  const [route, setRoute] = useState<NavRoute>('home');
  const [bpAddTrigger, setBpAddTrigger] = useState(0);
  const [bsAddTrigger, setBsAddTrigger] = useState(0);
  const [toast, setToast] = useState<string | null>(null);

  const notify = (msg: string) => {
    setToast(msg);
  };

  useEffect(() => {
    if (!toast) return;
    const timer = window.setTimeout(() => setToast(null), 2600);
    return () => window.clearTimeout(timer);
  }, [toast]);

  // Apply Light / Dark / System theme
  useEffect(() => {
    const root = document.documentElement;
    const media = window.matchMedia('(prefers-color-scheme: dark)');
    const apply = () => {
      const dark =
        db.settings.themeMode === 'DARK' ||
        (db.settings.themeMode === 'SYSTEM' && media.matches);
      root.classList.toggle('dark', dark);
    };
    apply();
    media.addEventListener('change', apply);
    return () => media.removeEventListener('change', apply);
  }, [db.settings.themeMode]);

  const bgClass =
    db.settings.backgroundMode === 'GRADIENT'
      ? 'bg-mode-gradient'
      : db.settings.backgroundMode === 'GRID'
      ? 'bg-mode-grid'
      : db.settings.backgroundMode === 'WARM'
      ? 'bg-mode-warm'
      : 'bg-slate-50 dark:bg-[#12101a]';

  const navItems: { id: NavRoute; label: string; icon: React.ComponentType<{ className?: string }> }[] = [
    { id: 'home', label: t.navHome, icon: Home },
    { id: 'today', label: t.navToday, icon: CalendarCheck },
    { id: 'blood_pressure', label: t.navBloodPressure, icon: HeartPulse },
    { id: 'blood_sugar', label: t.navBloodSugar, icon: Droplet },
    { id: 'medications', label: t.navMedications, icon: Pill },
    { id: 'settings', label: t.navSettings, icon: Settings },
  ];

  const screenTitle: Record<NavRoute, string> = {
    home: t.appName,
    today: t.todayTitle,
    blood_pressure: t.bpTitle,
    blood_sugar: t.bsTitle,
    medications: t.medTitle,
    settings: t.settingsTitle,
  };

  const quickAddBp = () => {
    setRoute('blood_pressure');
    setBpAddTrigger((n) => n + 1);
  };

  const quickAddBs = () => {
    setRoute('blood_sugar');
    setBsAddTrigger((n) => n + 1);
  };

  return (
    <div className={`min-h-screen ${bgClass} text-slate-900 dark:text-slate-100 flex`}>
      {/* Desktop Sidebar Rail */}
      <aside className="hidden lg:flex flex-col w-60 shrink-0 border-r border-slate-200/80 dark:border-slate-800 bg-white/85 dark:bg-[#171422]/90 backdrop-blur-sm sticky top-0 h-screen">
        <div className="px-5 py-5 flex items-center gap-3 border-b border-slate-200/80 dark:border-slate-800">
          <div className="w-9 h-9 rounded-xl bg-[#3700B3] text-white flex items-center justify-center shadow-sm">
            <HeartPulse className="w-5 h-5" />
          </div>
          <div className="min-w-0">
            <p className="font-bold text-sm leading-tight truncate">{t.appName}</p>
            <p className="text-[11px] text-slate-500 dark:text-slate-400">v1.0</p>
          </div>
        </div>
        <nav className="p-3 space-y-1 flex-1">
          {navItems.map((item) => {
            const Icon = item.icon;
            const active = route === item.id;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => setRoute(item.id)}
                className={`w-full flex items-center gap-3 px-3.5 py-2.5 rounded-xl text-sm font-medium transition-colors ${
                  active
                    ? 'bg-[#6200EE]/10 text-[#6200EE] dark:bg-[#BB86FC]/15 dark:text-[#BB86FC]'
                    : 'text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800/70'
                }`}
              >
                <Icon className="w-4 h-4 shrink-0" />
                <span className="truncate">{item.label}</span>
              </button>
            );
          })}
        </nav>
      </aside>

      {/* Main Content */}
      <div className="flex-1 flex flex-col min-w-0 pb-20 lg:pb-8">
        <header className="sticky top-0 z-30 bg-[#3700B3] dark:bg-[#221445] text-white shadow-sm">
          <div className="max-w-5xl mx-auto px-4 sm:px-6 h-14 flex items-center justify-between">
            <div className="flex items-center gap-2.5 min-w-0">
              <HeartPulse className="w-5 h-5 lg:hidden shrink-0" />
              <h1 className="font-semibold text-base sm:text-lg truncate">
                {screenTitle[route]}
              </h1>
            </div>
            <button
              type="button"
              onClick={() => setRoute('settings')}
              aria-label={t.navSettings}
              className="lg:hidden p-2 rounded-lg hover:bg-white/10 transition-colors"
            >
              <Settings className="w-5 h-5" />
            </button>
          </div>
        </header>

        <main className="flex-1 max-w-5xl w-full mx-auto px-4 sm:px-6 py-5">
          {route === 'home' && (
            <HomeScreen
              db={db}
              t={t}
              locale={db.settings.languageCode}
              onNavigate={setRoute}
              onQuickAddBp={quickAddBp}
              onQuickAddBs={quickAddBs}
            />
          )}
          {route === 'today' && (
            <TodayScreen
              db={db}
              t={t}
              locale={db.settings.languageCode}
              onToggleIntake={store.toggleIntakeTaken}
              onLogManualIntake={(medId) => {
                store.logManualIntake(medId);
                notify(t.todayTaken);
              }}
              onQuickAddBp={quickAddBp}
              onQuickAddBs={quickAddBs}
            />
          )}
          {route === 'blood_pressure' && (
            <BloodPressureScreen
              items={db.bloodPressure}
              t={t}
              locale={db.settings.languageCode}
              openAddTrigger={bpAddTrigger}
              onAdd={store.addBloodPressure}
              onUpdate={store.updateBloodPressure}
              onDelete={store.deleteBloodPressure}
              onDeleteOld={store.deleteOldBloodPressure}
              onNotify={notify}
            />
          )}
          {route === 'blood_sugar' && (
            <BloodSugarScreen
              items={db.bloodSugar}
              t={t}
              locale={db.settings.languageCode}
              openAddTrigger={bsAddTrigger}
              onAdd={store.addBloodSugar}
              onUpdate={store.updateBloodSugar}
              onDelete={store.deleteBloodSugar}
              onDeleteOld={store.deleteOldBloodSugar}
              onNotify={notify}
            />
          )}
          {route === 'medications' && (
            <MedicationsScreen
              medications={db.medications}
              t={t}
              onAdd={store.addMedication}
              onUpdate={store.updateMedication}
              onDelete={store.deleteMedication}
              onAdjustStock={store.adjustMedicationStock}
              onRecordPurchase={store.recordMedicationPurchase}
              onNotify={notify}
            />
          )}
          {route === 'settings' && (
            <SettingsScreen
              db={db}
              t={t}
              onUpdateSettings={store.updateSettings}
              onImportDatabase={store.replaceDatabase}
              onNotify={notify}
            />
          )}
        </main>
      </div>

      {/* Mobile Bottom Navigation */}
      <nav className="lg:hidden fixed bottom-0 inset-x-0 z-40 bg-white/95 dark:bg-[#1a1626]/95 backdrop-blur-sm border-t border-slate-200 dark:border-slate-800 px-1 py-1.5">
        <div className="grid grid-cols-5 gap-0.5 max-w-lg mx-auto">
          {navItems
            .filter((i) => i.id !== 'settings')
            .map((item) => {
              const Icon = item.icon;
              const active = route === item.id;
              return (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => setRoute(item.id)}
                  className={`flex flex-col items-center justify-center gap-0.5 py-1.5 rounded-xl text-[10px] font-medium transition-colors ${
                    active
                      ? 'text-[#6200EE] dark:text-[#BB86FC] bg-[#6200EE]/10 dark:bg-[#BB86FC]/15'
                      : 'text-slate-500 dark:text-slate-400'
                  }`}
                >
                  <Icon className="w-5 h-5" />
                  <span className="truncate max-w-full px-1">{item.label}</span>
                </button>
              );
            })}
        </div>
      </nav>

      {/* Toast */}
      {toast && (
        <div className="fixed bottom-20 lg:bottom-6 left-1/2 -translate-x-1/2 z-50 px-4 py-2.5 rounded-xl bg-slate-900 dark:bg-white text-white dark:text-slate-900 text-xs font-medium shadow-lg pointer-events-none">
          {toast}
        </div>
      )}
    </div>
  );
}

export default App;
