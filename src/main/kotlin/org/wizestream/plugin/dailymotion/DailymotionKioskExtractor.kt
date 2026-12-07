/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.wizestream.plugin.dailymotion

import org.schabi.newpipe.extractor.Page
import org.schabi.newpipe.extractor.StreamingService
import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.kiosk.KioskExtractor
import org.schabi.newpipe.extractor.linkhandler.ListLinkHandler
import org.schabi.newpipe.extractor.plugin.KioskBrowseRequest
import org.schabi.newpipe.extractor.stream.StreamInfoItem

class DailymotionKioskExtractor(
    service: StreamingService,
    handler: ListLinkHandler,
    kioskId: String,
    private val request: KioskBrowseRequest? = null,
    private val filters: Map<String, String> = emptyMap()
) : KioskExtractor<StreamInfoItem>(service, handler, kioskId) {
    private val path = "/videos"
    private val locale by lazy {
        DailymotionKioskLocale.capture(request?.localization ?: extractorLocalization, request?.contentCountry ?: extractorContentCountry)
    }
    private val parameters by lazy { mapOf("sort" to "trending") + filters + ("localization" to locale.apiValue) }
    private lateinit var initial: InfoItemsPage<StreamInfoItem>

    override fun onFetchPage(downloader: Downloader) {
        initial = load(1)
    }

    override fun getName(): String = "Trending"

    override fun getInitialPage(): InfoItemsPage<StreamInfoItem> {
        assertPageFetched()
        return initial
    }

    override fun getPage(page: Page?): InfoItemsPage<StreamInfoItem> = load(DailymotionCatalog.pageNumber(page, DailymotionCatalog.listScope(path, parameters)))

    private fun load(number: Int): InfoItemsPage<StreamInfoItem> = DailymotionCatalog.streams(
        DailymotionApi(downloader, locale.localization), serviceId, path, parameters, number
    )
}
