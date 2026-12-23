package io.github.sophon.obs.adapter.outbound.oslog

import io.github.sophon.obs.app.model.LogLevel
import io.github.sophon.obs.app.outPort.WriteLogPort
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.cstr
import kotlinx.cinterop.ptr
import platform.Foundation.NSBundle
import platform.darwin.OS_LOG_TYPE_DEBUG
import platform.darwin.OS_LOG_TYPE_DEFAULT
import platform.darwin.OS_LOG_TYPE_ERROR
import platform.darwin.OS_LOG_TYPE_INFO
import platform.darwin.__dso_handle
import platform.darwin._os_log_internal
import platform.darwin.os_log_create
import platform.darwin.os_log_type_enabled
import platform.darwin.os_log_type_t

// one shared log, since a log per tag would need a thread-safe cache
@OptIn(ExperimentalForeignApi::class)
internal class OsLogAdapter : WriteLogPort {

    private val log = os_log_create(NSBundle.mainBundle.bundleIdentifier ?: DEFAULT_SUBSYSTEM, CATEGORY)

    override fun write(level: LogLevel, tag: String, throwable: Throwable?, message: () -> String) {
        val type = level.toOsLogType()
        if (os_log_type_enabled(log, type)) {
            val entry = entryOf(tag = tag, message = message(), throwable = throwable)
            // `os_log` is a C macro, so call what it expands to; `cstr` so `%s` gets a C string
            _os_log_internal(__dso_handle.ptr, log, type, PUBLIC_STRING_FORMAT, entry.cstr)
        }
    }

    private fun entryOf(tag: String, message: String, throwable: Throwable?): String {
        val entry = if (throwable == null) {
            "[$tag] $message"
        } else {
            "[$tag] $message\n${throwable.stackTraceToString()}"
        }
        return entry
    }
}


private fun LogLevel.toOsLogType(): os_log_type_t {
    val type = when (this) {
        LogLevel.DEBUG -> OS_LOG_TYPE_DEBUG
        LogLevel.INFO -> OS_LOG_TYPE_INFO
        LogLevel.WARN -> OS_LOG_TYPE_DEFAULT
        LogLevel.ERROR -> OS_LOG_TYPE_ERROR
    }
    return type
}


private const val DEFAULT_SUBSYSTEM = "io.github.sophon.fightingnerd"
private const val CATEGORY = "app"

// without `{public}`, os_log redacts the string as <private>
private const val PUBLIC_STRING_FORMAT = "%{public}s"
