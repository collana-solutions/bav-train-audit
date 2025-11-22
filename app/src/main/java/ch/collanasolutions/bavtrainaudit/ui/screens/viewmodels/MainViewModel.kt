package ch.collanasolutions.bavtrainaudit.ui.screens.viewmodels

import androidx.lifecycle.ViewModel
import ch.collanasolutions.bavtrainaudit.data.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.koin.core.component.KoinComponent

class MainViewModel(): ViewModel(), KoinComponent {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()
}