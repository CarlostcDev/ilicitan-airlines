package com.carlostcdev.ilicitanairlines.data.remote.useraccount.repository

import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.request.UserPassengerDocumentRequest
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.request.UserPassengerRequest
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserAccountResponse
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerDocumentDetailsResponse
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerDocumentResponse
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerResponse

interface UserAccountRepository {
    suspend fun getCurrentUser(sessionId: String): UserAccountResponse
    suspend fun getPassengers(sessionId: String): List<UserPassengerResponse>
    suspend fun getPassenger(passengerId: Long, sessionId: String): UserPassengerResponse
    suspend fun createPassenger(request: UserPassengerRequest, sessionId: String): UserPassengerResponse
    suspend fun updatePassenger(passengerId: Long, request: UserPassengerRequest, sessionId: String): UserPassengerResponse
    suspend fun deletePassenger(passengerId: Long, sessionId: String)
    suspend fun getDocuments(passengerId: Long, sessionId: String): List<UserPassengerDocumentResponse>
    suspend fun getDocument(passengerId: Long, documentId: Long, sessionId: String): UserPassengerDocumentDetailsResponse
    suspend fun createDocument(passengerId: Long, request: UserPassengerDocumentRequest, sessionId: String): UserPassengerDocumentResponse
    suspend fun updateDocument(passengerId: Long, documentId: Long, request: UserPassengerDocumentRequest, sessionId: String): UserPassengerDocumentResponse
    suspend fun deleteDocument(passengerId: Long, documentId: Long, sessionId: String)
    suspend fun changePassword(currentPassword: String, newPassword: String, sessionId: String)
    suspend fun setPassword(idToken: String, newPassword: String, sessionId: String)
}