package com.galaxyfirm.app.features.catcher.ui

import androidx.recyclerview.widget.RecyclerView
import com.galaxyfirm.app.R
import com.galaxyfirm.app.data.model.local.InfoCatcherEntity
import com.galaxyfirm.app.databinding.RowInfoCatcherItemsBinding

class InfoCatcherViewHolder(
    private val binding: RowInfoCatcherItemsBinding,
    private val onItemClicked: (String) -> Unit
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(item: InfoCatcherEntity) {
        binding.delete.setOnClickListener {
            onItemClicked(item.device)
        }

        binding.device.text = String.format(
            binding.device.context.getString(R.string.device_format_1), item.model, item.csc
        )
    }
}