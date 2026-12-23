package io.github.sophon.discord.adapter.outbound.loki

internal sealed interface LokiSettings {
    data object Disabled : LokiSettings

    data class Enabled(
        val host: String,
        val user: String,
        val password: String,
    ) : LokiSettings {
        override fun toString(): String = "Enabled(host=$host, user=$user, password=***)"
    }

    data class Incomplete(val missingKeys: List<String>) : LokiSettings

    companion object {
        fun fromEnvironment(environment: Map<String, String>): LokiSettings {
            val isEnabled = environment[LOKI_ENABLED]?.toBooleanStrictOrNull() == true
            val settings = if (isEnabled) {
                enabledFrom(environment)
            } else {
                Disabled
            }
            return settings
        }

        private fun enabledFrom(environment: Map<String, String>): LokiSettings {
            val credentialKeys = listOf(LOKI_HOST, LOKI_USER, LOKI_PASSWORD)
            val missingKeys = credentialKeys.filter { environment[it].isNullOrBlank() }
            val settings = if (missingKeys.isEmpty()) {
                Enabled(
                    host = environment.getValue(LOKI_HOST).trimEnd('/'),
                    user = environment.getValue(LOKI_USER),
                    password = environment.getValue(LOKI_PASSWORD),
                )
            } else {
                Incomplete(missingKeys = missingKeys)
            }
            return settings
        }
    }
}


internal const val LOKI_ENABLED = "LOKI_ENABLED"
internal const val LOKI_HOST = "LOKI_HOST"
internal const val LOKI_USER = "LOKI_USER"
internal const val LOKI_PASSWORD = "LOKI_PASSWORD"
