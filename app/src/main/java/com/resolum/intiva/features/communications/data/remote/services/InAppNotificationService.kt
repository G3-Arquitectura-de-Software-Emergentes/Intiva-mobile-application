package com.resolum.intiva.features.communications.data.remote.services

import com.resolum.intiva.features.communications.data.remote.models.InAppNotificationResponseDto
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.PATCH
import retrofit2.http.Path

interface InAppNotificationService {

    @PATCH("notifications/{id}/read")
    suspend fun markRead(@Path("id") notificationId: Long)

    @GET("notifications")
    suspend fun getNotifications(
        @Query("userId") userId: Long
    ): InAppNotificationResponseDto
}
