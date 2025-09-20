package com.pagination.library.core.contracts

/**
 * Container for different load states in pagination.
 * Composite Pattern implementation.
 */
data class LoadStates(
    val refresh: LoadState = LoadState.NotLoading,
    val prepend: LoadState = LoadState.NotLoading,
    val append: LoadState = LoadState.NotLoading
) {
    /**
     * Returns true if any of the load states is in loading state.
     */
    fun isLoading(): Boolean = refresh is LoadState.Loading || 
                                prepend is LoadState.Loading || 
                                append is LoadState.Loading
    
    /**
     * Returns true if any of the load states is in error state.
     */
    fun hasError(): Boolean = refresh is LoadState.Error || 
                              prepend is LoadState.Error || 
                              append is LoadState.Error
}
