package com.antinormies.immersivechinese.feature.videos

data class ReviewVideo(
    val level: Int,
    val title: String,
    val channel: String,
    val durationLabel: String,
    val youtubeId: String,
    val description: String,
)

object VideoCatalog {

    val videos: List<ReviewVideo> = listOf(
        ReviewVideo(
            level = 1,
            title = "HSK 1 Vocabulary & Sentences — Full Word List",
            channel = "Everyday Chinese",
            durationLabel = "8h course",
            youtubeId = "38WI82HI9RI",
            description = "Complete HSK 1 review: every word from the official list with example sentences and native pronunciation.",
        ),
        ReviewVideo(
            level = 1,
            title = "150 Essential HSK 1 Words for Beginners",
            channel = "HiChinese Learning",
            durationLabel = "1h 15m",
            youtubeId = "vmlo5ZVuaDk",
            description = "The 150 most essential HSK 1 words in a fast, beginner-friendly review format.",
        ),
        ReviewVideo(
            level = 1,
            title = "HSK 1 Vocabulary Course (Nouns)",
            channel = "Mandarin Corner",
            durationLabel = "Lesson",
            youtubeId = "ioBSLcibMJg",
            description = "Systematic HSK 1 noun-by-noun review with example sentences from a classic vocabulary course.",
        ),
        ReviewVideo(
            level = 2,
            title = "HSK 2 Vocabulary & Sentences — Full Word List",
            channel = "Everyday Chinese",
            durationLabel = "2h course",
            youtubeId = "ttmqMaoMdVw",
            description = "Every HSK 2 word with example sentences, grammar points and listening practice.",
        ),
        ReviewVideo(
            level = 2,
            title = "HSK 2 Vocabulary List (Flashcards)",
            channel = "Everyday Chinese",
            durationLabel = "1h 30m",
            youtubeId = "7cqNb5FDt0A",
            description = "Flashcard-style rapid review built for testing your recall of HSK 2 vocabulary.",
        ),
        ReviewVideo(
            level = 2,
            title = "HSK 2 Complete Course — 150 Words + Grammar",
            channel = "Yimin Chinese",
            durationLabel = "2h course",
            youtubeId = "s8GBblvfOKA",
            description = "All-in-one HSK 2 course: words, useful sentences, grammar explanation and listening.",
        ),
        ReviewVideo(
            level = 3,
            title = "HSK 3 Complete 300 Vocabulary Words & Sentences",
            channel = "Mandarin Corner",
            durationLabel = "4–5h course",
            youtubeId = "1D5a2LGgFFk",
            description = "Full 300-word HSK 3 vocabulary course with sentence examples and timestamps.",
        ),
        ReviewVideo(
            level = 3,
            title = "HSK 3 Lesson — Grammar, Conversation & Vocabulary",
            channel = "ChineseFor.Us",
            durationLabel = "Lesson",
            youtubeId = "gCUVE8ofS20",
            description = "Structured intermediate HSK 3 lesson covering grammar, conversation and vocabulary.",
        ),
        ReviewVideo(
            level = 3,
            title = "HSK 3 Standard Course — Lesson 1",
            channel = "Everyday Chinese",
            durationLabel = "Lesson",
            youtubeId = "qLg0X1bn8L0",
            description = "Entry point into the official HSK 3 standard curriculum walkthrough.",
        ),
        ReviewVideo(
            level = 4,
            title = "HSK 4 Complete 600 Vocabulary Words & Sentences",
            channel = "Mandarin Corner",
            durationLabel = "5h 49m",
            youtubeId = "g3I_yQni6jI",
            description = "Comprehensive HSK 4 review covering all 600 words with example sentences.",
        ),
        ReviewVideo(
            level = 4,
            title = "HSK 4 — 600 Words/Sentences with English Prompts",
            channel = "Mandarin Corner",
            durationLabel = "4h+",
            youtubeId = "fcsyH3azsUk",
            description = "Passive-listening friendly HSK 4 review with English prompts for every item.",
        ),
        ReviewVideo(
            level = 4,
            title = "HSK 4 Lesson 1: 简单的爱情",
            channel = "Everyday Chinese",
            durationLabel = "Lesson",
            youtubeId = "3vDJKNXuHx8",
            description = "Lesson-by-lesson HSK 4 textbook walkthrough from the standard course.",
        ),
        ReviewVideo(
            level = 5,
            title = "HSK 5 Complete Vocabulary — Part 1 of 2",
            channel = "Mandarin Corner",
            durationLabel = "3h 45m",
            youtubeId = "Nby-Vl7ghm8",
            description = "First 600 words of the HSK 5 vocabulary list with sentence examples and timestamps.",
        ),
        ReviewVideo(
            level = 5,
            title = "HSK 5 Complete Vocabulary — Part 2 of 2",
            channel = "Mandarin Corner",
            durationLabel = "3h 30m",
            youtubeId = "LCHQFCdTgaw",
            description = "Words 601–1300 of the HSK 5 list — the direct continuation of Part 1.",
        ),
        ReviewVideo(
            level = 5,
            title = "HSK 5 Advanced Vocabulary with Sentences & Grammar",
            channel = "Everyday Chinese",
            durationLabel = "2h 15m",
            youtubeId = "x5JIrmgsmjM",
            description = "Concentrated HSK 5 vocabulary and grammar study guide with example sentences.",
        ),
    )

    fun forLevel(level: Int): List<ReviewVideo> = videos.filter { it.level == level }

    fun byId(youtubeId: String): ReviewVideo? = videos.firstOrNull { it.youtubeId == youtubeId }
}
