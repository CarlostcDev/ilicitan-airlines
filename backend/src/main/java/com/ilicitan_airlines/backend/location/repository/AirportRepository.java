package com.ilicitan_airlines.backend.location.repository;

import com.ilicitan_airlines.backend.location.dto.user.response.AirportUserResponse;
import com.ilicitan_airlines.backend.location.entity.Airport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AirportRepository extends JpaRepository<Airport, Long> {
    @Query("""
    SELECT new com.ilicitan_airlines.backend.location.dto.user.response.AirportUserResponse(
        a.id, a.iataCode, c.name, a.name, co.isoCode, c.bannerCityUrl, a.latitude, a.longitude
    ) FROM Airport a JOIN a.city c JOIN c.country co
    WHERE a.status = 'ACTIVE' AND EXISTS (
            SELECT 1 FROM Flight f WHERE f.origin = a AND f.status NOT IN ('CANCELLED', 'BOARDING')
    ) ORDER BY c.name ASC
    """)
    List<AirportUserResponse> findAllActiveDepartureAirports();

    @Query("""
    SELECT new com.ilicitan_airlines.backend.location.dto.user.response.AirportUserResponse(
        a.id, a.iataCode, c.name, a.name, co.isoCode, c.bannerCityUrl, a.latitude, a.longitude
    ) FROM Airport a JOIN a.city c JOIN c.country co
    WHERE a.status = 'ACTIVE' AND EXISTS (
        SELECT 1 FROM Flight f WHERE f.origin.id = :originId AND f.destination.id = a.id AND f.status NOT IN ('CANCELLED', 'BOARDING')
    ) ORDER BY c.name ASC
    """)
    List<AirportUserResponse> findAllActiveArrivalAirports(@Param("originId") Long originId);

    Optional<Airport> findByIataCode(String iataCode);
}