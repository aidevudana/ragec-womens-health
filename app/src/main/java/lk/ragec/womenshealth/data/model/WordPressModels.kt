package lk.ragec.womenshealth.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Maps a WordPress REST API `/posts?_embed` response.
 * `_embed` inlines featured media, author, and terms so we can fetch
 * everything needed for a card/detail screen in a single network call.
 */
@JsonClass(generateAdapter = true)
data class WpPost(
    val id: Int,
    val date: String,
    val slug: String,
    val link: String,
    val title: WpRendered,
    val excerpt: WpRendered,
    val content: WpRendered,
    val author: Int,
    val categories: List<Int> = emptyList(),
    @Json(name = "_embedded") val embedded: WpEmbedded? = null
) {
    val titlePlain: String get() = title.rendered.stripHtml()
    val excerptPlain: String get() = excerpt.rendered.stripHtml()

    val featuredImageUrl: String?
        get() = embedded?.featuredMedia?.firstOrNull()?.sourceUrl

    val authorName: String
        get() = embedded?.author?.firstOrNull()?.name ?: "Ragec"

    val authorAvatarUrl: String?
        get() = embedded?.author?.firstOrNull()?.avatarUrls?.large

    val categoryNames: List<String>
        get() = embedded?.terms?.flatten()?.filter { it.taxonomy == "category" }?.map { it.name }
            ?: emptyList()

    /** Rough reading time estimate from the plain-text word count. */
    val readTimeMinutes: Int
        get() = (content.rendered.stripHtml().split(Regex("\\s+")).size / 200).coerceAtLeast(1)
}

@JsonClass(generateAdapter = true)
data class WpRendered(val rendered: String)

@JsonClass(generateAdapter = true)
data class WpEmbedded(
    @Json(name = "author") val author: List<WpAuthor>? = null,
    @Json(name = "wp:featuredmedia") val featuredMedia: List<WpMedia>? = null,
    @Json(name = "wp:term") val terms: List<List<WpTerm>>? = null
)

@JsonClass(generateAdapter = true)
data class WpAuthor(
    val id: Int,
    val name: String,
    @Json(name = "avatar_urls") val avatarUrls: WpAvatarUrls? = null
)

@JsonClass(generateAdapter = true)
data class WpAvatarUrls(
    @Json(name = "96") val large: String? = null
)

@JsonClass(generateAdapter = true)
data class WpMedia(
    val id: Int,
    @Json(name = "source_url") val sourceUrl: String?
)

@JsonClass(generateAdapter = true)
data class WpTerm(
    val id: Int,
    val name: String,
    val taxonomy: String
)

@JsonClass(generateAdapter = true)
data class WpCategory(
    val id: Int,
    val name: String,
    val count: Int
)

private fun String.stripHtml(): String =
    Regex("<[^>]*>").replace(this, "")
        .replace("&#8217;", "'")
        .replace("&#8216;", "'")
        .replace("&#8220;", "\"")
        .replace("&#8221;", "\"")
        .replace("&amp;", "&")
        .replace("&nbsp;", " ")
        .trim()
