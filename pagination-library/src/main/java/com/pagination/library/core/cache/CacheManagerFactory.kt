package com.pagination.library.core.cache

/**
 * Cache Manager Factory
 * Factory Pattern implementation.
 */
object CacheManagerFactory {
    
    /**
     * Creates a cache manager with the specified strategy.
     */
    fun <Key : Any, Value : Any> create(
        strategy: EvictionStrategy = EvictionStrategy.LRU
    ): CacheManager<Key, Value> {
        return when (strategy) {
            EvictionStrategy.LRU -> LRUCacheManager()
            EvictionStrategy.LFU,
            EvictionStrategy.FIFO,
            EvictionStrategy.TTL -> AdvancedCacheManager(strategy)
        }
    }
    
    /**
     * Creates a default LRU cache manager.
     */
    fun <Key : Any, Value : Any> createDefault(): CacheManager<Key, Value> {
        return LRUCacheManager()
    }
}
