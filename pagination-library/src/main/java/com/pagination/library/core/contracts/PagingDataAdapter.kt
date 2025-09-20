package com.pagination.library.core.contracts

import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

/**
 * PagingDataAdapter - RecyclerView adapter for displaying paginated data
 * 
 * SOLID Principles Applied:
 * - Single Responsibility: Only responsible for adapting paginated data to RecyclerView
 * - Open/Closed: Open for extension, closed for modification
 * - Liskov Substitution: Can be substituted with any PagingDataAdapter implementation
 * 
 * Design Patterns Applied:
 * - Adapter Pattern: Adapts PagingData to RecyclerView
 * - Template Method Pattern: Defines the adapter structure
 * - Observer Pattern: Notifies of data changes
 */
abstract class PagingDataAdapter<Value : Any, VH : RecyclerView.ViewHolder>(
    diffCallback: DiffUtil.ItemCallback<Value>
) : ListAdapter<Value, VH>(diffCallback) {
    
    private var currentPagingData: PagingData<Value>? = null
    private var loadStates: LoadStates = LoadStates()
    private var cacheInfo: CacheInfo? = null
    
    /**
     * Submits new paginated data to the adapter.
     * Observer Pattern implementation.
     */
    fun submitData(pagingData: PagingData<Value>) {
        currentPagingData = pagingData
        loadStates = pagingData.getLoadStates()
        cacheInfo = pagingData.getCacheInfo()
        submitList(pagingData.getData())
    }
    
    /**
     * Returns the current load states.
     */
    fun getLoadStates(): LoadStates = loadStates
    
    /**
     * Returns true if the adapter is currently loading.
     */
    fun isLoading(): Boolean = loadStates.isLoading()
    
    /**
     * Returns true if the adapter has an error state.
     */
    fun hasError(): Boolean = loadStates.hasError()
    
    /**
     * Returns the current paging data.
     */
    fun getCurrentPagingData(): PagingData<Value>? = currentPagingData
    
    /**
     * Returns cache information if available.
     */
    fun getCacheInfo(): CacheInfo? = cacheInfo
    
    /**
     * Returns cache hit rate if available.
     */
    fun getCacheHitRate(): Double? = cacheInfo?.hitRate
    
    /**
     * Returns cache utilization if available.
     */
    fun getCacheUtilization(): Double? = cacheInfo?.utilization
}
