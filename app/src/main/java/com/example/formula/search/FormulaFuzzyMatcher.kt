package com.example.formula.search

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Lightweight, bounded, deterministic fuzzy matcher using Optimal String Alignment
 * (restricted Damerau–Levenshtein distance) and character bigram similarity.
 *
 * Length-aware thresholds prevent short queries (e.g. `pi`, `si`, `emi`) from producing
 * noisy unrelated matches while handling common misspellings and adjacent transpositions
 * in longer queries (e.g. `pythagorian`, `pythagorus`, `qudratic`, `circumfrence`).
 */
object FormulaFuzzyMatcher {

    data class FuzzyMatch(
        val similarity: Float,
        val distance: Int,
        val isPrefix: Boolean = false
    )

    /**
     * Computes restricted Damerau–Levenshtein distance (insert, delete, substitute, adjacent transpose).
     * Returns `maxDistance + 1` immediately when distance exceeds [maxDistance].
     */
    fun damerauLevenshteinBounded(a: String, b: String, maxDistance: Int): Int {
        if (a == b) return 0
        val lenA = a.length
        val lenB = b.length
        if (abs(lenA - lenB) > maxDistance) return maxDistance + 1
        if (lenA == 0) return lenB
        if (lenB == 0) return lenA

        var prevPrev = IntArray(lenB + 1)
        var prev = IntArray(lenB + 1) { it }
        var curr = IntArray(lenB + 1)

        for (i in 1..lenA) {
            curr[0] = i
            var rowMin = curr[0]
            val ai = a[i - 1]
            for (j in 1..lenB) {
                val bj = b[j - 1]
                val cost = if (ai == bj) 0 else 1
                var best = min(
                    min(prev[j] + 1, curr[j - 1] + 1),
                    prev[j - 1] + cost
                )
                if (i > 1 && j > 1 && ai == b[j - 2] && a[i - 2] == bj) {
                    best = min(best, prevPrev[j - 2] + cost)
                }
                curr[j] = best
                if (best < rowMin) rowMin = best
            }
            if (rowMin > maxDistance) return maxDistance + 1
            val tmp = prevPrev
            prevPrev = prev
            prev = curr
            curr = tmp
        }
        return prev[lenB]
    }

    /**
     * Dice coefficient over character bigrams (0f..1f). Helpful for vowel/ending swaps.
     */
    fun bigramSimilarity(a: String, b: String): Float {
        if (a == b) return 1f
        if (a.length < 2 || b.length < 2) return 0f
        val countsA = HashMap<Int, Int>(a.length)
        for (i in 0 until a.length - 1) {
            val key = (a[i].code shl 16) or a[i + 1].code
            countsA[key] = (countsA[key] ?: 0) + 1
        }
        var overlap = 0
        for (i in 0 until b.length - 1) {
            val key = (b[i].code shl 16) or b[i + 1].code
            val available = countsA[key] ?: 0
            if (available > 0) {
                overlap++
                countsA[key] = available - 1
            }
        }
        val total = (a.length - 1) + (b.length - 1)
        return (2f * overlap) / total
    }

    /**
     * Determines safe maximum edit distance for a query token of length [queryLength].
     */
    fun maxAllowedDistance(queryLength: Int): Int = when {
        queryLength <= 3 -> 0
        queryLength <= 5 -> 1
        queryLength <= 11 -> 2
        else -> 3
    }

    /**
     * Evaluates prefix or fuzzy similarity between normalized [queryToken] and [candidateToken].
     * Returns `null` when tokens are not close enough to be considered a valid match.
     */
    fun matchToken(queryToken: String, candidateToken: String): FuzzyMatch? {
        if (queryToken.isEmpty() || candidateToken.isEmpty()) return null
        if (queryToken == candidateToken) {
            return FuzzyMatch(similarity = 1f, distance = 0)
        }

        val qLen = queryToken.length
        val cLen = candidateToken.length

        // Safe prefix matching (min 3 chars so short fragments like "ar" don't flood results).
        if (qLen >= 3 && candidateToken.startsWith(queryToken)) {
            val ratio = qLen.toFloat() / cLen.toFloat()
            val sim = (0.76f + 0.22f * ratio).coerceAtMost(0.98f)
            return FuzzyMatch(similarity = sim, distance = 0, isPrefix = true)
        }

        // Strict guard: never fuzzy-match very short tokens or wildly different lengths.
        val maxDist = maxAllowedDistance(qLen)
        if (maxDist == 0 || cLen < 4) return null
        if (abs(qLen - cLen) > maxDist) return null

        val dist = damerauLevenshteinBounded(queryToken, candidateToken, maxDist)
        if (dist > maxDist) {
            // Secondary bigram check only for longer words with identical starting char
            if (qLen >= 7 && cLen >= 7 && queryToken[0] == candidateToken[0]) {
                val bg = bigramSimilarity(queryToken, candidateToken)
                if (bg >= 0.72f) {
                    return FuzzyMatch(similarity = bg * 0.85f, distance = maxDist + 1)
                }
            }
            return null
        }

        // Guard distance=2 matches on medium words: require matching first char OR decent bigram overlap
        val maxLen = max(qLen, cLen).toFloat()
        val editSim = 1f - (dist.toFloat() / maxLen)
        if (dist >= 2 && queryToken[0] != candidateToken[0]) {
            val bg = bigramSimilarity(queryToken, candidateToken)
            if (bg < 0.50f) return null
        }
        if (editSim < 0.60f) return null

        val bg = bigramSimilarity(queryToken, candidateToken)
        val combined = (0.72f * editSim + 0.28f * bg).coerceIn(0f, 0.96f)
        return FuzzyMatch(similarity = combined, distance = dist)
    }

    /**
     * Supports prefix match on a collapsed query string for slightly longer fragments (e.g. `circum`).
     */
    fun isStrongPrefix(queryToken: String, candidateToken: String): Boolean {
        return queryToken.length >= 3 && candidateToken.startsWith(queryToken)
    }
}
