package io.github.sophon.obs.app.service

import assertk.assertThat
import assertk.assertions.containsExactly
import io.github.sophon.obs.model.DailyUsage
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test

class PublishDailyReportServiceTest {
    @Test
    fun `report is logged as a metric line and a text line`() = runTest {
        // given
        val logEventPort = FakeLogEventPort()
        val service = PublishDailyReportService(logEventPort = logEventPort)

        // when
        service.invoke(DailyUsage(date = day, usageList = listOf(fdUsage, helpUsage), errorCount = 4))

        // then
        assertThat(logEventPort.loggedLineList).containsExactly(
            "daily_report date=2026-12-22 usage=19 errors=4",
            "daily_report_text date=2026-12-22; Tekken 8 Fd: 12; Help: 3; errors: 4; total: 19",
        )
    }

    @Test
    fun `empty day is logged with zero usage and no empty text part`() = runTest {
        // given
        val logEventPort = FakeLogEventPort()
        val service = PublishDailyReportService(logEventPort = logEventPort)

        // when
        service.invoke(DailyUsage(date = day, usageList = emptyList(), errorCount = 0))

        // then
        assertThat(logEventPort.loggedLineList).containsExactly(
            "daily_report date=2026-12-22 usage=0 errors=0",
            "daily_report_text date=2026-12-22; errors: 0; total: 0",
        )
    }
}


private val day = LocalDate(2026, 12, 22)
private val fdUsage = DailyUsage.Usage(game = "Tekken 8", command = "Fd", count = 12)
private val helpUsage = DailyUsage.Usage(game = null, command = "Help", count = 3)
