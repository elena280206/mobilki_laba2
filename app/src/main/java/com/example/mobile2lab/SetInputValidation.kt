package com.example.mobile2lab

/** Проверяет формат и допустимые значения полей подхода. */
object SetInputValidation {
    private val weightInput = Regex("[0-9]*([.,][0-9]*)?")
    private val completeWeight = Regex("([0-9]+([.,][0-9]+)?|[.,][0-9]+)")
    private val repetitionsInput = Regex("[0-9]*")

    /** Допускает промежуточный ввод веса, включая пустую строку и один разделитель. */
    fun acceptsWeightInput(value: String): Boolean {
        if (!weightInput.matches(value)) return false
        if (value.isEmpty() || value == "." || value == ",") return true
        return value.replace(',', '.').toDoubleOrNull()?.isFinite() == true
    }

    /** Проверяет, что [value] задаёт конечный положительный вес. */
    fun isValidWeight(value: String): Boolean =
        completeWeight.matches(value) &&
            value.replace(',', '.').toDoubleOrNull()?.let { it.isFinite() && it > 0 } == true

    /** Допускает пустую строку или цифры, которые помещаются в тип [Int]. */
    fun acceptsRepetitionsInput(value: String): Boolean =
        repetitionsInput.matches(value) && (value.isEmpty() || value.toIntOrNull() != null)

    /** Проверяет, что [value] задаёт положительное целое число повторений. */
    fun isValidRepetitions(value: String): Boolean =
        repetitionsInput.matches(value) && (value.toIntOrNull() ?: 0) > 0
}
