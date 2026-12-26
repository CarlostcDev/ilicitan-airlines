package com.carlostcdev.ilicitanairlines.ui.screens.booking.payment

import android.util.Base64
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.local.session.SessionManager
import com.carlostcdev.ilicitanairlines.data.local.session.SessionStorage
import com.carlostcdev.ilicitanairlines.data.local.session.StoredCheckout
import com.carlostcdev.ilicitanairlines.data.local.session.StoredSession
import com.carlostcdev.ilicitanairlines.data.remote.payment.dto.request.CreatePaymentCheckoutRequest
import com.carlostcdev.ilicitanairlines.data.remote.payment.dto.response.PaymentCheckoutResponse
import com.carlostcdev.ilicitanairlines.data.remote.payment.repository.PaymentRepository
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.request.CreateReservationRequest
import com.carlostcdev.ilicitanairlines.data.remote.reservation.repository.ReservationRepository
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserAccountResponse
import com.carlostcdev.ilicitanairlines.model.Flight
import com.carlostcdev.ilicitanairlines.model.enums.FlightType
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingUiState
import com.carlostcdev.ilicitanairlines.util.state.RequestErrorType
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import com.carlostcdev.ilicitanairlines.util.state.request
import com.carlostcdev.ilicitanairlines.util.validation.AuthValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.security.SecureRandom
import java.time.LocalDateTime
import java.time.ZoneOffset
import javax.inject.Inject

@HiltViewModel
class PaymentViewModel @Inject constructor(
    private val reservationRepository: ReservationRepository,
    private val paymentRepository: PaymentRepository,
    private val sessionManager: SessionManager,
    private val sessionStorage: SessionStorage
) : ViewModel() {
    private data class PaymentAttempt(
        val token: String,
        val sessionId: String?,
        val sessionKey: String
    )

    private val _uiState = MutableStateFlow(PaymentUiState())
    val uiState = _uiState.asStateFlow()

    private val secureRandom = SecureRandom()
    private var attempt: PaymentAttempt? = null
    private var pendingRequest: CreateReservationRequest? = null
    private var activeSessionKey: String? = null
    private var reservationJob: Job? = null
    private var recoveryJob: Job? = null
    private var statusJob: Job? = null
    private var storageJob: Job? = null
    private var creatingIntent = false

    init {
        viewModelScope.launch {
            sessionManager.session.map(::getSessionKey).distinctUntilChanged().collect { key ->
                resetInternal()
                activeSessionKey = key
                if (key != null) recoverCheckout()
            }
        }
    }

    fun initializeContact(user: UserAccountResponse?) {
        val state = _uiState.value
        if (state.hasAttempt || user == null) return
        if (state.email.text.isEmpty()) state.email.edit { append(user.email) }
        if (state.phone.text.isEmpty()) state.phone.edit { append(user.phone.orEmpty()) }
    }

    fun createReservation(booking: BookingUiState) {
        val state = _uiState.value
        if (!booking.isBookingCompleted || state.isLoading || state.recoveryFailed || attempt != null) return

        val email = booking.confirmedPassengers
            .firstOrNull { it.passengerNumber == 1 }
            ?.email.orEmpty().trim()

        val emailError = if (email.length > 255) R.string.error_email_invalid else AuthValidator.validateEmail(email)

        if (emailError != null) {
            _uiState.update {
                it.copy(
                    reservationStatus = RequestStatus.Error(RequestErrorType.INVALID_REQUEST),
                    error = emailError
                )
            }
            return
        }

        val session = sessionManager.session.value
        val key = getSessionKey(session) ?: return
        if (key != activeSessionKey) return

        val bytes = ByteArray(32).also(secureRandom::nextBytes)
        val token = Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
        val current = PaymentAttempt(token, (session as? StoredSession.Authenticated)?.sessionId, key)

        pendingRequest = buildReservationRequest(booking, token, email, null)
        attempt = current
        _uiState.update { it.copy(hasAttempt = true) }
        submitReservation(current)
    }

    fun retryReservation() {
        val current = attempt ?: return
        if (_uiState.value.isLoading || _uiState.value.reservation != null || !isActive(current)) return
        submitReservation(current)
    }

    private fun submitReservation(current: PaymentAttempt) {
        val body = pendingRequest ?: return
        _uiState.update { it.copy(reservationStatus = RequestStatus.Loading, error = null) }

        reservationJob = viewModelScope.launch {
            val result = request(onError = {}) {
                reservationRepository.createReservation(body, current.sessionId)
            }

            if (!isActive(current)) return@launch

            val rejected = result is RequestStatus.Error && result.httpCode in setOf(400, 404, 409)
            if (rejected) {
                attempt = null
                pendingRequest = null
            }

            _uiState.update { it.copy(reservationStatus = result, hasAttempt = !rejected) }

            if (result is RequestStatus.Success) {
                pendingRequest = null
                persistCheckout(current, false)
            }
        }
    }

    fun retrySaveCheckout() {
        val current = attempt ?: return
        if (_uiState.value.isLoading || _uiState.value.reservation == null || !isActive(current)) return

        storageJob = viewModelScope.launch {
            persistCheckout(current, _uiState.value.hasCheckoutStarted)
        }
    }

    private suspend fun persistCheckout(current: PaymentAttempt, started: Boolean): Boolean {
        val reservation = _uiState.value.reservation ?: return false
        if (!isActive(current)) return false

        _uiState.update { it.copy(isSaving = true, error = null) }

        return try {
            sessionStorage.saveCheckout(StoredCheckout(current.sessionKey, current.token, reservation, started))

            if (!isActive(current)) return false

            _uiState.update { it.copy(isPersisted = true, hasCheckoutStarted = started) }
            true
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            if (isActive(current)) _uiState.update { it.copy(error = R.string.payment_storage_error) }
            false
        } finally {
            if (isActive(current)) _uiState.update { it.copy(isSaving = false) }
        }
    }

    fun beginConfirmation(): Boolean {
        val current = attempt ?: return false
        val state = _uiState.value
        val reservation = state.reservation ?: return false
        if (!state.canPay || !isActive(current)) return false

        if (!LocalDateTime.now(ZoneOffset.UTC).isBefore(reservation.checkoutExpiresAtUtc)) {
            _uiState.update { it.copy(error = R.string.error_checkout_expired) }
            refreshPaymentStatus()
            return false
        }

        _uiState.update { it.copy(isConfirming = true, error = null) }
        return true
    }

    suspend fun createPaymentIntent(): RequestStatus<PaymentCheckoutResponse> = withContext(Dispatchers.Main.immediate) {
        val current = attempt
            ?: return@withContext RequestStatus.Error(RequestErrorType.UNAUTHORIZED)

        val state = _uiState.value
        val reservation = state.reservation
            ?: return@withContext RequestStatus.Error(RequestErrorType.INVALID_REQUEST)

        if (!isActive(current) || !state.isConfirming || !state.isPersisted || creatingIntent) {
            return@withContext RequestStatus.Error(RequestErrorType.INVALID_REQUEST)
        }

        creatingIntent = true

        try {
            if (!state.hasCheckoutStarted && !persistCheckout(current, true)) {
                return@withContext RequestStatus.Error(RequestErrorType.UNKNOWN)
            }

            if (!isActive(current)) return@withContext RequestStatus.Error(RequestErrorType.UNAUTHORIZED)

            val result = request(onError = {}) {
                paymentRepository.createCheckout(
                    CreatePaymentCheckoutRequest(reservation.reservationId, current.token),
                    current.sessionId
                )
            }

            if (!isActive(current)) return@withContext RequestStatus.Error(RequestErrorType.UNAUTHORIZED)

            val response = result.dataOrNull()

            if (response != null && (!response.clientSecret.matches(Regex("^pi_[A-Za-z0-9]+_secret_[A-Za-z0-9]+$")) ||
                    (_uiState.value.payment != null && _uiState.value.payment?.paymentId != response.paymentId))) {
                _uiState.update { it.copy(error = R.string.error_request_invalid_response) }
                return@withContext RequestStatus.Error(RequestErrorType.INVALID_RESPONSE)
            }

            if (result is RequestStatus.Error) {
                _uiState.update { it.copy(error = result.messageRes) }
            }

            return@withContext result
        } finally {
            if (isActive(current)) creatingIntent = false
        }
    }

    fun onPaymentCompleted() = finishConfirmation(completed = true)

    fun onPaymentFailed() = finishConfirmation(failed = true)

    fun onPaymentCanceled() = finishConfirmation()

    private fun finishConfirmation(completed: Boolean = false, failed: Boolean = false) {
        val current = attempt ?: return
        if (!isActive(current) || !_uiState.value.isConfirming) return

        _uiState.update {
            it.copy(
                isConfirming = false,
                awaitingConfirmation = completed,
                error = if (failed) it.error ?: R.string.payment_confirmation_error else null
            )
        }

        if (_uiState.value.hasCheckoutStarted) refreshPaymentStatus(poll = completed)
    }

    fun refreshPaymentStatus(poll: Boolean = false) {
        val current = attempt ?: return
        val state = _uiState.value
        val reservation = state.reservation ?: return
        if (state.isLoading || !isActive(current)) return

        _uiState.update { it.copy(isCheckingPayment = true) }

        statusJob = viewModelScope.launch {
            try {
                repeat(if (poll) 12 else 1) { index ->
                    if (index > 0) delay(5000)

                    val result = request(onError = {}) {
                        paymentRepository.getPaymentStatus(reservation.reservationId, current.token, current.sessionId)
                    }

                    if (!isActive(current)) return@launch

                    val payment = result.dataOrNull()

                    if (payment != null && (payment.reservationId != reservation.reservationId ||
                            payment.bookingReference != reservation.bookingReference ||
                            payment.amount.compareTo(reservation.totalAmount) != 0 ||
                            (_uiState.value.lastPayment != null && _uiState.value.lastPayment?.paymentId != payment.paymentId))) {
                        _uiState.update { it.copy(paymentStatus = RequestStatus.Error(RequestErrorType.INVALID_RESPONSE)) }
                        return@launch
                    }

                    _uiState.update {
                        it.copy(paymentStatus = result, lastPayment = payment ?: it.lastPayment)
                    }

                    if (result is RequestStatus.Error || _uiState.value.isPaymentFinished) return@launch
                }
            } finally {
                if (isActive(current)) _uiState.update {
                    it.copy(isCheckingPayment = false, awaitingConfirmation = false)
                }
            }
        }
    }

    fun recoverCheckout() {
        val key = activeSessionKey ?: return
        if (recoveryJob?.isActive == true || attempt != null) return

        _uiState.update { it.copy(isRecovering = true, recoveryFailed = false, error = null) }

        recoveryJob = viewModelScope.launch {
            var restored = false

            try {
                val stored = sessionStorage.getCheckout()
                if (activeSessionKey != key || getSessionKey(sessionManager.session.value) != key) return@launch

                if (stored != null && stored.sessionKey == key) {
                    val session = sessionManager.session.value

                    attempt = PaymentAttempt(stored.checkoutToken, (session as? StoredSession.Authenticated)?.sessionId, key)
                    _uiState.update {
                        it.copy(
                            hasAttempt = true,
                            hasCheckoutStarted = stored.hasCheckoutStarted,
                            isPersisted = true,
                            reservationStatus = RequestStatus.Success(stored.reservation)
                        )
                    }
                    restored = true
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                if (activeSessionKey == key) _uiState.update { it.copy(recoveryFailed = true, error = R.string.payment_storage_error) }
            } finally {
                if (activeSessionKey == key) _uiState.update { it.copy(isRecovering = false) }
            }

            if (restored) refreshPaymentStatus()
        }
    }

    fun finishCheckout(onFinished: () -> Unit) {
        if (!_uiState.value.isPaymentFinished || _uiState.value.isLoading) return
        clearCheckout(onFinished)
    }

    fun discardCheckout(onDiscarded: () -> Unit) {
        if (_uiState.value.hasCheckoutStarted || _uiState.value.isLoading) return
        clearCheckout(onDiscarded)
    }

    private fun clearCheckout(onFinished: () -> Unit) {
        val current = attempt ?: return
        if (!isActive(current)) return

        _uiState.update { it.copy(isFinishing = true, error = null) }

        storageJob = viewModelScope.launch {
            try {
                sessionStorage.clearCheckout()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                if (isActive(current)) _uiState.update { it.copy(isFinishing = false, error = R.string.payment_storage_error) }
                return@launch
            }

            if (!isActive(current)) return@launch

            storageJob = null
            resetInternal()
            onFinished()
        }
    }

    fun reset() {
        val state = _uiState.value
        if (attempt != null || state.isRecovering) return
        resetInternal()
        _uiState.update { it.copy(recoveryFailed = state.recoveryFailed) }
    }

    private fun resetInternal() {
        reservationJob?.cancel()
        recoveryJob?.cancel()
        statusJob?.cancel()
        storageJob?.cancel()
        reservationJob = null
        recoveryJob = null
        statusJob = null
        storageJob = null
        attempt = null
        pendingRequest = null
        creatingIntent = false
        _uiState.value = PaymentUiState()
    }

    private fun getSessionKey(session: StoredSession?): String? = when (session) {
        StoredSession.Guest -> "guest"
        is StoredSession.Authenticated -> session.sessionId
        null -> null
    }

    private fun isActive(current: PaymentAttempt): Boolean =
        attempt === current && activeSessionKey == current.sessionKey &&
                getSessionKey(sessionManager.session.value) == current.sessionKey

    private fun buildReservationRequest(
        booking: BookingUiState,
        token: String,
        email: String,
        phone: String?
    ): CreateReservationRequest {
        fun segment(flight: Flight, flightType: FlightType) = CreateReservationRequest.Segment(
            fareId = flight.fareId,
            passengers = booking.confirmedPassengers.map { passenger ->
                CreateReservationRequest.PassengerSelection(
                    passengerNumber = passenger.passengerNumber,
                    flightSeatId = booking.seats[flightType].getValue(passenger.passengerNumber)?.flightSeatId,
                    baggageOptionIds = booking.baggages[flightType].getValue(passenger.passengerNumber)
                        .filterNot { it.included || it.price == 0.0 }
                        .map { it.id }
                        .distinct()
                        .sorted()
                )
            }
        )

        return CreateReservationRequest(
            checkoutToken = token,
            contactEmail = email,
            contactPhone = phone,
            adultPassengers = booking.adultPassengers,
            minorPassengers = booking.minorPassengers,
            passengers = booking.confirmedPassengers.map {
                CreateReservationRequest.Passenger(
                    passengerNumber = it.passengerNumber,
                    firstName = it.firstName,
                    lastName = it.lastName,
                    birthDate = it.birthDate,
                    gender = it.gender,
                    nationalityCountry = it.nationalityCountry,
                    documentType = it.documentType,
                    documentNumber = it.documentNumber,
                    issuingCountry = it.issuingCountry,
                    documentExpiryDate = it.documentExpiryDate
                )
            },
            segments = buildList {
                add(segment(requireNotNull(booking.outboundFlight), FlightType.OUTBOUND))
                if (booking.isRoundTrip) add(segment(requireNotNull(booking.inboundFlight), FlightType.INBOUND))
            }
        )
    }
}
