package lk.ragec.womenshealth.data.model

/** A single video ready for display, parsed from the channel's public RSS feed. */
data class VideoItem(
    val videoId: String,
    val title: String,
    val thumbnailUrl: String,
    val publishedAt: String,
    val durationLabel: String,
    val viewCountLabel: String
)
