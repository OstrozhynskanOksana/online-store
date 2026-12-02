package com.onlinestore.auth.security;

import com.onlinestore.auth.entity.UserEntity;
import com.onlinestore.auth.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class Oauth2LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final AuthService authService;
    private final JwtService jwtService;
    private final String redirectUri;

    public Oauth2LoginSuccessHandler(AuthService authService,
                                     JwtService jwtService,
                                     @Value("${app.oauth2.redirect-uri}") String redirectUri) {
        this.authService = authService;
        this.jwtService = jwtService;
        this.redirectUri = redirectUri;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
        String email = oauth2User.getAttribute("email");
        String providerId = oauth2User.getName();

        UserEntity user = authService.processOauth2User(email, providerId);
        String jwt = jwtService.generateToken(user);

        String targetUrl = UriComponentsBuilder.fromUriString(redirectUri)
                .queryParam("token", jwt)
                .build()
                .toUriString();
        response.sendRedirect(targetUrl);
    }
}
