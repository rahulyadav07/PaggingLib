package com.pagination.library.core.strategies

/**
 * Response models for different API types
 * Value Object Pattern implementation.
 */
data class ServerResponse<Value : Any>(
    val data: List<Value>,
    val currentPage: Int,
    val totalPages: Int,
    val hasNext: Boolean,
    val hasPrevious: Boolean
)

data class SocialMediaResponse<Value : Any>(
    val data: List<Value>,
    val nextCursor: Long?,
    val prevCursor: Long?,
    val hasNext: Boolean,
    val hasPrevious: Boolean
)

data class GoogleApiResponse<Value : Any>(
    val data: List<Value>,
    val nextPageToken: String?,
    val prevPageToken: String?,
    val totalItems: Long?
)
