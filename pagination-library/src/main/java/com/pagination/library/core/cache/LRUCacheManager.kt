package com.pagination.library.core.cache

import com.pagination.library.core.contracts.CacheInfo
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

/**
 * LRU Cache Manager implementation
 * 
 * Design Patterns Applied:
 * - Strategy Pattern: LRU eviction strategy
 * - Template Method Pattern: Defines cache algorithm structure
 */
class LRUCacheManager<Key : Any, Value : Any> : CacheManager<Key, Value> {
    
    private val cache = ConcurrentHashMap<Key, CacheEntry<Value>>()
    private val accessOrder = mutableListOf<Key>()
    private val hits = AtomicLong(0)
    private val misses = AtomicLong(0)
    private val evictions = AtomicLong(0)
    
    // Hardcoded optimal configuration
    private val maxSize = 20 // Cache up to 20 pages
    private val ttlMillis = 300_000L // 5 minutes TTL
    
    override fun get(key: Key): Value? {
        val entry = cache[key]
        
        if (entry != null && !entry.isExpired()) {
            // Update access order for LRU
            synchronized(accessOrder) {
                accessOrder.remove(key)
                accessOrder.add(key)
            }
            hits.incrementAndGet()
            return entry.value
        }
        
        // Remove expired entry
        if (entry != null) {
            cache.remove(key)
            synchronized(accessOrder) {
                accessOrder.remove(key)
            }
        }
        
        misses.incrementAndGet()
        return null
    }
    
    override fun put(key: Key, value: Value) {
        val entry = CacheEntry(value, System.currentTimeMillis())
        
        // Remove existing entry if present
        val existingEntry = cache.put(key, entry)
        if (existingEntry == null) {
            synchronized(accessOrder) {
                accessOrder.add(key)
            }
        }
        
        // Evict if necessary
        evictIfNeeded()
    }
    
    override fun clear() {
        cache.clear()
        synchronized(accessOrder) {
            accessOrder.clear()
        }
        hits.set(0)
        misses.set(0)
        evictions.set(0)
    }
    
    override fun getCacheInfo(): CacheInfo {
        val totalRequests = hits.get() + misses.get()
        val hitRate = if (totalRequests > 0) hits.get().toDouble() / totalRequests else 0.0
        val missRate = 1.0 - hitRate
        
        return CacheInfo(
            hitRate = hitRate,
            missRate = missRate,
            evictions = evictions.get(),
            cacheSize = cache.size,
            maxCacheSize = maxSize,
            strategy = "LRU"
        )
    }
    
    override fun isEnabled(): Boolean = true
    
    override fun size(): Int = cache.size
    
    override fun capacity(): Int = maxSize
    
    /**
     * Evicts least recently used items if cache is full.
     */
    private fun evictIfNeeded() {
        if (cache.size > maxSize) {
            synchronized(accessOrder) {
                while (cache.size > maxSize && accessOrder.isNotEmpty()) {
                    val oldestKey = accessOrder.removeAt(0)
                    cache.remove(oldestKey)
                    evictions.incrementAndGet()
                }
            }
        }
    }
    
    /**
     * Cache entry with TTL support.
     */
    private data class CacheEntry<Value>(
        val value: Value,
        val timestamp: Long
    ) {
        fun isExpired(): Boolean {
            return System.currentTimeMillis() - timestamp > ttlMillis
        }
    }
}
