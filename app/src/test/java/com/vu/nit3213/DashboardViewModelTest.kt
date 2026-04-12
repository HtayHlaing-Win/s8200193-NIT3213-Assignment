package com.vu.nit3213

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.vu.nit3213.dashboard.data.DashboardRepository
import com.vu.nit3213.dashboard.data.Entity
import com.vu.nit3213.dashboard.ui.DashboardUiState
import com.vu.nit3213.dashboard.ui.DashboardViewModel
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
class DashboardViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var dashboardRepository: DashboardRepository
    private lateinit var viewModel: DashboardViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        dashboardRepository = mock()
        viewModel = DashboardViewModel(dashboardRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is Loading`() = runTest {
        val state = viewModel.uiState.first()
        assertTrue(state is DashboardUiState.Loading)
    }

    @Test
    fun `loadDashboard success emits Success with entity list`() = runTest {
        val fakeEntities = listOf(
            Entity(description = "A blue planet", properties = mapOf("name" to "Earth", "type" to "Terrestrial")),
            Entity(description = "The red planet", properties = mapOf("name" to "Mars", "type" to "Terrestrial"))
        )
        whenever(dashboardRepository.getDashboardEntities("planets"))
            .thenReturn(fakeEntities)

        viewModel.loadDashboard("planets")
        advanceUntilIdle()

        val state = viewModel.uiState.first()
        assertTrue(state is DashboardUiState.Success)
        assertEquals(2, (state as DashboardUiState.Success).entities.size)
    }

    @Test
    fun `loadDashboard failure emits Error`() = runTest {
        whenever(dashboardRepository.getDashboardEntities("badkey"))
            .thenThrow(RuntimeException("Network error"))

        viewModel.loadDashboard("badkey")
        advanceUntilIdle()

        val state = viewModel.uiState.first()
        assertTrue(state is DashboardUiState.Error)
        assertEquals("Network error", (state as DashboardUiState.Error).message)
    }

    @Test
    fun `loadDashboard returns empty list on empty response`() = runTest {
        whenever(dashboardRepository.getDashboardEntities("empty"))
            .thenReturn(emptyList())

        viewModel.loadDashboard("empty")
        advanceUntilIdle()

        val state = viewModel.uiState.first()
        assertTrue(state is DashboardUiState.Success)
        assertTrue((state as DashboardUiState.Success).entities.isEmpty())
    }
}
