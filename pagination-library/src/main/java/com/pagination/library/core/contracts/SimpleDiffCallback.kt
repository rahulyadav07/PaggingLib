package com.pagination.library.core.contracts

import androidx.recyclerview.widget.DiffUtil

/**
 * Simple diff callback for basic data types.
 * Strategy Pattern implementation.
 */
class SimpleDiffCallback<Value : Any>(
    private val areItemsTheSame: (Value, Value) -> Boolean = { old, new -> old == new },
    private val areContentsTheSame: (Value, Value) -> Boolean = { old, new -> old == new }
) : DiffUtil.ItemCallback<Value>() {
    
    override fun areItemsTheSame(oldItem: Value, newItem: Value): Boolean {
        return areItemsTheSame(oldItem, newItem)
    }
    
    override fun areContentsTheSame(oldItem: Value, newItem: Value): Boolean {
        return areContentsTheSame(oldItem, newItem)
    }
}
