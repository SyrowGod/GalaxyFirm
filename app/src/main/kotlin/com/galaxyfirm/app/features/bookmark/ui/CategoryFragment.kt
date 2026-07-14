package com.galaxyfirm.app.features.bookmark.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.galaxyfirm.app.GalaxyFirm
import com.galaxyfirm.app.R
import com.galaxyfirm.app.common.ui.base.GalaxyFirmFragment
import com.galaxyfirm.app.common.ui.recyclerview.RecyclerViewVerticalMarginDecorator
import com.galaxyfirm.app.common.util.Tools
import com.galaxyfirm.app.databinding.FragmentCategoryBinding
import com.galaxyfirm.app.features.bookmark.viewmodel.CategoryViewModel
import com.galaxyfirm.app.features.bookmark.viewmodel.CategoryViewModelFactory
import kotlinx.coroutines.launch

class CategoryFragment : GalaxyFirmFragment<FragmentCategoryBinding>() {

    private val categoryViewModel by activityViewModels<CategoryViewModel> {
        CategoryViewModelFactory(
            getString(R.string.category_all),
            (requireActivity().application as GalaxyFirm).repositoryProvider.getBCRepository()
        )
    }

    override fun onCreateView(inflater: LayoutInflater) = FragmentCategoryBinding.inflate(inflater)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val categoryAdapter = CategoryAdapter(
            categoryList = listOf(),
            onLayoutClicked = { id, name, position ->
                startActivity(
                    Intent(requireContext(), CategoryEditActivity::class.java).apply {
                        putExtra("id", id)
                        putExtra("name", name)
                        putExtra("position", position)
                    }
                )
            },
            onDeleteClicked = {
                categoryViewModel.deleteCategory(it)
            }
        )

        binding!!.recyclerView.adapter = categoryAdapter
        binding!!.recyclerView.apply {
            addItemDecoration(
                RecyclerViewVerticalMarginDecorator(
                    Tools.dpToPx(
                        requireContext(), 8f
                    )
                )
            )
            adapter = categoryAdapter
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                categoryViewModel.getAllCategory().collect {
                    categoryAdapter.setCategory(it)
                }
            }
        }
    }
}