package com.vu.nit3213

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.vu.nit3213.login.data.LoginRepository
import com.vu.nit3213.login.data.LoginResponse
import com.vu.nit3213.login.ui.LoginUiState
import com.vu.nit3213.login.ui.LoginViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var loginRepository: LoginRepository
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        loginRepository = mock()
        viewModel = LoginViewModel(loginRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is Idle`() = runTest {
        val state = viewModel.uiState.first()
        assertTrue(state is LoginUiState.Idle)
    }

    @Test
    fun `login with blank username emits Error`() = runTest {
        viewModel.login("", "s1234567")
        val state = viewModel.uiState.first()
        assertTrue(state is LoginUiState.Error)
    }

    @Test
    fun `login with blank password emits Error`() = runTest {
        viewModel.login("John", "")
        val state = viewModel.uiState.first()
        assertTrue(state is LoginUiState.Error)
    }

    @Test
    fun `successful login emits Success with keypass`() = runTest {
        whenever(loginRepository.login("John", "s1234567"))
            .thenReturn(LoginResponse("planets"))

        viewModel.login("John", "s1234567")
        advanceUntilIdle()

        val state = viewModel.uiState.first()
        assertTrue(state is LoginUiState.Success)
        assertEquals("planets", (state as LoginUiState.Success).keypass)
    }

    @Test
    fun `failed login emits Error with message`() = runTest {
        whenever(loginRepository.login("John", "s0000000"))
            .thenThrow(RuntimeException("401 Unauthorized"))

        viewModel.login("John", "s0000000")
        advanceUntilIdle()

        val state = viewModel.uiState.first()
        assertTrue(state is LoginUiState.Error)
        assertTrue((state as LoginUiState.Error).message.contains("401"))
    }
}
