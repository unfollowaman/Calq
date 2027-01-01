package com.example.formula.search

import com.example.data.catalog.FormulaEntry

/**
 * Ranked classification of how a formula matched a search query.
 * Higher-ranked match types carry stronger relevance signals in deterministic sorting.
 */
enum class FormulaMatchType(val priority: Int, val label: String) {
    EXACT_TITLE(100, "Exact title"),
    EXACT_ALIAS(92, "Exact alias"),
    EXACT_EXPRESSION(88, "Exact expression"),
    PREFIX_TITLE(80, "Title prefix"),
    PHRASE_TITLE(75, "Title phrase"),
    PHRASE_ALIAS(70, "Alias phrase"),
    TOKEN_EXACT(62, "Keyword match"),
    VARIABLE_MATCH(54, "Variable match"),
    UNIT_MATCH(48, "Unit match"),
    CATEGORY_MATCH(44, "Category match"),
    FUZZY_TITLE(38, "Similar title"),
    FUZZY_ALIAS(34, "Similar alias"),
    DESCRIPTION_CONDITION(28, "Description match"),
    FUZZY_TERM(20, "Similar term"),
    WEAK_DESCRIPTION(10, "Related note")
}

enum class SearchSuggestionKind {
    SPELLING_CORRECTION,
    FORMULA_NAME,
    ALIAS,
    RELATED_TERM
}

/**
 * Actionable suggestion surfaced calmly beneath the search bar or in empty states.
 */
data class SearchSuggestion(
    val queryText: String,
    val displayLabel: String,
    val kind: SearchSuggestionKind
)

/**
 * Single ranked match returned by [FormulaSearchEngine].
 */
data class FormulaSearchHit(
    val entry: FormulaEntry,
    val score: Int,
    val primaryMatchType: FormulaMatchType,
    val matchedTokens: Set<String>
)

/**
 * Complete deterministic output for a Formula Library search request.
 */
data class FormulaSearchResult(
    val hits: List<FormulaSearchHit>,
    val normalizedQuery: String,
    val isEmptyQuery: Boolean,
    val correctionSuggestion: SearchSuggestion? = null,
    val suggestions: List<SearchSuggestion> = emptyList(),
    val hasMatchesOutsideCategory: Boolean = false
) {
    val entries: List<FormulaEntry> get() = hits.map { it.entry }
}

/**
 * Optional search-only supplemental metadata keyed by stable [formulaId].
 * Kept strictly outside [FormulaEntry] so mathematical expressions and Phase 1
 * catalogue definitions remain immutable.
 */
internal data class SupplementalSearchMetadata(
    val synonyms: List<String> = emptyList(),
    val abbreviations: List<String> = emptyList(),
    val symbolPatterns: List<String> = emptyList(),
    val variableTerms: List<String> = emptyList(),
    val unitTerms: List<String> = emptyList()
)

/**
 * Immutable pre-normalized search document built once per formula at index startup.
 */
internal data class IndexedFormula(
    val entry: FormulaEntry,
    val normalizedTitle: String,
    val titleTokens: List<String>,
    val titleTokenSet: Set<String>,
    val normalizedAliases: List<String>,
    val aliasTokens: Set<String>,
    val aliasTokenLists: List<List<String>>,
    val compactExpressions: Set<String>,
    val normalizedExpressions: List<String>,
    val expressionTokens: Set<String>,
    val normalizedCategory: String,
    val categoryTokens: Set<String>,
    val variableSymbolsNormalized: Set<String>,
    val variableTokens: Set<String>,
    val variablePhrases: List<String>,
    val unitTokens: Set<String>,
    val unitCompactForms: Set<String>,
    val descriptionTokens: Set<String>,
    val conditionTokens: Set<String>,
    val constantTokens: Set<String>,
    val allSearchableTokens: Set<String>,
    val hasCustomAliases: Boolean,
    val hasSymbolMetadata: Boolean,
    val hasVariableMetadata: Boolean,
    val hasUnitMetadata: Boolean,
    val hasDescriptionOrConditionMetadata: Boolean
)
