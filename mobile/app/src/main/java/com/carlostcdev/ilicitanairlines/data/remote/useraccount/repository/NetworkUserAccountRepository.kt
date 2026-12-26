package com.carlostcdev.ilicitanairlines.data.remote.useraccount.repository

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
    override suspend fun getCurrentUser(): UserAccountResponse {
        return userAccountApiService.getCurrentUser()
    }

    override suspend fun getPassengers(): List<UserPassengerResponse> {
        return userAccountApiService.getPassengers()
    }

    override suspend fun getPassenger(passengerId: Long): UserPassengerResponse {
        return userAccountApiService.getPassenger(passengerId)
    }

    override suspend fun createPassenger(request: UserPassengerRequest): UserPassengerResponse {
        return userAccountApiService.createPassenger(request)
    }

    override suspend fun updatePassenger(passengerId: Long, request: UserPassengerRequest): UserPassengerResponse {
        return userAccountApiService.updatePassenger(passengerId, request)
    }

    override suspend fun deletePassenger(passengerId: Long) {
        userAccountApiService.deletePassenger(passengerId)
    }

    override suspend fun getDocuments(passengerId: Long): List<UserPassengerDocumentResponse> {
        return userAccountApiService.getDocuments(passengerId)
    }

    override suspend fun getDocument(passengerId: Long, documentId: Long): UserPassengerDocumentDetailsResponse {
        return userAccountApiService.getDocument(passengerId, documentId)
    }

    override suspend fun createDocument(passengerId: Long, request: UserPassengerDocumentRequest): UserPassengerDocumentResponse {
        return userAccountApiService.createDocument(passengerId, request)
    }

    override suspend fun updateDocument(passengerId: Long, documentId: Long, request: UserPassengerDocumentRequest): UserPassengerDocumentResponse {
        return userAccountApiService.updateDocument(passengerId, documentId, request)
    }

    override suspend fun deleteDocument(passengerId: Long, documentId: Long) {
        userAccountApiService.deleteDocument(passengerId, documentId)
    }

    override suspend fun changePassword(currentPassword: String, newPassword: String) {
        userAccountApiService.changePassword(ChangePasswordRequest(currentPassword, newPassword))
    }

    override suspend fun setPassword(idToken: String, newPassword: String) {
        userAccountApiService.setPassword(SetPasswordRequest(idToken, newPassword))
    }
}