package com.aaralink.common.ui

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

/**
 * Represents a UI-level action that can be triggered from shared components.
 */
sealed class UiAction(open val id: String) {
    data class Navigation(override val id: String, val destination: String) : UiAction(id)
    data class ExternalLink(override val id: String, val url: String) : UiAction(id)
    data class Custom(override val id: String, val metadata: Map<String, String> = emptyMap()) : UiAction(id)
}

/**
 * Provides a base contract for cross-platform view models that rely on coroutines.
 */
abstract class CommonViewModel {
    protected val viewModelScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    open fun onCleared() {
        viewModelScope.cancel()
    }
}
