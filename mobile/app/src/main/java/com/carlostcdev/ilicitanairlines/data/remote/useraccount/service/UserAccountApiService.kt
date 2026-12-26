package com.carlostcdev.ilicitanairlines.data.remote.useraccount.service

import com.carlostcdev.ilicitanairlines.data.remote.auth.dto.request.ChangePasswordRequest
import com.carlostcdev.ilicitanairlines.data.remote.auth.dto.request.SetPasswordRequest
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.request.UserPassengerDocumentRequest
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.request.UserPassengerRequest
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserAccountResponse
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerDocumentDetailsResponse
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerDocumentResponse
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface UserAccountApiService {
    @GET("user-accounts/me")
    suspend fun getCurrentUser(): UserAccountResponse

    @GET("user-accounts/me/passengers")
    suspend fun getPassengers(): List<UserPassengerResponse>

    @GET("user-accounts/me/passengers/{passengerId}")
    suspend fun getPassenger(@Path("passengerId") passengerId: Long): UserPassengerResponse

    @POST("user-accounts/me/passengers")
    suspend fun createPassenger(@Body request: UserPassengerRequest): UserPassengerResponse

    @PUT("user-accounts/me/passengers/{passengerId}")
    suspend fun updatePassenger(@Path("passengerId") passengerId: Long, @Body request: UserPassengerRequest): UserPassengerResponse

    @DELETE("user-accounts/me/passengers/{passengerId}")
    suspend fun deletePassenger(@Path("passengerId") passengerId: Long)

    @GET("user-accounts/me/passengers/{passengerId}/documents")
    suspend fun getDocuments(@Path("passengerId") passengerId: Long): List<UserPassengerDocumentResponse>

    @GET("user-accounts/me/passengers/{passengerId}/documents/{documentId}")
    suspend fun getDocument(@Path("passengerId") passengerId: Long, @Path("documentId") documentId: Long): UserPassengerDocumentDetailsResponse

    @POST("user-accounts/me/passengers/{passengerId}/documents")
    suspend fun createDocument(@Path("passengerId") passengerId: Long, @Body request: UserPassengerDocumentRequest): UserPassengerDocumentResponse

    @PUT("user-accounts/me/passengers/{passengerId}/documents/{documentId}")
    suspend fun updateDocument(@Path("passengerId") passengerId: Long, @Path("documentId") documentId: Long, @Body request: UserPassengerDocumentRequest): UserPassengerDocumentResponse

    @DELETE("user-accounts/me/passengers/{passengerId}/documents/{documentId}")
    suspend fun deleteDocument(@Path("passengerId") passengerId: Long, @Path("documentId") documentId: Long)

    @POST("auth/password/change")
    suspend fun changePassword(@Body request: ChangePasswordRequest)

    @POST("auth/password/set")
    suspend fun setPassword(@Body request: SetPasswordRequest)
}