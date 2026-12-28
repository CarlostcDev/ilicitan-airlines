package com.carlostcdev.ilicitanairlines.data.remote.useraccount.service

import com.carlostcdev.ilicitanairlines.data.network.SessionTag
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
import retrofit2.http.Tag

interface UserAccountApiService {
    @GET("user-accounts/me")
    suspend fun getCurrentUser(@Tag sessionTag: SessionTag): UserAccountResponse

    @GET("user-accounts/me/passengers")
    suspend fun getPassengers(@Tag sessionTag: SessionTag): List<UserPassengerResponse>

    @GET("user-accounts/me/passengers/{passengerId}")
    suspend fun getPassenger(@Path("passengerId") passengerId: Long, @Tag sessionTag: SessionTag): UserPassengerResponse

    @POST("user-accounts/me/passengers")
    suspend fun createPassenger(@Body request: UserPassengerRequest, @Tag sessionTag: SessionTag): UserPassengerResponse

    @PUT("user-accounts/me/passengers/{passengerId}")
    suspend fun updatePassenger(@Path("passengerId") passengerId: Long, @Body request: UserPassengerRequest, @Tag sessionTag: SessionTag): UserPassengerResponse

    @DELETE("user-accounts/me/passengers/{passengerId}")
    suspend fun deletePassenger(@Path("passengerId") passengerId: Long, @Tag sessionTag: SessionTag)

    @GET("user-accounts/me/passengers/{passengerId}/documents")
    suspend fun getDocuments(@Path("passengerId") passengerId: Long, @Tag sessionTag: SessionTag): List<UserPassengerDocumentResponse>

    @GET("user-accounts/me/passengers/{passengerId}/documents/{documentId}")
    suspend fun getDocument(@Path("passengerId") passengerId: Long, @Path("documentId") documentId: Long, @Tag sessionTag: SessionTag): UserPassengerDocumentDetailsResponse

    @POST("user-accounts/me/passengers/{passengerId}/documents")
    suspend fun createDocument(@Path("passengerId") passengerId: Long, @Body request: UserPassengerDocumentRequest, @Tag sessionTag: SessionTag): UserPassengerDocumentResponse

    @PUT("user-accounts/me/passengers/{passengerId}/documents/{documentId}")
    suspend fun updateDocument(@Path("passengerId") passengerId: Long, @Path("documentId") documentId: Long, @Body request: UserPassengerDocumentRequest, @Tag sessionTag: SessionTag): UserPassengerDocumentResponse

    @DELETE("user-accounts/me/passengers/{passengerId}/documents/{documentId}")
    suspend fun deleteDocument(@Path("passengerId") passengerId: Long, @Path("documentId") documentId: Long, @Tag sessionTag: SessionTag)

    @POST("auth/password/change")
    suspend fun changePassword(@Body request: ChangePasswordRequest, @Tag sessionTag: SessionTag)

    @POST("auth/password/set")
    suspend fun setPassword(@Body request: SetPasswordRequest, @Tag sessionTag: SessionTag)
}