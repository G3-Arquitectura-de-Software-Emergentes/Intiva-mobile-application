package com.resolum.intiva.features.iam.data.remote.services

import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AuthServiceTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var authService: AuthService

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        val retrofit = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        authService = retrofit.create(AuthService::class.java)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `signUp should return success response`() = runTest {

        val mockResponse = """
        {
            "id": "1",
            "email": "test@mail.com"
        }
    """

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(mockResponse)
        )

        fun part(value: String) = value.toRequestBody("text/plain".toMediaType())
        val response = authService.signUp(
            email = part("test@mail.com"),
            password = part("1234"),
            name = part("Test User"),
            age = part("25"),
            phoneNumber = part("999999999"),
            bio = part("Test profile")
        )

        val request = mockWebServer.takeRequest()

        assertEquals("/authentication/sign-up", request.path)
        assertEquals("POST", request.method)
        assertTrue(request.getHeader("Content-Type")!!.startsWith("multipart/form-data"))
        val body = request.body.readUtf8()
        for (field in listOf("email", "password", "name", "age", "phoneNumber", "bio")) {
            assertTrue(body.contains("name=\"$field\""))
        }
        assertTrue(body.contains("test@mail.com"))

        assertEquals("test@mail.com", response.email)
    }
}
