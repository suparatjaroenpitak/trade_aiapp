package com.aitrade.app.presentation.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aitrade.app.domain.model.AiAnalysis
import com.aitrade.app.domain.repository.AiRepository
import com.aitrade.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AiUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val analysis: AiAnalysis? = null,
    val selectedSymbol: String = "BTC",
    val selectedInterval: String = "1h",
)

@HiltViewModel
class AiViewModel @Inject constructor(
    private val aiRepository: AiRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AiUiState())
    val uiState: StateFlow<AiUiState> = _uiState.asStateFlow()

    fun setSymbol(symbol: String) {
        _uiState.value = _uiState.value.copy(selectedSymbol = symbol.uppercase())
    }

    fun analyze(symbol: String? = null, interval: String? = null) {
        val sym = symbol?.uppercase() ?: _uiState.value.selectedSymbol
        val ivl = interval ?: _uiState.value.selectedInterval

        _uiState.value = _uiState.value.copy(selectedSymbol = sym, selectedInterval = ivl)

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null, analysis = null)
            when (val result = aiRepository.analyze(sym, ivl)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        analysis = result.data,
                    )
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message,
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
