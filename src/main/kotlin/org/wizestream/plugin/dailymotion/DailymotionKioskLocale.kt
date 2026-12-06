/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.wizestream.plugin.dailymotion

import java.util.Locale
import org.schabi.newpipe.extractor.localization.ContentCountry
import org.schabi.newpipe.extractor.localization.Localization

/** Dailymotion's documented localization changes selection, not geographic access restrictions. */
internal class DailymotionKioskLocale private constructor(val localization: Localization) {
    val apiValue: String get() = "${localization.languageCode}_${localization.countryCode}"

    companion object {
        fun capture(language: Localization, country: ContentCountry): DailymotionKioskLocale {
            val code = language.languageCode.lowercase(Locale.ROOT).takeIf { it in Locale.getISOLanguages() } ?: "en"
            val region = country.countryCode.uppercase(Locale.ROOT).takeIf { it in Locale.getISOCountries() } ?: "GB"
            return DailymotionKioskLocale(Localization(code, region))
        }
    }
}
