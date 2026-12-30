package com.healthmonitor.ui.navigation

import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.healthmonitor.ui.screens.*

/**
 * Returns to [targetRoute] after a successful save. If the screen was opened directly
 * (for example from a widget deep link), the target route is not on the back stack yet:
 * replace the add screen with the target history screen instead of doing nothing.
 */
private fun NavHostController.navigateAfterSave(targetRoute: String) {
    if (!popBackStack(targetRoute, false)) {
        popBackStack()
        navigate(targetRoute)
    }
}

@Composable
fun AppNavGraph(
    navController: NavHostController
) {
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            val viewModel: HomeViewModel = hiltViewModel()
            HomeScreen(
                onNavigateToToday = { navController.navigate("today") },
                onNavigateToBloodPressure = { navController.navigate("blood_pressure") },
                onNavigateToBloodSugar = { navController.navigate("blood_sugar") },
                onNavigateToMedications = { navController.navigate("medications") },
                onNavigateToSettings = { navController.navigate("settings") },
                onNavigateToUricAcid = { navController.navigate("uric_acid") },
                onNavigateToWeight = { navController.navigate("weight") },
                onNavigateToTemperature = { navController.navigate("body_temperature") },
                onNavigateToBloodOxygen = { navController.navigate("blood_oxygen") },
                onNavigateToCholesterol = { navController.navigate("cholesterol") },
                onNavigateToAnalytics = { navController.navigate("analytics") },
                onNavigateToCycleTracker = { navController.navigate("cycle_tracker") },
                onAddBpClick = { navController.navigate("add_blood_pressure") },
                onAddSugarClick = { navController.navigate("add_blood_sugar") },
                onAddUricAcidClick = { navController.navigate("add_uric_acid") },
                onAddWeightClick = { navController.navigate("add_weight") },
                onAddTemperatureClick = { navController.navigate("add_body_temperature") },
                onAddBloodOxygenClick = { navController.navigate("add_blood_oxygen") },
                onAddCholesterolClick = { navController.navigate("add_cholesterol") },
                viewModel = viewModel
            )
        }

        composable("analytics") {
            val viewModel: AnalyticsViewModel = hiltViewModel()
            AnalyticsScreen(
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable("today") {
            val viewModel: TodayViewModel = hiltViewModel()
            TodayScreen(
                onBackClick = { navController.popBackStack() },
                onHistoryClick = { navController.navigate("medication_intake_history") },
                viewModel = viewModel
            )
        }

        composable("blood_pressure") {
            val viewModel: BloodPressureHistoryViewModel = hiltViewModel()
            BloodPressureHistoryScreen(
                onAddClick = { navController.navigate("add_blood_pressure") },
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable("add_blood_pressure") {
            val viewModel: AddBloodPressureViewModel = hiltViewModel()
            AddBloodPressureScreen(
                onSaveClick = { navController.navigateAfterSave("blood_pressure") },
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable("weight") {
            val viewModel: WeightHistoryViewModel = hiltViewModel()
            WeightHistoryScreen(
                onAddClick = { navController.navigate("add_weight") },
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable("add_weight") {
            val viewModel: AddWeightViewModel = hiltViewModel()
            AddWeightScreen(
                onSaveClick = { navController.navigateAfterSave("weight") },
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable("body_temperature") {
            val viewModel: BodyTemperatureHistoryViewModel = hiltViewModel()
            BodyTemperatureHistoryScreen(
                onAddClick = { navController.navigate("add_body_temperature") },
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable("add_body_temperature") {
            val viewModel: AddBodyTemperatureViewModel = hiltViewModel()
            AddBodyTemperatureScreen(
                onSaveClick = { navController.navigateAfterSave("body_temperature") },
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable("blood_oxygen") {
            val viewModel: BloodOxygenHistoryViewModel = hiltViewModel()
            BloodOxygenHistoryScreen(
                onAddClick = { navController.navigate("add_blood_oxygen") },
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable("add_blood_oxygen") {
            val viewModel: AddBloodOxygenViewModel = hiltViewModel()
            AddBloodOxygenScreen(
                onSaveClick = { navController.navigateAfterSave("blood_oxygen") },
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable("cholesterol") {
            val viewModel: CholesterolHistoryViewModel = hiltViewModel()
            CholesterolHistoryScreen(
                onAddClick = { navController.navigate("add_cholesterol") },
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable("cycle_tracker") {
            val viewModel: CycleTrackerViewModel = hiltViewModel()
            CycleTrackerScreen(
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable("add_cholesterol") {
            val viewModel: AddCholesterolViewModel = hiltViewModel()
            AddCholesterolScreen(
                onSaveClick = { navController.navigateAfterSave("cholesterol") },
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable("blood_sugar") {
            val viewModel: BloodSugarHistoryViewModel = hiltViewModel()
            BloodSugarHistoryScreen(
                onAddClick = { navController.navigate("add_blood_sugar") },
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable("add_blood_sugar") {
            val viewModel: AddBloodSugarViewModel = hiltViewModel()
            AddBloodSugarScreen(
                onSaveClick = { navController.navigateAfterSave("blood_sugar") },
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable("medications") {
            val viewModel: MedicationsViewModel = hiltViewModel()
            MedicationsScreen(
                onAddClick = { navController.navigate("add_medication") },
                onBackClick = { navController.popBackStack() },
                onEditClick = { medication -> navController.navigate("edit_medication/${medication.id}") },
                viewModel = viewModel
            )
        }

        composable("add_medication") {
            val viewModel: AddEditMedicationViewModel = hiltViewModel()
            AddEditMedicationScreen(
                medicationId = null,
                onSaveClick = { navController.navigateAfterSave("medications") },
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable(
            route = "edit_medication/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { backStackEntry ->
            val medicationId = backStackEntry.arguments?.getLong("id")
            val viewModel: AddEditMedicationViewModel = hiltViewModel()
            AddEditMedicationScreen(
                medicationId = medicationId,
                onSaveClick = { navController.navigateAfterSave("medications") },
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable("settings") {
            val viewModel: SettingsViewModel = hiltViewModel()
            SettingsScreen(
                onBackClick = { navController.popBackStack() },
                onNavigateToExportImport = { navController.navigate("export_import") },
                viewModel = viewModel
            )
        }

        composable("export_import") {
            val viewModel: ExportImportViewModel = hiltViewModel()
            ExportImportScreen(
                onBackClick = { navController.popBackStack() },
                database = viewModel.database
            )
        }

        composable("uric_acid") {
            val viewModel: UricAcidHistoryViewModel = hiltViewModel()
            UricAcidHistoryScreen(
                onAddClick = { navController.navigate("add_uric_acid") },
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable("add_uric_acid") {
            val viewModel: AddUricAcidViewModel = hiltViewModel()
            AddUricAcidScreen(
                onSaveClick = { navController.navigateAfterSave("uric_acid") },
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable("medication_intake_history") {
            val viewModel: MedicationIntakeHistoryViewModel = hiltViewModel()
            MedicationIntakeHistoryScreen(
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }
    }
}
