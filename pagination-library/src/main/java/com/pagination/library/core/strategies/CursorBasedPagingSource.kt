package com.pagination.library.core.strategies

import com.pagination.library.core.contracts.LoadResult
import com.pagination.library.core.contracts.PaginationStrategy
import com.pagination.library.core.contracts.PagingSource

/**
 * CURSOR-BASED Pagination Strategy
 * 
 * Design Patterns Applied:
 * - Strategy Pattern: Implements CURSOR-BASED pagination
 * - Template Method Pattern: Defines pagination algorithm
 */
class CursorBasedPagingSource<Value : Any>(
    private val loadFromGoogleApi: suspend (cursor: String?, limit: Int) -> GoogleApiResponse<Value>
) : PagingSource<String, Value> {
    
    private val pageSize = 30 // Hardcoded optimal page size
    
    override suspend fun load(key: String?): LoadResult<String, Value> {
        return try {
            val response = loadFromGoogleApi(key, pageSize)
            
            LoadResult.Success(
                data = response.data,
                prevKey = response.prevPageToken,
                nextKey = if (response.nextPageToken != null) response.nextPageToken else null
            )
            
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
    
    override fun getRefreshKey(): String? = null
    
    override fun invalidate() {
        // Cache invalidation is handled automatically by the library
    }
    
    override fun getPaginationStrategy(): PaginationStrategy = PaginationStrategy.CURSOR_BASED
}
