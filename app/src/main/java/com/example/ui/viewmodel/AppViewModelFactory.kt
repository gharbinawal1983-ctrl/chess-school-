package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.repository.ChessRepository

class AppViewModelFactory(
    private val repository: ChessRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AnalysisViewModel::class.java) ->
                AnalysisViewModel(repository) as T
            modelClass.isAssignableFrom(OpeningsViewModel::class.java) ->
                OpeningsViewModel(repository) as T
            modelClass.isAssignableFrom(TrainingViewModel::class.java) ->
                TrainingViewModel(repository) as T
            modelClass.isAssignableFrom(PuzzlesViewModel::class.java) ->
                PuzzlesViewModel(repository) as T
            modelClass.isAssignableFrom(VisionViewModel::class.java) ->
                VisionViewModel(repository) as T
            modelClass.isAssignableFrom(MainViewModel::class.java) ->
                MainViewModel(repository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
