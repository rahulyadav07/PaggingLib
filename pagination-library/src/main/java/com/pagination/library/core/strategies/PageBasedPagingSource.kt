package com.pagination.library.core.strategies

import com.pagination.library.core.contracts.LoadResult
import com.pagination.library.core.contracts.PaginationStrategy
import com.pagination.library.core.contracts.PagingSource

/**
 * PAGE-BASED Pagination Strategy
 * 
 * Design Patterns Applied:
 * - Strategy Pattern: Implements PAGE-BASED pagination
 * - Template Method Pattern: Defines pagination algorithm
 */
class PageBasedPagingSource<Value : Any>(
    private val loadFromServer: suspend (page: Int, size: Int) -> ServerResponse<Value>
) : PagingSource<Int, Value> {
    
    private val pageSize = 20 // Hardcoded optimal page size
    
    override suspend fun load(key: Int): LoadResult<Int, Value> {
        return try {
            val page = key + 1 // Convert 0-based key to 1-based page
            
            val response = loadFromServer(page, pageSize)
            
            LoadResult.Success(
                data = response.data,
                prevKey = if (key > 0) key - 1 else null,
                nextKey = if (response.hasNext) key + 1 else null
            )
            
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
    
    override fun getRefreshKey(): Int? = null
    
    override fun invalidate() {
        // Cache invalidation is handled automatically by the library
    }
    
    override fun getPaginationStrategy(): PaginationStrategy = PaginationStrategy.PAGE_BASED
}
