package com.carlostcdev.ilicitanairlines

import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.CommercialFareOptionResponse
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.FlightFareOptionResponse
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.FlightOptionResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.request.CreateReservationRequest
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.BoardingPassResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationAccessResponse
import com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response.SeatMapResponse
import com.carlostcdev.ilicitanairlines.model.Flight
import com.carlostcdev.ilicitanairlines.model.enums.CommercialFareType
import com.carlostcdev.ilicitanairlines.model.enums.TicketStatus
import com.carlostcdev.ilicitanairlines.ui.screens.booking.seats.seatmap.SeatMapUiState
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDateTime

class ReservationContractTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun commercialFareSelectionPreservesFlightAndBaseFare() {
        val basic = CommercialFareOptionResponse(2, CommercialFareType.BASIC, 0.0, 60.0, 120.0, false, false, false, false, false)
        val plus = CommercialFareOptionResponse(3, CommercialFareType.PLUS, 150.0, 210.0, 420.0, true, true, true, true, true)
        val fare = FlightFareOptionResponse(1, "ECONOMY", "Economy", 20, 60.0, 120.0, 7.0, listOf(basic, plus))
        val option = FlightOptionResponse(
            id = 42, flightNumber = "IL123", originIata = "MAD", destinationIata = "ALC",
            departureTime = LocalDateTime.of(2027, 6, 1, 10, 0),
            arrivalTime = LocalDateTime.of(2027, 6, 1, 11, 0),
            durationMinutes = 60, status = "SCHEDULED", aircraftModel = "Airbus A320", fares = listOf(fare)
        )
        val selected = Flight(option, fare, "Madrid", "Alicante").withCommercialFare(plus.id)

        assertEquals(42L, selected.id)
        assertEquals(1L, selected.fareId)
        assertEquals(3L, selected.commercialFareId)
        assertEquals(420.0, selected.totalPrice, 0.0)
        assertEquals(2, selected.commercialFares.size)
    }

    @Test
    fun physicalSeatContractAndAvailability() {
        val map = json.decodeFromString<SeatMapResponse>(
            """{"minRow":1,"maxRow":2,"maxColumn":"B","seats":[
                {"seatId":8,"number":1,"letter":"A","value":"1A","price":0,"available":true},
                {"seatId":9,"number":1,"letter":"B","value":"1B","price":0,"available":false},
                {"seatId":10,"number":2,"letter":"A","value":"2A","price":0,"available":true}
            ]}"""
        )
        val state = SeatMapUiState(RequestStatus.Success(map), excludedSeatIds = setOf(10L))
        assertEquals(listOf(8L), state.availableSeats.map { it.id })
        assertEquals(0.0, map.price, 0.0)

        val segment = CreateReservationRequest.Segment(1L, 3L, listOf(CreateReservationRequest.PassengerSelection(1, 8L, emptyList())))
        val payload = json.parseToJsonElement(json.encodeToString(segment)).jsonObject
        assertEquals("3", payload.getValue("commercialFareId").jsonPrimitive.content)
        assertTrue(payload.toString().contains("\"seatId\":8"))
        assertFalse(payload.toString().contains("flightSeatId"))
    }

    @Test
    fun reservationTokenUsesUtcInstant() {
        val access = json.decodeFromString<ReservationAccessResponse>(
            """{"reservationId":42,"accessToken":"test-token","expiresAt":"2027-06-01T12:00:00Z"}"""
        )
        assertEquals(42L, access.reservationId)
        assertEquals(Instant.parse("2027-06-01T12:00:00Z"), access.expiresAt)
    }

    @Test
    fun boardingPassKeepsExactPayloadAndStatus() {
        val pass = json.decodeFromString<BoardingPassResponse>(
            """{"id":1,"ticketId":2,"passengerName":"ALEX MARTIN","bookingReference":"Q7K9MP",
                "flightId":42,"flightNumber":"IL123","originIata":"MAD","destinationIata":"ALC",
                "departureUtc":"2027-06-01T10:00:00Z","cabinClassCode":"ECONOMY","seatNumber":"1A",
                "qrPayload":"M1MARTIN/ALEX                   ","status":"CHECKED_IN","issuedAtUtc":"2027-05-30T10:00:00Z"}"""
        )
        assertEquals("M1MARTIN/ALEX                   ", pass.qrPayload)
        assertEquals(TicketStatus.CHECKED_IN, pass.status)
    }
}
