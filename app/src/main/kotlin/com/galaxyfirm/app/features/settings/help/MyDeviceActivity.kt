package com.galaxyfirm.app.features.settings.help

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.viewModels
import com.galaxyfirm.app.GalaxyFirm
import com.galaxyfirm.app.R
import com.galaxyfirm.app.common.ui.base.GalaxyFirmActivity
import com.galaxyfirm.app.common.util.Tools
import com.galaxyfirm.app.databinding.ActivityHelpDeviceBinding
import com.galaxyfirm.app.features.bookmark.ui.BookmarkDialog
import com.galaxyfirm.app.features.bookmark.viewmodel.BookmarkViewModel
import com.galaxyfirm.app.features.bookmark.viewmodel.BookmarkViewModelFactory

class MyDeviceActivity : GalaxyFirmActivity<ActivityHelpDeviceBinding>() {

    private val bookmarkViewModel by viewModels<BookmarkViewModel> {
        BookmarkViewModelFactory(
            (application as GalaxyFirm).repositoryProvider.getBCRepository(),
            (application as GalaxyFirm).repositoryProvider.getSettingsRepository()
        )
    }

    override fun createBinding() = ActivityHelpDeviceBinding.inflate(layoutInflater)

    override fun setContentInset() {
        setBottomInset(binding.tipCard, 12)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        initToolbar(binding.toolbar, getString(R.string.help_device_info))

        val userName =
            Settings.Global.getString(contentResolver, Settings.Global.DEVICE_NAME)

        binding.userName.text = userName

        val model = Build.MODEL
        val csc = Tools.getCSC()

        binding.model.text = model

        csc.let {
            if (it.isBlank()) {
                binding.csc.text = getString(R.string.unknown)
            } else {
                binding.csc.text = it
            }
        }

        val modelName = Settings.Global.getString(contentResolver, "default_device_name")
        if (modelName.isNullOrBlank()) {
            binding.deviceName.text = getString(R.string.unknown)
        } else {
            binding.deviceName.text = modelName
        }

        binding.editChip.setOnClickListener {
            startActivity(Intent(Settings.ACTION_DEVICE_INFO_SETTINGS))
        }

        binding.addBookmark.setOnClickListener {
            BookmarkDialog(onDialogClose = {
                bookmarkViewModel.addOrEditBookmark(it)
                Toast.makeText(
                    this@MyDeviceActivity,
                    getString(R.string.help_device_info_bookmark),
                    Toast.LENGTH_SHORT
                ).show()
            }).show(supportFragmentManager, null)
        }
    }
}
