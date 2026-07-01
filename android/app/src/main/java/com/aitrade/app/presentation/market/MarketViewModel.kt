package com.aitrade.app.presentation.market

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aitrade.app.domain.model.Coin
import com.aitrade.app.domain.model.MarketDetail
import com.aitrade.app.domain.repository.MarketRepository
import com.aitrade.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MarketUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val coins: List<Coin> = emptyList(),
    val searchResults: List<Coin> = emptyList(),
    val isSearching: Boolean = false,
    val detail: MarketDetail? = null,
    val isDetailLoading: Boolean = false,
    val selectedInterval: String = "1h",
)

@HiltViewModel
class MarketViewModel @Inject constructor(
    private val marketRepository: MarketRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MarketUiState())
    val uiState: StateFlow<MarketUiState> = _uiState.asStateFlow()

    init {
        loadMarketList()
    }

    fun loadMarketList() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val result = marketRepository.getMarketList(100)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        coins = result.data,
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

    fun search(query: String) {
        if (query.isBlank()) {
            _uiState.value = _uiState.value.copy(isSearching = false, searchResults = emptyList())
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSearching = true)
            when (val result = marketRepository.searchCoins(query)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isSearching = false,
                        searchResults = result.data,
                    )
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(isSearching = false)
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun loadDetail(symbol: String, interval: String = _uiState.value.selectedInterval) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isDetailLoading = true,
                error = null,
                selectedInterval = interval,
            )
            when (val result = marketRepository.getMarketDetail(symbol, interval)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isDetailLoading = false,
                        detail = result.data,
                    )
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isDetailLoading = false,
                        error = result.message,
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun changeInterval(symbol: String, interval: String) {
        _uiState.value = _uiState.value.copy(selectedInterval = interval)
        loadDetail(symbol, interval)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
