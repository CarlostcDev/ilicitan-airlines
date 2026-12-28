package com.ilicitan_airlines.backend.information.controller.user;

import io.swagger.v3.oas.annotations.Operation;

import com.ilicitan_airlines.backend.information.dto.user.response.BaggageOptionResponse;
import com.ilicitan_airlines.backend.information.service.BaggageOptionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/baggage-options")
@Tag(name = "Baggage Options", description = "Obtaining and using baggage options")
public class BaggageOptionController {
    private final BaggageOptionService baggageOptionService;

    @GetMapping
    @Operation(summary = "Consultar las opciones activas de equipaje y sus precios")
    public ResponseEntity<List<BaggageOptionResponse>> findAllActiveBaggageOptions() {
        return ResponseEntity.ok(baggageOptionService.findAllActiveBaggageOptions());
    }
}
