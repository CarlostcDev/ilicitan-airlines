package com.ilicitan_airlines.backend.identify.controller.user;

import com.ilicitan_airlines.backend.identify.dto.user.response.UserAccountResponse;
import com.ilicitan_airlines.backend.identify.service.UserAccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/user-accounts")
@Tag(name = "User Accounts", description = "User account use and management")
public class UserAccountController {
    private final UserAccountService userAccountService;

    @GetMapping("/me")
    @Operation(summary = "Obtener la cuenta del usuario autenticado")
    public UserAccountResponse getMe(@AuthenticationPrincipal Jwt jwt) {
        String subject = jwt.getSubject();
        if (subject == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        return userAccountService.getCurrentUser(Long.valueOf(subject));
    }
}