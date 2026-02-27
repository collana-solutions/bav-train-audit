package ch.collanasolutions.bavtrainaudit.di

import ch.collanasolutions.bavtrainaudit.ui.state.viewmodels.ImportViewModel
import ch.collanasolutions.bavtrainaudit.ui.state.viewmodels.MainViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

/**
 * Koin module for ViewModels
 */
val viewModelModule = module {

    // Import ViewModel
    viewModel { ImportViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get()
    ) }

    // Main ViewModel
    viewModel { MainViewModel(context = get(), databaseService = get()) }

}
