/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.wizestream.plugin.dailymotion

import org.schabi.newpipe.extractor.exceptions.ParsingException
import org.schabi.newpipe.extractor.plugin.KioskBrowseRequest
import org.schabi.newpipe.extractor.plugin.KioskFilterGroup
import org.schabi.newpipe.extractor.plugin.KioskFilterKind
import org.schabi.newpipe.extractor.plugin.KioskFilterOption
import org.schabi.newpipe.extractor.plugin.KioskFilterOptionsPage

/** Public API v0 list filters; no authenticated-only tag endpoint is advertised. */
internal object DailymotionKioskFilters {
    private val rankings = linkedMapOf(
        "trending" to "Trending",
        "recent" to "Newest",
        "visited" to "Most viewed",
        "visited-today" to "Most viewed today",
        "visited-week" to "Most viewed this week",
        "visited-month" to "Most viewed this month"
    )
    private val categories = linkedMapOf(
        "animals" to "Animals", "auto" to "Automotive", "creation" to "Creative",
        "fun" to "Entertainment", "lifestyle" to "Lifestyle", "music" to "Music",
        "news" to "News", "people" to "People", "school" to "Education",
        "shortfilms" to "Short films", "sport" to "Sports", "tech" to "Technology",
        "travel" to "Travel", "tv" to "TV", "videogames" to "Video games"
    )
    private val periods = linkedMapOf("86400" to "Last 24 hours", "604800" to "Last 7 days", "2592000" to "Last 30 days")
    private val schema = listOf(
        group("sort", "Ranking", KioskFilterKind.SORT, rankings),
        group("category", "Category", KioskFilterKind.CATEGORY, categories),
        group("published", "Uploaded within", KioskFilterKind.PERIOD, periods)
    )

    fun groups(request: KioskBrowseRequest): List<KioskFilterGroup> {
        parameters(request)
        return schema
    }

    fun parameters(request: KioskBrowseRequest): Map<String, String> {
        if (request.kioskId != "Trending") throw ParsingException("Unknown Dailymotion discovery kiosk")
        val result = linkedMapOf<String, String>()
        for ((key, values) in request.selections) {
            val value = values.singleOrNull() ?: throw ParsingException("Select only one option per Dailymotion filter")
            val (parameter, choices) = when (key) {
                "sort" -> "sort" to rankings
                "category" -> "channel" to categories
                "published" -> "timeframe" to periods
                else -> throw ParsingException("Unknown Dailymotion discovery filter")
            }
            if (value !in choices) throw ParsingException("Unsupported Dailymotion discovery option")
            result[parameter] = value
        }
        return result
    }

    fun options(request: KioskBrowseRequest, groupId: String, query: String, cursor: String?): KioskFilterOptionsPage {
        throw ParsingException("Dailymotion discovery uses fixed option lists")
    }

    private fun group(id: String, label: String, kind: KioskFilterKind, options: Map<String, String>) =
        KioskFilterGroup(id, label, kind, 1, false, options.map { (key, value) -> KioskFilterOption(key, value) })
}
