package com.galaxyfirm.app.features.main.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.galaxyfirm.app.data.model.remote.ApiResponse
import com.galaxyfirm.app.data.model.remote.AppVersionStatus
import com.galaxyfirm.app.data.repository.AppMetadataRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AppMetadataViewModel(
    private val appMetadataRepository: AppMetadataRepository
) : ViewModel() {

    private val _isOldVersion = MutableStateFlow<ApiResponse<AppVersionStatus>>(ApiResponse.Loading)
    val isOldVersion: StateFlow<ApiResponse<AppVersionStatus>> = _isOldVersion.asStateFlow()

    init {
        viewModelScope.launch {
            checkAppVersion()
        }
    }

    private fun checkAppVersion() = viewModelScope.launch(Dispatchers.IO) {
        _isOldVersion.value = appMetadataRepository.checkAppVersion()
    }
}