package io.github.sophon.botdiscord.adapter.outbound.loki

import assertk.assertThat
import assertk.assertions.doesNotContain
import assertk.assertions.isEqualTo
import io.github.sophon.discord.adapter.outbound.loki.LOKI_ENABLED
import io.github.sophon.discord.adapter.outbound.loki.LOKI_HOST
import io.github.sophon.discord.adapter.outbound.loki.LOKI_PASSWORD
import io.github.sophon.discord.adapter.outbound.loki.LOKI_USER
import io.github.sophon.discord.adapter.outbound.loki.LokiSettings
import kotlin.test.Test

internal class LokiSettingsTest {
    @Test
    fun `disabled without LOKI_ENABLED`() {
        // given
        val environment = credentials
        val expected = LokiSettings.Disabled

        // when
        val result = LokiSettings.fromEnvironment(environment)

        // then
        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `disabled when LOKI_ENABLED is not true`() {
        // given
        val environment = credentials + (LOKI_ENABLED to "yes")
        val expected = LokiSettings.Disabled

        // when
        val result = LokiSettings.fromEnvironment(environment)

        // then
        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `enabled with every credential`() {
        // given
        val environment = credentials + (LOKI_ENABLED to "true")
        val expected = LokiSettings.Enabled(host = HOST, user = USER, password = PASSWORD)

        // when
        val result = LokiSettings.fromEnvironment(environment)

        // then
        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `trailing slash is dropped from the host`() {
        // given
        val environment = credentials + mapOf(LOKI_ENABLED to "true", LOKI_HOST to "$HOST/")
        val expected = LokiSettings.Enabled(host = HOST, user = USER, password = PASSWORD)

        // when
        val result = LokiSettings.fromEnvironment(environment)

        // then
        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `missing and blank credentials are reported`() {
        // given
        val environment = mapOf(LOKI_ENABLED to "true", LOKI_HOST to HOST, LOKI_USER to " ")
        val expected = LokiSettings.Incomplete(missingKeys = listOf(LOKI_USER, LOKI_PASSWORD))

        // when
        val result = LokiSettings.fromEnvironment(environment)

        // then
        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `password is not printed`() {
        // given
        val settings = LokiSettings.Enabled(host = HOST, user = USER, password = PASSWORD)

        // when
        val result = settings.toString()

        // then
        assertThat(result).doesNotContain(PASSWORD)
    }
}


private const val HOST = "https://logs-prod-012.grafana.net"
private const val USER = "123456"
private const val PASSWORD = "glc_test_token"

private val credentials = mapOf(LOKI_HOST to HOST, LOKI_USER to USER, LOKI_PASSWORD to PASSWORD)
