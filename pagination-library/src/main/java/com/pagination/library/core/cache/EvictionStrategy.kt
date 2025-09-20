package com.pagination.library.core.cache

/**
 * Eviction strategies for cache management.
 * Strategy Pattern implementation.
 */
enum class EvictionStrategy {
    LRU,  // Least Recently Used
    LFU,  // Least Frequently Used
    FIFO, // First In, First Out
    TTL   // Time To Live
}
