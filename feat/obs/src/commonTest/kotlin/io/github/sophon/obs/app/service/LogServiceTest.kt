package io.github.sophon.obs.app.service

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import io.github.sophon.obs.app.model.LogLevel
import io.github.sophon.obs.app.outPort.WriteLogPort
import kotlin.test.Test

internal class LogServiceTest {
    @Test
    fun `each level is written at its own level`() {
        // given
        val port = FakeWriteLogPort()
        val service = LogService(port)
        val expected = listOf(LogLevel.DEBUG, LogLevel.INFO, LogLevel.WARN, LogLevel.ERROR)

        // when
        service.d(TAG) { MESSAGE }
        service.i(TAG) { MESSAGE }
        service.w(TAG) { MESSAGE }
        service.e(TAG) { MESSAGE }

        // then
        assertThat(port.entryList.map { it.level }).isEqualTo(expected)
    }

    @Test
    fun `tag throwable and message reach the port`() {
        // given
        val port = FakeWriteLogPort()
        val service = LogService(port)
        val throwable = IllegalStateException("boom")
        val expected = Entry(level = LogLevel.ERROR, tag = TAG, throwable = throwable, message = MESSAGE)

        // when
        service.e(TAG, throwable) { MESSAGE }

        // then
        assertThat(port.entryList).containsExactly(expected)
    }

    @Test
    fun `message is left for the port to evaluate`() {
        // given
        val port = FakeWriteLogPort(isEnabled = false)
        val service = LogService(port)
        var isEvaluated = false

        // when
        service.d(TAG) {
            isEvaluated = true
            MESSAGE
        }

        // then
        assertThat(isEvaluated).isFalse()
    }
}


private data class Entry(
    val level: LogLevel,
    val tag: String,
    val throwable: Throwable?,
    val message: String,
)

private class FakeWriteLogPort(private val isEnabled: Boolean = true) : WriteLogPort {
    val entryList = mutableListOf<Entry>()

    override fun write(level: LogLevel, tag: String, throwable: Throwable?, message: () -> String) {
        if (isEnabled) {
            entryList += Entry(level = level, tag = tag, throwable = throwable, message = message())
        }
    }
}


private const val TAG = "LogServiceTest"
private const val MESSAGE = "Bot starting"
