import { useCallback, useEffect, useState } from 'react';
import {
  AppSettings,
  BloodPressureMeasurement,
  BloodSugarMeasurement,
  DEFAULT_SETTINGS,
  HealthDatabase,
  Medication,
  MedicationIntake,
} from '../types';
import { getScheduledTimestampForToday, isSameDay } from '../utils/health';

const STORAGE_KEY = 'health_monitor_db_v10';

function emptyDatabase(): HealthDatabase {
  return {
    bloodPressure: [],
    bloodSugar: [],
    medications: [],
    medicationIntake: [],
    settings: { ...DEFAULT_SETTINGS },
  };
}

function loadDatabase(): HealthDatabase {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return emptyDatabase();
    const parsed = JSON.parse(raw) as Partial<HealthDatabase>;
    return {
      bloodPressure: Array.isArray(parsed.bloodPressure) ? parsed.bloodPressure : [],
      bloodSugar: Array.isArray(parsed.bloodSugar) ? parsed.bloodSugar : [],
      medications: Array.isArray(parsed.medications) ? parsed.medications : [],
      medicationIntake: Array.isArray(parsed.medicationIntake) ? parsed.medicationIntake : [],
      settings: { ...DEFAULT_SETTINGS, ...(parsed.settings ?? {}) },
    };
  } catch {
    return emptyDatabase();
  }
}

function nextId(items: { id: number }[]): number {
  return items.reduce((max, item) => Math.max(max, item.id), 0) + 1;
}

function ensureTodaySchedule(db: HealthDatabase): HealthDatabase {
  const now = Date.now();
  const additions: MedicationIntake[] = [];
  let currentMaxId = db.medicationIntake.reduce((max, i) => Math.max(max, i.id), 0);

  for (const med of db.medications) {
    if (!med.reminderEnabled || med.reminderTimes.length === 0) continue;
    for (const hhmm of med.reminderTimes) {
      const scheduledTime = getScheduledTimestampForToday(hhmm);
      const exists = db.medicationIntake.some(
        (i) =>
          i.medicationId === med.id &&
          isSameDay(i.scheduledTime, now) &&
          Math.abs(i.scheduledTime - scheduledTime) < 60_000
      );
      if (!exists) {
        currentMaxId += 1;
        additions.push({
          id: currentMaxId,
          medicationId: med.id,
          medicationName: med.name,
          dosage: med.dosage,
          scheduledTime,
          takenTime: null,
          isTaken: false,
          note: '',
        });
      }
    }
  }

  if (additions.length === 0) return db;
  return {
    ...db,
    medicationIntake: [...db.medicationIntake, ...additions],
  };
}

export function useHealthStore() {
  const [db, setDb] = useState<HealthDatabase>(() => ensureTodaySchedule(loadDatabase()));

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(db));
    } catch {
      // Ignore storage quota issues
    }
  }, [db]);

  const addBloodPressure = useCallback(
    (entry: Omit<BloodPressureMeasurement, 'id'>) => {
      setDb((prev) => ({
        ...prev,
        bloodPressure: [{ ...entry, id: nextId(prev.bloodPressure) }, ...prev.bloodPressure].sort(
          (a, b) => b.timestamp - a.timestamp
        ),
      }));
    },
    []
  );

  const updateBloodPressure = useCallback((entry: BloodPressureMeasurement) => {
    setDb((prev) => ({
      ...prev,
      bloodPressure: prev.bloodPressure
        .map((item) => (item.id === entry.id ? entry : item))
        .sort((a, b) => b.timestamp - a.timestamp),
    }));
  }, []);

  const deleteBloodPressure = useCallback((id: number) => {
    setDb((prev) => ({
      ...prev,
      bloodPressure: prev.bloodPressure.filter((item) => item.id !== id),
    }));
  }, []);

  const deleteOldBloodPressure = useCallback((days: number): number => {
    const cutoff = Date.now() - days * 86_400_000;
    let removed = 0;
    setDb((prev) => {
      const kept = prev.bloodPressure.filter((item) => item.timestamp >= cutoff);
      removed = prev.bloodPressure.length - kept.length;
      return { ...prev, bloodPressure: kept };
    });
    return removed;
  }, []);

  const addBloodSugar = useCallback((entry: Omit<BloodSugarMeasurement, 'id'>) => {
    setDb((prev) => ({
      ...prev,
      bloodSugar: [{ ...entry, id: nextId(prev.bloodSugar) }, ...prev.bloodSugar].sort(
        (a, b) => b.timestamp - a.timestamp
      ),
    }));
  }, []);

  const updateBloodSugar = useCallback((entry: BloodSugarMeasurement) => {
    setDb((prev) => ({
      ...prev,
      bloodSugar: prev.bloodSugar
        .map((item) => (item.id === entry.id ? entry : item))
        .sort((a, b) => b.timestamp - a.timestamp),
    }));
  }, []);

  const deleteBloodSugar = useCallback((id: number) => {
    setDb((prev) => ({
      ...prev,
      bloodSugar: prev.bloodSugar.filter((item) => item.id !== id),
    }));
  }, []);

  const deleteOldBloodSugar = useCallback((days: number): number => {
    const cutoff = Date.now() - days * 86_400_000;
    let removed = 0;
    setDb((prev) => {
      const kept = prev.bloodSugar.filter((item) => item.timestamp >= cutoff);
      removed = prev.bloodSugar.length - kept.length;
      return { ...prev, bloodSugar: kept };
    });
    return removed;
  }, []);

  const addMedication = useCallback((med: Omit<Medication, 'id'>) => {
    setDb((prev) => {
      const created: Medication = { ...med, id: nextId(prev.medications) };
      return ensureTodaySchedule({
        ...prev,
        medications: [...prev.medications, created],
      });
    });
  }, []);

  const updateMedication = useCallback((med: Medication) => {
    setDb((prev) => {
      const medications = prev.medications.map((m) => (m.id === med.id ? med : m));
      const now = Date.now();
      // Remove un-taken future/today auto-scheduled doses for this med so updated reminder times stay in sync
      const preservedIntake = prev.medicationIntake.filter(
        (i) => !(i.medicationId === med.id && isSameDay(i.scheduledTime, now) && !i.isTaken)
      );
      return ensureTodaySchedule({
        ...prev,
        medications,
        medicationIntake: preservedIntake.map((i) =>
          i.medicationId === med.id
            ? { ...i, medicationName: med.name, dosage: med.dosage }
            : i
        ),
      });
    });
  }, []);

  const deleteMedication = useCallback((id: number) => {
    setDb((prev) => ({
      ...prev,
      medications: prev.medications.filter((m) => m.id !== id),
      medicationIntake: prev.medicationIntake.filter((i) => i.medicationId !== id || i.isTaken),
    }));
  }, []);

  const adjustMedicationStock = useCallback((id: number, delta: number) => {
    setDb((prev) => ({
      ...prev,
      medications: prev.medications.map((m) =>
        m.id === id ? { ...m, stockQuantity: Math.max(0, m.stockQuantity + delta) } : m
      ),
    }));
  }, []);

  const recordMedicationPurchase = useCallback((id: number, addQty = 0) => {
    setDb((prev) => ({
      ...prev,
      medications: prev.medications.map((m) =>
        m.id === id
          ? {
              ...m,
              lastPurchaseDate: Date.now(),
              stockQuantity: Math.max(0, m.stockQuantity + addQty),
            }
          : m
      ),
    }));
  }, []);

  const toggleIntakeTaken = useCallback((intakeId: number) => {
    setDb((prev) => {
      const target = prev.medicationIntake.find((i) => i.id === intakeId);
      if (!target) return prev;
      const nextTaken = !target.isTaken;
      const stockDelta = nextTaken ? -1 : 1;
      return {
        ...prev,
        medicationIntake: prev.medicationIntake.map((i) =>
          i.id === intakeId
            ? { ...i, isTaken: nextTaken, takenTime: nextTaken ? Date.now() : null }
            : i
        ),
        medications: prev.medications.map((m) =>
          m.id === target.medicationId
            ? { ...m, stockQuantity: Math.max(0, m.stockQuantity + stockDelta) }
            : m
        ),
      };
    });
  }, []);

  const updateIntakeNote = useCallback((intakeId: number, note: string) => {
    setDb((prev) => ({
      ...prev,
      medicationIntake: prev.medicationIntake.map((i) =>
        i.id === intakeId ? { ...i, note } : i
      ),
    }));
  }, []);

  const logManualIntake = useCallback((medicationId: number, note = '') => {
    setDb((prev) => {
      const med = prev.medications.find((m) => m.id === medicationId);
      if (!med) return prev;
      const now = Date.now();
      const intake: MedicationIntake = {
        id: nextId(prev.medicationIntake),
        medicationId: med.id,
        medicationName: med.name,
        dosage: med.dosage,
        scheduledTime: now,
        takenTime: now,
        isTaken: true,
        note,
      };
      return {
        ...prev,
        medicationIntake: [...prev.medicationIntake, intake],
        medications: prev.medications.map((m) =>
          m.id === med.id ? { ...m, stockQuantity: Math.max(0, m.stockQuantity - 1) } : m
        ),
      };
    });
  }, []);

  const updateSettings = useCallback((patch: Partial<AppSettings>) => {
    setDb((prev) => ({
      ...prev,
      settings: { ...prev.settings, ...patch, id: 1 },
    }));
  }, []);

  const replaceDatabase = useCallback((next: HealthDatabase) => {
    setDb(ensureTodaySchedule(next));
  }, []);

  return {
    db,
    addBloodPressure,
    updateBloodPressure,
    deleteBloodPressure,
    deleteOldBloodPressure,
    addBloodSugar,
    updateBloodSugar,
    deleteBloodSugar,
    deleteOldBloodSugar,
    addMedication,
    updateMedication,
    deleteMedication,
    adjustMedicationStock,
    recordMedicationPurchase,
    toggleIntakeTaken,
    updateIntakeNote,
    logManualIntake,
    updateSettings,
    replaceDatabase,
  };
}
