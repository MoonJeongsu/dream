package com.moons.dream

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.moons.dream.ui.dream.DreamViewModel

class DreamViewModelFactory(
    private val app: MoonsDreamApp,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DreamViewModel::class.java)) {
            return DreamViewModel(app) as T
        }
        throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}
