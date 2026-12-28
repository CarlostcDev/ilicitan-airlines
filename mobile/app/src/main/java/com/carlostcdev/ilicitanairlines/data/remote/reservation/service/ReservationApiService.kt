package com.carlostcdev.ilicitanairlines.data.remote.reservation.service

import com.carlostcdev.ilicitanairlines.data.network.SessionTag
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.request.ApiDataRequest
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.request.CreateReservationRequest
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.request.ReservationAccessRequest
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ApiDataResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.BoardingPassResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.CheckinResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationAccessResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationCancellationResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationCheckoutResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationDetailResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationFlightResponse
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationPageResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Tag

interface ReservationApiService {
    @POST("reservations")
    suspend fun createReservation(
        @Body request: CreateReservationRequest,
        @Tag sessionTag: SessionTag?
    ): ReservationCheckoutResponse

    @GET("reservations")
    suspend fun getReservations(@Query("page") page: Int, @Query("size") size: Int, @Tag sessionTag: SessionTag): ReservationPageResponse

    @POST("reservations/access")
    suspend fun openReservation(@Body request: ReservationAccessRequest): ReservationAccessResponse

    @GET("reservations/{reservationId}")
    suspend fun getReservation(
        @Path("reservationId") reservationId: Long,
        @Header("X-Reservation-Token") accessToken: String?,
        @Tag sessionTag: SessionTag?
    ): ReservationDetailResponse

    @GET("reservations/{reservationId}/flights")
    suspend fun getFlights(
        @Path("reservationId") reservationId: Long,
        @Header("X-Reservation-Token") accessToken: String?,
        @Tag sessionTag: SessionTag?
    ): List<ReservationFlightResponse>

    @GET("reservations/{reservationId}/flights/{segmentId}")
    suspend fun getFlight(
        @Path("reservationId") reservationId: Long,
        @Path("segmentId") segmentId: Long,
        @Header("X-Reservation-Token") accessToken: String?,
        @Tag sessionTag: SessionTag?
    ): ReservationFlightResponse

    @GET("reservations/{reservationId}/tickets/{ticketId}/api-data")
    suspend fun getApiData(
        @Path("reservationId") reservationId: Long,
        @Path("ticketId") ticketId: Long,
        @Header("X-Reservation-Token") accessToken: String?,
        @Tag sessionTag: SessionTag?
    ): ApiDataResponse

    @PUT("reservations/{reservationId}/tickets/{ticketId}/api-data")
    suspend fun updateApiData(
        @Path("reservationId") reservationId: Long,
        @Path("ticketId") ticketId: Long,
        @Body request: ApiDataRequest,
        @Header("X-Reservation-Token") accessToken: String?,
        @Tag sessionTag: SessionTag?
    ): ApiDataResponse

    @GET("reservations/{reservationId}/flights/{segmentId}/checkin")
    suspend fun getCheckin(
        @Path("reservationId") reservationId: Long,
        @Path("segmentId") segmentId: Long,
        @Header("X-Reservation-Token") accessToken: String?,
        @Tag sessionTag: SessionTag?
    ): CheckinResponse

    @POST("reservations/{reservationId}/flights/{segmentId}/checkin")
    suspend fun checkIn(
        @Path("reservationId") reservationId: Long,
        @Path("segmentId") segmentId: Long,
        @Header("X-Reservation-Token") accessToken: String?,
        @Tag sessionTag: SessionTag?
    ): CheckinResponse

    @GET("reservations/{reservationId}/flights/{segmentId}/boarding-passes")
    suspend fun getBoardingPasses(
        @Path("reservationId") reservationId: Long,
        @Path("segmentId") segmentId: Long,
        @Header("X-Reservation-Token") accessToken: String?,
        @Tag sessionTag: SessionTag?
    ): List<BoardingPassResponse>

    @POST("reservations/{reservationId}/cancel")
    suspend fun cancelReservation(
        @Path("reservationId") reservationId: Long,
        @Header("X-Reservation-Token") accessToken: String?,
        @Tag sessionTag: SessionTag?
    ): ReservationCancellationResponse
}
