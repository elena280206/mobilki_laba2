package com.example.mobile2lab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Три состояния запроса к локальному серверу. */
@Composable
fun MockoonCard(state: MockoonUiState, onRetry: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Сообщение с сервера", style = MaterialTheme.typography.titleMedium)
            when (state) {
                MockoonUiState.Loading -> {
                    CircularProgressIndicator()
                    Text("Загрузка…")
                }
                is MockoonUiState.Success -> Text(state.data.message)
                is MockoonUiState.Error -> {
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                    Button(onClick = onRetry) { Text("Повторить") }
                }
            }
        }
    }
}
