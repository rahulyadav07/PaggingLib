package com.pagination.library.core.strategies

import com.pagination.library.core.contracts.PagingSource

/**
 * PaginationStrategyFactory - Factory for creating pagination strategies
 * 
 * SOLID Principles Applied:
 * - Single Responsibility: Only responsible for creating pagination strategies
 * - Open/Closed: Open for extension, closed for modification
 * - Dependency Inversion: Depends on abstractions, not concretions
 * 
 * Design Patterns Applied:
 * - Factory Pattern: Creates pagination strategies
 * - Strategy Pattern: Different pagination strategies
 * - Template Method Pattern: Defines strategy structure
 */
object PaginationStrategyFactory {
    
    /**
     * Creates a LIMIT-OFFSET pagination strategy for Room database.
     */
    fun <Value : Any> createLimitOffsetStrategy(
        loadFromRoom: suspend (offset: Int, limit: Int) -> List<Value>,
        getTotalCount: suspend () -> Int
    ): PagingSource<Int, Value> {
        return LimitOffsetPagingSource(loadFromRoom, getTotalCount)
    }
    
    /**
     * Creates a PAGE-BASED pagination strategy for server API.
     */
    fun <Value : Any> createPageBasedStrategy(
        loadFromServer: suspend (page: Int, size: Int) -> ServerResponse<Value>
    ): PagingSource<Int, Value> {
        return PageBasedPagingSource(loadFromServer)
    }
    
    /**
     * Creates a KEYSET pagination strategy for social media.
     */
    fun <Value : Any> createKeysetStrategy(
        loadFromSocialMedia: suspend (cursor: Long?, limit: Int) -> SocialMediaResponse<Value>
    ): PagingSource<Long, Value> {
        return KeysetPagingSource(loadFromSocialMedia)
    }
    
    /**
     * Creates a CURSOR-BASED pagination strategy for Google API.
     */
    fun <Value : Any> createCursorBasedStrategy(
        loadFromGoogleApi: suspend (cursor: String?, limit: Int) -> GoogleApiResponse<Value>
    ): PagingSource<String, Value> {
        return CursorBasedPagingSource(loadFromGoogleApi)
    }
}
