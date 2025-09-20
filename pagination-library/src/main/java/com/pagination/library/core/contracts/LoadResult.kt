package com.pagination.library.core.contracts

/**
 * LoadResult - Result of a load operation from PagingSource
 * 
 * Design Patterns Applied:
 * - Result Pattern: Encapsulates success/failure states
 * - Sealed Class Pattern: Type-safe result handling
 */
sealed class LoadResult<Key : Any, Value : Any> {
    
    /**
     * Successful load result with data.
     */
    data class Success<Key : Any, Value : Any>(
        val data: List<Value>,
        val prevKey: Key? = null,
        val nextKey: Key? = null
    ) : LoadResult<Key, Value>()
    
    /**
     * Error result when loading fails.
     */
    data class Error<Key : Any, Value : Any>(
        val exception: Throwable
    ) : LoadResult<Key, Value>()
}
