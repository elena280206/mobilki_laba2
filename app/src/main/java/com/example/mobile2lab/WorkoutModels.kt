package com.example.mobile2lab

import androidx.annotation.StringRes
import kotlinx.serialization.Serializable

/**
 * Упражнение из каталога.
 *
 * @property id Постоянный идентификатор для переходов между экранами.
 * @property name Строковый ресурс названия.
 * @property muscles Строковый ресурс с группами мышц.
 * @property description Строковый ресурс описания.
 */
data class Exercise(
    val id: Int,
    @param:StringRes val name: Int,
    @param:StringRes val muscles: Int,
    @param:StringRes val description: Int
)

/** Каталог упражнений со стабильными идентификаторами. */
val exercises = listOf(
    Exercise(1, R.string.squat, R.string.squat_muscles, R.string.squat_description),
    Exercise(2, R.string.bench_press, R.string.bench_press_muscles, R.string.bench_press_description),
    Exercise(3, R.string.deadlift, R.string.deadlift_muscles, R.string.deadlift_description),
    Exercise(4, R.string.curl, R.string.curl_muscles, R.string.curl_description),
    Exercise(5, R.string.row, R.string.row_muscles, R.string.row_description),
    Exercise(6, R.string.lunge, R.string.lunge_muscles, R.string.lunge_description),
    Exercise(7, R.string.press, R.string.press_muscles, R.string.press_description),
    Exercise(8, R.string.calf, R.string.calf_muscles, R.string.calf_description)
)

/**
 * Записанный подход для упражнения [exerciseId].
 *
 * @property weight Вес в килограммах в формате ввода пользователя.
 * @property repetitions Введённое число повторений.
 * @property completed Выполнен ли подход.
 */
@Serializable
data class WorkoutSet(
    val exerciseId: Int,
    val weight: String,
    val repetitions: String,
    val completed: Boolean
)
