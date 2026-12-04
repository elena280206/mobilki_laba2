package com.example.mobile2lab

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Для эмулятора Android 10.0.2.2 — компьютер с Mockoon.
// Порт 3000 замените на порт Mockoon. Для реального устройства укажите LAN IP
// компьютера, например http://192.168.1.10:3000 (оба устройства в одной сети).
private const val MOCKOON_BASE_URL = "http://10.0.2.2:3000"

/** Ответ GET /message: {"message":"Привет из Mockoon!"}. */
@Serializable
data class MockoonMessage(val message: String)

sealed interface MockoonUiState {
    data object Loading : MockoonUiState
    data class Success(val data: MockoonMessage) : MockoonUiState
    data class Error(val message: String) : MockoonUiState
}

/** Один клиент на время жизни ViewModel; запрос не блокирует главный поток. */
class MockoonViewModel : ViewModel() {
    private val client = HttpClient(OkHttp) {
        expectSuccess = true // HTTP 4xx/5xx попадут в catch.
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 10_000
            connectTimeoutMillis = 5_000
            socketTimeoutMillis = 10_000
        }
    }

    var uiState: MockoonUiState by mutableStateOf(MockoonUiState.Loading)
        private set
    private var requestJob: Job? = null

    init {
        load()
    }

    fun load() {
        if (requestJob?.isActive == true) return
        uiState = MockoonUiState.Loading
        requestJob = viewModelScope.launch {
            uiState = try {
                val data = client.get("$MOCKOON_BASE_URL/message").body<MockoonMessage>()
                MockoonUiState.Success(data)
            } catch (e: CancellationException) {
                throw e // Отмена при закрытии экрана не является сетевой ошибкой.
            } catch (e: ResponseException) {
                MockoonUiState.Error("Mockoon вернул HTTP ${e.response.status.value}.")
            } catch (e: Exception) {
                MockoonUiState.Error(
                    "Не удалось загрузить данные. Проверьте запуск Mockoon, адрес сервера " +
                        "и формат JSON: ожидается поле message."
                )
            }
        }
    }

    override fun onCleared() {
        client.close()
        super.onCleared()
    }
}
