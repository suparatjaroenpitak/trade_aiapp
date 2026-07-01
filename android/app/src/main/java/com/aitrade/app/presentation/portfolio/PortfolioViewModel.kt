package com.aitrade.app.presentation.portfolio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aitrade.app.domain.model.Portfolio
import com.aitrade.app.domain.model.TradeItem
import com.aitrade.app.domain.repository.TradeRepository
import com.aitrade.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PortfolioUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val portfolio: Portfolio? = null,
    val trades: List<TradeItem> = emptyList(),
    val selectedTab: Int = 0,
)

@HiltViewModel
class PortfolioViewModel @Inject constructor(
    private val tradeRepository: TradeRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PortfolioUiState())
    val uiState: StateFlow<PortfolioUiState> = _uiState.asStateFlow()

    init {
        loadAll()
    }

    fun loadAll() {
        loadPortfolio()
        loadTrades()
    }

    fun loadPortfolio() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            when (val result = tradeRepository.getPortfolio()) {
                is Resource.Success -> _uiState.value = _uiState.value.copy(
                    isLoading = false, portfolio = result.data)
                is Resource.Error -> _uiState.value = _uiState.value.copy(
                    isLoading = false, error = result.message)
                else -> {}
            }
        }
    }

    fun loadTrades() {
        viewModelScope.launch {
            when (val result = tradeRepository.getTrades()) {
                is Resource.Success -> _uiState.value = _uiState.value.copy(trades = result.data)
                is Resource.Error -> _uiState.value = _uiState.value.copy(error = result.message)
                else -> {}
            }
        }
    }

    fun setTab(tab: Int) {
        _uiState.value = _uiState.value.copy(selectedTab = tab)
    }
}
