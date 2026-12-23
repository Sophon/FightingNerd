package io.github.sophon.discord.adapter.outbound.loki

import ch.qos.logback.classic.LoggerContext
import com.github.loki4j.logback.Loki4jAppender
import com.github.loki4j.logback.PipelineConfigAppenderBase.BasicAuth
import com.github.loki4j.logback.PipelineConfigAppenderBase.BatchCfg
import com.github.loki4j.logback.PipelineConfigAppenderBase.HttpCfg
import org.slf4j.Logger
import org.slf4j.LoggerFactory

// in code, not logback.xml, so it's only attached when the Loki env vars are set
internal class LokiShipping(
    private val settings: LokiSettings,
) {

    fun start() {
        when (settings) {
            is LokiSettings.Enabled -> attachAppender(settings)
            is LokiSettings.Incomplete -> LoggerFactory.getLogger(TAG)
                .warn("Loki shipping is enabled but not configured, missing: ${settings.missingKeys.joinToString()}")
            LokiSettings.Disabled -> Unit
        }
    }

    private fun attachAppender(settings: LokiSettings.Enabled) {
        val context = LoggerFactory.getILoggerFactory() as? LoggerContext
        if (context == null) {
            LoggerFactory.getLogger(TAG).warn("Loki shipping needs Logback as the SLF4J backend, skipping")
            return
        }

        val appender = createAppender(settings)
        appender.context = context
        appender.start()
        context.getLogger(Logger.ROOT_LOGGER_NAME).addAppender(appender)

        // drains the pending batch on deploy or crash
        Runtime.getRuntime().addShutdownHook(Thread { appender.stop() })

        LoggerFactory.getLogger(TAG).info("Loki shipping started: ${settings.host}")
    }

    private fun createAppender(settings: LokiSettings.Enabled): Loki4jAppender {
        val appender = Loki4jAppender().apply {
            name = APPENDER_NAME
            setLabels(LABELS)
            setHttp(
                HttpCfg().apply {
                    setUrl("${settings.host}$PUSH_PATH")
                    setAuth(
                        BasicAuth().apply {
                            setUsername(settings.user)
                            setPassword(settings.password)
                        }
                    )
                    setRequestTimeoutMs(REQUEST_TIMEOUT_MS)
                }
            )
            setBatch(
                BatchCfg().apply {
                    setMaxBytes(BATCH_MAX_BYTES)
                }
            )
        }
        return appender
    }
}


private const val TAG = "LokiShipping"
private const val APPENDER_NAME = "LOKI"
private const val PUSH_PATH = "/loki/api/v1/push"
private const val LABELS = "project=fightingnerd\nlevel=%level"

// Grafana Cloud limits
private const val REQUEST_TIMEOUT_MS = 15_000L
private const val BATCH_MAX_BYTES = 65_536
