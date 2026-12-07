package com.ilicitan_airlines.backend.location.dto.user.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import java.math.BigDecimal;

@Builder
@Schema(name = "AirportUserResponse", description = "Datos de un aeropuerto para el usuario")
public record AirportUserResponse(
        @Schema(description = "Identificador del aeropuerto", example = "1")
        Long id,

        @Schema(description = "Código IATA del aeropuerto", example = "HND")
        String iataCode,

        @Schema(description = "Nombre de la ciudad", example = "Tokyo")
        String cityName,

        @Schema(description = "Nombre del aeropuerto", example = "Tokyo Haneda Airport")
        String airportName,

        @Schema(description = "Código ISO del país", example = "JP")
        String countryIsoCode,

        @Schema(description = "URL de la imagen de la ciudad", example = "https://assets.ilicitan-airlines.com/tokyo.webp")
        String cityBannerUrl,

        @Schema(description = "Latitud del aeropuerto", example = "35.5496780")
        BigDecimal latitude,

        @Schema(description = "Longitud del aeropuerto", example = "139.7869580")
        BigDecimal longitude
) {}