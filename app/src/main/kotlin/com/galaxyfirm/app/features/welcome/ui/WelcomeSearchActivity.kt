package com.galaxyfirm.app.features.welcome.ui

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bluesion.oneui.switchcard.OneUISwitchCardListener
import com.galaxyfirm.app.GalaxyFirm
import com.galaxyfirm.app.R
import com.galaxyfirm.app.common.ui.base.GalaxyFirmActivity
import com.galaxyfirm.app.common.ui.recyclerview.GalaxyFirmDivider
import com.galaxyfirm.app.data.repository.WelcomeSearchRepository
import com.galaxyfirm.app.data.source.local.DatabaseProvider
import com.galaxyfirm.app.databinding.ActivityWelcomeSearchBinding
import com.galaxyfirm.app.features.settings.viewmodel.SettingsViewModel
import com.galaxyfirm.app.features.settings.viewmodel.SettingsViewModelFactory
import com.galaxyfirm.app.features.welcome.viewmodel.WelcomeSearchViewModel
import com.galaxyfirm.app.features.welcome.viewmodel.WelcomeSearchViewModelFactory
import kotlinx.coroutines.launch

class WelcomeSearchActivity : GalaxyFirmActivity<ActivityWelcomeSearchBinding>() {

    private lateinit var adapter: WelcomeSearchAdapter

    private val settingsViewModel by viewModels<SettingsViewModel> {
        SettingsViewModelFactory(
            (application as GalaxyFirm).repositoryProvider.getSettingsRepository()
        )
    }

    private val wsViewModel by viewModels<WelcomeSearchViewModel> {
        WelcomeSearchViewModelFactory(
            WelcomeSearchRepository(DatabaseProvider.getWelcomeSearchDao())
        )
    }

    private var showToolbarMenuIcon = false

    override fun createBinding() = ActivityWelcomeSearchBinding.inflate(layoutInflater)

    override fun setContentInset() {
        setBottomInset(binding.main)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        initToolbar(binding.includeToolbar.appBar, getString(R.string.welcome_search))
        adapter =
            WelcomeSearchAdapter(
                deviceList = emptyList(),
                onItemClicked = {
                    wsViewModel.delete(it)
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

        val switchCardListener = object : OneUISwitchCardListener {
            override fun onCheckedChange(isChecked: Boolean) {
                settingsViewModel.enableWelcomeSearch(isChecked)
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    wsViewModel.allDevices.collect {
                        adapter.updateList(it)
                        if (it.isEmpty()) {
                            showToolbarMenuIcon = false
                            binding.savedDevicesLayout.visibility = View.GONE
                            binding.emptyButton.visibility = View.VISIBLE
                            binding.emptyText.visibility = View.VISIBLE
                        } else {
                            showToolbarMenuIcon = true
                            binding.savedDevicesLayout.visibility = View.VISIBLE
                            binding.emptyButton.visibility = View.GONE
                            binding.emptyText.visibility = View.GONE
                        }
                        invalidateOptionsMenu()
                    }
                }

                launch {
                    settingsViewModel.settingsState.collect {
                        binding.welcomeSwitchCard.setSwitchCardListener(null)
                        binding.welcomeSwitchCard.setStatus(it.isWelcomeSearchEnabled)
                        binding.welcomeSwitchCard.setSwitchCardListener(switchCardListener)
                    }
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
        if (adapter.itemCount >= 5) {
            Toast.makeText(this, getString(R.string.multi_search_limit), Toast.LENGTH_SHORT).show()
        } else {
            WelcomeSearchDialog().show(supportFragmentManager, null)
        }
    }
}
