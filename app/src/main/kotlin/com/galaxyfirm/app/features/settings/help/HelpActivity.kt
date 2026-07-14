package com.galaxyfirm.app.features.settings.help

import android.content.Intent
import android.os.Bundle
import com.galaxyfirm.app.R
import com.galaxyfirm.app.common.ui.base.GalaxyFirmActivity
import com.galaxyfirm.app.databinding.ActivityHelpBinding

class HelpActivity : GalaxyFirmActivity<ActivityHelpBinding>() {

    override fun createBinding() = ActivityHelpBinding.inflate(layoutInflater)

    override fun setContentInset() {
        setBottomInset(binding.main)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        initToolbar(binding.includeToolbar.appBar, getString(R.string.help))

        binding.helpManual.setOnClickListener {
            startActivity(Intent(this, FirmwareManualActivity::class.java))
        }

        binding.helpDevice.setOnClickListener {
            startActivity(Intent(this, MyDeviceActivity::class.java))
        }
    }
}
