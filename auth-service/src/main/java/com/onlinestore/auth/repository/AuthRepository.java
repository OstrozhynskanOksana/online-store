package com.onlinestore.auth.repository;

import com.onlinestore.auth.entity.AuthEntity;
import com.onlinestore.auth.entity.AuthProvider;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthRepository extends JpaRepository<AuthEntity, Long> {
    Optional<AuthEntity> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<AuthEntity> findByProviderAndProviderId(AuthProvider provider, String providerId);
}
