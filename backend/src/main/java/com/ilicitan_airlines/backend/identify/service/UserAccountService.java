package com.ilicitan_airlines.backend.identify.service;

import com.ilicitan_airlines.backend.identify.dto.user.response.UserAccountResponse;
import com.ilicitan_airlines.backend.identify.entity.UserAccount;
import com.ilicitan_airlines.backend.identify.enums.AuthAccountProvider;
import com.ilicitan_airlines.backend.identify.repository.AuthAccountRepository;
import com.ilicitan_airlines.backend.identify.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UserAccountService {
    private final UserAccountRepository userAccountRepository;
    private final AuthAccountRepository authAccountRepository;

    @Transactional(readOnly = true)
    public UserAccountResponse getCurrentUser(Long id) {
        UserAccount user = userAccountRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        return new UserAccountResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhone(),
                user.getProfilePhotoUrl(),
                user.getRole().getCode(),
                authAccountRepository.existsByUserAccount_IdAndProvider(user.getId(), AuthAccountProvider.EMAIL)
        );
    }
}