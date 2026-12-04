package com.example.mobile2lab

import androidx.compose.runtime.*
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** Хранит последний подход каждого упражнения и восстанавливает записи из сохранённого состояния. */
class WorkoutViewModel(private val state: SavedStateHandle) : ViewModel() {
    /** Последние записанные подходы, по одному на упражнение. */
    var savedSets by mutableStateOf(Json.decodeFromString<List<WorkoutSet>>(state.get<String>("sets") ?: "[]"))
        private set

    /** Заменяет предыдущий подход для упражнения из [set]. */
    fun saveSet(set: WorkoutSet) {
        savedSets = savedSets.filterNot { it.exerciseId == set.exerciseId } + set
        state["sets"] = Json.encodeToString(savedSets)
    }
}
