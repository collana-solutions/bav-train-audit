package ch.collanasolutions.bavtrainaudit.di

import ch.collanasolutions.bavtrainaudit.ui.screens.import.ImportViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

/**
 * Koin module for ViewModels
 */
val viewModelModule = module {
    
    // Import ViewModel
    viewModel { ImportViewModel(get()) }
    
    // Add other ViewModels here as they are created
}
