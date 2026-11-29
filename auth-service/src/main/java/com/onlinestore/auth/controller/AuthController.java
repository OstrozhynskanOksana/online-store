package com.onlinestore.auth.controller;

import com.onlinestore.auth.dto.AuthDtoResponse;
import com.onlinestore.auth.dto.LoginDtoRequest;
import com.onlinestore.auth.dto.RegisterDtoRequest;
import com.onlinestore.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthDtoResponse> register(
            @Valid @RequestBody RegisterDtoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthDtoResponse> login(@Valid @RequestBody LoginDtoRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
