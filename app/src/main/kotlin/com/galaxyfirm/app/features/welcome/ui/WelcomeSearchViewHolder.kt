package com.galaxyfirm.app.features.welcome.ui

import androidx.recyclerview.widget.RecyclerView
import com.galaxyfirm.app.R
import com.galaxyfirm.app.data.model.local.WelcomeSearchEntity
import com.galaxyfirm.app.databinding.RowWelcomeSearchItemsBinding

class WelcomeSearchViewHolder(
    private val binding: RowWelcomeSearchItemsBinding,
    private val onItemClicked: (String) -> Unit
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(item: WelcomeSearchEntity) {
        binding.delete.setOnClickListener {
            onItemClicked(item.device)
        }

        binding.device.text =
            String.format(
                binding.device.context.getString(R.string.device_format_1),
                item.model,
                item.csc
            )
    }
}