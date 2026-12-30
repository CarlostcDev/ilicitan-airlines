package com.carlostcdev.ilicitanairlines.ui.screens.reservations.reservationdetail

import com.carlostcdev.ilicitanairlines.data.remote.airport.dto.response.AirportResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.request.ApiDataRequest
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ApiDataResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.CheckinResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationCancellationResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationDetailResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationFlightResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.TicketResponse
import com.carlostcdev.ilicitanairlines.model.enums.FlightStatus
import com.carlostcdev.ilicitanairlines.model.enums.PassengerType
import com.carlostcdev.ilicitanairlines.model.enums.PaymentStatus
import com.carlostcdev.ilicitanairlines.model.enums.ReservationFlightStatus
import com.carlostcdev.ilicitanairlines.model.enums.ReservationStatus
import com.carlostcdev.ilicitanairlines.model.enums.TicketStatus
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import java.time.Instant
import java.time.LocalDate
import java.time.Period
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.Locale

enum class CheckinWindow {
    UPCOMING, OPEN, CLOSED, UNAVAILABLE, COMPLETED
}

data class ReservationDetailUiState(
    val detailStatus: RequestStatus<ReservationDetailResponse> = RequestStatus.Idle,
    val selectedSegmentId: Long? = null,
    val checkinStatus: RequestStatus<CheckinResponse> = RequestStatus.Idle,
    val apiDataStatus: RequestStatus<ApiDataResponse> = RequestStatus.Idle,
    val apiUpdateStatus: RequestStatus<ApiDataResponse> = RequestStatus.Idle,
    val reviewStatus: RequestStatus<List<ApiDataResponse>> = RequestStatus.Idle,
    val cancellationStatus: RequestStatus<ReservationCancellationResponse> = RequestStatus.Idle,
    val removeStatus: RequestStatus<Unit> = RequestStatus.Idle,
    val savedLocally: Boolean = false,
    val isRefreshing: Boolean = false,
    val refreshError: RequestStatus.Error? = null,
    val now: Instant = Instant.now(),
    val airports: Map<String, AirportResponse> = emptyMap()
) {
    val detail get() = detailStatus.dataOrNull()
    val reservation get() = detail?.reservation
    val flights get() = reservation?.flights.orEmpty().sortedBy { it.segmentNumber }
    val passengers get() = detail?.passengers.orEmpty().sortedBy { it.passengerNumber }
    val tickets get() = detail?.tickets.orEmpty()
    val nextFlight get() = flights.firstOrNull { !isUsed(it) }
    val selectedFlight get() = flights.firstOrNull { it.id == selectedSegmentId }
    val flightTickets get() = tickets.filter { it.reservationFlightId == selectedSegmentId }
    val apiData get() = apiDataStatus.dataOrNull()
    val checkin get() = checkinStatus.dataOrNull()?.takeIf { it.reservationFlightId == selectedSegmentId }
    val boardingPasses get() = checkin?.boardingPasses.orEmpty().filter { it.status == TicketStatus.CHECKED_IN || it.status == TicketStatus.BOARDED }
    val completed get() = reservation?.status == ReservationStatus.COMPLETED ||
            (flights.isNotEmpty() && flights.all(::isUsed))
    val checkedIn get() = selectedFlight?.let(::isCheckedIn) == true || checkin?.completed == true
    val checkinWindow get() = selectedFlight?.let { windowAt(it) } ?: CheckinWindow.UNAVAILABLE
    val reviewData get() = reviewStatus.dataOrNull().orEmpty()
    val refundableAmount get() = flights.filter { it.refundable }.sumOf { it.priceAmount }
    val isLoading get() = isRefreshing || listOf(detailStatus, checkinStatus, apiDataStatus, apiUpdateStatus,
        reviewStatus, cancellationStatus, removeStatus).any { it == RequestStatus.Loading }
    val canCheckIn get() = !isLoading && refreshError == null && checkinWindow == CheckinWindow.OPEN && checkin?.available == true
    val hasDuplicateDocuments get() = reviewData.mapNotNull { data ->
        data.documentNumber?.let { Triple(data.issuingCountry, data.documentType, it.trim().uppercase(Locale.ROOT)) }
    }.let { it.size != it.toSet().size }
    val canConfirmCheckin get() = canCheckIn && reviewStatus is RequestStatus.Success && !hasDuplicateDocuments &&
            flightTickets.isNotEmpty() && selectedFlight?.let { flight ->
        flightTickets.all { ticket -> reviewData.any { it.ticketId == ticket.id && isValidApiData(it, flight, now) } }
    } == true

    val cancellable get() = !isLoading && refreshError == null && canCancelAt(now)

    fun isUsed(flight: ReservationFlightResponse): Boolean {
        val segmentTickets = tickets.filter { it.reservationFlightId == flight.id }
        return flight.status == ReservationFlightStatus.COMPLETED ||
                segmentTickets.isNotEmpty() && segmentTickets.all { it.status == TicketStatus.BOARDED }
    }

    fun isCheckedIn(flight: ReservationFlightResponse): Boolean {
        val segmentTickets = tickets.filter { it.reservationFlightId == flight.id }
        return flight.checkedIn || segmentTickets.isNotEmpty() && segmentTickets.all {
            it.status == TicketStatus.CHECKED_IN || it.status == TicketStatus.BOARDED
        }
    }

    fun windowAt(flight: ReservationFlightResponse, time: Instant = now): CheckinWindow = when {
        isCheckedIn(flight) || isUsed(flight) -> CheckinWindow.COMPLETED
        reservation?.status != ReservationStatus.CONFIRMED || flight.status != ReservationFlightStatus.CONFIRMED ||
                flight.flightStatus !in setOf(FlightStatus.SCHEDULED, FlightStatus.DELAYED) ||
                tickets.filter { it.reservationFlightId == flight.id }.let { it.isEmpty() || it.any { ticket -> ticket.status != TicketStatus.CONFIRMED } } -> CheckinWindow.UNAVAILABLE
        time.isBefore(flight.checkinOpensAtUtc.toInstant()) -> CheckinWindow.UPCOMING
        !time.isBefore(flight.checkinClosesAtUtc.toInstant()) -> CheckinWindow.CLOSED
        else -> CheckinWindow.OPEN
    }

    fun canEditApiData(ticket: TicketResponse, time: Instant = now): Boolean {
        val flight = flights.firstOrNull { it.id == ticket.reservationFlightId } ?: return false
        return reservation?.status == ReservationStatus.CONFIRMED && ticket.status == TicketStatus.CONFIRMED &&
                flight.flightStatus in setOf(FlightStatus.SCHEDULED, FlightStatus.DELAYED) &&
                time.isBefore(flight.scheduledDepartureUtc.toInstant())
    }

    fun canCancelAt(time: Instant): Boolean = cancellationStatus !is RequestStatus.Success && detail?.cancellable == true && detail?.paymentStatus == PaymentStatus.COMPLETED &&
            reservation?.status == ReservationStatus.CONFIRMED && flights.isNotEmpty() && tickets.isNotEmpty() &&
            tickets.all { it.status == TicketStatus.CONFIRMED } && flights.all {
        !isCheckedIn(it) && it.status == ReservationFlightStatus.CONFIRMED &&
                it.flightStatus !in setOf(FlightStatus.DEPARTED, FlightStatus.ARRIVED) &&
                time.isBefore((it.estimatedDepartureUtc ?: it.scheduledDepartureUtc).toInstant())
    }
}

internal val ReservationFlightResponse.departureDate: LocalDate
    get() = scheduledDepartureUtc.atZoneSameInstant(ZoneId.of(originTimezone)).toLocalDate()

internal val ReservationFlightResponse.arrivalDate: LocalDate
    get() = (estimatedArrivalUtc ?: scheduledArrivalUtc).atZoneSameInstant(ZoneId.of(destinationTimezone)).toLocalDate()

private val countryCodes = Locale.getISOCountries().toSet()

internal fun isValidApiData(data: ApiDataResponse, flight: ReservationFlightResponse, now: Instant): Boolean =
    data.documentType != null && !data.documentNumber.isNullOrBlank() && data.documentNumber.length <= 50 &&
            data.issuingCountry?.let(countryCodes::contains) == true && data.nationalityCountry?.let(countryCodes::contains) == true &&
            data.documentExpiryDate?.isBefore(flight.arrivalDate) == false && data.gender != null &&
            data.birthDate?.let { !it.isAfter(flight.departureDate) && !it.isAfter(now.atOffset(ZoneOffset.UTC).toLocalDate()) } == true

internal fun isValidApiData(request: ApiDataRequest, original: ApiDataResponse, flight: ReservationFlightResponse, now: Instant): Boolean =
    isValidApiData(ApiDataResponse(original.ticketId, request.documentType, request.documentNumber, request.issuingCountry,
        request.nationalityCountry, request.documentExpiryDate, request.birthDate, request.gender, original.editable), flight, now) &&
            (original.birthDate?.let { (Period.between(it, flight.departureDate).years >= PassengerType.MIN_ADULT_AGE) ==
                    (Period.between(request.birthDate, flight.departureDate).years >= PassengerType.MIN_ADULT_AGE) } ?: true)
