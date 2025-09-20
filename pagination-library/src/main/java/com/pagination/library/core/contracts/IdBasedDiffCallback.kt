package com.pagination.library.core.contracts

import androidx.recyclerview.widget.DiffUtil

/**
 * Diff callback for objects with ID field.
 * Strategy Pattern implementation.
 */
class IdBasedDiffCallback<Value : Any>(
    private val getId: (Value) -> Any
) : DiffUtil.ItemCallback<Value>() {
    
    override fun areItemsTheSame(oldItem: Value, newItem: Value): Boolean {
        return getId(oldItem) == getId(newItem)
    }
    
    override fun areContentsTheSame(oldItem: Value, newItem: Value): Boolean {
        return oldItem == newItem
    }
}
