package com.antinormies.immersivechinese.core.domain

import com.antinormies.immersivechinese.core.model.Conversation
import com.antinormies.immersivechinese.core.model.ConversationLine
import com.antinormies.immersivechinese.core.model.Story
import com.antinormies.immersivechinese.core.model.StoryQuiz
import com.antinormies.immersivechinese.core.model.StorySentence

data class StoryContent(
    val story: Story,
    val sentences: List<StorySentence>,
    val quizzes: List<StoryQuiz>,
)

data class ConversationContent(
    val conversation: Conversation,
    val lines: List<ConversationLine>,
)
