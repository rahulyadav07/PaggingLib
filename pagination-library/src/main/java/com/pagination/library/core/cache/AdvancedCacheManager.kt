package com.pagination.library.core.cache

import com.pagination.library.core.contracts.CacheInfo
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

/**
 * Advanced Cache Manager with multiple eviction strategies
 * 
 * Design Patterns Applied:
 * - Strategy Pattern: Different eviction strategies
 * - Factory Pattern: Creates cache managers
 * - Decorator Pattern: Adds functionality to base cache
 */
class AdvancedCacheManager<Key : Any, Value : Any>(
    private val strategy: EvictionStrategy = EvictionStrategy.LRU
) : CacheManager<Key, Value> {
    
    private val cache = ConcurrentHashMap<Key, AdvancedCacheEntry<Value>>()
    private val accessOrder = mutableListOf<Key>()
    private val frequency = ConcurrentHashMap<Key, AtomicLong>()
    private val hits = AtomicLong(0)
    private val misses = AtomicLong(0)
    private val evictions = AtomicLong(0)
    
    // Hardcoded optimal configuration
    private val maxSize = 25 // Cache up to 25 pages
    private val ttlMillis = 300_000L // 5 minutes TTL
    
    override fun get(key: Key): Value? {
        val entry = cache[key]
        
        if (entry != null && !entry.isExpired()) {
            // Update access order and frequency
            updateAccess(key)
            hits.incrementAndGet()
            return entry.value
        }
        
        // Remove expired entry
        if (entry != null) {
            cache.remove(key)
            frequency.remove(key)
            synchronized(accessOrder) {
                accessOrder.remove(key)
            }
        }
        
        misses.incrementAndGet()
        return null
    }
    
    override fun put(key: Key, value: Value) {
        val entry = AdvancedCacheEntry(value, System.currentTimeMillis())
        
        // Remove existing entry if present
        val existingEntry = cache.put(key, entry)
        if (existingEntry == null) {
            synchronized(accessOrder) {
                accessOrder.add(key)
            }
            frequency[key] = AtomicLong(1)
        } else {
            frequency[key]?.incrementAndGet()
        }
        
        // Evict if necessary
        evictIfNeeded()
    }
    
    override fun clear() {
        cache.clear()
        frequency.clear()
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
            strategy = strategy.name
        )
    }
    
    override fun isEnabled(): Boolean = true
    
    override fun size(): Int = cache.size
    
    override fun capacity(): Int = maxSize
    
    /**
     * Updates access order and frequency.
     */
    private fun updateAccess(key: Key) {
        synchronized(accessOrder) {
            accessOrder.remove(key)
            accessOrder.add(key)
        }
        frequency[key]?.incrementAndGet()
    }
    
    /**
     * Evicts items based on the selected strategy.
     */
    private fun evictIfNeeded() {
        if (cache.size > maxSize) {
            synchronized(accessOrder) {
                while (cache.size > maxSize && accessOrder.isNotEmpty()) {
                    val keyToEvict = when (strategy) {
                        EvictionStrategy.LRU -> accessOrder.removeAt(0)
                        EvictionStrategy.LFU -> findLeastFrequentKey()
                        EvictionStrategy.FIFO -> accessOrder.removeAt(0)
                        EvictionStrategy.TTL -> findOldestKey()
                    }
                    
                    if (keyToEvict != null) {
                        cache.remove(keyToEvict)
                        frequency.remove(keyToEvict)
                        accessOrder.remove(keyToEvict)
                        evictions.incrementAndGet()
                    }
                }
            }
        }
    }
    
    /**
     * Finds the least frequently used key.
     */
    private fun findLeastFrequentKey(): Key? {
        return frequency.minByOrNull { it.value.get() }?.key
    }
    
    /**
     * Finds the oldest key by timestamp.
     */
    private fun findOldestKey(): Key? {
        return cache.minByOrNull { it.value.timestamp }?.key
    }
    
    /**
     * Advanced cache entry with TTL and access tracking.
     */
    private data class AdvancedCacheEntry<Value>(
        val value: Value,
        val timestamp: Long
    ) {
        fun isExpired(): Boolean {
            return System.currentTimeMillis() - timestamp > ttlMillis
        }
    }
}
