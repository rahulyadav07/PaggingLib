package com.example.pagginglib

import com.example.pagginglib.data.User
import com.example.pagginglib.data.UserPagingSource
import com.example.pagginglib.paging.AutoPagination
import com.example.pagginglib.paging.PagingConfig
import com.example.pagginglib.paging.SimplePagination
import com.example.pagginglib.ui.UserAdapter
import org.junit.Test
import org.junit.Assert.*

/**
 * Simple test to verify pagination library compiles and works correctly.
 */
class PaginationTest {
    
    @Test
    fun testPaginationCreation() {
        // Test that we can create pagination components
        val pagingSource = UserPagingSource()
        val config = PagingConfig(pageSize = 20)
        val pagination = SimplePagination.create(pagingSource, config)
        
        assertNotNull("Pagination should be created", pagination)
        assertTrue("Should have more data initially", pagination.hasMoreData())
    }
    
    @Test
    fun testPagingConfig() {
        val config = PagingConfig(
            pageSize = 20,
            prefetchDistance = 5,
            enablePlaceholders = false
        )
        
        assertEquals("Page size should be 20", 20, config.pageSize)
        assertEquals("Prefetch distance should be 5", 5, config.prefetchDistance)
        assertFalse("Placeholders should be disabled", config.enablePlaceholders)
    }
    
    @Test
    fun testUserPagingSource() {
        val pagingSource = UserPagingSource()
        assertNotNull("PagingSource should be created", pagingSource)
    }
}
