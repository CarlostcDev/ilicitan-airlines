package com.carlostcdev.ilicitanairlines.data.remote.useraccount.repository

import com.carlostcdev.ilicitanairlines.data.network.SessionTag
import com.carlostcdev.ilicitanairlines.data.remote.auth.dto.request.ChangePasswordRequest
import com.carlostcdev.ilicitanairlines.data.remote.auth.dto.request.SetPasswordRequest
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.request.UserPassengerDocumentRequest
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.request.UserPassengerRequest
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserAccountResponse
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerDocumentDetailsResponse
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerDocumentResponse
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerResponse
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.service.UserAccountApiService
import javax.inject.Inject

class NetworkUserAccountRepository @Inject constructor(
    private val userAccountApiService: UserAccountApiService
) : UserAccountRepository {
    override suspend fun getCurrentUser(sessionId: String): UserAccountResponse =
        userAccountApiService.getCurrentUser(SessionTag(sessionId))

    override suspend fun getPassengers(sessionId: String): List<UserPassengerResponse> =
        userAccountApiService.getPassengers(SessionTag(sessionId))

    override suspend fun getPassenger(passengerId: Long, sessionId: String): UserPassengerResponse =
        userAccountApiService.getPassenger(passengerId, SessionTag(sessionId))

    override suspend fun createPassenger(request: UserPassengerRequest, sessionId: String): UserPassengerResponse =
        userAccountApiService.createPassenger(request, SessionTag(sessionId))

    override suspend fun updatePassenger(passengerId: Long, request: UserPassengerRequest, sessionId: String): UserPassengerResponse =
        userAccountApiService.updatePassenger(passengerId, request, SessionTag(sessionId))

    override suspend fun deletePassenger(passengerId: Long, sessionId: String) {
        userAccountApiService.deletePassenger(passengerId, SessionTag(sessionId))
    }

    override suspend fun getDocuments(passengerId: Long, sessionId: String): List<UserPassengerDocumentResponse> =
        userAccountApiService.getDocuments(passengerId, SessionTag(sessionId))

    override suspend fun getDocument(passengerId: Long, documentId: Long, sessionId: String): UserPassengerDocumentDetailsResponse =
        userAccountApiService.getDocument(passengerId, documentId, SessionTag(sessionId))

    override suspend fun createDocument(passengerId: Long, request: UserPassengerDocumentRequest, sessionId: String): UserPassengerDocumentResponse =
        userAccountApiService.createDocument(passengerId, request, SessionTag(sessionId))

    override suspend fun updateDocument(passengerId: Long, documentId: Long, request: UserPassengerDocumentRequest, sessionId: String): UserPassengerDocumentResponse =
        userAccountApiService.updateDocument(passengerId, documentId, request, SessionTag(sessionId))

    override suspend fun deleteDocument(passengerId: Long, documentId: Long, sessionId: String) {
        userAccountApiService.deleteDocument(passengerId, documentId, SessionTag(sessionId))
    }

    override suspend fun changePassword(currentPassword: String, newPassword: String, sessionId: String) {
        userAccountApiService.changePassword(ChangePasswordRequest(currentPassword, newPassword), SessionTag(sessionId))
    }

    override suspend fun setPassword(idToken: String, newPassword: String, sessionId: String) {
        userAccountApiService.setPassword(SetPasswordRequest(idToken, newPassword), SessionTag(sessionId))
    }
}