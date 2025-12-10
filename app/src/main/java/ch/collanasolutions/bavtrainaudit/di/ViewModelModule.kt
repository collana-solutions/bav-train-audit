package ch.collanasolutions.bavtrainaudit.di

import ch.collanasolutions.bavtrainaudit.ui.screens.imports.ImportViewModel
import ch.collanasolutions.bavtrainaudit.ui.screens.viewmodels.MainViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

/**
 * Koin module for ViewModels
 */
val viewModelModule = module {

    // Import ViewModel
    viewModel { ImportViewModel(get(), get(), get(), get(), get(), get(), get()
    ) }

    // Main ViewModel
    viewModel { MainViewModel(databaseService = get(), trainlistRepository = get()) }

}
