package com.healthmonitor.ui.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.healthmonitor.data.local.*
import com.healthmonitor.ui.screens.*

class HomeViewModelFactory(
    private val bloodPressureDao: BloodPressureDao,
    private val medicationDao: MedicationDao,
    private val bloodSugarDao: BloodSugarDao,
    private val uricAcidDao: UricAcidDao
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            return HomeViewModel(bloodPressureDao, medicationDao, bloodSugarDao, uricAcidDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class BloodPressureHistoryViewModelFactory(
    private val bloodPressureDao: BloodPressureDao
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BloodPressureHistoryViewModel::class.java)) {
            return BloodPressureHistoryViewModel(bloodPressureDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class AddBloodPressureViewModelFactory(
    private val bloodPressureDao: BloodPressureDao
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AddBloodPressureViewModel::class.java)) {
            return AddBloodPressureViewModel(bloodPressureDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class BloodSugarHistoryViewModelFactory(
    private val bloodSugarDao: BloodSugarDao
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BloodSugarHistoryViewModel::class.java)) {
            return BloodSugarHistoryViewModel(bloodSugarDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class AddBloodSugarViewModelFactory(
    private val bloodSugarDao: BloodSugarDao
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AddBloodSugarViewModel::class.java)) {
            return AddBloodSugarViewModel(bloodSugarDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class MedicationsViewModelFactory(
    private val medicationDao: MedicationDao
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MedicationsViewModel::class.java)) {
            return MedicationsViewModel(medicationDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class AddEditMedicationViewModelFactory(
    private val medicationDao: MedicationDao
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AddEditMedicationViewModel::class.java)) {
            return AddEditMedicationViewModel(medicationDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class SettingsViewModelFactory(
    private val settingsDao: SettingsDao
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            return SettingsViewModel(settingsDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class TodayViewModelFactory(
    private val medicationDao: MedicationDao,
    private val intakeDao: MedicationIntakeDao
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TodayViewModel::class.java)) {
            return TodayViewModel(medicationDao, intakeDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class UricAcidHistoryViewModelFactory(
    private val uricAcidDao: UricAcidDao
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UricAcidHistoryViewModel::class.java)) {
            return UricAcidHistoryViewModel(uricAcidDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class AddUricAcidViewModelFactory(
    private val uricAcidDao: UricAcidDao
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AddUricAcidViewModel::class.java)) {
            return AddUricAcidViewModel(uricAcidDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class MedicationIntakeHistoryViewModelFactory(
    private val medicationIntakeDao: MedicationIntakeDao
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MedicationIntakeHistoryViewModel::class.java)) {
            return MedicationIntakeHistoryViewModel(medicationIntakeDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
