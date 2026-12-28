import { useRef, useState } from 'react';
import {
  Bell,
  Download,
  Globe,
  Info,
  Minus,
  Palette,
  Plus,
  Upload,
  Volume2,
} from 'lucide-react';
import { exportDatabaseToXml, importDatabaseFromXml, ValidationResult } from '../data/xml';
import { LANGUAGE_OPTIONS, Translations } from '../i18n';
import {
  AppSettings,
  BackgroundMode,
  HealthDatabase,
  NotificationSound,
  ThemeMode,
} from '../types';
import { downloadTextFile, playNotificationPreview } from '../utils/health';

interface SettingsScreenProps {
  db: HealthDatabase;
  t: Translations;
  onUpdateSettings: (patch: Partial<AppSettings>) => void;
  onImportDatabase: (next: HealthDatabase) => void;
  onNotify: (msg: string) => void;
}

function Toggle({
  checked,
  onChange,
  label,
  hint,
}: {
  checked: boolean;
  onChange: (next: boolean) => void;
  label: string;
  hint?: string;
}) {
  return (
    <div className="flex items-center justify-between gap-4">
      <div>
        <p className="text-sm font-medium">{label}</p>
        {hint && <p className="text-xs text-slate-500 dark:text-slate-400 mt-0.5">{hint}</p>}
      </div>
      <button
        type="button"
        role="switch"
        aria-checked={checked}
        onClick={() => onChange(!checked)}
        className={`relative shrink-0 w-11 h-6 rounded-full transition-colors ${
          checked ? 'bg-[#6200EE] dark:bg-[#BB86FC]' : 'bg-slate-300 dark:bg-slate-700'
        }`}
      >
        <span
          className={`block w-5 h-5 rounded-full bg-white shadow transform transition-transform ${
            checked ? 'translate-x-5.5' : 'translate-x-0.5'
          }`}
        />
      </button>
    </div>
  );
}

export function SettingsScreen({
  db,
  t,
  onUpdateSettings,
  onImportDatabase,
  onNotify,
}: SettingsScreenProps) {
  const { settings } = db;
  const fileInputRef = useRef<HTMLInputElement | null>(null);
  const [importStatus, setImportStatus] = useState<ValidationResult | null>(null);

  const adjustReminderTimes = (
    kind: 'bp' | 'sugar',
    delta: number
  ) => {
    if (kind === 'bp') {
      const nextCount = Math.max(1, Math.min(6, settings.bpMeasurementsPerDay + delta));
      const nextTimes = [...settings.bpReminderTimes];
      while (nextTimes.length < nextCount) nextTimes.push('12:00');
      onUpdateSettings({
        bpMeasurementsPerDay: nextCount,
        bpReminderTimes: nextTimes.slice(0, nextCount),
      });
    } else {
      const nextCount = Math.max(1, Math.min(6, settings.sugarMeasurementsPerDay + delta));
      const nextTimes = [...settings.sugarReminderTimes];
      while (nextTimes.length < nextCount) nextTimes.push('12:00');
      onUpdateSettings({
        sugarMeasurementsPerDay: nextCount,
        sugarReminderTimes: nextTimes.slice(0, nextCount),
      });
    }
  };

  const handleExportXml = () => {
    const xml = exportDatabaseToXml(db);
    const stamp = new Date().toISOString().slice(0, 10);
    downloadTextFile(`health-monitor-backup-${stamp}.xml`, xml);
    onNotify('XML backup exported');
  };

  const handleImportFile = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const text = await file.text();
    const result = importDatabaseFromXml(text);
    setImportStatus(result);
    if (result.valid && result.data) {
      onImportDatabase(result.data);
      onNotify('XML backup imported successfully');
    } else {
      onNotify(result.error ?? 'Invalid XML file');
    }
    e.target.value = '';
  };

  const themes: { id: ThemeMode; label: string }[] = [
    { id: 'LIGHT', label: t.settingsThemeLight },
    { id: 'DARK', label: t.settingsThemeDark },
    { id: 'SYSTEM', label: t.settingsThemeSystem },
  ];

  const backgrounds: { id: BackgroundMode; label: string }[] = [
    { id: 'DEFAULT', label: 'Default' },
    { id: 'GRADIENT', label: 'Soft Tint' },
    { id: 'GRID', label: 'Grid' },
    { id: 'WARM', label: 'Warm' },
  ];

  const sounds: { id: NotificationSound; label: string }[] = [
    { id: 'default', label: t.soundDefault },
    { id: 'chime', label: t.soundChime },
    { id: 'silent', label: t.soundSilent },
  ];

  return (
    <div className="space-y-4 max-w-3xl">
      {/* BP Reminders */}
      <section className="rounded-2xl bg-white dark:bg-[#1e1b29] border border-slate-200 dark:border-slate-700/70 p-5 space-y-4 shadow-sm">
        <div className="flex items-center gap-2 text-sm font-semibold text-[#6200EE] dark:text-[#BB86FC]">
          <Bell className="w-4 h-4" />
          {t.settingsBpReminders}
        </div>
        <Toggle
          checked={settings.bpReminderEnabled}
          onChange={(v) => onUpdateSettings({ bpReminderEnabled: v })}
          label={t.settingsEnableBp}
        />
        {settings.bpReminderEnabled && (
          <div className="space-y-3 pt-2 border-t border-slate-100 dark:border-slate-800">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm font-medium">{t.settingsMeasurementsPerDay}</p>
                <p className="text-xs text-slate-500">{t.settingsHowMany}</p>
              </div>
              <div className="flex items-center gap-2">
                <button
                  type="button"
                  onClick={() => adjustReminderTimes('bp', -1)}
                  className="w-8 h-8 rounded-lg border border-slate-300 dark:border-slate-600 flex items-center justify-center"
                >
                  <Minus className="w-4 h-4" />
                </button>
                <span className="w-6 text-center font-semibold tabular-nums">
                  {settings.bpMeasurementsPerDay}
                </span>
                <button
                  type="button"
                  onClick={() => adjustReminderTimes('bp', 1)}
                  className="w-8 h-8 rounded-lg border border-slate-300 dark:border-slate-600 flex items-center justify-center"
                >
                  <Plus className="w-4 h-4" />
                </button>
              </div>
            </div>
            <div>
              <p className="text-xs text-slate-500 mb-2">
                {t.settingsSetTimes} ({settings.bpMeasurementsPerDay}):
              </p>
              <div className="grid grid-cols-2 sm:grid-cols-3 gap-2">
                {settings.bpReminderTimes.slice(0, settings.bpMeasurementsPerDay).map((time, idx) => (
                  <input
                    key={idx}
                    type="time"
                    value={time}
                    onChange={(e) => {
                      const next = [...settings.bpReminderTimes];
                      next[idx] = e.target.value;
                      onUpdateSettings({ bpReminderTimes: next });
                    }}
                    className="rounded-xl border border-slate-300 dark:border-slate-600 bg-slate-50 dark:bg-slate-900/60 px-3 py-2 text-sm tabular-nums"
                  />
                ))}
              </div>
            </div>
          </div>
        )}
      </section>

      {/* Blood Sugar Reminders */}
      <section className="rounded-2xl bg-white dark:bg-[#1e1b29] border border-slate-200 dark:border-slate-700/70 p-5 space-y-4 shadow-sm">
        <div className="flex items-center gap-2 text-sm font-semibold text-[#018786] dark:text-[#03DAC5]">
          <Bell className="w-4 h-4" />
          {t.settingsSugarReminders}
        </div>
        <Toggle
          checked={settings.sugarReminderEnabled}
          onChange={(v) => onUpdateSettings({ sugarReminderEnabled: v })}
          label={t.settingsEnableSugar}
        />
        {settings.sugarReminderEnabled && (
          <div className="space-y-3 pt-2 border-t border-slate-100 dark:border-slate-800">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm font-medium">{t.settingsMeasurementsPerDay}</p>
                <p className="text-xs text-slate-500">{t.settingsHowMany}</p>
              </div>
              <div className="flex items-center gap-2">
                <button
                  type="button"
                  onClick={() => adjustReminderTimes('sugar', -1)}
                  className="w-8 h-8 rounded-lg border border-slate-300 dark:border-slate-600 flex items-center justify-center"
                >
                  <Minus className="w-4 h-4" />
                </button>
                <span className="w-6 text-center font-semibold tabular-nums">
                  {settings.sugarMeasurementsPerDay}
                </span>
                <button
                  type="button"
                  onClick={() => adjustReminderTimes('sugar', 1)}
                  className="w-8 h-8 rounded-lg border border-slate-300 dark:border-slate-600 flex items-center justify-center"
                >
                  <Plus className="w-4 h-4" />
                </button>
              </div>
            </div>
            <div className="grid grid-cols-2 sm:grid-cols-3 gap-2">
              {settings.sugarReminderTimes.slice(0, settings.sugarMeasurementsPerDay).map((time, idx) => (
                <input
                  key={idx}
                  type="time"
                  value={time}
                  onChange={(e) => {
                    const next = [...settings.sugarReminderTimes];
                    next[idx] = e.target.value;
                    onUpdateSettings({ sugarReminderTimes: next });
                  }}
                  className="rounded-xl border border-slate-300 dark:border-slate-600 bg-slate-50 dark:bg-slate-900/60 px-3 py-2 text-sm tabular-nums"
                />
              ))}
            </div>
          </div>
        )}
      </section>

      {/* Medication Alerts */}
      <section className="rounded-2xl bg-white dark:bg-[#1e1b29] border border-slate-200 dark:border-slate-700/70 p-5 space-y-4 shadow-sm">
        <p className="text-sm font-semibold">{t.settingsMedAlerts}</p>
        <Toggle
          checked={settings.lowStockAlertEnabled}
          onChange={(v) => onUpdateSettings({ lowStockAlertEnabled: v })}
          label={t.settingsLowStock}
        />
        <Toggle
          checked={settings.purchaseReminderEnabled}
          onChange={(v) => onUpdateSettings({ purchaseReminderEnabled: v })}
          label={t.settingsPurchase}
          hint={t.settingsAlertsInfo}
        />
      </section>

      {/* Appearance & Language */}
      <section className="rounded-2xl bg-white dark:bg-[#1e1b29] border border-slate-200 dark:border-slate-700/70 p-5 space-y-5 shadow-sm">
        <div className="flex items-center gap-2 text-sm font-semibold">
          <Palette className="w-4 h-4 text-[#6200EE] dark:text-[#BB86FC]" />
          {t.settingsAppearance}
        </div>

        <div>
          <p className="text-xs font-medium text-slate-500 mb-2">{t.settingsTheme}</p>
          <div className="grid grid-cols-3 gap-2">
            {themes.map((item) => (
              <button
                key={item.id}
                type="button"
                onClick={() => onUpdateSettings({ themeMode: item.id })}
                className={`py-2 px-3 rounded-xl text-sm font-medium border transition-colors ${
                  settings.themeMode === item.id
                    ? 'bg-[#6200EE] text-white border-[#6200EE] dark:bg-[#7c3aed] dark:border-[#7c3aed]'
                    : 'bg-slate-50 dark:bg-slate-900/60 border-slate-200 dark:border-slate-700 text-slate-700 dark:text-slate-200'
                }`}
              >
                {item.label}
              </button>
            ))}
          </div>
        </div>

        <div>
          <p className="text-xs font-medium text-slate-500 mb-2">{t.settingsBackground}</p>
          <div className="grid grid-cols-2 sm:grid-cols-4 gap-2">
            {backgrounds.map((bg) => (
              <button
                key={bg.id}
                type="button"
                onClick={() => onUpdateSettings({ backgroundMode: bg.id })}
                className={`py-2 px-3 rounded-xl text-xs font-medium border transition-colors ${
                  settings.backgroundMode === bg.id
                    ? 'bg-[#6200EE] text-white border-[#6200EE] dark:bg-[#7c3aed] dark:border-[#7c3aed]'
                    : 'bg-slate-50 dark:bg-slate-900/60 border-slate-200 dark:border-slate-700 text-slate-700 dark:text-slate-200'
                }`}
              >
                {bg.label}
              </button>
            ))}
          </div>
        </div>

        <div>
          <label className="flex items-center gap-1.5 text-xs font-medium text-slate-500 mb-2">
            <Globe className="w-3.5 h-3.5" />
            {t.settingsLanguage}
          </label>
          <div className="grid grid-cols-2 sm:grid-cols-5 gap-2">
            {LANGUAGE_OPTIONS.map((lang) => (
              <button
                key={lang.code}
                type="button"
                onClick={() => onUpdateSettings({ languageCode: lang.code })}
                className={`py-2 px-2 rounded-xl text-xs font-medium border transition-colors ${
                  settings.languageCode === lang.code
                    ? 'bg-[#018786] text-white border-[#018786] dark:bg-[#0d9488] dark:border-[#0d9488]'
                    : 'bg-slate-50 dark:bg-slate-900/60 border-slate-200 dark:border-slate-700 text-slate-700 dark:text-slate-200'
                }`}
              >
                {lang.label}
              </button>
            ))}
          </div>
        </div>

        <div>
          <label className="flex items-center gap-1.5 text-xs font-medium text-slate-500 mb-2">
            <Volume2 className="w-3.5 h-3.5" />
            {t.settingsNotificationSound}
          </label>
          <div className="grid grid-cols-3 gap-2">
            {sounds.map((s) => (
              <button
                key={s.id}
                type="button"
                onClick={() => {
                  onUpdateSettings({ notificationSoundUri: s.id });
                  playNotificationPreview(s.id);
                }}
                className={`py-2 px-3 rounded-xl text-xs font-medium border transition-colors ${
                  settings.notificationSoundUri === s.id
                    ? 'bg-[#6200EE] text-white border-[#6200EE] dark:bg-[#7c3aed] dark:border-[#7c3aed]'
                    : 'bg-slate-50 dark:bg-slate-900/60 border-slate-200 dark:border-slate-700 text-slate-700 dark:text-slate-200'
                }`}
              >
                {s.label}
              </button>
            ))}
          </div>
        </div>
      </section>

      {/* XML Export / Import */}
      <section className="rounded-2xl bg-white dark:bg-[#1e1b29] border border-slate-200 dark:border-slate-700/70 p-5 space-y-3 shadow-sm">
        <p className="text-sm font-semibold">{t.settingsBackup}</p>
        <div className="flex flex-wrap gap-2.5">
          <button
            type="button"
            onClick={handleExportXml}
            className="px-4 py-2.5 rounded-xl bg-[#6200EE] hover:bg-[#5000C8] dark:bg-[#7c3aed] text-white text-sm font-medium flex items-center gap-2"
          >
            <Download className="w-4 h-4" />
            {t.settingsExportXml}
          </button>
          <button
            type="button"
            onClick={() => fileInputRef.current?.click()}
            className="px-4 py-2.5 rounded-xl border border-slate-300 dark:border-slate-600 hover:bg-slate-50 dark:hover:bg-slate-800 text-sm font-medium flex items-center gap-2"
          >
            <Upload className="w-4 h-4" />
            {t.settingsImportXml}
          </button>
          <input
            ref={fileInputRef}
            type="file"
            accept=".xml,application/xml,text/xml"
            onChange={handleImportFile}
            className="hidden"
          />
        </div>
        {importStatus && (
          <p
            className={`text-xs ${
              importStatus.valid
                ? 'text-emerald-700 dark:text-emerald-400'
                : 'text-rose-600 dark:text-rose-400'
            }`}
          >
            {importStatus.valid && importStatus.counts
              ? `Imported: ${importStatus.counts.bloodPressure} BP, ${importStatus.counts.bloodSugar} Sugar, ${importStatus.counts.medications} Meds, ${importStatus.counts.medicationIntake} Intakes`
              : importStatus.error}
          </p>
        )}
      </section>

      {/* About */}
      <section className="rounded-2xl bg-white dark:bg-[#1e1b29] border border-slate-200 dark:border-slate-700/70 p-5 shadow-sm">
        <div className="flex items-center gap-2 text-sm font-semibold mb-1.5">
          <Info className="w-4 h-4 text-[#018786] dark:text-[#03DAC5]" />
          {t.settingsAbout}
        </div>
        <p className="text-sm font-medium">{t.settingsVersion}</p>
        <p className="text-xs text-slate-500 dark:text-slate-400 mt-0.5">{t.settingsDescription}</p>
      </section>
    </div>
  );
}
