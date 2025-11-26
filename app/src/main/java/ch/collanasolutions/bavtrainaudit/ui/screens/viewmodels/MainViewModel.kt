package ch.collanasolutions.bavtrainaudit.ui.screens.viewmodels

import androidx.lifecycle.ViewModel
import ch.collanasolutions.bavtrainaudit.data.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.koin.core.component.KoinComponent

class MainViewModel(): ViewModel(), KoinComponent {

    //managing UI states
    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    //parameters passed from wagon selection to error screen
    private val _selectedTrainNr = MutableStateFlow<String?>(null)
    val selectedTrainNr: StateFlow<String?> = _selectedTrainNr.asStateFlow()

    private val _selectedWagonNr = MutableStateFlow<String?>(null)
    val selectedWagonNr: StateFlow<String?> = _selectedWagonNr.asStateFlow()

    fun setSelectedTrainNr(trainNr: String?) {
        _selectedTrainNr.value = trainNr
    }

    fun setSelectedWagonNr(wagonNr: String?) {
        _selectedWagonNr.value = wagonNr
    }

    fun resetSelectedTrainNr() {
        _selectedTrainNr.value = null
    }

    fun resetSelectedWagonNr() {
        _selectedWagonNr.value = null
    }


}