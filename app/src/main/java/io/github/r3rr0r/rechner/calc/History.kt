package io.github.r3rr0r.rechner.calc

data class HistoryEntry(val expression: String, val result: String)

/** Recent calculations, newest first, without duplicates. */
object History {
    const val MAX = 30

    fun add(list: List<HistoryEntry>, entry: HistoryEntry): List<HistoryEntry> =
        (listOf(entry) + list.filterNot { it == entry }).take(MAX)

    /**
     * Inserts a past [result] into the current input: replaces a finished or empty
     * expression, follows an operator or "(", and is multiplied onto a trailing number.
     */
    fun recall(state: CalcState, result: String): CalcState {
        val base = if (state.evaluated || state.error) "" else state.expression
        val value = if (result.startsWith("−") && base.isNotEmpty()) "($result)" else result
        val next = when {
            base.isEmpty() -> value
            base.last() in "+−×÷(" -> base + value
            else -> base + "×" + value
        }
        if (next.length > CalcLogic.MAX_LEN) return state
        return CalcState(expression = next, preview = CalcLogic.preview(next))
    }
}
