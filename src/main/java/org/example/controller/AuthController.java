package org.example.controller;

import org.example.controller.dto.LoginRequest;
import org.example.controller.dto.LogoutRequest;
import org.example.controller.dto.RefreshRequest;
import org.example.controller.dto.TokenResponse;
import org.example.service.AuthService;
import org.example.service.JwtService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/api/token")
@RestController
public class AuthController {
    private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;

    private final AuthService authService;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @PostMapping
    public TokenResponse login(@RequestBody LoginRequest login) {
        var auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(login.username(), login.password())
        );

        UserDetails userDetails = (UserDetails) auth.getPrincipal();

        String accessToken = jwtService.generateAccessToken(userDetails);

        String refreshToken = jwtService.generateRefreshToken(userDetails);

        return new TokenResponse(accessToken, refreshToken);
    }

    @PostMapping("/refresh")
    public TokenResponse refresh(@RequestBody RefreshRequest request) {
        String refreshToken = request.refreshToken();

        return authService.refreshToken(refreshToken);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION) String authorization,
            @RequestBody LogoutRequest request
    ) {
        String accessToken = authorization.substring(7);

        if (accessToken != null) {
            jwtService.invalidateToken(accessToken);
        }

        jwtService.invalidateToken(request.refreshToken());

        return ResponseEntity.noContent().build();
    }

}
