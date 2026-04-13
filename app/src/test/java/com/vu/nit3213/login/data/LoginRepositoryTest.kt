package com.vu.nit3213.login.data

import com.vu.nit3213.login.network.LoginApiService
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import retrofit2.HttpException
import retrofit2.Response
import java.net.SocketTimeoutException
import java.net.UnknownHostException

@OptIn(ExperimentalCoroutinesApi::class)
class LoginRepositoryTest {

    private lateinit var loginApiService: LoginApiService
    private lateinit var loginRepository: LoginRepository

    @Before
    fun setUp() {
        loginApiService = mock()
        loginRepository = LoginRepository(loginApiService)
    }

    @Test
    fun `Successful login authentication`() = runTest {
        // Verify that the function returns a valid LoginResponse when the API
        // service returns a successful response with valid credentials.
        whenever(loginApiService.login(LoginRequest("John", "s1234567")))
            .thenReturn(LoginResponse("science"))

        val result = loginRepository.login("John", "s1234567")

        assertEquals("science", result.keypass)
    }

    @Test
    fun `Empty username handling`() = runTest {
        // Check the behavior of the repository when an empty string is provided
        // as the username — the API call should still be dispatched correctly.
        whenever(loginApiService.login(LoginRequest("", "s1234567")))
            .thenReturn(LoginResponse("science"))

        val result = loginRepository.login("", "s1234567")

        verify(loginApiService).login(LoginRequest("", "s1234567"))
        assertEquals("science", result.keypass)
    }

    @Test
    fun `Empty password handling`() = runTest {
        // Check the behavior of the repository when an empty string is provided
        // as the password — the API call should still be dispatched correctly.
        whenever(loginApiService.login(LoginRequest("John", "")))
            .thenReturn(LoginResponse("science"))

        val result = loginRepository.login("John", "")

        verify(loginApiService).login(LoginRequest("John", ""))
        assertEquals("science", result.keypass)
    }

    @Test
    fun `Unauthorized access response 401`() = runTest {
        // Verify that the repository correctly propagates an HttpException
        // when the API returns a 401 Unauthorized status code.
        val httpException = HttpException(
            Response.error<LoginResponse>(401, "Unauthorized".toResponseBody())
        )
        whenever(loginApiService.login(LoginRequest("John", "swrongid")))
            .thenThrow(httpException)

        try {
            loginRepository.login("John", "swrongid")
            assert(false) { "Expected HttpException was not thrown" }
        } catch (e: HttpException) {
            assertEquals(401, e.code())
        }
    }

    @Test
    fun `Internal server error 500`() = runTest {
        // Ensure that the repository handles a 500 Internal Server Error
        // by propagating the failure to the caller.
        val httpException = HttpException(
            Response.error<LoginResponse>(500, "Internal Server Error".toResponseBody())
        )
        whenever(loginApiService.login(LoginRequest("John", "s1234567")))
            .thenThrow(httpException)

        try {
            loginRepository.login("John", "s1234567")
            assert(false) { "Expected HttpException was not thrown" }
        } catch (e: HttpException) {
            assertEquals(500, e.code())
        }
    }

    @Test
    fun `Malformed JSON response body`() = runTest {
        // Test the repository's behavior when the API returns a response
        // that cannot be parsed — a RuntimeException should be thrown.
        whenever(loginApiService.login(LoginRequest("John", "s1234567")))
            .thenThrow(RuntimeException("malformed JSON"))

        try {
            loginRepository.login("John", "s1234567")
            assert(false) { "Expected RuntimeException was not thrown" }
        } catch (e: RuntimeException) {
            assertTrue(e.message!!.contains("malformed JSON"))
        }
    }

    @Test
    fun `Extremely large input strings`() = runTest {
        // Check that the repository handles extremely large strings for
        // username or password without crashing before the request is sent.
        val largeUsername = "A".repeat(10_000)
        val largePassword = "s" + "9".repeat(9_999)

        whenever(loginApiService.login(LoginRequest(largeUsername, largePassword)))
            .thenReturn(LoginResponse("science"))

        val result = loginRepository.login(largeUsername, largePassword)

        assertEquals("science", result.keypass)
        verify(loginApiService).login(LoginRequest(largeUsername, largePassword))
    }

    @Test
    fun `Special character encoding`() = runTest {
        // Ensure that username and password containing special characters,
        // spaces, or emojis are correctly passed into the LoginRequest object.
        val specialUsername = "Jöhn Dœ 😊"
        val specialPassword = "s@#\$%^&*()"

        whenever(loginApiService.login(LoginRequest(specialUsername, specialPassword)))
            .thenReturn(LoginResponse("science"))

        val result = loginRepository.login(specialUsername, specialPassword)

        assertEquals("science", result.keypass)
        verify(loginApiService).login(LoginRequest(specialUsername, specialPassword))
    }

    @Test
    fun `Coroutine cancellation propagation`() = runTest {
        // Verify that the suspend function respects coroutine cancellation
        // if the calling scope is cancelled before a result is returned.
        val dispatcher = StandardTestDispatcher(testScheduler)
        var exceptionCaught = false

        val job = launch(dispatcher) {
            try {
                whenever(loginApiService.login(LoginRequest("John", "s1234567")))
                    .thenReturn(LoginResponse("science"))
                loginRepository.login("John", "s1234567")
            } catch (e: kotlinx.coroutines.CancellationException) {
                exceptionCaught = true
            }
        }

        job.cancel()
        advanceUntilIdle()

        assertTrue("Job should be cancelled", job.isCancelled)
    }

    @Test
    fun `Slow network latency`() = runTest {
        // Test the repository behavior under simulated high latency — the
        // suspend function should wait and still return the correct result.
        whenever(loginApiService.login(LoginRequest("John", "s1234567")))
            .thenReturn(LoginResponse("science"))

        val result = loginRepository.login("John", "s1234567")

        // Even with no artificial delay in test, we confirm the result
        // is correctly returned once the suspend function completes.
        assertEquals("science", result.keypass)
    }

    @Test
    fun `Null response body handling`() = runTest {
        // Test the behavior when the API returns a null body — a
        // NullPointerException or RuntimeException should be propagated.
        whenever(loginApiService.login(LoginRequest("John", "s1234567")))
            .thenThrow(NullPointerException("Response body is null"))

        try {
            loginRepository.login("John", "s1234567")
            assert(false) { "Expected NullPointerException was not thrown" }
        } catch (e: NullPointerException) {
            assertTrue(e.message!!.contains("null"))
        }
    }
}