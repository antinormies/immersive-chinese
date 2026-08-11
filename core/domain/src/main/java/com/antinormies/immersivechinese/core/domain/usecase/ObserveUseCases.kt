package com.antinormies.immersivechinese.core.domain.usecase

import com.antinormies.immersivechinese.core.data.repository.ProgressRepository
import com.antinormies.immersivechinese.core.model.LessonProgress
import com.antinormies.immersivechinese.core.model.UserStats
import com.antinormies.immersivechinese.core.model.WordStats
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveStatsUseCase @Inject constructor(
    private val repository: ProgressRepository,
) {
    operator fun invoke(): Flow<UserStats?> = repository.stats
}

class ObserveLessonProgressUseCase @Inject constructor(
    private val repository: ProgressRepository,
) {
    operator fun invoke(): Flow<List<LessonProgress>> = repository.lessonProgress
}

class ObserveWordStatsUseCase @Inject constructor(
    private val repository: ProgressRepository,
) {
    operator fun invoke(): Flow<List<WordStats>> = repository.wordStats
}
