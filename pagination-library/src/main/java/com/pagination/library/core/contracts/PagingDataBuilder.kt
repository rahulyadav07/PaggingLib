package com.pagination.library.core.contracts

/**
 * Builder for creating PagingData with custom configurations.
 * Builder Pattern implementation.
 */
class PagingDataBuilder<Value : Any> {
    private var data: List<Value> = emptyList()
    private var loadStates: LoadStates = LoadStates()
    private var cacheInfo: CacheInfo? = null
    
    fun data(data: List<Value>): PagingDataBuilder<Value> {
        this.data = data
        return this
    }
    
    fun loadStates(loadStates: LoadStates): PagingDataBuilder<Value> {
        this.loadStates = loadStates
        return this
    }
    
    fun cacheInfo(cacheInfo: CacheInfo): PagingDataBuilder<Value> {
        this.cacheInfo = cacheInfo
        return this
    }
    
    fun build(): PagingData<Value> {
        return PagingData(data, loadStates, cacheInfo)
    }
}

/**
 * Extension function to create PagingData with builder pattern.
 * Builder Pattern implementation.
 */
fun <Value : Any> pagingData(builder: PagingDataBuilder<Value>.() -> Unit): PagingData<Value> {
    return PagingDataBuilder<Value>().apply(builder).build()
}
