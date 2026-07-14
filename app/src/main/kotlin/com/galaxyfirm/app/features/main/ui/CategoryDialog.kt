package com.galaxyfirm.app.features.main.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.galaxyfirm.app.GalaxyFirm
import com.galaxyfirm.app.R
import com.galaxyfirm.app.common.ui.base.GalaxyFirmBottomSheetDialogFragment
import com.galaxyfirm.app.common.util.Tools
import com.galaxyfirm.app.databinding.DialogCategoryBinding
import com.galaxyfirm.app.features.bookmark.viewmodel.CategoryViewModel
import com.galaxyfirm.app.features.bookmark.viewmodel.CategoryViewModelFactory
import kotlinx.coroutines.launch

class CategoryDialog(
    private val category: String,
    private val onCategoryClicked: (String) -> Unit
) : GalaxyFirmBottomSheetDialogFragment<DialogCategoryBinding>() {

    private val categoryViewModel by viewModels<CategoryViewModel> {
        CategoryViewModelFactory(
            getString(R.string.category_all),
            (requireActivity().application as GalaxyFirm).repositoryProvider.getBCRepository()
        )
    }

    override fun onCreateView(inflater: LayoutInflater) = DialogCategoryBinding.inflate(inflater)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setNotDraggable()

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                categoryViewModel.currentCategoryList.collect { categoryList ->
                    var checkedPosition = 0
                    if (categoryList.size != 1) {
                        for ((index, value) in categoryList.withIndex()) {
                            if (category == value) {
                                checkedPosition = index
                                break
                            }
                        }
                    }

                    binding!!.recyclerView.adapter =
                        CategoryAdapter(
                            categoryList = categoryList,
                            checkedPosition = checkedPosition,
                            onItemClicked = {
                                onCategoryClicked(
                                    Tools.getCategory(
                                        requireContext(),
                                        categoryList[it]
                                    )
                                )
                                dismiss()
                            }
                        )
                }
            }
        }

        binding!!.ok.setOnClickListener {
            dismiss()
        }
    }
}
