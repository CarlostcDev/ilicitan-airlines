package com.carlostcdev.ilicitanairlines.data.remote.seat

import com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response.SeatResponse
import com.carlostcdev.ilicitanairlines.model.Seat
import com.carlostcdev.ilicitanairlines.model.enums.CabinClassType

fun SeatResponse.toSeat(cabinClass: CabinClassType, price: Double): Seat =
    Seat(
        flightSeatId = id,
        number = number,
        letter = letter,
        cabinClass = cabinClass.name,
        price = price
    )