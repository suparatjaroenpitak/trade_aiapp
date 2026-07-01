package com.aitrade.app.presentation.market

import com.aitrade.app.domain.model.Coin
import com.aitrade.app.domain.model.MarketDetail
import com.aitrade.app.domain.repository.MarketRepository
import com.aitrade.app.util.Resource
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MarketViewModelTest {

    private lateinit var viewModel: MarketViewModel
    private val repository: MarketRepository = mockk()
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        coEvery { repository.getMarketList(any()) } returns Resource.Success(emptyList())
        viewModel = MarketViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `load market list on init`() {
        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.coins.isEmpty())
    }

    @Test
    fun `load market list with data`() {
        val coins = listOf(
            Coin("BTC", "Bitcoin", 50000.0, 2.5, 51000.0, 49000.0, 1_000_000.0, 1_000_000_000.0, true),
        )
        coEvery { repository.getMarketList(any()) } returns Resource.Success(coins)

        viewModel.loadMarketList()

        assertEquals(1, viewModel.uiState.value.coins.size)
        assertEquals("BTC", viewModel.uiState.value.coins.first().symbol)
    }

    @Test
    fun `load market list error`() {
        coEvery { repository.getMarketList(any()) } returns Resource.Error("Network error")

        viewModel.loadMarketList()

        assertNotNull(viewModel.uiState.value.error)
    }
}
