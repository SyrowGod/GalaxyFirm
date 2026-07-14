package com.galaxyfirm.app

import android.app.Application
import com.google.firebase.messaging.FirebaseMessaging
import com.galaxyfirm.app.data.repository.RepositoryProvider
import com.galaxyfirm.app.data.source.local.DatabaseProvider

class GalaxyFirm : Application() {

    val repositoryProvider: RepositoryProvider by lazy {
        RepositoryProvider(this)
    }

    override fun onCreate() {
        super.onCreate()
        DatabaseProvider.initialize(this)
        repositoryProvider.initialize()

        FirebaseMessaging.getInstance().subscribeToTopic("update")
    }
}
