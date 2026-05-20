package dev.orbit.launcher.core.common

object FuzzyMatcher {
    fun score(query: String, candidate: String): Float {
        val normalizedQuery = query.normalizeForSearch()
        val normalizedCandidate = candidate.normalizeForSearch()
        if (normalizedQuery.isBlank()) return 0f
        if (normalizedCandidate == normalizedQuery) return 1f
        if (normalizedCandidate.startsWith(normalizedQuery)) return 0.92f
        if (normalizedCandidate.contains(normalizedQuery)) return 0.78f

        var queryIndex = 0
        var streak = 0
        var bestStreak = 0
        var gapPenalty = 0

        for (candidateChar in normalizedCandidate) {
            if (queryIndex < normalizedQuery.length && candidateChar == normalizedQuery[queryIndex]) {
                queryIndex++
                streak++
                bestStreak = maxOf(bestStreak, streak)
            } else {
                if (queryIndex > 0) gapPenalty++
                streak = 0
            }
        }

        if (queryIndex != normalizedQuery.length) return 0f

        val coverage = normalizedQuery.length.toFloat() / normalizedCandidate.length.coerceAtLeast(1)
        val continuity = bestStreak.toFloat() / normalizedQuery.length
        val gapFactor = 1f - (gapPenalty.toFloat() / (normalizedCandidate.length * 2)).coerceIn(0f, 0.35f)
        return (0.42f + coverage * 0.28f + continuity * 0.2f + gapFactor * 0.1f).coerceIn(0f, 0.89f)
    }
}

fun String.normalizeForSearch(): String =
    lowercase()
        .replace(Regex("[^a-z0-9 ]"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()
