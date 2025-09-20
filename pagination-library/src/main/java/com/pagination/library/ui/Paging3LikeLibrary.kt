package com.pagination.library.ui

import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.pagination.library.core.contracts.PagingDataAdapter
import com.pagination.library.core.manager.PagingManager
import com.pagination.library.core.manager.PagingManagerFactory
import com.pagination.library.core.strategies.*
import kotlinx.coroutines.launch

/**
 * Paging3LikeLibrary - Main entry point for pagination
 * 
 * SOLID Principles Applied:
 * - Single Responsibility: Only responsible for providing pagination API
 * - Open/Closed: Open for extension, closed for modification
 * - Interface Segregation: Provides focused interfaces
 * - Dependency Inversion: Depends on abstractions, not concretions
 * 
 * Design Patterns Applied:
 * - Facade Pattern: Provides simple interface to complex subsystem
 * - Factory Pattern: Creates pagination managers
 * - Builder Pattern: For complex pagination setup
 * - Observer Pattern: Handles lifecycle events
 */
object Paging3LikeLibrary {
    
    /**
     * Sets up pagination for Room database.
     * Facade Pattern implementation.
     */
    fun <Value : Any> setupForRoom(
        recyclerView: RecyclerView,
        adapter: PagingDataAdapter<Value, *>,
        lifecycleOwner: LifecycleOwner,
        loadFromRoom: suspend (offset: Int, limit: Int) -> List<Value>,
        getTotalCount: suspend () -> Int
    ): PagingManager<Int, Value> {
        
        // Set up RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(lifecycleOwner as android.content.Context)
        recyclerView.adapter = adapter
        
        // Create PagingManager for Room database
        val pagingManager = PagingManagerFactory.createForRoom(loadFromRoom, getTotalCount)
        
        // Set up automatic pagination
        setupAutoPagination(recyclerView, adapter, pagingManager, lifecycleOwner)
        
        return pagingManager
    }
    
    /**
     * Sets up pagination for server API.
     * Facade Pattern implementation.
     */
    fun <Value : Any> setupForServer(
        recyclerView: RecyclerView,
        adapter: PagingDataAdapter<Value, *>,
        lifecycleOwner: LifecycleOwner,
        loadFromServer: suspend (page: Int, size: Int) -> ServerResponse<Value>
    ): PagingManager<Int, Value> {
        
        // Set up RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(lifecycleOwner as android.content.Context)
        recyclerView.adapter = adapter
        
        // Create PagingManager for server API
        val pagingManager = PagingManagerFactory.createForServer(loadFromServer)
        
        // Set up automatic pagination
        setupAutoPagination(recyclerView, adapter, pagingManager, lifecycleOwner)
        
        return pagingManager
    }
    
    /**
     * Sets up pagination for social media API.
     * Facade Pattern implementation.
     */
    fun <Value : Any> setupForSocialMedia(
        recyclerView: RecyclerView,
        adapter: PagingDataAdapter<Value, *>,
        lifecycleOwner: LifecycleOwner,
        loadFromSocialMedia: suspend (cursor: Long?, limit: Int) -> SocialMediaResponse<Value>
    ): PagingManager<Long, Value> {
        
        // Set up RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(lifecycleOwner as android.content.Context)
        recyclerView.adapter = adapter
        
        // Create PagingManager for social media API
        val pagingManager = PagingManagerFactory.createForSocialMedia(loadFromSocialMedia)
        
        // Set up automatic pagination
        setupAutoPagination(recyclerView, adapter, pagingManager, lifecycleOwner)
        
        return pagingManager
    }
    
    /**
     * Sets up pagination for Google API.
     * Facade Pattern implementation.
     */
    fun <Value : Any> setupForGoogleApi(
        recyclerView: RecyclerView,
        adapter: PagingDataAdapter<Value, *>,
        lifecycleOwner: LifecycleOwner,
        loadFromGoogleApi: suspend (cursor: String?, limit: Int) -> GoogleApiResponse<Value>
    ): PagingManager<String, Value> {
        
        // Set up RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(lifecycleOwner as android.content.Context)
        recyclerView.adapter = adapter
        
        // Create PagingManager for Google API
        val pagingManager = PagingManagerFactory.createForGoogleApi(loadFromGoogleApi)
        
        // Set up automatic pagination
        setupAutoPagination(recyclerView, adapter, pagingManager, lifecycleOwner)
        
        return pagingManager
    }
    
    /**
     * Sets up automatic pagination with scroll detection.
     * Observer Pattern implementation.
     */
    private fun <Key : Any, Value : Any> setupAutoPagination(
        recyclerView: RecyclerView,
        adapter: PagingDataAdapter<Value, *>,
        pagingManager: PagingManager<Key, Value>,
        lifecycleOwner: LifecycleOwner
    ) {
        
        // Set up scroll listener for automatic loading
        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                
                val layoutManager = recyclerView.layoutManager as? LinearLayoutManager
                if (layoutManager != null && !pagingManager.getLoadStates().isLoading() && pagingManager.hasMoreData()) {
                    val visibleItemCount = layoutManager.childCount
                    val totalItemCount = layoutManager.itemCount
                    val firstVisibleItem = layoutManager.findFirstVisibleItemPosition()
                    
                    // Load more when 5 items from end (hardcoded optimal value)
                    if (totalItemCount - (firstVisibleItem + visibleItemCount) <= 5) {
                        loadMoreData(pagingManager, adapter, lifecycleOwner)
                    }
                }
            }
        })
        
        // Load initial data
        loadInitialData(pagingManager, adapter, lifecycleOwner)
    }
    
    /**
     * Loads initial data automatically.
     * Observer Pattern implementation.
     */
    private fun <Key : Any, Value : Any> loadInitialData(
        pagingManager: PagingManager<Key, Value>,
        adapter: PagingDataAdapter<Value, *>,
        lifecycleOwner: LifecycleOwner
    ) {
        lifecycleOwner.lifecycleScope.launch {
            try {
                val pagingData = pagingManager.loadInitial()
                adapter.submitData(pagingData)
            } catch (e: Exception) {
                // Error handling is done internally by the library
                e.printStackTrace()
            }
        }
    }
    
    /**
     * Loads more data automatically when scrolling.
     * Observer Pattern implementation.
     */
    private fun <Key : Any, Value : Any> loadMoreData(
        pagingManager: PagingManager<Key, Value>,
        adapter: PagingDataAdapter<Value, *>,
        lifecycleOwner: LifecycleOwner
    ) {
        lifecycleOwner.lifecycleScope.launch {
            try {
                val pagingData = pagingManager.loadNext()
                adapter.submitData(pagingData)
            } catch (e: Exception) {
                // Error handling is done internally by the library
                e.printStackTrace()
            }
        }
    }
}

/**
 * Extension functions for easier usage.
 * Extension Function Pattern implementation.
 */

/**
 * Extension function for Room database pagination.
 */
fun <Value : Any> RecyclerView.setupPaginationForRoom(
    adapter: PagingDataAdapter<Value, *>,
    lifecycleOwner: LifecycleOwner,
    loadFromRoom: suspend (offset: Int, limit: Int) -> List<Value>,
    getTotalCount: suspend () -> Int
): PagingManager<Int, Value> {
    return Paging3LikeLibrary.setupForRoom(this, adapter, lifecycleOwner, loadFromRoom, getTotalCount)
}

/**
 * Extension function for server API pagination.
 */
fun <Value : Any> RecyclerView.setupPaginationForServer(
    adapter: PagingDataAdapter<Value, *>,
    lifecycleOwner: LifecycleOwner,
    loadFromServer: suspend (page: Int, size: Int) -> ServerResponse<Value>
): PagingManager<Int, Value> {
    return Paging3LikeLibrary.setupForServer(this, adapter, lifecycleOwner, loadFromServer)
}

/**
 * Extension function for social media API pagination.
 */
fun <Value : Any> RecyclerView.setupPaginationForSocialMedia(
    adapter: PagingDataAdapter<Value, *>,
    lifecycleOwner: LifecycleOwner,
    loadFromSocialMedia: suspend (cursor: Long?, limit: Int) -> SocialMediaResponse<Value>
): PagingManager<Long, Value> {
    return Paging3LikeLibrary.setupForSocialMedia(this, adapter, lifecycleOwner, loadFromSocialMedia)
}

/**
 * Extension function for Google API pagination.
 */
fun <Value : Any> RecyclerView.setupPaginationForGoogleApi(
    adapter: PagingDataAdapter<Value, *>,
    lifecycleOwner: LifecycleOwner,
    loadFromGoogleApi: suspend (cursor: String?, limit: Int) -> GoogleApiResponse<Value>
): PagingManager<String, Value> {
    return Paging3LikeLibrary.setupForGoogleApi(this, adapter, lifecycleOwner, loadFromGoogleApi)
}
