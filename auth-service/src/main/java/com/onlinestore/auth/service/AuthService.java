package com.onlinestore.auth.service;

import com.onlinestore.auth.dto.AuthDtoResponse;
import com.onlinestore.auth.dto.LoginDtoRequest;
import com.onlinestore.auth.dto.RegisterDtoRequest;
import com.onlinestore.auth.entity.AuthProvider;
import com.onlinestore.auth.entity.MembershipTier;
import com.onlinestore.auth.entity.Role;
import com.onlinestore.auth.entity.UserEntity;
import com.onlinestore.auth.event.AuthEventPublisher;
import com.onlinestore.auth.exception.EmailAlreadyExistsException;
import com.onlinestore.auth.exception.InvalidCredentialsException;
import com.onlinestore.auth.repository.UserRepository;
import com.onlinestore.auth.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthEventPublisher eventPublisher;

    @Transactional
    public AuthDtoResponse register(RegisterDtoRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException(request.email());
        }

        UserEntity entity = new UserEntity();
        entity.setEmail(request.email());
        entity.setPassword(passwordEncoder.encode(request.password()));
        entity.setRole(Role.USER);
        entity.setTier(MembershipTier.REGULAR);
        entity.setProvider(AuthProvider.LOCAL);

        UserEntity saved = userRepository.save(entity);
        eventPublisher.publishUserRegistered(saved);

        return new AuthDtoResponse(saved.getEmail(), jwtService.generateToken(saved));
    }

    @Transactional(readOnly = true)
    public AuthDtoResponse login(LoginDtoRequest request) {
        UserEntity entity = userRepository.findByEmail(request.email())
                .orElseThrow(InvalidCredentialsException::new);

        if (entity.getPassword() == null
                || !passwordEncoder.matches(request.password(), entity.getPassword())) {
            throw new InvalidCredentialsException();
        }

        return new AuthDtoResponse(entity.getEmail(), jwtService.generateToken(entity));
    }

    @Transactional
    public UserEntity processOauth2User(String email, String providerId) {
        return userRepository.findByProviderAndProviderId(AuthProvider.GOOGLE, providerId)
                .or(() -> userRepository.findByEmail(email))
                .orElseGet(() -> registerOauth2User(email, providerId));
    }

    private UserEntity registerOauth2User(String email, String providerId) {
        UserEntity entity = new UserEntity();
        entity.setEmail(email);
        entity.setProvider(AuthProvider.GOOGLE);
        entity.setProviderId(providerId);

        UserEntity saved = userRepository.save(entity);
        eventPublisher.publishUserRegistered(saved);
        return saved;
    }
}
