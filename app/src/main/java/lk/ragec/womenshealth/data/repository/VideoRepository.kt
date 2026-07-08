package lk.ragec.womenshealth.data.repository

import lk.ragec.womenshealth.data.model.VideoItem
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import org.jsoup.parser.Parser
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

/**
 * Reads the channel's free public Atom/RSS feed instead of the YouTube Data API —
 * no API key, no quota, no Google Cloud setup. Trade-off: no view counts or exact
 * durations (YouTube doesn't include them in the feed), and it's capped at the
 * channel's 15 most recent uploads. Fine for a "recent videos" tab.
 */
class VideoRepository(
    private val httpClient: OkHttpClient,
    private val channelId: String
) {
    suspend fun getRecentUploads(): List<VideoItem> {
        val url = "https://www.youtube.com/feeds/videos.xml?channel_id=$channelId"
        val request = Request.Builder().url(url).build()

        val xml = httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("Feed request failed: ${response.code}")
            response.body?.string() ?: error("Empty feed response")
        }

        val doc = Jsoup.parse(xml, "", Parser.xmlParser())
        return doc.select("entry").map { entry ->
            val videoId = entry.selectFirst("videoId")?.text().orEmpty()
            val title = entry.selectFirst("title")?.text().orEmpty()
            val published = entry.selectFirst("published")?.text().orEmpty()
            val thumbUrl = entry.selectFirst("thumbnail")?.attr("url").orEmpty()

            VideoItem(
                videoId = videoId,
                title = title,
                thumbnailUrl = thumbUrl,
                publishedAt = published.takeIf { it.isNotEmpty() }?.let(::formatRelativeDate) ?: "",
                durationLabel = "",   // not available without the Data API
                viewCountLabel = ""   // not available without the Data API
            )
        }.filter { it.videoId.isNotEmpty() }
    }

    private fun formatRelativeDate(iso: String): String {
        val published = Instant.parse(iso)
        val days = Duration.between(published, Instant.now()).toDays()
        return when {
            days < 1 -> "today"
            days < 7 -> "$days days ago"
            days < 30 -> "${(days / 7.0).roundToInt()} weeks ago"
            days < 365 -> "${(days / 30.0).roundToInt()} months ago"
            else -> DateTimeFormatter.ofPattern("MMM yyyy").withZone(ZoneId.systemDefault()).format(published)
        }
    }
}
