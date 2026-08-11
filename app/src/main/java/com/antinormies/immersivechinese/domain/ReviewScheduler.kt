package com.antinormies.immersivechinese.domain

import com.antinormies.immersivechinese.data.local.ReviewItemEntity

enum class ReviewGrade { AGAIN, HARD, GOOD, EASY }

object ReviewScheduler {

    private const val DAY_MS = 86_400_000L

    /** Words answered wrong during lessons become due almost immediately. */
    fun scheduleAfterWrong(wordId: String, now: Long = System.currentTimeMillis()): ReviewItemEntity =
        ReviewItemEntity(
            wordId = wordId,
            ease = 2.5f,
            intervalDays = 0,
            repetitions = 0,
            dueAt = now + 5 * 60_000L,
            lastReviewedAt = now,
        )

    fun grade(item: ReviewItemEntity, grade: ReviewGrade, now: Long = System.currentTimeMillis()): ReviewItemEntity =
        when (grade) {
            ReviewGrade.AGAIN -> item.copy(
                repetitions = 0,
                intervalDays = 0,
                dueAt = now + 10 * 60_000L,
                lastReviewedAt = now,
            )
            ReviewGrade.HARD -> {
                val interval = maxOf(1, (item.intervalDays * 1.2).toInt())
                item.copy(
                    repetitions = item.repetitions + 1,
                    intervalDays = interval,
                    dueAt = now + interval * DAY_MS,
                    lastReviewedAt = now,
                )
            }
            ReviewGrade.GOOD -> {
                val reps = item.repetitions + 1
                val interval = when (reps) {
                    1 -> 1
                    2 -> 3
                    else -> (item.intervalDays * 2.5).toInt()
                }
                item.copy(
                    repetitions = reps,
                    intervalDays = interval,
                    dueAt = now + interval * DAY_MS,
                    lastReviewedAt = now,
                )
            }
            ReviewGrade.EASY -> {
                val reps = item.repetitions + 1
                val interval = (item.intervalDays * 2.2).toInt() + 1
                item.copy(
                    repetitions = reps,
                    ease = (item.ease + 0.15f).coerceAtMost(3.2f),
                    intervalDays = interval,
                    dueAt = now + interval * DAY_MS,
                    lastReviewedAt = now,
                )
            }
        }

    /** Long-ago mastered words drop out of review automatically. */
    fun isMastered(item: ReviewItemEntity): Boolean =
        item.repetitions >= 5 && item.intervalDays >= 21
}
