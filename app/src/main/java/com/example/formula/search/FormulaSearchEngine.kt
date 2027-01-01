package com.example.formula.search

import com.example.data.local.FormulaBookmarkCompat
import com.example.data.catalog.FormulaCatalog
import com.example.data.catalog.FormulaCategory
import com.example.data.catalog.FormulaEntry
import com.example.data.catalog.FormulaInputSchema
import com.example.data.catalog.UnitDimension
import com.example.formula.FormulaSolverRegistry
import com.example.formula.FormulaUnitSupport

/**
 * Fast, offline, deterministic, typo-tolerant search engine for CALQ's Formula Library.
 *
 * Indexes all catalogue entries once at initialization (titles, aliases, supplemental
 * synonyms/abbreviations, normalized expressions/symbols, variables, real units from both
 * catalogue entries and [FormulaUnitSupport], categories, explanations, conditions, and
 * special cases). Never mutates formula entries or invokes the solver engine.
 */
object FormulaSearchEngine {

    private data class ScoredSignal(
        val score: Int,
        val matchType: FormulaMatchType
    )

    private data class VocabTerm(
        val normalized: String,
        val display: String,
        val weight: Int
    )

    // Pre-built immutable index computed once from the static catalogue.
    private val indexedFormulas: List<IndexedFormula>
    private val vocabTerms: List<VocabTerm>
    private val vocabExactSet: Set<String>

    // Coverage stats surfaced to automated tests and reports.
    internal val indexSize: Int get() = indexedFormulas.size
    internal val indexedFormulaIds: Set<String> get() = indexedFormulas.mapTo(LinkedHashSet()) { it.entry.id }
    internal val allIndexedEntries: List<IndexedFormula> get() = indexedFormulas

    init {
        val built = ArrayList<IndexedFormula>(FormulaCatalog.allFormulas.size)
        val vocabMap = LinkedHashMap<String, VocabTerm>()

        for (entry in FormulaCatalog.allFormulas) {
            val doc = buildIndexedDocument(entry)
            built.add(doc)

            // Collect high-signal clean English/math terms for "Did you mean?" suggestions.
            fun recordVocab(rawWords: List<String>, weight: Int) {
                for (w in rawWords) {
                    if (w.length < 4) continue
                    val prev = vocabMap[w]
                    if (prev == null || weight > prev.weight) {
                        val display = w.replaceFirstChar { it.uppercaseChar() }
                        vocabMap[w] = VocabTerm(w, display, weight)
                    }
                }
            }

            recordVocab(FormulaQueryNormalizer.extractCleanWords(entry.name), weight = 10)
            entry.aliases.forEach { alias ->
                recordVocab(FormulaQueryNormalizer.extractCleanWords(alias), weight = 8)
            }
            val supp = FormulaSearchMetadata.byFormulaId[entry.id]
            supp?.synonyms?.forEach { syn ->
                recordVocab(FormulaQueryNormalizer.extractCleanWords(syn), weight = 7)
            }
            recordVocab(FormulaQueryNormalizer.extractCleanWords(entry.category.displayName), weight = 6)
            entry.variables.forEach { v ->
                recordVocab(FormulaQueryNormalizer.extractCleanWords(v.description), weight = 4)
            }
        }

        indexedFormulas = built
        vocabTerms = vocabMap.values.sortedWith(compareByDescending<VocabTerm> { it.weight }.thenBy { it.normalized })
        vocabExactSet = vocabMap.keys
    }

    /**
     * Searches the indexed catalogue with optional category and bookmark constraints.
     * Results are deduplicated by formula ID and sorted deterministically.
     */
    fun search(
        query: String,
        category: FormulaCategory? = null,
        bookmarkedOnly: Boolean = false,
        bookmarkedIds: Set<String> = emptySet()
    ): FormulaSearchResult {
        val canonicalBookmarks = if (bookmarkedOnly) {
            FormulaBookmarkCompat.migrateBookmarkIds(
                storedIds = bookmarkedIds,
                validCatalogIds = FormulaCatalog.allFormulaIds
            ).canonicalIds
        } else {
            emptySet()
        }

        val normalizedQuery = FormulaQueryNormalizer.normalizeText(query)
        val rawTrimmed = query.trim()

        if (rawTrimmed.isEmpty() || normalizedQuery.isEmpty()) {
            val entries = indexedFormulas
                .asSequence()
                .map { it.entry }
                .filter { (category == null || it.category == category) && (!bookmarkedOnly || it.id in canonicalBookmarks) }
                .map { FormulaSearchHit(it, score = 0, primaryMatchType = FormulaMatchType.EXACT_TITLE, matchedTokens = emptySet()) }
                .toList()
            return FormulaSearchResult(
                hits = entries,
                normalizedQuery = "",
                isEmptyQuery = true
            )
        }

        val compactQuery = FormulaQueryNormalizer.normalizeCompactExpression(rawTrimmed)
        val powerQuery = normalizePowerExpression(rawTrimmed)
        val allQueryTokens = FormulaQueryNormalizer.tokenize(rawTrimmed, removeStopWords = false)
        val meaningfulTokens = FormulaQueryNormalizer.tokenize(rawTrimmed, removeStopWords = true)
            .distinct()
        val isMathQuery = FormulaQueryNormalizer.looksLikeMathOrUnitQuery(rawTrimmed)

        // Score across ALL entries (preserving bookmark filter) once so we can also tell
        // whether matches exist in other categories when the active category yields 0 results.
        val allMatches = ArrayList<FormulaSearchHit>(24)
        for (doc in indexedFormulas) {
            if (bookmarkedOnly && doc.entry.id !in canonicalBookmarks) continue
            val hit = scoreFormula(
                doc = doc,
                rawTrimmed = rawTrimmed,
                normalizedQuery = normalizedQuery,
                compactQuery = compactQuery,
                powerQuery = powerQuery,
                allQueryTokens = allQueryTokens,
                meaningfulTokens = meaningfulTokens,
                isMathQuery = isMathQuery
            )
            if (hit != null) {
                allMatches.add(hit)
            }
        }

        allMatches.sortWith(
            compareByDescending<FormulaSearchHit> { it.score }
                .thenByDescending { it.primaryMatchType.priority }
                .thenBy { it.entry.category.displayOrder }
                .thenBy { it.entry.displayOrder }
                .thenBy { it.entry.id }
        )

        val scopedHits = if (category == null) {
            allMatches
        } else {
            allMatches.filter { it.entry.category == category }
        }

        val hasMatchesOutsideCategory = category != null && scopedHits.isEmpty() && allMatches.isNotEmpty()
        val correction = buildSpellingCorrection(rawTrimmed, meaningfulTokens, scopedHits)
        val suggestions = buildSuggestions(scopedHits, correction, meaningfulTokens)

        return FormulaSearchResult(
            hits = scopedHits,
            normalizedQuery = normalizedQuery,
            isEmptyQuery = false,
            correctionSuggestion = correction,
            suggestions = suggestions,
            hasMatchesOutsideCategory = hasMatchesOutsideCategory
        )
    }

    /** Convenience wrapper returning just the ranked [FormulaEntry] list. */
    fun filterEntries(
        query: String = "",
        category: FormulaCategory? = null,
        bookmarkedOnly: Boolean = false,
        bookmarkedIds: Set<String> = emptySet()
    ): List<FormulaEntry> = search(query, category, bookmarkedOnly, bookmarkedIds).entries

    private fun scoreFormula(
        doc: IndexedFormula,
        rawTrimmed: String,
        normalizedQuery: String,
        compactQuery: String,
        powerQuery: String,
        allQueryTokens: List<String>,
        meaningfulTokens: List<String>,
        isMathQuery: Boolean
    ): FormulaSearchHit? {
        var score = 0
        var bestType: FormulaMatchType? = null
        val matchedTokens = LinkedHashSet<String>()

        fun record(points: Int, type: FormulaMatchType) {
            score += points
            if (bestType == null || type.priority > bestType!!.priority) {
                bestType = type
            }
        }

        // ---- 1. Exact & Prefix Title / Alias Matching ----
        val lowerRaw = rawTrimmed.lowercase()
        val titleMatchesExact = doc.normalizedTitle == normalizedQuery ||
            doc.entry.name.lowercase() == lowerRaw
        if (titleMatchesExact) {
            record(1200, FormulaMatchType.EXACT_TITLE)
            matchedTokens.addAll(doc.titleTokens)
        } else if (doc.normalizedAliases.any { it == normalizedQuery } ||
            doc.entry.aliases.any { it.lowercase() == lowerRaw }
        ) {
            record(1050, FormulaMatchType.EXACT_ALIAS)
            matchedTokens.addAll(meaningfulTokens)
        }

        // Prefix or full-phrase containment on title/alias
        var hasStrongTextMatch = titleMatchesExact || bestType == FormulaMatchType.EXACT_ALIAS
        if (!titleMatchesExact && normalizedQuery.length >= 3) {
            if (doc.normalizedTitle.startsWith(normalizedQuery)) {
                record(840, FormulaMatchType.PREFIX_TITLE)
                matchedTokens.addAll(meaningfulTokens)
                hasStrongTextMatch = true
            } else if (doc.normalizedTitle.contains(normalizedQuery)) {
                record(720, FormulaMatchType.PHRASE_TITLE)
                matchedTokens.addAll(meaningfulTokens)
                hasStrongTextMatch = true
            }
            if (doc.normalizedAliases.any { it.startsWith(normalizedQuery) }) {
                record(660, FormulaMatchType.PHRASE_ALIAS)
                matchedTokens.addAll(meaningfulTokens)
                hasStrongTextMatch = true
            } else if (doc.normalizedAliases.any { it.contains(normalizedQuery) }) {
                record(560, FormulaMatchType.PHRASE_ALIAS)
                matchedTokens.addAll(meaningfulTokens)
                hasStrongTextMatch = true
            }
        }

        // Exact expression / normalized mathematical symbol match (e.g. πr², 2πr, F=ma, sqrt(s*(s-a))
        val exprSignal = scoreExpressionMatch(doc, rawTrimmed, compactQuery, powerQuery, isMathQuery)
        val isStructuredExprQuery = rawTrimmed.contains('(') || rawTrimmed.contains('=') ||
            powerQuery.contains('^') || (isMathQuery && rawTrimmed.contains('*'))
        if (isStructuredExprQuery && exprSignal == null && !hasStrongTextMatch) {
            return null
        }
        if (exprSignal != null) {
            record(exprSignal.score, exprSignal.matchType)
            matchedTokens.addAll(meaningfulTokens)
        }

        // Exact category match
        if (doc.normalizedCategory == normalizedQuery) {
            record(520, FormulaMatchType.CATEGORY_MATCH)
            matchedTokens.addAll(meaningfulTokens)
        }

        // ---- 2. Token-by-Token Multi-Word / Fuzzy / Unit / Variable Scoring ----
        if (meaningfulTokens.isNotEmpty()) {
            var matchedCount = 0
            var exactTokenCount = 0
            var titleExactCount = 0
            var aliasExactCount = 0
            var fuzzyCount = 0
            var weakDescCount = 0
            var tokenScoreTotal = 0

            for (token in meaningfulTokens) {
                val tokSignal = scoreSingleToken(doc, token, isMathQuery)
                if (tokSignal != null) {
                    matchedCount++
                    tokenScoreTotal += tokSignal.score
                    matchedTokens.add(token)
                    when (tokSignal.matchType) {
                        FormulaMatchType.EXACT_TITLE,
                        FormulaMatchType.PREFIX_TITLE,
                        FormulaMatchType.PHRASE_TITLE -> {
                            exactTokenCount++
                            titleExactCount++
                        }
                        FormulaMatchType.EXACT_ALIAS,
                        FormulaMatchType.PHRASE_ALIAS -> {
                            exactTokenCount++
                            aliasExactCount++
                        }
                        FormulaMatchType.TOKEN_EXACT,
                        FormulaMatchType.EXACT_EXPRESSION,
                        FormulaMatchType.VARIABLE_MATCH,
                        FormulaMatchType.UNIT_MATCH,
                        FormulaMatchType.CATEGORY_MATCH -> {
                            exactTokenCount++
                        }
                        FormulaMatchType.FUZZY_TITLE,
                        FormulaMatchType.FUZZY_ALIAS,
                        FormulaMatchType.FUZZY_TERM -> {
                            fuzzyCount++
                        }
                        FormulaMatchType.DESCRIPTION_CONDITION,
                        FormulaMatchType.WEAK_DESCRIPTION -> {
                            weakDescCount++
                        }
                    }
                    if (bestType == null || tokSignal.matchType.priority > bestType!!.priority) {
                        bestType = tokSignal.matchType
                    }
                }
            }

            val reqCount = meaningfulTokens.size
            val hasDirectExpressionHit = exprSignal != null && exprSignal.score >= 520

            // Strict multi-word guard: if no strong whole-expression hit, require ALL meaningful
            // tokens to match (preventing broad single-word bleed across multi-word queries).
            val qualifiesMultiWord = when {
                hasDirectExpressionHit -> true
                bestType == FormulaMatchType.EXACT_TITLE || bestType == FormulaMatchType.EXACT_ALIAS -> true
                reqCount == 1 -> matchedCount == 1
                reqCount == 2 -> matchedCount == 2
                else -> matchedCount == reqCount ||
                    (matchedCount >= reqCount - 1 && exactTokenCount >= 2 && fuzzyCount == 0 && reqCount >= 3)
            }

            if (!qualifiesMultiWord) {
                return null
            }

            // Apply bonus when all meaningful tokens match in title or alias (any word order!).
            var bonus = tokenScoreTotal
            if (reqCount >= 2 && matchedCount == reqCount) {
                bonus += 180
                if (titleExactCount == reqCount) {
                    bonus += 260
                    if (bestType == null || FormulaMatchType.PHRASE_TITLE.priority > bestType!!.priority) {
                        bestType = FormulaMatchType.PHRASE_TITLE
                    }
                } else if (titleExactCount + aliasExactCount == reqCount) {
                    bonus += 200
                }
                // Check if non-stop words match all tokens in an exact alias
                if (doc.aliasTokenLists.any { list ->
                        val meaningfulAlias = list.filter { it !in FormulaQueryNormalizer.STOP_WORDS }.toSet()
                        meaningfulAlias.isNotEmpty() && meaningfulAlias == meaningfulTokens.toSet()
                    }
                ) {
                    bonus += 320
                }
            }

            // Light penalty for multi-word queries that only matched via weak description tokens.
            if (exactTokenCount == 0 && fuzzyCount == 0 && weakDescCount > 0 && !hasDirectExpressionHit) {
                bonus -= 40
            }

            // Bonus when non-meaningful raw tokens (like "formula" in "nCr formula") also match exact alias
            if (allQueryTokens.size > meaningfulTokens.size && doc.entry.aliases.any {
                    it.lowercase() == lowerRaw
                }
            ) {
                bonus += 250
            }

            score += bonus.coerceAtLeast(0)
        }

        // Minimum relevance cutoff to avoid surfacing low-signal noise.
        val minScore = when {
            exprSignal != null && exprSignal.score >= 480 -> 450
            meaningfulTokens.size == 1 && meaningfulTokens.first().length <= 2 -> 240
            else -> 95
        }
        if (score < minScore || bestType == null) return null

        // Subtle preference: exact/shorter titles slightly break ties when everything else matches equally.
        val lengthBonus = (40 - doc.titleTokens.size * 3).coerceIn(0, 32)
        return FormulaSearchHit(
            entry = doc.entry,
            score = score + lengthBonus,
            primaryMatchType = bestType!!,
            matchedTokens = matchedTokens
        )
    }

    private fun scoreExpressionMatch(
        doc: IndexedFormula,
        rawTrimmed: String,
        compactQuery: String,
        powerQuery: String,
        isMathQuery: Boolean
    ): ScoredSignal? {
        if (compactQuery.length < 2) return null
        val lowerRaw = rawTrimmed.lowercase()

        // Direct raw substring match against display or plain-text expression (e.g. "sqrt(s*(s-a)")
        val rawExprHit = rawTrimmed.length >= 4 && (
            doc.entry.expression.lowercase().contains(lowerRaw) ||
                doc.entry.plainTextExpression.lowercase().contains(lowerRaw)
            )

        // Exact unit compact match (e.g. "kg/m3" <-> "kg/m³", "m/s")
        if (compactQuery in doc.unitCompactForms && (isMathQuery || compactQuery.length >= 3)) {
            return ScoredSignal(score = 640, matchType = FormulaMatchType.UNIT_MATCH)
        }

        // Power-preserving match (`x^2` / `x²` distinct from `x₂`)
        if (powerQuery.length >= 3 && (powerQuery.contains('^') || powerQuery.contains("sqrt") || powerQuery.contains("pi"))) {
            for (expr in doc.normalizedExpressions) {
                if (expr == powerQuery) {
                    return ScoredSignal(score = 960, matchType = FormulaMatchType.EXACT_EXPRESSION)
                }
                if (expr.contains(powerQuery)) {
                    val ratioBonus = ((powerQuery.length.toFloat() / expr.length.toFloat()) * 180).toInt()
                    return ScoredSignal(score = 660 + ratioBonus, matchType = FormulaMatchType.EXACT_EXPRESSION)
                }
            }
        }

        // Compact algebraic pattern match (e.g. "πr²" -> "pir2", "2πr" -> "2pir", "F=ma" -> "f=ma")
        if (compactQuery.length >= 3 && (isMathQuery || compactQuery in doc.compactExpressions)) {
            var best: ScoredSignal? = null
            for (expr in doc.compactExpressions) {
                if (expr == compactQuery) {
                    return ScoredSignal(score = 980, matchType = FormulaMatchType.EXACT_EXPRESSION)
                }
                // Substring expression match requires >= 4 compact chars or explicit math query symbol
                if (compactQuery.length >= 4 || (isMathQuery && compactQuery.length >= 3)) {
                    if (expr.contains(compactQuery)) {
                        val ratioBonus = ((compactQuery.length.toFloat() / expr.length.toFloat()) * 180).toInt()
                        val cand = ScoredSignal(score = 620 + ratioBonus, matchType = FormulaMatchType.EXACT_EXPRESSION)
                        if (best == null || cand.score > best.score) best = cand
                    }
                }
            }
            if (best != null) return best
        }

        if (rawExprHit) {
            return ScoredSignal(score = 720, matchType = FormulaMatchType.EXACT_EXPRESSION)
        }

        return null
    }

    private fun scoreSingleToken(
        doc: IndexedFormula,
        token: String,
        isMathQuery: Boolean
    ): ScoredSignal? {
        // Exact token checks (ordered strongest to weakest)
        if (token in doc.titleTokenSet) {
            return ScoredSignal(score = 420, matchType = FormulaMatchType.TOKEN_EXACT)
        }
        if (token in doc.aliasTokens) {
            return ScoredSignal(score = 380, matchType = FormulaMatchType.EXACT_ALIAS)
        }
        if (token in doc.unitTokens && (token.length >= 2 || isMathQuery || token in setOf("m", "s", "g", "n", "j", "w", "v", "a", "r"))) {
            // Single-letter unit tokens shouldn't dominate plain English searches
            val pts = if (token.length >= 2) 330 else 110
            return ScoredSignal(score = pts, matchType = FormulaMatchType.UNIT_MATCH)
        }
        if (token in doc.unitCompactForms && token.length >= 2) {
            return ScoredSignal(score = 340, matchType = FormulaMatchType.UNIT_MATCH)
        }
        if (token in doc.variableSymbolsNormalized) {
            val pts = if (token.length >= 2) 320 else 150
            return ScoredSignal(score = pts, matchType = FormulaMatchType.VARIABLE_MATCH)
        }
        if (token in doc.variableTokens) {
            return ScoredSignal(score = 290, matchType = FormulaMatchType.VARIABLE_MATCH)
        }
        if (token in doc.expressionTokens && token.length >= 2) {
            return ScoredSignal(score = 280, matchType = FormulaMatchType.EXACT_EXPRESSION)
        }
        if (token in doc.categoryTokens) {
            return ScoredSignal(score = 260, matchType = FormulaMatchType.CATEGORY_MATCH)
        }
        if (token in doc.constantTokens && token.length >= 2) {
            return ScoredSignal(score = 220, matchType = FormulaMatchType.VARIABLE_MATCH)
        }
        if (token in doc.conditionTokens && token.length >= 2) {
            return ScoredSignal(score = 175, matchType = FormulaMatchType.DESCRIPTION_CONDITION)
        }
        if (token in doc.descriptionTokens && token.length >= 2) {
            return ScoredSignal(score = 140, matchType = FormulaMatchType.DESCRIPTION_CONDITION)
        }

        // Prefix / Fuzzy matching (guarded by FormulaFuzzyMatcher length thresholds)
        if (token.length < 3) return null

        var bestFuzzy: ScoredSignal? = null
        fun consider(cand: String, exactBase: Int, prefixType: FormulaMatchType, fuzzyType: FormulaMatchType) {
            val m = FormulaFuzzyMatcher.matchToken(token, cand) ?: return
            val pts = if (m.isPrefix) {
                (exactBase * m.similarity).toInt()
            } else {
                // Distance=1 strongly outranks distance=2
                val distPenalty = if (m.distance <= 1) 0.90f else 0.72f
                (exactBase * m.similarity * distPenalty).toInt()
            }
            val type = if (m.isPrefix) prefixType else fuzzyType
            if (bestFuzzy == null || pts > bestFuzzy!!.score) {
                bestFuzzy = ScoredSignal(pts, type)
            }
        }

        for (t in doc.titleTokenSet) {
            consider(t, exactBase = 360, prefixType = FormulaMatchType.PREFIX_TITLE, fuzzyType = FormulaMatchType.FUZZY_TITLE)
        }
        for (a in doc.aliasTokens) {
            consider(a, exactBase = 310, prefixType = FormulaMatchType.PHRASE_ALIAS, fuzzyType = FormulaMatchType.FUZZY_ALIAS)
        }
        for (v in doc.variableTokens) {
            consider(v, exactBase = 230, prefixType = FormulaMatchType.VARIABLE_MATCH, fuzzyType = FormulaMatchType.FUZZY_TERM)
        }
        for (u in doc.unitTokens) {
            if (u.length >= 4) {
                consider(u, exactBase = 210, prefixType = FormulaMatchType.UNIT_MATCH, fuzzyType = FormulaMatchType.FUZZY_TERM)
            }
        }
        for (c in doc.categoryTokens) {
            consider(c, exactBase = 215, prefixType = FormulaMatchType.CATEGORY_MATCH, fuzzyType = FormulaMatchType.FUZZY_TERM)
        }
        // Weak fallback against description tokens only when word is >= 5 chars (prevents noise)
        if (bestFuzzy == null && token.length >= 5) {
            for (d in doc.descriptionTokens) {
                if (d.length >= 5) {
                    val m = FormulaFuzzyMatcher.matchToken(token, d)
                    if (m != null && (m.isPrefix || m.distance <= 1)) {
                        val pts = (120 * m.similarity).toInt()
                        if (bestFuzzy == null || pts > bestFuzzy!!.score) {
                            bestFuzzy = ScoredSignal(pts, FormulaMatchType.WEAK_DESCRIPTION)
                        }
                    }
                }
            }
        }

        return bestFuzzy
    }

    /**
     * Generates a calm, actionable `"Did you mean ...?"` spelling correction when the user
     * enters a likely misspelled word (length >= 4, not already an exact vocabulary token).
     */
    private fun buildSpellingCorrection(
        rawTrimmed: String,
        meaningfulTokens: List<String>,
        scopedHits: List<FormulaSearchHit>
    ): SearchSuggestion? {
        if (FormulaQueryNormalizer.looksLikeMathOrUnitQuery(rawTrimmed)) return null
        if (meaningfulTokens.isEmpty()) return null

        var changed = false
        val correctedTokens = ArrayList<String>(meaningfulTokens.size)
        val displayTokens = ArrayList<String>(meaningfulTokens.size)

        for (tok in meaningfulTokens) {
            if (tok.length < 4 || tok in vocabExactSet) {
                correctedTokens.add(tok)
                displayTokens.add(tok)
                continue
            }

            var bestTerm: VocabTerm? = null
            var bestScore = 0f

            for (vocab in vocabTerms) {
                // Skip prefix suggestions for "Did you mean" — only actual spelling corrections
                val m = FormulaFuzzyMatcher.matchToken(tok, vocab.normalized) ?: continue
                if (m.isPrefix || m.distance == 0) continue
                if (m.similarity < 0.70f) continue
                val weighted = m.similarity + (vocab.weight * 0.01f)
                if (weighted > bestScore) {
                    bestScore = weighted
                    bestTerm = vocab
                }
            }

            if (bestTerm != null) {
                changed = true
                correctedTokens.add(bestTerm.normalized)
                displayTokens.add(bestTerm.display)
            } else {
                correctedTokens.add(tok)
                displayTokens.add(tok)
            }
        }

        if (!changed) return null

        val correctedQuery = correctedTokens.joinToString(" ")
        val displayLabel = if (displayTokens.size == 1) {
            displayTokens.first()
        } else {
            displayTokens.joinToString(" ") { it.replaceFirstChar { c -> c.uppercaseChar() } }
        }

        // Only surface correction when it actually differs meaningfully from raw input
        if (correctedQuery.equals(rawTrimmed.trim().lowercase(), ignoreCase = true)) return null
        // Avoid distracting corrections when top hit is already an exact title match
        if (scopedHits.firstOrNull()?.primaryMatchType == FormulaMatchType.EXACT_TITLE) return null

        return SearchSuggestion(
            queryText = correctedQuery,
            displayLabel = displayLabel,
            kind = SearchSuggestionKind.SPELLING_CORRECTION
        )
    }

    /**
     * Produces up to 3 compact actionable suggestions (correction + top formula/alias matches)
     * without overwhelming the search screen.
     */
    private fun buildSuggestions(
        scopedHits: List<FormulaSearchHit>,
        correction: SearchSuggestion?,
        meaningfulTokens: List<String>
    ): List<SearchSuggestion> {
        val out = ArrayList<SearchSuggestion>(3)
        if (correction != null) out.add(correction)

        if (scopedHits.isNotEmpty() && meaningfulTokens.size == 1 && meaningfulTokens.first().length >= 3) {
            for (hit in scopedHits.take(3)) {
                if (out.size >= 3) break
                val name = hit.entry.name
                if (out.none { it.queryText.equals(name, ignoreCase = true) } &&
                    !name.equals(meaningfulTokens.first(), ignoreCase = true)
                ) {
                    out.add(
                        SearchSuggestion(
                            queryText = name,
                            displayLabel = name,
                            kind = SearchSuggestionKind.FORMULA_NAME
                        )
                    )
                }
            }
        }
        return out
    }

    private fun buildIndexedDocument(entry: FormulaEntry): IndexedFormula {
        val supp = FormulaSearchMetadata.byFormulaId[entry.id]

        val normalizedTitle = FormulaQueryNormalizer.normalizeText(entry.name)
        val titleTokens = FormulaQueryNormalizer.tokenize(entry.name, removeStopWords = true)
        val titleTokenSet = titleTokens.toSet()

        val allAliases = buildList {
            addAll(entry.aliases)
            supp?.synonyms?.let { addAll(it) }
            supp?.abbreviations?.let { addAll(it) }
        }
        val normalizedAliases = allAliases.map { FormulaQueryNormalizer.normalizeText(it) }.filter { it.isNotEmpty() }.distinct()
        val aliasTokenLists = allAliases.map { FormulaQueryNormalizer.tokenize(it, removeStopWords = false) }
        val aliasTokens = LinkedHashSet<String>()
        allAliases.forEach { a ->
            aliasTokens.addAll(FormulaQueryNormalizer.tokenize(a, removeStopWords = false))
        }

        // Expression canonical forms (full expression + split LHS/RHS sides around `=`, `,`, `⇔`)
        val compactExpressions = LinkedHashSet<String>()
        val normalizedExpressions = LinkedHashSet<String>()
        val expressionTokens = LinkedHashSet<String>()

        fun addExpr(raw: String) {
            if (raw.isBlank()) return
            val fullCompact = FormulaQueryNormalizer.normalizeCompactExpression(raw)
            if (fullCompact.length >= 2) compactExpressions.add(fullCompact)
            val fullPower = normalizePowerExpression(raw)
            if (fullPower.length >= 2) normalizedExpressions.add(fullPower)
            expressionTokens.addAll(FormulaQueryNormalizer.tokenize(raw, removeStopWords = true))

            // Index individual equations & sides (e.g. "A = π·r²" -> "π·r²" -> "pir2")
            raw.split(Regex("[,=⇔]")).forEach { part ->
                val sideCompact = FormulaQueryNormalizer.normalizeCompactExpression(part)
                if (sideCompact.length >= 3) compactExpressions.add(sideCompact)
                val sidePower = normalizePowerExpression(part)
                if (sidePower.length >= 3) normalizedExpressions.add(sidePower)
            }
        }
        addExpr(entry.expression)
        addExpr(entry.plainTextExpression)
        supp?.symbolPatterns?.forEach { addExpr(it) }

        val normalizedCategory = FormulaQueryNormalizer.normalizeText(entry.category.displayName)
        val categoryTokens = FormulaQueryNormalizer.tokenize(entry.category.displayName, removeStopWords = true).toSet()

        // Variables (symbols + names/descriptions + supplemental variable terms)
        val varSymbolsNorm = LinkedHashSet<String>()
        val varTokens = LinkedHashSet<String>()
        val varPhrases = ArrayList<String>(entry.variables.size)
        for (v in entry.variables) {
            val symCompact = FormulaQueryNormalizer.normalizeCompactExpression(v.symbol)
            if (symCompact.isNotEmpty()) varSymbolsNorm.add(symCompact)
            FormulaQueryNormalizer.tokenize(v.symbol, removeStopWords = false).forEach { varSymbolsNorm.add(it) }
            varTokens.addAll(FormulaQueryNormalizer.tokenize(v.description, removeStopWords = true))
            varPhrases.add(FormulaQueryNormalizer.normalizeText(v.description))
        }
        supp?.variableTerms?.forEach { term ->
            varTokens.addAll(FormulaQueryNormalizer.tokenize(term, removeStopWords = true))
        }

        // Real units ONLY: formula.units + variable.unit + FormulaUnitSupport dimensions on spec
        val unitTokens = LinkedHashSet<String>()
        val unitCompactForms = LinkedHashSet<String>()
        fun addUnitRaw(raw: String?) {
            if (raw.isNullOrBlank()) return
            val (toks, comps) = FormulaQueryNormalizer.extractUnitForms(raw)
            unitTokens.addAll(toks)
            unitCompactForms.addAll(comps)
        }
        addUnitRaw(entry.units)
        entry.variables.forEach { v ->
            addUnitRaw(v.unit)
            if (v.dimension != UnitDimension.NONE && v.dimension != UnitDimension.CURRENCY) {
                addDimensionUnits(v.dimension, unitTokens, unitCompactForms)
            }
        }
        supp?.unitTerms?.forEach { addUnitRaw(it) }
        FormulaSolverRegistry.specFor(entry.id)?.modes?.forEach { mode ->
            mode.inputs.forEach { inp ->
                if (inp is FormulaInputSchema.Scalar && inp.dimension != UnitDimension.NONE && inp.dimension != UnitDimension.CURRENCY) {
                    addDimensionUnits(inp.dimension, unitTokens, unitCompactForms)
                }
            }
        }

        // Constants
        val constantTokens = LinkedHashSet<String>()
        entry.constants.forEach { c ->
            constantTokens.addAll(FormulaQueryNormalizer.tokenize(c.symbol, removeStopWords = false))
            constantTokens.addAll(FormulaQueryNormalizer.tokenize(c.description, removeStopWords = true))
            addUnitRaw(c.unit)
        }

        // Descriptions, conditions, special cases
        val descTokens = LinkedHashSet<String>()
        descTokens.addAll(FormulaQueryNormalizer.tokenize(entry.explanation, removeStopWords = true))
        descTokens.addAll(FormulaQueryNormalizer.tokenize(entry.shortDescription, removeStopWords = true))

        val condTokens = LinkedHashSet<String>()
        entry.conditions.forEach { condTokens.addAll(FormulaQueryNormalizer.tokenize(it, removeStopWords = true)) }
        entry.specialCases.forEach { condTokens.addAll(FormulaQueryNormalizer.tokenize(it, removeStopWords = true)) }

        val allTokens = LinkedHashSet<String>().apply {
            addAll(titleTokenSet)
            addAll(aliasTokens)
            addAll(expressionTokens)
            addAll(categoryTokens)
            addAll(varTokens)
            addAll(unitTokens)
            addAll(constantTokens)
            addAll(descTokens)
            addAll(condTokens)
        }

        return IndexedFormula(
            entry = entry,
            normalizedTitle = normalizedTitle,
            titleTokens = titleTokens,
            titleTokenSet = titleTokenSet,
            normalizedAliases = normalizedAliases,
            aliasTokens = aliasTokens,
            aliasTokenLists = aliasTokenLists,
            compactExpressions = compactExpressions,
            normalizedExpressions = normalizedExpressions.toList(),
            expressionTokens = expressionTokens,
            normalizedCategory = normalizedCategory,
            categoryTokens = categoryTokens,
            variableSymbolsNormalized = varSymbolsNorm,
            variableTokens = varTokens,
            variablePhrases = varPhrases,
            unitTokens = unitTokens,
            unitCompactForms = unitCompactForms,
            descriptionTokens = descTokens,
            conditionTokens = condTokens,
            constantTokens = constantTokens,
            allSearchableTokens = allTokens,
            hasCustomAliases = allAliases.isNotEmpty(),
            hasSymbolMetadata = compactExpressions.isNotEmpty(),
            hasVariableMetadata = varTokens.isNotEmpty() || varSymbolsNorm.isNotEmpty(),
            hasUnitMetadata = unitTokens.isNotEmpty() || unitCompactForms.isNotEmpty(),
            hasDescriptionOrConditionMetadata = descTokens.isNotEmpty() || condTokens.isNotEmpty()
        )
    }

    private fun addDimensionUnits(
        dimension: UnitDimension,
        unitTokens: MutableSet<String>,
        unitCompactForms: MutableSet<String>
    ) {
        val baseSym = dimension.baseUnitSymbol
        if (baseSym.isNotBlank()) {
            val (t, c) = FormulaQueryNormalizer.extractUnitForms(baseSym)
            unitTokens.addAll(t)
            unitCompactForms.addAll(c)
        }
        FormulaUnitSupport.unitsFor(dimension).forEach { unit ->
            val (t1, c1) = FormulaQueryNormalizer.extractUnitForms(unit.symbol)
            val (t2, c2) = FormulaQueryNormalizer.extractUnitForms(unit.label)
            unitTokens.addAll(t1)
            unitTokens.addAll(t2)
            unitCompactForms.addAll(c1)
            unitCompactForms.addAll(c2)
        }
    }

    /**
     * Preserves explicit power marker (`^`) so `x^2` and `x²` match each other
     * without colliding with subscript `x₂`.
     */
    private fun normalizePowerExpression(raw: String): String {
        val s = raw
            .replace('×', '*')
            .replace('·', '*')
            .replace('∙', '*')
            .replace('÷', '/')
            .replace('–', '-')
            .replace('—', '-')
            .replace('−', '-')
            .replace("√", "sqrt")
            .replace("π", "pi")
            .replace("θ", "theta")
            .replace("α", "alpha")
            .replace("β", "beta")
            .replace("λ", "lambda")
            .replace("μ", "mu")
            .replace("σ", "sigma")
            .replace("ρ", "rho")
            .replace("Δ", "delta")
            .replace("Σ", "sum")
            .replace("Ω", "ohm")
            .replace("²", "^2")
            .replace("³", "^3")
            .replace("⁴", "^4")
            .replace("ⁿ", "^n")
            .replace("ᵐ", "^m")
            .replace("ᵏ", "^k")
            .replace("₀", "0")
            .replace("₁", "1")
            .replace("₂", "2")
            .replace("₃", "3")
            .replace("ₙ", "n")
            .replace("ᵢ", "i")
            .replace("*", "")
            .lowercase()

        return s.filterNot { it.isWhitespace() }
    }
}
