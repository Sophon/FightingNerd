package io.github.sophon.obs.adapter.outbound.logback

import ch.qos.logback.classic.LoggerContext
import io.github.sophon.obs.model.LogDropRule
import org.slf4j.LoggerFactory

internal class LogDropping(
    private val ruleList: List<LogDropRule>,
) {

    fun start() {
        val context = LoggerFactory.getILoggerFactory() as? LoggerContext
        if (context == null) {
            LoggerFactory.getLogger(TAG).warn("Log dropping needs Logback as the SLF4J backend, skipping")
        } else if (ruleList.isNotEmpty()) {
            val filter = LogDropTurboFilter(ruleList)
            filter.context = context
            filter.start()
            context.addTurboFilter(filter)
        }
    }
}


private const val TAG = "LogDropping"
