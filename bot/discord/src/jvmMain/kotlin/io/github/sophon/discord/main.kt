package io.github.sophon.discord

import dev.kord.core.Kord
import io.github.oshai.kotlinlogging.KotlinLogging
import io.github.sophon.core.util.maskSecret
import io.github.sophon.discord.adapter.inbound.kord.DiscordBot
import io.github.sophon.discord.adapter.inbound.scheduler.GlossaryScheduler
import io.github.sophon.discord.adapter.inbound.scheduler.ReportScheduler
import io.github.sophon.discord.adapter.inbound.scheduler.ServerCountScheduler
import io.github.sophon.discord.adapter.inbound.scheduler.WikiScheduler
import io.github.sophon.discord.adapter.outbound.logback.KordMessageSnapshotDropRule
import io.github.sophon.discord.adapter.outbound.logback.LogDropping
import io.github.sophon.discord.adapter.outbound.loki.LokiSettings
import io.github.sophon.discord.adapter.outbound.loki.LokiShipping
import io.ktor.client.HttpClient
import io.ktor.client.engine.java.Java
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.koin.java.KoinJavaComponent.getKoin
import java.io.File

internal suspend fun main() = coroutineScope {
    startLogging()

    val apiKey = getApiKey()
    val kord = createKord(apiKey.value)
    initKoin(kord)
    logApiKey(apiKey)

    val discordBot = getKoin().get<DiscordBot>()
    getKoin().get<ReportScheduler>().start()
    getKoin().get<ServerCountScheduler>().start()
    getKoin().get<WikiScheduler>().start()
    getKoin().get<GlossaryScheduler>().start()

    launch {
        discordBot.startSession()
    }.join()
}

private suspend fun createKord(apiKey: String): Kord {
    return Kord(token = apiKey) {
        httpClient = HttpClient(Java) {
            install(ContentNegotiation) {
                json(
                    Json {
                        encodeDefaults = false
                        allowStructuredMapKeys = true
                        ignoreUnknownKeys = true
                        isLenient = true
                    }
                )
            }

            install(HttpTimeout) {
                requestTimeoutMillis = 1L shl 20
                socketTimeoutMillis = requestTimeoutMillis
            }

            install(WebSockets)
        }
    }
}

// first thing in main, so library logs are dropped and shipped from startup
private fun startLogging() {
    LokiShipping(settings = LokiSettings.fromEnvironment(System.getenv())).start()
    LogDropping(ruleList = listOf(KordMessageSnapshotDropRule)).start()
}

private fun getApiKey(): ApiKey {
    // env var first (for production/Docker)
    System.getenv(ENV_API_DISCORD)?.let { apiKey ->
        return ApiKey.Env(apiKey)
    }

    // fall back to config file (for local development)
    val configFile = File(CONFIG_FILE_NAME)
    if (configFile.exists().not()) {
        error("No API key found. Set $ENV_API_DISCORD env var or create $CONFIG_FILE_NAME")
    }

    val json = Json {
        ignoreUnknownKeys = true
    }
    val localConfig = json.decodeFromString<LocalDiscordConfig>(configFile.readText())

    return ApiKey.ConfigFile(localConfig.discordBotApiKey)
}

private fun logApiKey(apiKey: ApiKey) {
    when (apiKey) {
        is ApiKey.Env -> logger.info { "API from env: ${apiKey.value.maskSecret()}" }
        is ApiKey.ConfigFile -> logger.debug { "API from file: ${apiKey.value}" }
    }
}

private sealed interface ApiKey {
    val value: String

    @JvmInline
    value class Env(override val value: String) : ApiKey

    @JvmInline
    value class ConfigFile(override val value: String) : ApiKey
}

/**
 * Local-dev secrets file ([CONFIG_FILE_NAME]); not the feature config in `res/`.
 */
@Serializable
private data class LocalDiscordConfig(
    val discordBotApiKey: String,
)


private val logger = KotlinLogging.logger {}
