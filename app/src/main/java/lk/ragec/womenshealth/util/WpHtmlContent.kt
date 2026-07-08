package lk.ragec.womenshealth.util

import org.jsoup.Jsoup
import org.jsoup.nodes.Element

/** A block of WP post content, ready for native rendering — never HTML in a WebView. */
sealed class ContentBlock {
    data class Paragraph(val text: String) : ContentBlock()
    data class Heading(val text: String, val level: Int) : ContentBlock()
    data class ListBlock(val items: List<String>, val ordered: Boolean) : ContentBlock()
    data class Image(val url: String, val caption: String?) : ContentBlock()
}

/** Parses WordPress `content.rendered` HTML into a flat list of native content blocks. */
fun parseWpContent(html: String): List<ContentBlock> {
    val body = Jsoup.parse(html).body()
    val blocks = mutableListOf<ContentBlock>()

    fun handle(element: Element) {
        when (element.tagName()) {
            "p" -> {
                val text = element.text().trim()
                if (text.isNotEmpty()) blocks += ContentBlock.Paragraph(text)
            }
            "h1", "h2", "h3", "h4" -> {
                val level = element.tagName().removePrefix("h").toIntOrNull() ?: 2
                blocks += ContentBlock.Heading(element.text().trim(), level)
            }
            "ul", "ol" -> {
                val items = element.children().filter { it.tagName() == "li" }.map { it.text().trim() }
                if (items.isNotEmpty()) blocks += ContentBlock.ListBlock(items, ordered = element.tagName() == "ol")
            }
            "figure", "img" -> {
                val img = if (element.tagName() == "img") element else element.selectFirst("img")
                val src = img?.attr("src")
                val caption = element.selectFirst("figcaption")?.text()
                if (!src.isNullOrBlank()) blocks += ContentBlock.Image(src, caption)
            }
            else -> element.children().forEach(::handle)
        }
    }

    body.children().forEach(::handle)
    return blocks
}
