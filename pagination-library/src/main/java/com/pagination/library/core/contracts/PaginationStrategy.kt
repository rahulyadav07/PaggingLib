package com.pagination.library.core.contracts

/**
 * PaginationStrategy - Enumeration of supported pagination strategies
 * 
 * Design Patterns Applied:
 * - Strategy Pattern: Different pagination strategies
 * - Enum Pattern: Type-safe strategy selection
 */
enum class PaginationStrategy {
    LIMIT_OFFSET,
    PAGE_BASED,
    KEYSET,
    CURSOR_BASED
}
