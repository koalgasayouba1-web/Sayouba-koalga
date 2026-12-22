package com.example.data

import android.util.Xml
import com.example.model.NewsArticle
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.regex.Pattern

object RssNewsParser {
    private val imgSrcPattern = Pattern.compile("<img[^>]+src=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE)
    private val htmlTagPattern = Pattern.compile("<[^>]+>")

    private val dateFormats = listOf(
        "EEE, dd MMM yyyy HH:mm:ss Z",
        "EEE, dd MMM yyyy HH:mm:ss zzz",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ssZ",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "dd MMM yyyy HH:mm:ss Z"
    )

    fun parse(xmlContent: String, sourceName: String, defaultCategory: String): List<NewsArticle> {
        val articles = mutableListOf<NewsArticle>()
        runCatching {
            val parser = Xml.newPullParser()
            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            parser.setInput(StringReader(xmlContent))

            var inItem = false
            var title = ""
            var description = ""
            var link = ""
            var pubDate = ""
            var imageUrl: String? = null
            var category = defaultCategory
            var eventType = parser.eventType

            while (eventType != XmlPullParser.END_DOCUMENT) {
                val tagName = parser.name?.lowercase(Locale.ROOT)
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        when (tagName) {
                            "item", "entry" -> {
                                inItem = true
                                title = ""
                                description = ""
                                link = ""
                                pubDate = ""
                                imageUrl = null
                                category = defaultCategory
                            }
                            "title" -> if (inItem) {
                                title = safeNextText(parser)
                            }
                            "description", "summary", "content:encoded" -> if (inItem) {
                                val raw = safeNextText(parser)
                                if (imageUrl == null) {
                                    imageUrl = extractImgUrl(raw)
                                }
                                if (description.isBlank() || tagName == "description") {
                                    val cleaned = stripHtml(raw)
                                    if (cleaned.isNotBlank()) description = cleaned
                                }
                            }
                            "link" -> if (inItem) {
                                val href = parser.getAttributeValue(null, "href")
                                if (!href.isNullOrBlank()) {
                                    link = href
                                } else {
                                    val text = safeNextText(parser)
                                    if (text.isNotBlank()) link = text
                                }
                            }
                            "pubdate", "published", "updated" -> if (inItem && pubDate.isBlank()) {
                                pubDate = safeNextText(parser)
                            }
                            "category" -> if (inItem) {
                                val cat = safeNextText(parser)
                                if (cat.isNotBlank() && cat.length <= 24) {
                                    category = cat
                                }
                            }
                            "enclosure", "media:content", "media:thumbnail" -> if (inItem && imageUrl == null) {
                                val urlAttr = parser.getAttributeValue(null, "url")
                                val typeAttr = parser.getAttributeValue(null, "type")
                                if (!urlAttr.isNullOrBlank() && (typeAttr == null || typeAttr.startsWith("image"))) {
                                    imageUrl = urlAttr
                                }
                            }
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        if ((tagName == "item" || tagName == "entry") && inItem) {
                            inItem = false
                            val cleanTitle = stripHtml(title).trim()
                            val cleanLink = link.trim()
                            if (cleanTitle.isNotBlank() && cleanLink.isNotBlank()) {
                                val id = "${sourceName}_${cleanLink.hashCode()}"
                                articles.add(
                                    NewsArticle(
                                        id = id,
                                        title = cleanTitle,
                                        summary = description.ifBlank { cleanTitle },
                                        source = sourceName,
                                        category = normalizeCategory(category, cleanTitle, defaultCategory),
                                        publishedAtMillis = parseDateMillis(pubDate),
                                        imageUrl = imageUrl?.takeIf { it.startsWith("http") }?.replace("http://", "https://"),
                                        articleUrl = cleanLink.replace("http://", "https://")
                                    )
                                )
                            }
                        }
                    }
                }
                eventType = parser.next()
            }
        }
        return articles
    }

    private fun safeNextText(parser: XmlPullParser): String {
        return runCatching {
            val text = parser.nextText()
            text ?: ""
        }.getOrDefault("")
    }

    private fun extractImgUrl(html: String): String? {
        val matcher = imgSrcPattern.matcher(html)
        return if (matcher.find()) matcher.group(1) else null
    }

    private fun stripHtml(raw: String): String {
        val noTags = htmlTagPattern.matcher(raw).replaceAll(" ")
        return noTags
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#039;", "'")
            .replace("&apos;", "'")
            .replace("&rsquo;", "’")
            .replace("&lsquo;", "‘")
            .replace("&laquo;", "«")
            .replace("&raquo;", "»")
            .replace("&#8217;", "’")
            .replace("&#8211;", "–")
            .replace("&#8230;", "…")
            .replace("&eacute;", "é")
            .replace("&egrave;", "è")
            .replace("&ecirc;", "ê")
            .replace("&agrave;", "à")
            .replace("&ccedil;", "ç")
            .replace("&ocirc;", "ô")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun normalizeCategory(raw: String, title: String, fallback: String): String {
        val combined = "$raw $title".lowercase(Locale.FRANCE)
        return when {
            combined.contains("mercato") || combined.contains("transfert") || combined.contains("signe") -> "Mercato"
            combined.contains("ligue des champions") || combined.contains("ldc") -> "Ligue des Champions"
            combined.contains("ligue 1") || combined.contains("psg") || combined.contains("om") || combined.contains("ol") -> "Ligue 1"
            combined.contains("premier league") || combined.contains("arsenal") || combined.contains("liverpool") -> "Premier League"
            combined.contains("bleus") || combined.contains("équipe de france") || combined.contains("deschamps") -> "Équipe de France"
            else -> fallback
        }
    }

    private fun parseDateMillis(dateStr: String): Long {
        if (dateStr.isBlank()) return System.currentTimeMillis()
        for (pattern in dateFormats) {
            runCatching {
                val sdf = SimpleDateFormat(pattern, Locale.ENGLISH)
                val parsed = sdf.parse(dateStr.trim())
                if (parsed != null) return parsed.time
            }
        }
        return System.currentTimeMillis()
    }
}
