package io.github.r3rr0r.rechner

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import io.github.r3rr0r.rechner.calc.CalcLogic
import io.github.r3rr0r.rechner.calc.CalcState
import io.github.r3rr0r.rechner.calc.History
import io.github.r3rr0r.rechner.calc.HistoryEntry
import io.github.r3rr0r.rechner.calc.Key

class CalculatorViewModel : ViewModel() {
    var state by mutableStateOf(CalcState())
        private set

    var history by mutableStateOf(emptyList<HistoryEntry>())
        private set

    fun onKey(key: Key) {
        val next = CalcLogic.reduce(state, key)
        if (next.evaluated && !state.evaluated && next.history != null) {
            history = History.add(history, HistoryEntry(next.history, next.expression))
        }
        state = next
    }

    fun recall(entry: HistoryEntry) {
        state = History.recall(state, entry.result)
    }

    fun clearHistory() {
        history = emptyList()
    }
}
