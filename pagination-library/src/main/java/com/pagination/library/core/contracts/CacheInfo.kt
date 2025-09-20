package com.pagination.library.core.contracts

/**
 * Cache information for monitoring and debugging.
 * Value Object Pattern implementation.
 */
data class CacheInfo(
    val hitRate: Double,
    val missRate: Double,
    val evictions: Long,
    val cacheSize: Int,
    val maxCacheSize: Int,
    val strategy: String
) {
    val utilization: Double
        get() = cacheSize.toDouble() / maxCacheSize
}
