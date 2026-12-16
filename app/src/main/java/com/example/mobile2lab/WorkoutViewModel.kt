package com.example.mobile2lab

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Предоставляет интерфейсу подходы из Room и обрабатывает их сохранение. */
class WorkoutViewModel(application: Application) : AndroidViewModel(application) {
    /** Блокирует повторное сохранение, пока предыдущая запись не завершилась. */
    var isSaving by mutableStateOf(false)
        private set

    private val repository = WorkoutRepository(
        WorkoutDatabase.getDatabase(application).workoutSetDao()
    )

    /** Сообщает о результате отправки локальной истории на сервер. */
    var syncMessage by mutableStateOf("Ожидание синхронизации")
        private set

    init { sync() }

    fun sync() {
        viewModelScope.launch { syncNow() }
    }

    private suspend fun syncNow() {
        syncMessage = "Синхронизация с Mockoon…"
        try {
            repository.sync()
            syncMessage = "История синхронизирована с Mockoon"
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            syncMessage = "Данные в Room. Mockoon недоступен: ${error.message}. Нажмите «Синхронизировать»."
        }
    }

    /** Удаляет из Room и передаёт удаление в Mockoon. */
    fun deleteSet(set: WorkoutSet) {
        viewModelScope.launch {
            try {
                repository.deleteSet(set.id)
                syncNow()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                syncMessage = "Не удалось удалить подход: ${error.message}"
            }
        }
    }

    override fun onCleared() {
        repository.close()
        super.onCleared()
    }

    /** Последние подходы упражнений, автоматически обновляемые из базы. */
    val savedSets = repository.savedSets.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    /** Вызывает [onSaved] после записи на диск, а [onError] — при ошибке записи. */
    fun saveSet(set: WorkoutSet, onSaved: () -> Unit, onError: () -> Unit) {
        if (isSaving) return
        isSaving = true
        viewModelScope.launch {
            try {
                repository.saveSet(set)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                onError()
                return@launch
            } finally {
                isSaving = false
            }
            onSaved()
            syncNow()
        }
    }
}
