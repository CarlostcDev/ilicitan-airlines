package com.ilicitan_airlines.backend.information.service;

import com.ilicitan_airlines.backend.information.dto.admin.request.BaggageOptionUpdateAdminRequest;
import com.ilicitan_airlines.backend.information.dto.admin.response.BaggageOptionAdminResponse;
import com.ilicitan_airlines.backend.information.dto.user.response.BaggageOptionResponse;
import com.ilicitan_airlines.backend.information.entity.BaggageOption;
import com.ilicitan_airlines.backend.information.enums.BaggageStatus;
import com.ilicitan_airlines.backend.information.enums.BaggageType;
import com.ilicitan_airlines.backend.information.repository.BaggageOptionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BaggageOptionService {
    private final BaggageOptionRepository baggageOptionRepository;

    @Transactional(readOnly = true)
    public List<BaggageOptionResponse> findAllActiveBaggageOptions() {
        return baggageOptionRepository.findAllByStatusOrderByIdAsc(BaggageStatus.ACTIVE).stream()
                .map(bo -> BaggageOptionResponse.builder()
                        .id(bo.getId())
                        .name(bo.getName())
                        .type(bo.getType())
                        .weight(bo.getWeight())
                        .length(bo.getLength())
                        .width(bo.getWidth())
                        .height(bo.getHeight())
                        .price(bo.getPrice())
                        .build())
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BaggageOptionAdminResponse> getAllBaggageOption() {
        return baggageOptionRepository.findAll().stream()
                .map(bo -> BaggageOptionAdminResponse.builder()
                        .id(bo.getId())
                        .name(bo.getName())
                        .type(bo.getType())
                        .weight(bo.getWeight())
                        .length(bo.getLength())
                        .width(bo.getWidth())
                        .height(bo.getHeight())
                        .price(bo.getPrice())
                        .status(bo.getStatus())
                        .createdAt(bo.getCreatedAt())
                        .updatedAt(bo.getUpdatedAt())
                        .build())
                .toList();
    }

    @Transactional
    public void updateBaggageOption(Long id, BaggageOptionUpdateAdminRequest request) {
        BaggageOption baggageOption = baggageOptionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No se ha encontrado el equipaje " + id));

        if (baggageOption.getType() == BaggageType.PERSONAL_ITEM) {
            if ((request.type() != null && request.type() != BaggageType.PERSONAL_ITEM)
                    || (request.status() != null && request.status() != BaggageStatus.ACTIVE)
                    || (request.weight() != null && request.weight().compareTo(BigDecimal.valueOf(7)) != 0)
                    || (request.price() != null && request.price().signum() != 0)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La mochila básica debe ser gratuita, de 7 kg y estar activa");
            }
        } else if (request.type() == BaggageType.PERSONAL_ITEM || (request.price() != null && request.price().signum() <= 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El equipaje adicional debe tener un precio positivo");
        }

        baggageOption.updateBaggageOption(
                request.name(),
                request.type(),
                request.weight(),
                request.length(),
                request.width(),
                request.height(),
                request.price(),
                request.status()
        );
    }
}
