package com.aitrade.app.presentation.auth

import com.aitrade.app.domain.model.AuthTokens
import com.aitrade.app.domain.model.User
import com.aitrade.app.domain.repository.AuthRepository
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
class AuthViewModelTest {

    private lateinit var viewModel: AuthViewModel
    private val repository: AuthRepository = mockk()

    private val testDispatcher = UnconfinedTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        coEvery { repository.getSavedUser() } returns null
        coEvery { repository.getSavedTokens() } returns null
        viewModel = AuthViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `login with empty email shows error`() {
        viewModel.updateLoginEmail("")
        viewModel.updateLoginPassword("password123")
        viewModel.login()

        assertNotNull(viewModel.loginForm.value.emailError)
        assertFalse(viewModel.uiState.value.isLoggedIn)
    }

    @Test
    fun `login with empty password shows error`() {
        viewModel.updateLoginEmail("test@test.com")
        viewModel.updateLoginPassword("")
        viewModel.login()

        assertNotNull(viewModel.loginForm.value.passwordError)
        assertFalse(viewModel.uiState.value.isLoggedIn)
    }

    @Test
    fun `login success updates state`() {
        val user = User("1", "test@test.com", "testuser", "User", null, "en", "2024-01-01")
        val tokens = AuthTokens("access", "refresh", "2025-01-01")

        coEvery { repository.login("test@test.com", "password") } returns
                Resource.Success(Pair(user, tokens))
        coEvery { repository.getSavedUser() } returns null
        coEvery { repository.getSavedTokens() } returns null

        viewModel.updateLoginEmail("test@test.com")
        viewModel.updateLoginPassword("password")
        viewModel.login()

        assertEquals(true, viewModel.uiState.value.isLoggedIn)
        assertEquals("testuser", viewModel.uiState.value.user?.username)
    }
}
