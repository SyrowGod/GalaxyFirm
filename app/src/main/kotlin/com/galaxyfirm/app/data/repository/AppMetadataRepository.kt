package com.galaxyfirm.app.data.repository

import com.galaxyfirm.app.data.model.remote.ApiResponse
import com.galaxyfirm.app.data.model.remote.AppVersionStatus
import com.galaxyfirm.app.data.source.remote.AppMetadataFetcher

class AppMetadataRepository(private val appMetadataFetcher: AppMetadataFetcher) {

    suspend fun checkAppVersion(): ApiResponse<AppVersionStatus> {
        return appMetadataFetcher.checkAppVersion()
    }
}