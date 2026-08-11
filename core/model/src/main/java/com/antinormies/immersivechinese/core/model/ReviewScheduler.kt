package com.antinormies.immersivechinese.core.model

import kotlin.math.max

private const val DAY_MS = 86_400_000L

fun scheduleAfterWrong(wordId: String, now: Long = System.currentTimeMillis()): ReviewItem =
    ReviewItem(
        wordId = wordId,
        ease = 2.5f,
        intervalDays = 0,
        repetitions = 0,
        dueAt = now + 5 * 60_000L,
        lastReviewedAt = now,
    )

fun gradeReview(item: ReviewItem, grade: ReviewGrade, now: Long = System.currentTimeMillis()): ReviewItem =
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

fun isReviewMastered(item: ReviewItem): Boolean =
    item.repetitions >= 5 && item.intervalDays >= 21
