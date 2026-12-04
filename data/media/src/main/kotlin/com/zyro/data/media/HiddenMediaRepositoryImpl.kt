package com.zyro.data.media

import com.zyro.core.common.coroutines.Dispatcher
import com.zyro.core.common.coroutines.ZyroDispatchers
import com.zyro.core.database.dao.HiddenMediaDao
import com.zyro.core.database.entity.HiddenMediaEntity
import com.zyro.domain.media.HiddenMediaRepository
import com.zyro.domain.media.VideoMedia
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class HiddenMediaRepositoryImpl @Inject constructor(
    private val hiddenMediaDao: HiddenMediaDao,
    @Dispatcher(ZyroDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : HiddenMediaRepository {

    override fun observeHiddenMedia(): Flow<List<VideoMedia>> =
        hiddenMediaDao.observeHiddenMedia().map { rows -> rows.map { it.toDomain() } }

    override suspend fun hideMedia(mediaIds: List<String>) = withContext(ioDispatcher) {
        val now = System.currentTimeMillis()
        mediaIds.distinct().forEach { mediaId ->
            hiddenMediaDao.hide(
                HiddenMediaEntity(
                    mediaId = mediaId,
                    hiddenAtEpochMs = now,
                ),
            )
        }
    }

    override suspend fun unhideMedia(mediaId: String) = withContext(ioDispatcher) {
        hiddenMediaDao.unhide(mediaId)
    }
}
