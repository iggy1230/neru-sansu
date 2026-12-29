package com.example.game

import kotlin.random.Random

/**
 * Generates multiplication questions (1..9 × 1..9) from the selected tables.
 * Avoids repeating the exact same question twice in a row when alternatives exist.
 */
class QuestionGenerator(
    private val random: Random = Random.Default,
) {
    fun nextQuestion(
        tables: List<Int>,
        previous: QuizQuestion? = null,
        nowMs: Long = 0L,
    ): QuizQuestion {
        val safeTables = if (tables.isEmpty()) (1..9).toList() else tables.distinct().sorted()
        val candidates = buildList {
            for (left in safeTables) {
                for (right in 1..9) {
                    add(left to right)
                }
            }
        }
        val filtered = if (previous != null && candidates.size > 1) {
            candidates.filterNot { (l, r) -> l == previous.left && r == previous.right }
        } else {
            candidates
        }
        val (left, right) = filtered[random.nextInt(filtered.size)]
        return QuizQuestion(left = left, right = right, askedAtMs = nowMs)
    }

    /** Returns the sequential question table × (stepIndex + 1) for ordered practice. */
    fun orderedQuestion(
        table: Int,
        stepIndex: Int,
        nowMs: Long = 0L,
    ): QuizQuestion = QuizQuestion(
        left = table.coerceIn(1, 9),
        right = (stepIndex + 1).coerceIn(1, 9),
        askedAtMs = nowMs,
    )

    /** Builds the 9 multipliers for Practice mode: ascending (1..9), descending (9..1), or shuffled. */
    fun buildPracticeSequence(order: PracticeOrder): List<Int> = when (order) {
        PracticeOrder.ASC -> (1..9).toList()
        PracticeOrder.DESC -> (9 downTo 1).toList()
        PracticeOrder.SHUFFLE -> (1..9).shuffled(random)
    }

    /** Returns the practice question table × multiplier. */
    fun practiceQuestion(
        table: Int,
        multiplier: Int,
        nowMs: Long = 0L,
    ): QuizQuestion = QuizQuestion(
        left = table.coerceIn(1, 9),
        right = multiplier.coerceIn(1, 9),
        askedAtMs = nowMs,
    )
}
