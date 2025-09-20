package com.pagination.library.core.contracts

/**
 * Load state for pagination operations.
 * State Pattern implementation.
 */
sealed class LoadState {
    object Loading : LoadState()
    object NotLoading : LoadState()
    data class Error(val error: Throwable) : LoadState()
}
