export type SugarMeasurementType = 'FASTING' | 'BEFORE_MEAL' | 'AFTER_MEAL' | 'RANDOM';

export type ThemeMode = 'LIGHT' | 'DARK' | 'SYSTEM';

export type BackgroundMode = 'DEFAULT' | 'GRADIENT' | 'GRID' | 'WARM';

export type LanguageCode = 'en' | 'ru' | 'uk' | 'zh' | 'ko';

export type NotificationSound = 'default' | 'chime' | 'silent';

export type NavRoute =
  | 'home'
  | 'today'
  | 'blood_pressure'
  | 'blood_sugar'
  | 'medications'
  | 'settings';

export interface BloodPressureMeasurement {
  id: number;
  systolic: number;
  diastolic: number;
  pulse: number;
  timestamp: number;
  note: string;
  medicationNote: string;
}

export interface BloodSugarMeasurement {
  id: number;
  glucoseLevel: number;
  measurementType: SugarMeasurementType;
  timestamp: number;
  note: string;
  medicationNote: string;
  foodNote: string;
  breadUnits: number;
}

export interface Medication {
  id: number;
  name: string;
  dosage: string;
  timesPerDay: number;
  stockQuantity: number;
  minStockThreshold: number;
  lastPurchaseDate: number;
  purchaseIntervalDays: number;
  reminderEnabled: boolean;
  reminderTimes: string[]; // ["08:00", "20:00"]
}

export interface MedicationIntake {
  id: number;
  medicationId: number;
  medicationName: string;
  dosage: string;
  scheduledTime: number;
  takenTime: number | null;
  isTaken: boolean;
  note: string;
}

export interface AppSettings {
  id: number;
  bpReminderEnabled: boolean;
  bpReminderTimes: string[];
  bpMeasurementsPerDay: number;
  lowStockAlertEnabled: boolean;
  purchaseReminderEnabled: boolean;
  themeMode: ThemeMode;
  backgroundMode: BackgroundMode;
  languageCode: LanguageCode;
  notificationSoundUri: NotificationSound;
  sugarReminderEnabled: boolean;
  sugarReminderTimes: string[];
  sugarMeasurementsPerDay: number;
}

export interface HealthDatabase {
  bloodPressure: BloodPressureMeasurement[];
  bloodSugar: BloodSugarMeasurement[];
  medications: Medication[];
  medicationIntake: MedicationIntake[];
  settings: AppSettings;
}

export const DEFAULT_SETTINGS: AppSettings = {
  id: 1,
  bpReminderEnabled: false,
  bpReminderTimes: ['08:00', '20:00'],
  bpMeasurementsPerDay: 2,
  lowStockAlertEnabled: true,
  purchaseReminderEnabled: true,
  themeMode: 'SYSTEM',
  backgroundMode: 'DEFAULT',
  languageCode: 'en',
  notificationSoundUri: 'default',
  sugarReminderEnabled: false,
  sugarReminderTimes: ['07:30', '13:30', '19:30'],
  sugarMeasurementsPerDay: 3,
};
