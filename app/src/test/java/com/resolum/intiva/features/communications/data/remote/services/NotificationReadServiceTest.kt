package com.resolum.intiva.features.communications.data.remote.services

import com.resolum.intiva.core.network.model.NetworkResult
import com.resolum.intiva.features.communications.data.repositories.InAppNotificationRepositoryImpl
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class NotificationReadServiceTest {
    private lateinit var server: MockWebServer
    private lateinit var repository: InAppNotificationRepositoryImpl

    @Before fun setup() {
        server = MockWebServer()
        server.start()
        val service = Retrofit.Builder().baseUrl(server.url("/api/v1/"))
            .addConverterFactory(GsonConverterFactory.create()).build()
            .create(InAppNotificationService::class.java)
        repository = InAppNotificationRepositoryImpl(service)
    }

    @After fun tearDown() { server.shutdown() }

    @Test fun `read sends PATCH and accepts no content`() = runTest {
        server.enqueue(MockResponse().setResponseCode(204))
        assertTrue(repository.markRead(7) is NetworkResult.Success)
        val request = server.takeRequest()
        assertEquals("PATCH", request.method)
        assertEquals("/api/v1/notifications/7/read", request.path)
    }

    @Test fun `failed read is surfaced instead of reported as success`() = runTest {
        server.enqueue(MockResponse().setResponseCode(500).setBody("{}"))
        assertTrue(repository.markRead(7) is NetworkResult.Error)
    }
}
