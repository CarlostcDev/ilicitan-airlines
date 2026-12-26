package com.ilicitan_airlines.backend.identify.repository;

import com.ilicitan_airlines.backend.identify.entity.AuthAccount;
import com.ilicitan_airlines.backend.identify.enums.AuthAccountProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AuthAccountRepository extends JpaRepository<AuthAccount, Long> {
    Optional<AuthAccount> findByUserAccount_IdAndProvider(Long userId, AuthAccountProvider provider);

    Optional<AuthAccount> findByProviderAndProviderSubject(AuthAccountProvider provider, String providerSubject);

    boolean existsByUserAccount_IdAndProvider(Long userId, AuthAccountProvider provider);
}