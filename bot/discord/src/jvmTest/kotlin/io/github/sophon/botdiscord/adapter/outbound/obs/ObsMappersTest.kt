package io.github.sophon.botdiscord.adapter.outbound.obs

import assertk.assertThat
import assertk.assertions.isEqualTo
import io.github.sophon.discord.adapter.outbound.obs.toDailyUsage
import io.github.sophon.discord.adapter.outbound.obs.toObs
import io.github.sophon.discord.app.model.ServerCount
import io.github.sophon.discord.app.model.UsageReport
import io.github.sophon.obs.model.DailyUsage
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import io.github.sophon.obs.model.ServerCount as ObsServerCount

class ObsMappersTest {
    //region toDailyUsage
    @Test
    fun `failed usages are summed into the error count`() {
        // given
        val usageReport = usageReportOf(
            UsageReport.Usage(game = null, command = "failed", count = 2),
            UsageReport.Usage(game = null, command = "failed", count = 3),
        )

        // when
        val result = usageReport.toDailyUsage()

        // then
        assertThat(result.errorCount).isEqualTo(5L)
    }

    @Test
    fun `failed usages are left out of the usage list`() {
        // given
        val usageReport = usageReportOf(
            UsageReport.Usage(game = "Tekken_8", command = "Fd", count = 42),
            UsageReport.Usage(game = null, command = "failed", count = 3),
        )
        val expected = listOf(DailyUsage.Usage(game = "Tekken_8", command = "Fd", count = 42))

        // when
        val result = usageReport.toDailyUsage()

        // then
        assertThat(result.usageList).isEqualTo(expected)
    }

    @Test
    fun `report without failures has no errors`() {
        // given
        val usageReport = usageReportOf(UsageReport.Usage(game = null, command = "Gl", count = 3))
        val expected = DailyUsage(
            date = date,
            usageList = listOf(DailyUsage.Usage(game = null, command = "Gl", count = 3)),
            errorCount = 0,
        )

        // when
        val result = usageReport.toDailyUsage()

        // then
        assertThat(result).isEqualTo(expected)
    }
    //endregion

    //region toObs
    @Test
    fun `server count keeps its numbers`() {
        // given
        val serverCount = ServerCount(date = date, serverCount = 694, userCount = 169)
        val expected = ObsServerCount(date = date, serverCount = 694, userCount = 169)

        // when
        val result = serverCount.toObs()

        // then
        assertThat(result).isEqualTo(expected)
    }
    //endregion


    private fun usageReportOf(vararg usage: UsageReport.Usage): UsageReport {
        val usageReport = UsageReport(date = date, usageList = usage.toList())
        return usageReport
    }
}


private val date = LocalDate(year = 2026, month = 10, day = 5)
