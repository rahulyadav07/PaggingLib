package com.pagination.library.core.manager

import com.pagination.library.core.contracts.*
import com.pagination.library.core.cache.CacheManager
import com.pagination.library.core.cache.CacheManagerFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * PagingManager - Core manager for pagination operations
 * 
 * SOLID Principles Applied:
 * - Single Responsibility: Only responsible for managing pagination operations
 * - Open/Closed: Open for extension, closed for modification
 * - Liskov Substitution: Can be substituted with any PagingManager implementation
 * - Interface Segregation: Depends only on required interfaces
 * - Dependency Inversion: Depends on abstractions, not concretions
 * 
 * Design Patterns Applied:
 * - Manager Pattern: Manages pagination operations
 * - Strategy Pattern: Uses different pagination strategies
 * - Observer Pattern: Notifies of state changes
 * - Template Method Pattern: Defines pagination algorithm structure
 */
class PagingManager<Key : Any, Value : Any>(
    private val pagingSource: PagingSource<Key, Value>
) {
    
    private val cacheManager: CacheManager<Key, List<Value>> = CacheManagerFactory.createDefault()
    private var currentData: List<Value> = emptyList()
    private var currentLoadStates: LoadStates = LoadStates()
    private var currentKey: Key? = null
    private var hasMoreData: Boolean = true
    
    /**
     * Loads the initial page of data with automatic cache management.
     * Template Method Pattern implementation.
     */
    suspend fun loadInitial(): PagingData<Value> {
        currentLoadStates = LoadStates(refresh = LoadState.Loading)
        
        return try {
            val initialKey = pagingSource.getRefreshKey()
            
            // Check cache first
            val cachedData = cacheManager.get(initialKey)
            if (cachedData != null) {
                currentData = cachedData
                currentKey = getNextKey(initialKey)
                hasMoreData = true
                currentLoadStates = LoadStates(refresh = LoadState.NotLoading)
                return PagingData.fromWithCache(currentData, cacheManager.getCacheInfo())
            }
            
            // Load from source if not in cache
            val result = pagingSource.load(initialKey)
            
            when (result) {
                is LoadResult.Success -> {
                    currentData = result.data
                    currentKey = result.nextKey
                    hasMoreData = result.nextKey != null
                    currentLoadStates = LoadStates(refresh = LoadState.NotLoading)
                    
                    // Cache the result
                    cacheManager.put(initialKey, result.data)
                    
                    PagingData.fromWithCache(currentData, cacheManager.getCacheInfo())
                }
                is LoadResult.Error -> {
                    currentLoadStates = LoadStates(refresh = LoadState.Error(result.exception))
                    PagingData.empty()
                }
            }
        } catch (e: Exception) {
            currentLoadStates = LoadStates(refresh = LoadState.Error(e))
            PagingData.empty()
        }
    }
    
    /**
     * Loads the next page of data with automatic cache management.
     * Template Method Pattern implementation.
     */
    suspend fun loadNext(): PagingData<Value> {
        if (!hasMoreData || currentKey == null) {
            return PagingData.from(currentData)
        }
        
        currentLoadStates = currentLoadStates.copy(append = LoadState.Loading)
        
        return try {
            val key = currentKey!!
            
            // Check cache first
            val cachedData = cacheManager.get(key)
            if (cachedData != null) {
                currentData = currentData + cachedData
                currentKey = getNextKey(key)
                hasMoreData = true
                currentLoadStates = currentLoadStates.copy(append = LoadState.NotLoading)
                return PagingData.fromWithCache(currentData, cacheManager.getCacheInfo())
            }
            
            // Load from source if not in cache
            val result = pagingSource.load(key)
            
            when (result) {
                is LoadResult.Success -> {
                    currentData = currentData + result.data
                    currentKey = result.nextKey
                    hasMoreData = result.nextKey != null
                    currentLoadStates = currentLoadStates.copy(append = LoadState.NotLoading)
                    
                    // Cache the result
                    cacheManager.put(key, result.data)
                    
                    PagingData.fromWithCache(currentData, cacheManager.getCacheInfo())
                }
                is LoadResult.Error -> {
                    currentLoadStates = currentLoadStates.copy(append = LoadState.Error(result.exception))
                    PagingData.from(currentData)
                }
            }
        } catch (e: Exception) {
            currentLoadStates = currentLoadStates.copy(append = LoadState.Error(e))
            PagingData.from(currentData)
        }
    }
    
    /**
     * Refreshes the data by reloading from the beginning.
     * Template Method Pattern implementation.
     */
    suspend fun refresh(): PagingData<Value> {
        currentData = emptyList()
        currentKey = null
        hasMoreData = true
        
        // Clear cache to ensure fresh data
        cacheManager.clear()
        
        return loadInitial()
    }
    
    /**
     * Returns a Flow of PagingData for reactive updates.
     * Observer Pattern implementation.
     */
    fun getPagingDataFlow(): Flow<PagingData<Value>> = flow {
        emit(loadInitial())
    }
    
    /**
     * Returns the current load states.
     */
    fun getLoadStates(): LoadStates = currentLoadStates
    
    /**
     * Returns true if there's more data to load.
     */
    fun hasMoreData(): Boolean = hasMoreData
    
    /**
     * Returns the current data.
     */
    fun getCurrentData(): List<Value> = currentData
    
    /**
     * Returns cache statistics.
     */
    fun getCacheStats(): CacheInfo = cacheManager.getCacheInfo()
    
    /**
     * Clears the cache manually.
     */
    fun clearCache() = cacheManager.clear()
    
    /**
     * Returns true if cache is enabled.
     */
    fun isCacheEnabled(): Boolean = cacheManager.isEnabled()
    
    /**
     * Helper method to get next key based on pagination strategy.
     * Strategy Pattern implementation.
     */
    private fun getNextKey(key: Key): Key? {
        return when (pagingSource.getPaginationStrategy()) {
            PaginationStrategy.LIMIT_OFFSET -> {
                @Suppress("UNCHECKED_CAST")
                (key as? Int)?.let { it + 1 } as? Key
            }
            PaginationStrategy.PAGE_BASED -> {
                @Suppress("UNCHECKED_CAST")
                (key as? Int)?.let { it + 1 } as? Key
            }
            PaginationStrategy.KEYSET -> {
                // For keyset, next key is provided by the source
                null
            }
            PaginationStrategy.CURSOR_BASED -> {
                // For cursor-based, next key is provided by the source
                null
            }
        }
    }
}

/**
 * PagingManagerFactory - Factory for creating PagingManager instances
 * 
 * Design Patterns Applied:
 * - Factory Pattern: Creates PagingManager instances
 * - Builder Pattern: For complex manager construction
 */
object PagingManagerFactory {
    
    /**
     * Creates a PagingManager with the given PagingSource.
     * Factory Pattern implementation.
     */
    fun <Key : Any, Value : Any> create(
        pagingSource: PagingSource<Key, Value>
    ): PagingManager<Key, Value> {
        return PagingManager(pagingSource)
    }
    
    /**
     * Creates a PagingManager for Room database.
     * Factory Pattern implementation.
     */
    fun <Value : Any> createForRoom(
        loadFromRoom: suspend (offset: Int, limit: Int) -> List<Value>,
        getTotalCount: suspend () -> Int
    ): PagingManager<Int, Value> {
        val pagingSource = com.pagination.library.core.strategies.PaginationStrategyFactory
            .createLimitOffsetStrategy(loadFromRoom, getTotalCount)
        return PagingManager(pagingSource)
    }
    
    /**
     * Creates a PagingManager for server API.
     * Factory Pattern implementation.
     */
    fun <Value : Any> createForServer(
        loadFromServer: suspend (page: Int, size: Int) -> com.pagination.library.core.strategies.ServerResponse<Value>
    ): PagingManager<Int, Value> {
        val pagingSource = com.pagination.library.core.strategies.PaginationStrategyFactory
            .createPageBasedStrategy(loadFromServer)
        return PagingManager(pagingSource)
    }
    
    /**
     * Creates a PagingManager for social media API.
     * Factory Pattern implementation.
     */
    fun <Value : Any> createForSocialMedia(
        loadFromSocialMedia: suspend (cursor: Long?, limit: Int) -> com.pagination.library.core.strategies.SocialMediaResponse<Value>
    ): PagingManager<Long, Value> {
        val pagingSource = com.pagination.library.core.strategies.PaginationStrategyFactory
            .createKeysetStrategy(loadFromSocialMedia)
        return PagingManager(pagingSource)
    }
    
    /**
     * Creates a PagingManager for Google API.
     * Factory Pattern implementation.
     */
    fun <Value : Any> createForGoogleApi(
        loadFromGoogleApi: suspend (cursor: String?, limit: Int) -> com.pagination.library.core.strategies.GoogleApiResponse<Value>
    ): PagingManager<String, Value> {
        val pagingSource = com.pagination.library.core.strategies.PaginationStrategyFactory
            .createCursorBasedStrategy(loadFromGoogleApi)
        return PagingManager(pagingSource)
    }
}
