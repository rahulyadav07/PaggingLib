package com.pagination.library.core.strategies

import com.pagination.library.core.contracts.LoadResult
import com.pagination.library.core.contracts.PaginationStrategy
import com.pagination.library.core.contracts.PagingSource

/**
 * KEYSET Pagination Strategy
 * 
 * Design Patterns Applied:
 * - Strategy Pattern: Implements KEYSET pagination
 * - Template Method Pattern: Defines pagination algorithm
 */
class KeysetPagingSource<Value : Any>(
    private val loadFromSocialMedia: suspend (cursor: Long?, limit: Int) -> SocialMediaResponse<Value>
) : PagingSource<Long, Value> {
    
    private val pageSize = 25 // Hardcoded optimal page size
    
    override suspend fun load(key: Long?): LoadResult<Long, Value> {
        return try {
            val response = loadFromSocialMedia(key, pageSize)
            
            LoadResult.Success(
                data = response.data,
                prevKey = response.prevCursor,
                nextKey = if (response.hasNext) response.nextCursor else null
            )
            
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
    
    override fun getRefreshKey(): Long? = null
    
    override fun invalidate() {
        // Cache invalidation is handled automatically by the library
    }
    
    override fun getPaginationStrategy(): PaginationStrategy = PaginationStrategy.KEYSET
}
