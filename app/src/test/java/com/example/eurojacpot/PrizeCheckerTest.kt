package com.example.eurojacpot

import com.example.eurojacpot.data.PrizeChecker
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrizeCheckerTest {
    @Test
    fun allPrizeCombinationsAreRecognized() {
        val prizes = listOf(
            5 to 2,
            5 to 1,
            5 to 0,
            4 to 2,
            4 to 1,
            4 to 0,
            3 to 2,
            3 to 1,
            3 to 0,
            2 to 2,
            2 to 1,
            1 to 2
        )

        prizes.forEach { (mains, euros) ->
            assertTrue("Debe ser premio: $mains+$euros", PrizeChecker.isPrizeCombination(mains, euros))
        }
    }

    @Test
    fun nonPrizeCombinationsAreRejected() {
        listOf(0 to 0, 1 to 0, 1 to 1, 2 to 0, 0 to 2).forEach { (mains, euros) ->
            assertFalse("No debe ser premio: $mains+$euros", PrizeChecker.isPrizeCombination(mains, euros))
        }
    }
}
