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

internal const val MOCKOON_BASE_URL = "http://192.168.1.6:3000"

@Serializable
data class MockoonMessage(val message: String)

sealed interface MockoonUiState {
    data object Loading : MockoonUiState
    data class Success(val data: MockoonMessage) : MockoonUiState
    data class Error(val message: String) : MockoonUiState
}

class MockoonViewModel : ViewModel() {
    private val client = HttpClient(OkHttp) {
        expectSuccess = true
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 10000
            connectTimeoutMillis = 50000
            socketTimeoutMillis = 10000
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
                val data = client
                    .get("$MOCKOON_BASE_URL/message")
                    .body<MockoonMessage>()

                MockoonUiState.Success(data)
            } catch (e: CancellationException) {
                throw e
            } catch (e: ResponseException) {
                MockoonUiState.Error(
                    "Mockoon вернул HTTP ${e.response.status.value}."
                )
            } catch (e: Exception) {
                MockoonUiState.Error(
                    "Не удалось получить данные из Mockoon: " +
                            (e.localizedMessage ?: "неизвестная ошибка")
                )
            }
        }
    }

    override fun onCleared() {
        client.close()
        super.onCleared()
    }
}
