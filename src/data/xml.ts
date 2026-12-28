import {
  AppSettings,
  BackgroundMode,
  BloodPressureMeasurement,
  BloodSugarMeasurement,
  DEFAULT_SETTINGS,
  HealthDatabase,
  LanguageCode,
  Medication,
  MedicationIntake,
  NotificationSound,
  SugarMeasurementType,
  ThemeMode,
} from '../types';

function escapeXml(value: string | number | boolean | null | undefined): string {
  if (value === null || value === undefined) return '';
  return String(value)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&apos;');
}

export function exportDatabaseToXml(db: HealthDatabase): string {
  const lines: string[] = [];
  lines.push('<?xml version="1.0" encoding="UTF-8"?>');
  lines.push(`<health_monitor version="10" exportedAt="${Date.now()}">`);

  lines.push('  <blood_pressure_measurements>');
  for (const m of db.bloodPressure) {
    lines.push(
      `    <measurement id="${escapeXml(m.id)}" systolic="${escapeXml(m.systolic)}" diastolic="${escapeXml(m.diastolic)}" pulse="${escapeXml(m.pulse)}" timestamp="${escapeXml(m.timestamp)}" note="${escapeXml(m.note)}" medicationNote="${escapeXml(m.medicationNote)}" />`
    );
  }
  lines.push('  </blood_pressure_measurements>');

  lines.push('  <blood_sugar_measurements>');
  for (const s of db.bloodSugar) {
    lines.push(
      `    <measurement id="${escapeXml(s.id)}" glucoseLevel="${escapeXml(s.glucoseLevel)}" measurementType="${escapeXml(s.measurementType)}" timestamp="${escapeXml(s.timestamp)}" note="${escapeXml(s.note)}" medicationNote="${escapeXml(s.medicationNote)}" foodNote="${escapeXml(s.foodNote)}" breadUnits="${escapeXml(s.breadUnits)}" />`
    );
  }
  lines.push('  </blood_sugar_measurements>');

  lines.push('  <medications>');
  for (const med of db.medications) {
    lines.push(
      `    <medication id="${escapeXml(med.id)}" name="${escapeXml(med.name)}" dosage="${escapeXml(med.dosage)}" timesPerDay="${escapeXml(med.timesPerDay)}" stockQuantity="${escapeXml(med.stockQuantity)}" minStockThreshold="${escapeXml(med.minStockThreshold)}" lastPurchaseDate="${escapeXml(med.lastPurchaseDate)}" purchaseIntervalDays="${escapeXml(med.purchaseIntervalDays)}" reminderEnabled="${escapeXml(med.reminderEnabled)}" reminderTimes="${escapeXml(med.reminderTimes.join(','))}" />`
    );
  }
  lines.push('  </medications>');

  lines.push('  <medication_intake>');
  for (const intake of db.medicationIntake) {
    lines.push(
      `    <intake id="${escapeXml(intake.id)}" medicationId="${escapeXml(intake.medicationId)}" medicationName="${escapeXml(intake.medicationName)}" dosage="${escapeXml(intake.dosage)}" scheduledTime="${escapeXml(intake.scheduledTime)}" takenTime="${escapeXml(intake.takenTime ?? '')}" isTaken="${escapeXml(intake.isTaken)}" note="${escapeXml(intake.note)}" />`
    );
  }
  lines.push('  </medication_intake>');

  const st = db.settings;
  lines.push('  <settings>');
  lines.push(
    `    <setting id="${escapeXml(st.id)}" bpReminderEnabled="${escapeXml(st.bpReminderEnabled)}" bpReminderTimes="${escapeXml(st.bpReminderTimes.join(','))}" bpMeasurementsPerDay="${escapeXml(st.bpMeasurementsPerDay)}" lowStockAlertEnabled="${escapeXml(st.lowStockAlertEnabled)}" purchaseReminderEnabled="${escapeXml(st.purchaseReminderEnabled)}" themeMode="${escapeXml(st.themeMode)}" backgroundMode="${escapeXml(st.backgroundMode)}" languageCode="${escapeXml(st.languageCode)}" notificationSoundUri="${escapeXml(st.notificationSoundUri)}" sugarReminderEnabled="${escapeXml(st.sugarReminderEnabled)}" sugarReminderTimes="${escapeXml(st.sugarReminderTimes.join(','))}" sugarMeasurementsPerDay="${escapeXml(st.sugarMeasurementsPerDay)}" />`
  );
  lines.push('  </settings>');

  lines.push('</health_monitor>');
  return lines.join('\n');
}

export interface ValidationResult {
  valid: boolean;
  error?: string;
  counts?: {
    bloodPressure: number;
    bloodSugar: number;
    medications: number;
    medicationIntake: number;
  };
  data?: HealthDatabase;
}

const VALID_SUGAR_TYPES: SugarMeasurementType[] = ['FASTING', 'BEFORE_MEAL', 'AFTER_MEAL', 'RANDOM'];
const VALID_THEMES: ThemeMode[] = ['LIGHT', 'DARK', 'SYSTEM'];
const VALID_BGS: BackgroundMode[] = ['DEFAULT', 'GRADIENT', 'GRID', 'WARM'];
const VALID_LANGS: LanguageCode[] = ['en', 'ru', 'uk', 'zh', 'ko'];
const VALID_SOUNDS: NotificationSound[] = ['default', 'chime', 'silent'];

function parseTimeList(raw: string | null, fallback: string[]): string[] {
  if (!raw || !raw.trim()) return fallback;
  return raw
    .split(',')
    .map((s) => s.trim())
    .filter((s) => /^\d{1,2}:\d{2}$/.test(s));
}

export function importDatabaseFromXml(xmlText: string): ValidationResult {
  try {
    const parser = new DOMParser();
    const doc = parser.parseFromString(xmlText, 'application/xml');
    const parseErr = doc.querySelector('parsererror');
    if (parseErr) {
      return { valid: false, error: 'Invalid XML syntax.' };
    }
    const root = doc.documentElement;
    if (!root || root.tagName !== 'health_monitor') {
      return { valid: false, error: 'Missing <health_monitor> root element.' };
    }

    const bloodPressure: BloodPressureMeasurement[] = Array.from(
      root.querySelectorAll('blood_pressure_measurements > measurement')
    ).map((el, idx) => ({
      id: Number(el.getAttribute('id')) || idx + 1,
      systolic: Number(el.getAttribute('systolic')) || 120,
      diastolic: Number(el.getAttribute('diastolic')) || 80,
      pulse: Number(el.getAttribute('pulse')) || 70,
      timestamp: Number(el.getAttribute('timestamp')) || Date.now(),
      note: el.getAttribute('note') ?? '',
      medicationNote: el.getAttribute('medicationNote') ?? '',
    }));

    const bloodSugar: BloodSugarMeasurement[] = Array.from(
      root.querySelectorAll('blood_sugar_measurements > measurement')
    ).map((el, idx) => {
      const t = el.getAttribute('measurementType') as SugarMeasurementType;
      return {
        id: Number(el.getAttribute('id')) || idx + 1,
        glucoseLevel: Number(el.getAttribute('glucoseLevel')) || 5.5,
        measurementType: VALID_SUGAR_TYPES.includes(t) ? t : 'RANDOM',
        timestamp: Number(el.getAttribute('timestamp')) || Date.now(),
        note: el.getAttribute('note') ?? '',
        medicationNote: el.getAttribute('medicationNote') ?? '',
        foodNote: el.getAttribute('foodNote') ?? '',
        breadUnits: Number(el.getAttribute('breadUnits')) || 0,
      };
    });

    const medications: Medication[] = Array.from(
      root.querySelectorAll('medications > medication')
    ).map((el, idx) => ({
      id: Number(el.getAttribute('id')) || idx + 1,
      name: el.getAttribute('name') ?? 'Medication',
      dosage: el.getAttribute('dosage') ?? '',
      timesPerDay: Math.max(1, Number(el.getAttribute('timesPerDay')) || 1),
      stockQuantity: Math.max(0, Number(el.getAttribute('stockQuantity')) || 0),
      minStockThreshold: Math.max(0, Number(el.getAttribute('minStockThreshold')) || 5),
      lastPurchaseDate: Number(el.getAttribute('lastPurchaseDate')) || Date.now(),
      purchaseIntervalDays: Math.max(0, Number(el.getAttribute('purchaseIntervalDays')) || 30),
      reminderEnabled: el.getAttribute('reminderEnabled') === 'true',
      reminderTimes: parseTimeList(el.getAttribute('reminderTimes'), ['08:00']),
    }));

    const medicationIntake: MedicationIntake[] = Array.from(
      root.querySelectorAll('medication_intake > intake')
    ).map((el, idx) => {
      const takenRaw = el.getAttribute('takenTime');
      return {
        id: Number(el.getAttribute('id')) || idx + 1,
        medicationId: Number(el.getAttribute('medicationId')) || 0,
        medicationName: el.getAttribute('medicationName') ?? '',
        dosage: el.getAttribute('dosage') ?? '',
        scheduledTime: Number(el.getAttribute('scheduledTime')) || Date.now(),
        takenTime: takenRaw ? Number(takenRaw) || null : null,
        isTaken: el.getAttribute('isTaken') === 'true',
        note: el.getAttribute('note') ?? '',
      };
    });

    let settings: AppSettings = { ...DEFAULT_SETTINGS };
    const stEl = root.querySelector('settings > setting');
    if (stEl) {
      const theme = stEl.getAttribute('themeMode') as ThemeMode;
      const bg = stEl.getAttribute('backgroundMode') as BackgroundMode;
      const lang = stEl.getAttribute('languageCode') as LanguageCode;
      const sound = stEl.getAttribute('notificationSoundUri') as NotificationSound;
      settings = {
        id: 1,
        bpReminderEnabled: stEl.getAttribute('bpReminderEnabled') === 'true',
        bpReminderTimes: parseTimeList(stEl.getAttribute('bpReminderTimes'), DEFAULT_SETTINGS.bpReminderTimes),
        bpMeasurementsPerDay: Math.max(1, Math.min(6, Number(stEl.getAttribute('bpMeasurementsPerDay')) || 2)),
        lowStockAlertEnabled: stEl.getAttribute('lowStockAlertEnabled') !== 'false',
        purchaseReminderEnabled: stEl.getAttribute('purchaseReminderEnabled') !== 'false',
        themeMode: VALID_THEMES.includes(theme) ? theme : DEFAULT_SETTINGS.themeMode,
        backgroundMode: VALID_BGS.includes(bg) ? bg : DEFAULT_SETTINGS.backgroundMode,
        languageCode: VALID_LANGS.includes(lang) ? lang : DEFAULT_SETTINGS.languageCode,
        notificationSoundUri: VALID_SOUNDS.includes(sound) ? sound : DEFAULT_SETTINGS.notificationSoundUri,
        sugarReminderEnabled: stEl.getAttribute('sugarReminderEnabled') === 'true',
        sugarReminderTimes: parseTimeList(stEl.getAttribute('sugarReminderTimes'), DEFAULT_SETTINGS.sugarReminderTimes),
        sugarMeasurementsPerDay: Math.max(1, Math.min(6, Number(stEl.getAttribute('sugarMeasurementsPerDay')) || 3)),
      };
    }

    return {
      valid: true,
      counts: {
        bloodPressure: bloodPressure.length,
        bloodSugar: bloodSugar.length,
        medications: medications.length,
        medicationIntake: medicationIntake.length,
      },
      data: { bloodPressure, bloodSugar, medications, medicationIntake, settings },
    };
  } catch {
    return { valid: false, error: 'Failed to parse XML backup file.' };
  }
}
