package com.example.mobile2lab

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

/** Показывает черновик [state] и передаёт изменения полей обработчикам формы. */
@Composable
fun SetEditorScreen(
    state: SetEditorState,
    onExerciseChange: (Int) -> Unit,
    onWeightChange: (String) -> Unit,
    onRepetitionsChange: (String) -> Unit,
    onCompletedChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onSave: () -> Unit,
    isSaving: Boolean = false
) {
    val focusManager = LocalFocusManager.current

    Column(Modifier.fillMaxSize().imePadding()) {

        WorkoutTopBar(stringResource(R.string.add_set), onBack)
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(stringResource(R.string.screen_description), style = MaterialTheme.typography.bodyLarge)

            Text(stringResource(R.string.exercise), style = MaterialTheme.typography.titleMedium)

            ExercisePicker(exercises.map { it.name }, exercises.indexOfFirst { it.id == state.exerciseId }) {
                onExerciseChange(exercises[it].id)
            }

            OutlinedTextField(
                value = state.weight,
                onValueChange = onWeightChange,
                label = { Text(stringResource(R.string.weight)) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                singleLine = true,
                isError = state.weightError,
                // сообщ. об ошибке
                supportingText = { Text(stringResource(if (state.weightError) R.string.weight_error else R.string.weight_hint)) },
                modifier = Modifier.fillMaxWidth().testTag("weight_input")
            )

            OutlinedTextField(
                value = state.repetitions,
                onValueChange = onRepetitionsChange,
                label = { Text(stringResource(R.string.repetitions)) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                singleLine = true,
                isError = state.repetitionsError,
                // выводит подсказку
                supportingText = { Text(stringResource(if (state.repetitionsError) R.string.repetitions_error else R.string.repetitions_hint)) },
                modifier = Modifier.fillMaxWidth().testTag("repetitions_input")
            )
            // размещает подпись и переключатель рядом
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.set_completed), modifier = Modifier.weight(1f))

                Switch(checked = state.completed, onCheckedChange = onCompletedChange)
            }

            Button(
                onClick = {
                    focusManager.clearFocus()
                    onSave()
                },
                enabled = state.canSave && !isSaving,
                modifier = Modifier.fillMaxWidth().testTag("save_set")
            ) { Text(stringResource(R.string.save_set)) }

            Text(stringResource(R.string.storage_notice), style = MaterialTheme.typography.bodySmall)
        }
    }
}
