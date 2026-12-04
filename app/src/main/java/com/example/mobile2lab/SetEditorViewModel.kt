package com.example.mobile2lab

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Состояние формы, включая исходный текст обоих полей.
 *
 * @property weightTouched Пользователь редактировал поле веса.
 * @property repetitionsTouched Пользователь редактировал число повторений.
 */
@Serializable
data class SetEditorState(
    val exerciseId: Int,
    val weight: String = "",
    val repetitions: String = "",
    val completed: Boolean = true,
    val weightTouched: Boolean = false,
    val repetitionsTouched: Boolean = false
) {
    private val validWeight get() = SetInputValidation.isValidWeight(weight)
    private val validRepetitions get() = SetInputValidation.isValidRepetitions(repetitions)
    /** Показывать ли ошибку после редактирования веса. */
    val weightError get() = weightTouched && !validWeight
    /** Показывать ли ошибку после редактирования числа повторений. */
    val repetitionsError get() = repetitionsTouched && !validRepetitions
    /** Можно ли сохранить текущие значения веса и повторений. */
    val canSave get() = validWeight && validRepetitions
}

/** Управляет черновиком одной открытой формы записи подхода. */
class SetEditorViewModel(private val handle: SavedStateHandle) : ViewModel() {
    /** Текущий черновик, который отображает экран. */
    var uiState by mutableStateOf(
        handle.get<String>("draft")?.let { Json.decodeFromString<SetEditorState>(it) }
            ?: SetEditorState(handle.toRoute<AddSet>().exerciseId ?: exercises.first().id)
    )
        private set

    /** Обновляет форму и сохраняет [draft] для восстановления. */
    private fun update(draft: SetEditorState) {
        uiState = draft
        handle["draft"] = Json.encodeToString(draft)
    }

    /** Выбирает упражнение по его постоянному идентификатору [id]. */
    fun selectExercise(id: Int) = update(uiState.copy(exerciseId = id))
    /** Сохраняет введённый [text], в том числе при ошибке формата веса. */
    fun changeWeight(text: String) = update(uiState.copy(weight = text, weightTouched = true))
    /** Сохраняет введённый [text] для проверки числа повторений. */
    fun changeRepetitions(text: String) = update(uiState.copy(repetitions = text, repetitionsTouched = true))
    /** Устанавливает отметку выполнения подхода. */
    fun changeCompleted(value: Boolean) = update(uiState.copy(completed = value))

    /**
     * Создаёт подход из текущего черновика.
     *
     * @return Заполненный подход или `null`, если поля содержат ошибку.
     */
    fun makeSet(): WorkoutSet? {
        if (!uiState.canSave) return null
        return WorkoutSet(uiState.exerciseId, uiState.weight, uiState.repetitions, uiState.completed)
    }
}
