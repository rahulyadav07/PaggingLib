package com.pagination.library.core.contracts

/**
 * PagingSource - Core contract for pagination data sources
 * 
 * SOLID Principles Applied:
 * - Single Responsibility: Only responsible for loading paginated data
 * - Open/Closed: Open for extension, closed for modification
 * - Dependency Inversion: Depends on abstractions, not concretions
 * 
 * Design Patterns Applied:
 * - Strategy Pattern: Different pagination strategies implement this interface
 * - Template Method Pattern: Defines the algorithm structure
 */
interface PagingSource<Key : Any, Value : Any> {
    
    /**
     * Loads data for the given key.
     * @param key The key for the page to load
     * @return LoadResult containing the data or error
     */
    suspend fun load(key: Key): LoadResult<Key, Value>
    
    /**
     * Returns the refresh key for the first page.
     * Usually null for the first page.
     */
    fun getRefreshKey(): Key?
    
    /**
     * Called when the data is invalidated and needs to be refreshed.
     */
    fun invalidate()
    
    /**
     * Returns the pagination strategy used by this source.
     */
    fun getPaginationStrategy(): PaginationStrategy
}
