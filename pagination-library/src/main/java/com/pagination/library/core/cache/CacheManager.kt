package com.pagination.library.core.cache

import com.pagination.library.core.contracts.CacheInfo

/**
 * CacheManager - Internal cache management for pagination
 * 
 * SOLID Principles Applied:
 * - Single Responsibility: Only responsible for cache management
 * - Open/Closed: Open for extension, closed for modification
 * - Dependency Inversion: Depends on abstractions, not concretions
 * 
 * Design Patterns Applied:
 * - Strategy Pattern: Different eviction strategies
 * - Singleton Pattern: Single cache instance per manager
 * - Observer Pattern: Notifies of cache events
 */
interface CacheManager<Key : Any, Value : Any> {
    
    /**
     * Gets a value from cache.
     */
    fun get(key: Key): Value?
    
    /**
     * Puts a value in cache.
     */
    fun put(key: Key, value: Value)
    
    /**
     * Clears all cached data.
     */
    fun clear()
    
    /**
     * Returns cache statistics.
     */
    fun getCacheInfo(): CacheInfo
    
    /**
     * Returns true if cache is enabled.
     */
    fun isEnabled(): Boolean
    
    /**
     * Returns current cache size.
     */
    fun size(): Int
    
    /**
     * Returns maximum cache size.
     */
    fun capacity(): Int
}
