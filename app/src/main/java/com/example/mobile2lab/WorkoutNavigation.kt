package com.example.mobile2lab

import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Scaffold
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import androidx.navigation.toRoute
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

/** Вложенный граф экранов дневника. */
@Serializable
data object WorkoutGraph

/** Маршрут к списку упражнений. */
@Serializable
data object ExerciseList

/** История всех записанных подходов. */
@Serializable
data object WorkoutHistory

/** Маршрут к подробностям упражнения. */
@Serializable
data class ExerciseDetails(val exerciseId: Int)

/** Маршрут к форме, где [exerciseId] задаёт предварительный выбор. */
@Serializable
data class AddSet(val exerciseId: Int? = null)

/** Обработчик обращения к недоступной функции. */
fun interface PlaceholderNotifier {
    /** Уведомляет пользователя о недоступности функции. */
    fun notifyPlaceholder()
}

/** Предоставляет вложенным компонентам обработчик [PlaceholderNotifier]. */
val LocalPlaceholderNotifier = staticCompositionLocalOf<PlaceholderNotifier> {
    error("PlaceholderNotifier is not provided")
}


/** Связывает экраны дневника с навигацией и общим состоянием подходов. */
@Composable
fun WorkoutScreen() {
    val navController = rememberNavController()
    val diary: WorkoutViewModel = viewModel()
    val savedSets by diary.savedSets.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val placeholderMessage = stringResource(R.string.not_implemented)
    val savedMessage = stringResource(R.string.saved_message)
    val saveErrorMessage = stringResource(R.string.save_error)
    val notifier = remember(placeholderMessage, scope, snackbarHostState) {
        PlaceholderNotifier {
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(placeholderMessage, withDismissAction = true)
            }
        }
    }

    CompositionLocalProvider(LocalPlaceholderNotifier provides notifier) {
        Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
            NavHost(
                navController = navController,
                startDestination = WorkoutGraph,
                modifier = Modifier.padding(padding)
            ) {
                navigation<WorkoutGraph>(startDestination = ExerciseList) {
                    // показывает список упражнений
                    composable<ExerciseList> {
                        ExerciseListScreen(
                            onHistory = { navController.navigate(WorkoutHistory) },
                            savedSets = savedSets,
                            onExerciseClick = { navController.navigate(ExerciseDetails(it)) },
                            onAddSet = { navController.navigate(AddSet()) }
                        )
                    }
                    // выбранное упражнение и последний подход
                    composable<ExerciseDetails> { entry ->
                        val route = entry.toRoute<ExerciseDetails>()
                        ExerciseDetailsScreen(
                            exercise = exercises.first { it.id == route.exerciseId },
                            savedSet = savedSets.firstOrNull { it.exerciseId == route.exerciseId },
                            onBack = { navController.popBackStack() },
                            onAddSet = { navController.navigate(AddSet(route.exerciseId)) },
                            onHistory = { navController.navigate(WorkoutHistory) }
                        )
                    }
                    // форма записи подхода
                    composable<WorkoutHistory> {
                        WorkoutHistoryScreen(
                            savedSets, diary.syncMessage, diary::sync, diary::deleteSet,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable<AddSet> { entry ->
                        val editor: SetEditorViewModel = viewModel(entry)
                        SetEditorScreen(
                            state = editor.uiState,
                            isSaving = diary.isSaving,
                            onExerciseChange = editor::selectExercise,
                            onWeightChange = editor::changeWeight,
                            onRepetitionsChange = editor::changeRepetitions,
                            onCompletedChange = editor::changeCompleted,
                            onBack = { navController.popBackStack() },
                            // сохраняет подход и открывает подробности
                            onSave = save@{
                                val set = editor.makeSet() ?: return@save
                                diary.saveSet(
                                    set = set,
                                    onSaved = {
                                        navController.navigate(ExerciseDetails(set.exerciseId)) {
                                            popUpTo<ExerciseList>()
                                            launchSingleTop = true
                                        }
                                        scope.launch { snackbarHostState.showSnackbar(savedMessage) }
                                    },
                                    onError = {
                                        scope.launch { snackbarHostState.showSnackbar(saveErrorMessage) }
                                    }
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}
