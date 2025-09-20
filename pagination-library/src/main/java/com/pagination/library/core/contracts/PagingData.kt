package com.pagination.library.core.contracts

/**
 * PagingData - Immutable container for paginated data
 * 
 * SOLID Principles Applied:
 * - Single Responsibility: Only responsible for holding paginated data
 * - Open/Closed: Open for extension, closed for modification
 * - Liskov Substitution: Can be substituted with any PagingData implementation
 * 
 * Design Patterns Applied:
 * - Value Object Pattern: Immutable data container
 * - Builder Pattern: For complex object construction
 * - Factory Pattern: For creating instances
 */
class PagingData<Value : Any> private constructor(
    private val data: List<Value>,
    private val loadStates: LoadStates = LoadStates(),
    private val cacheInfo: CacheInfo? = null
) {
    
    /**
     * Returns the current data as a list.
     */
    fun getData(): List<Value> = data
    
    /**
     * Returns the current load states.
     */
    fun getLoadStates(): LoadStates = loadStates
    
    /**
     * Returns cache information if available.
     */
    fun getCacheInfo(): CacheInfo? = cacheInfo
    
    /**
     * Returns true if the data is empty.
     */
    fun isEmpty(): Boolean = data.isEmpty()
    
    /**
     * Returns the size of the current data.
     */
    fun size(): Int = data.size
    
    /**
     * Returns the item at the given index.
     */
    fun get(index: Int): Value = data[index]
    
    companion object {
        /**
         * Creates a PagingData from a list of items.
         * Factory Pattern implementation.
         */
        fun <Value : Any> from(data: List<Value>): PagingData<Value> {
            return PagingData(data)
        }
        
        /**
         * Creates an empty PagingData.
         * Factory Pattern implementation.
         */
        fun <Value : Any> empty(): PagingData<Value> {
            return PagingData(emptyList())
        }
        
        /**
         * Creates a PagingData with cache information.
         * Factory Pattern implementation.
         */
        fun <Value : Any> fromWithCache(
            data: List<Value>, 
            cacheInfo: CacheInfo
        ): PagingData<Value> {
            return PagingData(data, cacheInfo = cacheInfo)
        }
    }
}
