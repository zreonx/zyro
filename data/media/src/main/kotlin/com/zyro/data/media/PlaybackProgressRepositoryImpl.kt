package com.zyro.data.media

import com.zyro.core.common.coroutines.Dispatcher
import com.zyro.core.common.coroutines.ZyroDispatchers
import com.zyro.core.database.dao.HistoryDao
import com.zyro.core.database.dao.PlaybackProgressDao
import com.zyro.core.database.dao.SubtitlePreferenceDao
import com.zyro.core.database.entity.PlaybackProgressEntity
import com.zyro.domain.media.PlaybackProgressRepository
import com.zyro.domain.media.SubtitleMediaPreference
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

private const val COMPLETION_THRESHOLD_RATIO = 0.95

class PlaybackProgressRepositoryImpl @Inject constructor(
    private val progressDao: PlaybackProgressDao,
    private val historyDao: HistoryDao,
    private val subtitlePreferenceDao: SubtitlePreferenceDao,
    @Dispatcher(ZyroDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : PlaybackProgressRepository {

    override suspend fun getProgressPositionMs(mediaId: String): Long = withContext(ioDispatcher) {
        val entry = progressDao.getProgress(mediaId) ?: return@withContext 0L
        if (entry.completed) 0L else entry.positionMs.coerceAtLeast(0L)
    }

    override suspend fun saveProgress(
        mediaId: String,
        positionMs: Long,
        durationMs: Long,
        recordHistory: Boolean,
    ) = withContext(ioDispatcher) {
        val now = System.currentTimeMillis()
        val safePosition = positionMs.coerceAtLeast(0L)
        val safeDuration = durationMs.coerceAtLeast(0L)
        val completed = safeDuration > 0L &&
            safePosition >= (safeDuration.toDouble() * COMPLETION_THRESHOLD_RATIO).toLong()

        progressDao.upsertProgress(
            PlaybackProgressEntity(
                mediaId = mediaId,
                positionMs = safePosition,
                durationMs = safeDuration,
                completed = completed,
                updatedAtEpochMs = now,
            ),
        )
        if (recordHistory) {
            historyDao.recordPlay(mediaId = mediaId, playedAtEpochMs = now)
        }
    }

    override suspend fun getSubtitlePreference(mediaId: String): SubtitleMediaPreference? =
        withContext(ioDispatcher) {
            subtitlePreferenceDao.getPreference(mediaId)?.toDomain()
        }

    override suspend fun saveSubtitlePreference(preference: SubtitleMediaPreference) =
        withContext(ioDispatcher) {
            subtitlePreferenceDao.upsertPreference(preference.toEntity())
        }
}
