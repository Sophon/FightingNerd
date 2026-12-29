package io.github.sophon.botdiscord.adapter.inbound.scheduler

import assertk.assertThat
import assertk.assertions.isEqualTo
import io.github.sophon.discord.adapter.inbound.scheduler.untilNextUtcMidnight
import io.github.sophon.discord.adapter.inbound.scheduler.untilNextUtcMidnightOrNoon
import kotlin.test.Test
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class SchedulerUtilsTest {
    @Test
    fun `one second before midnight waits one second`() {
        // given
        val expected = 1.seconds
        val now = Instant.parse("2026-10-06T23:59:59Z")

        // when
        val result = untilNextUtcMidnight(now)

        // then
        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `exactly midnight waits a full day`() {
        // given
        val expected = 24.hours
        val now = Instant.parse("2026-10-07T00:00:00Z")

        // when
        val result = untilNextUtcMidnight(now)

        // then
        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `run after the grace period waits until the next midnight`() {
        // given
        val expected = (23.hours + 59.minutes)
        val now = Instant.parse("2026-10-07T00:01:00Z")

        // when
        val result = untilNextUtcMidnight(now)

        // then
        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `morning waits until noon`() {
        // given
        val expected = 3.hours
        val now = Instant.parse("2026-10-07T09:00:00Z")

        // when
        val result = untilNextUtcMidnightOrNoon(now)

        // then
        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `afternoon waits until midnight`() {
        // given
        val expected = 9.hours
        val now = Instant.parse("2026-10-07T15:00:00Z")

        // when
        val result = untilNextUtcMidnightOrNoon(now)

        // then
        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `exactly noon waits until midnight`() {
        // given
        val expected = 12.hours
        val now = Instant.parse("2026-10-07T12:00:00Z")

        // when
        val result = untilNextUtcMidnightOrNoon(now)

        // then
        assertThat(result).isEqualTo(expected)
    }

    @Test
    fun `exactly midnight waits until noon`() {
        // given
        val expected = 12.hours
        val now = Instant.parse("2026-10-07T00:00:00Z")

        // when
        val result = untilNextUtcMidnightOrNoon(now)

        // then
        assertThat(result).isEqualTo(expected)
    }
}
