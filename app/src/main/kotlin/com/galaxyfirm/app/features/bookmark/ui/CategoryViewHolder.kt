package com.galaxyfirm.app.features.bookmark.ui

import androidx.recyclerview.widget.RecyclerView
import com.galaxyfirm.app.data.model.local.CategoryEntity
import com.galaxyfirm.app.databinding.RowCategoryItemsBinding

class CategoryViewHolder(
    private val binding: RowCategoryItemsBinding,
    private val onLayoutClicked: (id: Long, name: String, position: Int) -> Unit,
    private val onDeleteClicked: (String) -> Unit
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(item: CategoryEntity) {
        binding.categoryLayout.setOnClickListener {
            onLayoutClicked(
                item.id!!, item.name, absoluteAdapterPosition
            )
        }

        binding.delete.setOnClickListener {
            onDeleteClicked(item.name)
        }

        binding.name.text = item.name
    }
}