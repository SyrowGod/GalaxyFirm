package com.galaxyfirm.app.features.settings.bookmark

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.fragment.app.viewModels
import com.galaxyfirm.app.GalaxyFirm
import com.galaxyfirm.app.R
import com.galaxyfirm.app.common.ui.base.GalaxyFirmBottomSheetDialogFragment
import com.galaxyfirm.app.databinding.DialogBookmarkResetBinding
import com.galaxyfirm.app.features.bookmark.viewmodel.BookmarkViewModel
import com.galaxyfirm.app.features.bookmark.viewmodel.BookmarkViewModelFactory
import com.galaxyfirm.app.features.bookmark.viewmodel.CategoryViewModel
import com.galaxyfirm.app.features.bookmark.viewmodel.CategoryViewModelFactory

class BookmarkResetDialog : GalaxyFirmBottomSheetDialogFragment<DialogBookmarkResetBinding>() {

    private val bookmarkViewModel by viewModels<BookmarkViewModel> {
        BookmarkViewModelFactory(
            (requireActivity().application as GalaxyFirm).repositoryProvider.getBCRepository(),
            (requireActivity().application as GalaxyFirm).repositoryProvider.getSettingsRepository()
        )
    }
    private val categoryViewModel by viewModels<CategoryViewModel> {
        CategoryViewModelFactory(
            getString(R.string.category_all),
            (requireActivity().application as GalaxyFirm).repositoryProvider.getBCRepository()
        )
    }

    override fun onCreateView(inflater: LayoutInflater) =
        DialogBookmarkResetBinding.inflate(inflater)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding!!.cancel.setOnClickListener {
            dismiss()
        }

        binding!!.ok.setOnClickListener {
            binding!!.message.visibility = View.GONE
            binding!!.loadingProgress.visibility = View.VISIBLE
            bookmarkViewModel.reset()
            categoryViewModel.reset()
            Toast.makeText(
                requireContext(),
                getString(R.string.settings_bookmark_reset_toast),
                Toast.LENGTH_SHORT
            ).show()
            dismiss()
        }
    }
}
