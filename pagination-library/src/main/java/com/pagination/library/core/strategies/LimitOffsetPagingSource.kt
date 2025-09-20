package com.pagination.library.core.strategies

import com.pagination.library.core.contracts.LoadResult
import com.pagination.library.core.contracts.PaginationStrategy
import com.pagination.library.core.contracts.PagingSource

/**
 * LIMIT-OFFSET Pagination Strategy
 * 
 * Design Patterns Applied:
 * - Strategy Pattern: Implements LIMIT-OFFSET pagination
 * - Template Method Pattern: Defines pagination algorithm
 */
class LimitOffsetPagingSource<Value : Any>(
    private val loadFromRoom: suspend (offset: Int, limit: Int) -> List<Value>,
    private val getTotalCount: suspend () -> Int
) : PagingSource<Int, Value> {
    
    private val pageSize = 20 // Hardcoded optimal page size
    
    override suspend fun load(key: Int): LoadResult<Int, Value> {
        return try {
            val offset = key * pageSize
            val totalCount = getTotalCount()
            
            if (offset >= totalCount) {
                return LoadResult.Success(
                    data = emptyList(),
                    prevKey = if (key > 0) key - 1 else null,
                    nextKey = null
                )
            }
            
            val data = loadFromRoom(offset, pageSize)
            val hasMore = offset + pageSize < totalCount
            
            LoadResult.Success(
                data = data,
                prevKey = if (key > 0) key - 1 else null,
                nextKey = if (hasMore) key + 1 else null
            )
            
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
    
    override fun getRefreshKey(): Int? = null
    
    override fun invalidate() {
        // Cache invalidation is handled automatically by the library
    }
    
    override fun getPaginationStrategy(): PaginationStrategy = PaginationStrategy.LIMIT_OFFSET
}
