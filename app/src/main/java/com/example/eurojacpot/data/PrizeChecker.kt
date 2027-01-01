package com.example.eurojacpot.data

object PrizeChecker {
    private val prizeCombinations = setOf(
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

    fun isPrizeCombination(mainMatches: Int, euroMatches: Int): Boolean {
        return (mainMatches to euroMatches) in prizeCombinations
    }
}
