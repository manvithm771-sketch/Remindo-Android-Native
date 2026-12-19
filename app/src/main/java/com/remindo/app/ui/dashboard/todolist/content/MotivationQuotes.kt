package com.remindo.app.core.common

object MotivationQuotes {
    val all: List<Pair<String, String>> = emptyList()

    fun nextIndex(excludeIndex: Int): Int {
        val total = all.size
        if (total <= 1) return 0
        var candidate = kotlin.random.Random.nextInt(if (excludeIndex in 0 until total) total - 1 else total)
        if (excludeIndex in 0 until total && candidate >= excludeIndex) {
            candidate = (candidate + 1) % total
        }
        return candidate
    }
}
