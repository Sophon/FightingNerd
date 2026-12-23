package io.github.sophon.obs.model

import io.github.sophon.core.architecture.DataError
import io.github.sophon.core.architecture.Error

sealed interface ObservabilityError: Error {
    data class Unknown(val error: DataError): ObservabilityError
}
