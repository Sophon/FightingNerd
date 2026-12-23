package io.github.sophon.obs.adapter.outbound.log

import io.github.oshai.kotlinlogging.KotlinLogging
import io.github.sophon.core.architecture.ExcludeFromCoverage
import io.github.sophon.obs.app.outPort.LogEventPort

@ExcludeFromCoverage("plain logger call")
internal class KotlinLoggingLogEventAdapter : LogEventPort {
    // fixed name, so Grafana queries and log drop rules have a stable logger to match
    private val logger = KotlinLogging.logger(LOGGER_NAME)

    override fun log(line: String) {
        logger.info { line }
    }
}


private const val LOGGER_NAME = "obs"
