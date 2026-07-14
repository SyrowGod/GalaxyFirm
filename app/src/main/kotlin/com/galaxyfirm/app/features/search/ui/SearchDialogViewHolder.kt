package com.galaxyfirm.app.features.search.ui

import androidx.recyclerview.widget.RecyclerView
import com.galaxyfirm.app.databinding.RowMainSearchDialogFirmwareItemsBinding

class SearchDialogViewHolder(
    private val binding: RowMainSearchDialogFirmwareItemsBinding
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(item: String) {
        binding.data.text = item
    }
}