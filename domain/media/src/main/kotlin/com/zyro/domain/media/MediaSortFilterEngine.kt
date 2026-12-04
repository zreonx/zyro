package com.zyro.domain.media

/**
 * Pure deterministic search, filtering, and sorting engine for local video lists.
 */
object MediaSortFilterEngine {

    fun apply(
        videos: List<VideoMedia>,
        searchQuery: String,
        filter: MediaFilter,
        sortField: VideoSortField,
        sortOrder: SortOrder,
    ): List<VideoMedia> {
        val normalizedQuery = searchQuery.trim()
        val filtered = videos.filter { video ->
            matchesQuery(video, normalizedQuery) && matchesFilter(video, filter)
        }
        return filtered.sortedWith(buildComparator(sortField, sortOrder))
    }

    private fun matchesQuery(video: VideoMedia, normalizedQuery: String): Boolean {
        if (normalizedQuery.isEmpty()) return true
        return video.title.contains(normalizedQuery, ignoreCase = true) ||
            video.displayName.contains(normalizedQuery, ignoreCase = true) ||
            video.folderName.contains(normalizedQuery, ignoreCase = true)
    }

    private fun matchesFilter(video: VideoMedia, filter: MediaFilter): Boolean = when (filter) {
        MediaFilter.ALL -> true
        MediaFilter.FAVORITES -> video.isFavorite
        MediaFilter.UNWATCHED -> !video.completed && video.progressPositionMs == 0L
        MediaFilter.IN_PROGRESS -> video.isInProgress
    }

    private fun buildComparator(
        sortField: VideoSortField,
        sortOrder: SortOrder,
    ): Comparator<VideoMedia> {
        val baseComparator: Comparator<VideoMedia> = when (sortField) {
            VideoSortField.TITLE -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.title }
            VideoSortField.DATE_ADDED -> compareBy { it.dateAddedEpochSec }
            VideoSortField.DURATION -> compareBy { it.durationMs }
            VideoSortField.SIZE -> compareBy { it.sizeBytes }
        }
        val ordered = if (sortOrder == SortOrder.ASCENDING) {
            baseComparator
        } else {
            baseComparator.reversed()
        }
        return ordered.thenBy(String.CASE_INSENSITIVE_ORDER) { it.title }
    }
}
