package com.healthmonitor.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.healthmonitor.data.local.AppDatabase
import com.healthmonitor.ui.screens.*

@Composable
fun AppNavGraph(
    navController: NavHostController,
    database: AppDatabase
) {
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            val viewModel: HomeViewModel = viewModel(
                factory = HomeViewModelFactory(
                    bloodPressureDao = database.bloodPressureDao(),
                    medicationDao = database.medicationDao(),
                    bloodSugarDao = database.bloodSugarDao(),
                    uricAcidDao = database.uricAcidDao()
                )
            )
            HomeScreen(
                onNavigateToToday = { navController.navigate("today") },
                onNavigateToBloodPressure = { navController.navigate("blood_pressure") },
                onNavigateToBloodSugar = { navController.navigate("blood_sugar") },
                onNavigateToMedications = { navController.navigate("medications") },
                onNavigateToSettings = { navController.navigate("settings") },
                onNavigateToUricAcid = { navController.navigate("uric_acid") },
                viewModel = viewModel
            )
        }

        composable("today") {
            val viewModel: TodayViewModel = viewModel(
                factory = TodayViewModelFactory(
                    medicationDao = database.medicationDao(),
                    intakeDao = database.medicationIntakeDao()
                )
            )
            TodayScreen(
                onBackClick = { navController.popBackStack() },
                onHistoryClick = { navController.navigate("medication_intake_history") },
                viewModel = viewModel
            )
        }

        composable("blood_pressure") {
            val viewModel: BloodPressureHistoryViewModel = viewModel(
                factory = BloodPressureHistoryViewModelFactory(bloodPressureDao = database.bloodPressureDao())
            )
            BloodPressureHistoryScreen(
                onAddClick = { navController.navigate("add_blood_pressure") },
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable("add_blood_pressure") {
            val viewModel: AddBloodPressureViewModel = viewModel(
                factory = AddBloodPressureViewModelFactory(bloodPressureDao = database.bloodPressureDao())
            )
            AddBloodPressureScreen(
                onSaveClick = { navController.popBackStack("blood_pressure", false) },
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable("blood_sugar") {
            val viewModel: BloodSugarHistoryViewModel = viewModel(
                factory = BloodSugarHistoryViewModelFactory(bloodSugarDao = database.bloodSugarDao())
            )
            BloodSugarHistoryScreen(
                onAddClick = { navController.navigate("add_blood_sugar") },
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable("add_blood_sugar") {
            val viewModel: AddBloodSugarViewModel = viewModel(
                factory = AddBloodSugarViewModelFactory(bloodSugarDao = database.bloodSugarDao())
            )
            AddBloodSugarScreen(
                onSaveClick = { navController.popBackStack("blood_sugar", false) },
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable("medications") {
            val viewModel: MedicationsViewModel = viewModel(
                factory = MedicationsViewModelFactory(medicationDao = database.medicationDao())
            )
            MedicationsScreen(
                onAddClick = { navController.navigate("add_medication") },
                onBackClick = { navController.popBackStack() },
                onEditClick = { medication -> navController.navigate("edit_medication/${medication.id}") },
                viewModel = viewModel
            )
        }

        composable("add_medication") {
            val viewModel: AddEditMedicationViewModel = viewModel(
                factory = AddEditMedicationViewModelFactory(medicationDao = database.medicationDao())
            )
            viewModel.context = navController.context
            AddEditMedicationScreen(
                medicationId = null,
                onSaveClick = { navController.popBackStack("medications", false) },
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable(
            route = "edit_medication/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { backStackEntry ->
            val medicationId = backStackEntry.arguments?.getLong("id")
            val viewModel: AddEditMedicationViewModel = viewModel(
                factory = AddEditMedicationViewModelFactory(medicationDao = database.medicationDao())
            )
            viewModel.context = navController.context
            AddEditMedicationScreen(
                medicationId = medicationId,
                onSaveClick = { navController.popBackStack("medications", false) },
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable("settings") {
            val viewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModelFactory(settingsDao = database.settingsDao())
            )
            SettingsScreen(
                onBackClick = { navController.popBackStack() },
                onNavigateToExportImport = { navController.navigate("export_import") },
                viewModel = viewModel
            )
        }

        composable("export_import") {
            ExportImportScreen(
                onBackClick = { navController.popBackStack() },
                database = database
            )
        }

        composable("uric_acid") {
            val viewModel: UricAcidHistoryViewModel = viewModel(
                factory = UricAcidHistoryViewModelFactory(uricAcidDao = database.uricAcidDao())
            )
            UricAcidHistoryScreen(
                onAddClick = { navController.navigate("add_uric_acid") },
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable("add_uric_acid") {
            val viewModel: AddUricAcidViewModel = viewModel(
                factory = AddUricAcidViewModelFactory(uricAcidDao = database.uricAcidDao())
            )
            AddUricAcidScreen(
                onSaveClick = { navController.popBackStack("uric_acid", false) },
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable("medication_intake_history") {
            val viewModel: MedicationIntakeHistoryViewModel = viewModel(
                factory = MedicationIntakeHistoryViewModelFactory(medicationIntakeDao = database.medicationIntakeDao())
            )
            MedicationIntakeHistoryScreen(
                onBackClick = { navController.popBackStack() },
                viewModel = viewModel
            )
        }
    }
}
