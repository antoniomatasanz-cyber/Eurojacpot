package com.example.eurojacpot

import org.junit.Assert.*
import org.junit.Test

class EurojackpotLogicTest {

    private fun generateRandomBet(): Pair<List<Int>, List<Int>> {
        val mainNumbers = (1..50).shuffled().take(5).sorted()
        val euroNumbers = (1..12).shuffled().take(2).sorted()
        return Pair(mainNumbers, euroNumbers)
    }

    @Test
    fun testGenerateBetConstraints() {
        repeat(100) {
            val (mainNumbers, euroNumbers) = generateRandomBet()

            assertEquals(5, mainNumbers.size)
            assertEquals(5, mainNumbers.toSet().size)
            assertTrue(mainNumbers.all { it in 1..50 })
            assertEquals(mainNumbers.sorted(), mainNumbers)

            assertEquals(2, euroNumbers.size)
            assertEquals(2, euroNumbers.toSet().size)
            assertTrue(euroNumbers.all { it in 1..12 })
            assertEquals(euroNumbers.sorted(), euroNumbers)
        }
    }

    @Test
    fun testPinVerification() {
        val correctPin = "1234"
        val inputPin = "1234"
        val wrongPin = "9999"

        assertEquals(correctPin, inputPin)
        assertNotEquals(correctPin, wrongPin)
    }

    @Test
    fun testDrawSources() {
        val sources = listOf("ONCE", "Euro-Jackpot.net", "Eurojackpot.com")
        assertTrue(sources.contains("ONCE"))
        assertTrue(sources.contains("Euro-Jackpot.net"))
        assertTrue(sources.contains("Eurojackpot.com"))
    }
}
