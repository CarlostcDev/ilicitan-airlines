package com.ilicitan_airlines.backend.information.controller.admin;

import com.ilicitan_airlines.backend.information.dto.admin.request.BoardingPassScanAdminRequest;
import com.ilicitan_airlines.backend.information.dto.admin.response.BoardingPassScanAdminResponse;
import com.ilicitan_airlines.backend.information.service.BoardingPassService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/boarding-passes")
@Tag(name = "Boarding administration", description = "Validación de tarjetas y registro de embarque")
public class BoardingPassAdminController {
    private final BoardingPassService boardingPassService;

    @PostMapping("/scan")
    @Operation(summary = "Registrar el embarque de un pasajero mediante QR", description = "Requiere FLIGHT_ADMIN o SUPER_ADMIN; solo admite tarjetas no utilizadas del vuelo en estado BOARDING", security = @SecurityRequirement(name = "bearerAuth"))
    public BoardingPassScanAdminResponse scan(@Valid @RequestBody BoardingPassScanAdminRequest request) {
        return boardingPassService.scan(request);
    }
}
