package io.github.r3rr0r.rechner

import io.github.r3rr0r.rechner.calc.CalcLogic
import io.github.r3rr0r.rechner.calc.CalcState
import io.github.r3rr0r.rechner.calc.Evaluator
import io.github.r3rr0r.rechner.calc.Key
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalcTest {

    private fun eval(s: String) = Evaluator.format(Evaluator.evaluate(s))

    private fun type(keys: String): CalcState {
        var st = CalcState()
        for (c in keys) {
            val k = when (c) {
                in '0'..'9' -> Key.Digit(c)
                '.' -> Key.Dot
                '+', '−', '×', '÷', '^' -> Key.Op(c)
                'r' -> Key.Root
                'q' -> Key.Square
                'π' -> Key.Pi
                '%' -> Key.Percent
                'p' -> Key.Paren
                's' -> Key.Sign
                'C' -> Key.Clear
                '<' -> Key.Back
                '=' -> Key.Equals
                else -> error("bad key $c")
            }
            st = CalcLogic.reduce(st, k)
        }
        return st
    }

    @Test fun scientificKeys() {
        assertEquals("1024", eval("2^10"))
        assertEquals("−4", eval("-2^2"))
        assertEquals("512", eval("2^3^2"))
        assertEquals("0.125", eval("2^-3"))
        assertEquals("3", eval("√9"))
        assertEquals("1.41421356237", eval("√2"))
        assertEquals("6.28318530718", eval("2×π"))
        assertEquals("3", eval("9^0.5"))
        assertEquals("25", type("5q=").expression)
        assertEquals("2×√", type("2r").expression)
        assertEquals("2×π×3", type("2π3").expression)
        assertEquals("4", type("r16=").expression)
        assertEquals("8", type("2^3").preview)
        assertEquals("3.14159265359", type("π").preview)
    }

    @Test fun basics() {
        assertEquals("7", eval("3+4"))
        assertEquals("14", eval("2+3×4"))
        assertEquals("20", eval("(2+3)×4"))
        assertEquals("0.5", eval("1÷2"))
        assertEquals("0.333333333333", eval("1÷3"))
        assertEquals("−1", eval("2−3"))
        assertEquals("0.3", eval("0.1+0.2"))
    }

    @Test fun percent() {
        assertEquals("55", eval("50+10%"))
        assertEquals("45", eval("50−10%"))
        assertEquals("5", eval("50×10%"))
        assertEquals("0.25", eval("25%"))
    }

    @Test fun autoCloseAndUnary() {
        assertEquals("−6", eval("2×(−3"))
        assertEquals("6", eval("−(−6)"))
    }

    @Test fun scientific() {
        assertEquals("1E12", eval("1000000×1000000"))
        assertEquals("1E−7", eval("1÷10000000"))
    }

    @Test fun divisionByZero() {
        val st = type("5÷0=")
        assertTrue(st.error)
    }

    @Test fun livePreview() {
        val st = type("12+3")
        assertEquals("12+3", st.expression)
        assertEquals("15", st.preview)
        assertEquals("15", type("12+3×").preview)
        assertNull(type("12").preview)
    }

    @Test fun inputRules() {
        assertEquals("5×", type("5+×").expression)
        assertEquals("0.5", type(".5").expression)
        assertEquals("1.5", type("1..5").expression)
        assertEquals("7", type("007").expression)
        assertEquals("(2+3)×4", type("p2+3p4").expression)
        assertEquals("(−8", type("8s").expression)
        assertEquals("8", type("8ss").expression)
        assertEquals("3×(−2", type("3×2s").expression)
    }

    @Test fun equalsAndContinue() {
        val st = type("6×7=")
        assertEquals("42", st.expression)
        assertEquals("6×7", st.history)
        assertEquals("42+1", type("6×7=+1").expression)
        assertEquals("9", type("6×7=9").expression)
    }

    @Test
    fun historyKeepsNewestFirstWithoutDuplicates() {
        var list = emptyList<io.github.r3rr0r.rechner.calc.HistoryEntry>()
        val a = io.github.r3rr0r.rechner.calc.HistoryEntry("1+1", "2")
        val b = io.github.r3rr0r.rechner.calc.HistoryEntry("2×3", "6")
        list = io.github.r3rr0r.rechner.calc.History.add(list, a)
        list = io.github.r3rr0r.rechner.calc.History.add(list, b)
        list = io.github.r3rr0r.rechner.calc.History.add(list, a)
        assertEquals(listOf(a, b), list)
    }

    @Test
    fun recallInsertsResultIntoInput() {
        val h = io.github.r3rr0r.rechner.calc.History
        assertEquals("6", h.recall(CalcState(), "6").expression)
        assertEquals("1+6", h.recall(CalcState(expression = "1+"), "6").expression)
        assertEquals("2×6", h.recall(CalcState(expression = "2"), "6").expression)
        assertEquals("1+(−4)", h.recall(CalcState(expression = "1+"), "−4").expression)
        assertEquals("6", h.recall(CalcState(expression = "9", evaluated = true), "6").expression)
        assertEquals("7", h.recall(CalcState(expression = "1+"), "6").preview)
    }
}
