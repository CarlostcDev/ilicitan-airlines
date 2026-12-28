package com.carlostcdev.ilicitanairlines.util.mappers

import com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response.SeatResponse
import com.carlostcdev.ilicitanairlines.model.Seat
import com.carlostcdev.ilicitanairlines.model.enums.CabinClassType

fun SeatResponse.toSeat(cabinClass: CabinClassType): Seat =
    Seat(
        flightSeatId = id,
        number = number,
        letter = letter,
        cabinClass = cabinClass.name,
        price = price
    )