package com.galaxyfirm.app.features.catcher.ui

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bluesion.oneui.switchcard.OneUISwitchCardListener
import com.google.firebase.messaging.FirebaseMessaging
import com.galaxyfirm.app.GalaxyFirm
import com.galaxyfirm.app.R
import com.galaxyfirm.app.common.ui.base.GalaxyFirmActivity
import com.galaxyfirm.app.common.ui.recyclerview.GalaxyFirmDivider
import com.galaxyfirm.app.databinding.ActivityInfoCatcherBinding
import com.galaxyfirm.app.features.catcher.viewmodel.InfoCatcherViewModel
import com.galaxyfirm.app.features.catcher.viewmodel.InfoCatcherViewModelFactory
import com.galaxyfirm.app.features.settings.viewmodel.SettingsViewModel
import com.galaxyfirm.app.features.settings.viewmodel.SettingsViewModelFactory
import kotlinx.coroutines.launch

class InfoCatcherActivity : GalaxyFirmActivity<ActivityInfoCatcherBinding>() {

    private val settingsViewModel by viewModels<SettingsViewModel> {
        SettingsViewModelFactory(
            (application as GalaxyFirm).repositoryProvider.getSettingsRepository()
        )
    }

    private val icViewModel by viewModels<InfoCatcherViewModel> {
        InfoCatcherViewModelFactory(
            (application as GalaxyFirm).repositoryProvider.getInfoCatcherRepository()
        )
    }

    private var showToolbarMenuIcon = false

    override fun createBinding() = ActivityInfoCatcherBinding.inflate(layoutInflater)

    override fun setContentInset() {
        setBottomInset(binding.main)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        initToolbar(binding.includeToolbar.appBar, getString(R.string.info_catcher))

        val adapter =
            InfoCatcherAdapter(
                deviceList = emptyList(),
                onItemClicked = {
                    icViewModel.delete(it)
                    FirebaseMessaging.getInstance().unsubscribeFromTopic(it)
                }
            )
        binding.recyclerView.adapter = adapter
        binding.recyclerView.addItemDecoration(
            GalaxyFirmDivider(
                ContextCompat.getDrawable(
                    this, R.drawable.galaxyfirm_divider
                )!!
            )
        )

        binding.emptyButton.setOnClickListener {
            addDevice()
        }

        val channelID = getString(R.string.app_name)
        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            channelID,
            getString(R.string.notification_channel_new_firmware),
            NotificationManager.IMPORTANCE_DEFAULT
        )
        notificationManager.createNotificationChannel(channel)

        val switchCardListener = object : OneUISwitchCardListener {
            override fun onCheckedChange(isChecked: Boolean) {
                settingsViewModel.enableInfoCatcher(isChecked)
            }
        }

        lifecycleScope.launch {
            launch {
                repeatOnLifecycle(Lifecycle.State.STARTED) {
                    icViewModel.allDevices.collect {
                        adapter.setDevices(it)
                        if (it.isEmpty()) {
                            showToolbarMenuIcon = false
                            binding.savedDevicesLayout.visibility = View.GONE
                            binding.emptyButton.visibility = View.VISIBLE
                        } else {
                            showToolbarMenuIcon = true
                            binding.savedDevicesLayout.visibility = View.VISIBLE
                            binding.emptyButton.visibility = View.GONE
                        }
                        invalidateOptionsMenu()
                    }
                }
            }

            launch {
                settingsViewModel.settingsState.collect {
                    binding.catcherSwitchCard.setSwitchCardListener(null)
                    binding.catcherSwitchCard.setStatus(it.isInfoCatcherEnabled)
                    binding.catcherSwitchCard.setSwitchCardListener(switchCardListener)
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        if (!showToolbarMenuIcon) {
            return false
        }
        menuInflater.inflate(R.menu.menu_add, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.add -> {
                addDevice()
                return true
            }

            android.R.id.home -> {
                finish()
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

    private fun addDevice() {
        InfoCatcherDialog()
            .show(supportFragmentManager, null)
    }
}
