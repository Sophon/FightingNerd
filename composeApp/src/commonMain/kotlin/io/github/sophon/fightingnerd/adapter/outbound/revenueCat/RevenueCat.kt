package io.github.sophon.fightingnerd.adapter.outbound.revenueCat

import com.revenuecat.purchases.kmp.Purchases
import com.revenuecat.purchases.kmp.PurchasesConfiguration
import io.github.oshai.kotlinlogging.KotlinLogging

internal fun initRevenueCat(apiKey: String) {
    if (apiKey.isBlank()) {
        logger.warn { "RevenueCat API key missing — skipping SDK init. Set REVENUECAT_API_KEY in local.properties or env." }
        return
    }

    Purchases.configure(PurchasesConfiguration.Builder(apiKey = apiKey).build())
}


private val logger = KotlinLogging.logger {}
