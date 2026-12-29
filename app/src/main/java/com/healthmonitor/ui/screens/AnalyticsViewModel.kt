package com.healthmonitor.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthmonitor.data.analytics.AnalyticsPeriod
import com.healthmonitor.data.analytics.HealthAlert
import com.healthmonitor.data.analytics.HealthAnalytics
import com.healthmonitor.data.analytics.HealthDigest
import com.healthmonitor.data.model.BloodOxygenMeasurement
import com.healthmonitor.data.model.BloodPressureMeasurement
import com.healthmonitor.data.model.BloodSugarMeasurement
import com.healthmonitor.data.model.BodyTemperatureMeasurement
import com.healthmonitor.data.model.CholesterolMeasurement
import com.healthmonitor.data.model.UricAcidMeasurement
import com.healthmonitor.data.model.WeightMeasurement
import com.healthmonitor.data.repository.HealthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val repository: HealthRepository
) : ViewModel() {

    sealed class UiState {
        object Loading : UiState()
        data class Success(
            val period: AnalyticsPeriod,
            val digest: HealthDigest,
            val alerts: List<HealthAlert>
        ) : UiState()
        data class Error(val message: String) : UiState()
    }

    private data class PartialData(
        val bp: List<BloodPressureMeasurement>,
        val sugar: List<BloodSugarMeasurement>,
        val weight: List<WeightMeasurement>,
        val uric: List<UricAcidMeasurement>,
        val temperature: List<BodyTemperatureMeasurement>,
        val oxygen: List<BloodOxygenMeasurement>,
        val cholesterol: List<CholesterolMeasurement>
    )

    private data class SecondaryData(
        val oxygen: List<BloodOxygenMeasurement>,
        val cholesterol: List<CholesterolMeasurement>,
        val period: AnalyticsPeriod
    )

    private val _period = MutableStateFlow(AnalyticsPeriod.WEEK)
    val period: StateFlow<AnalyticsPeriod> = _period.asStateFlow()

    val uiState: StateFlow<UiState>

    init {
        val partialFlow = combine(
            repository.getAllBloodPressureMeasurements(),
            repository.getAllBloodSugarMeasurements(),
            repository.getAllWeightMeasurements(),
            repository.getAllUricAcidMeasurements(),
            repository.getAllBodyTemperatureMeasurements()
        ) { bp, sugar, weight, uric, temperature ->
            PartialData(
                bp = bp,
                sugar = sugar,
                weight = weight,
                uric = uric,
                temperature = temperature,
                oxygen = emptyList(),
                cholesterol = emptyList()
            )
        }

        val secondaryFlow = combine(
            repository.getAllBloodOxygenMeasurements(),
            repository.getAllCholesterolMeasurements(),
            _period
        ) { oxygen, cholesterol, period ->
            SecondaryData(oxygen = oxygen, cholesterol = cholesterol, period = period)
        }

        val combined: Flow<UiState> = combine(partialFlow, secondaryFlow) { partial, secondary ->
            val now = System.currentTimeMillis()
            UiState.Success(
                period = secondary.period,
                digest = HealthAnalytics.buildDigest(
                    now = now,
                    period = secondary.period,
                    bloodPressure = partial.bp,
                    bloodSugar = partial.sugar,
                    weight = partial.weight,
                    uricAcid = partial.uric,
                    temperature = partial.temperature,
                    bloodOxygen = secondary.oxygen,
                    cholesterol = secondary.cholesterol
                ),
                alerts = HealthAnalytics.detectAlerts(
                    now = now,
                    bloodPressure = partial.bp,
                    bloodSugar = partial.sugar,
                    weight = partial.weight,
                    uricAcid = partial.uric,
                    temperature = partial.temperature,
                    bloodOxygen = secondary.oxygen,
                    cholesterol = secondary.cholesterol
                )
            )
        }

        uiState = combined
            .catch { e -> emit(UiState.Error(e.message ?: "Failed to load analytics")) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, UiState.Loading)
    }

    fun setPeriod(period: AnalyticsPeriod) {
        _period.value = period
    }
}
