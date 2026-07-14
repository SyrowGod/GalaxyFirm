package com.galaxyfirm.app.features.welcome.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.galaxyfirm.app.data.model.local.WelcomeSearchEntity
import com.galaxyfirm.app.data.repository.WelcomeSearchRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class WelcomeSearchViewModel(private val welcomeSearchRepository: WelcomeSearchRepository) :
    ViewModel() {

    val allDevices: Flow<List<WelcomeSearchEntity>> = welcomeSearchRepository.allDevices

    fun insert(model: String, csc: String) = viewModelScope.launch(Dispatchers.IO) {
        welcomeSearchRepository.insert(WelcomeSearchEntity(null, model, csc, model + csc))
    }

    fun delete(device: String) = viewModelScope.launch(Dispatchers.IO) {
        welcomeSearchRepository.delete(device)
    }
}