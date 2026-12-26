package com.carlostcdev.ilicitanairlines.data.remote.useraccount.repository

import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.request.UserPassengerDocumentRequest
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.request.UserPassengerRequest
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserAccountResponse
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerDocumentDetailsResponse
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerDocumentResponse
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerResponse

interface UserAccountRepository {
    suspend fun getCurrentUser(): UserAccountResponse
    suspend fun getPassengers(): List<UserPassengerResponse>
    suspend fun getPassenger(passengerId: Long): UserPassengerResponse
    suspend fun createPassenger(request: UserPassengerRequest): UserPassengerResponse
    suspend fun updatePassenger(passengerId: Long, request: UserPassengerRequest): UserPassengerResponse
    suspend fun deletePassenger(passengerId: Long)
    suspend fun getDocuments(passengerId: Long): List<UserPassengerDocumentResponse>
    suspend fun getDocument(passengerId: Long, documentId: Long): UserPassengerDocumentDetailsResponse
    suspend fun createDocument(passengerId: Long, request: UserPassengerDocumentRequest): UserPassengerDocumentResponse
    suspend fun updateDocument(passengerId: Long, documentId: Long, request: UserPassengerDocumentRequest): UserPassengerDocumentResponse
    suspend fun deleteDocument(passengerId: Long, documentId: Long)
    suspend fun changePassword(currentPassword: String, newPassword: String)
    suspend fun setPassword(idToken: String, newPassword: String)
}