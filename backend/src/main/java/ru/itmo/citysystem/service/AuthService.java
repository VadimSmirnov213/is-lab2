package ru.itmo.citysystem.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.citysystem.domain.AppUser;
import ru.itmo.citysystem.domain.Role;
import ru.itmo.citysystem.dto.AuthResponse;
import ru.itmo.citysystem.dto.LoginRequest;
import ru.itmo.citysystem.dto.RegisterRequest;
import ru.itmo.citysystem.error.ApiException;
import ru.itmo.citysystem.repository.AppUserRepository;
import ru.itmo.citysystem.security.JwtService;
import ru.itmo.citysystem.security.UserPrincipal;

@Service
public class AuthService {
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, JwtService jwtService) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String username = request.username().trim();
        if (username.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Username is required.");
        }
        if (appUserRepository.existsByUsernameIgnoreCase(username)) {
            throw new ApiException(HttpStatus.CONFLICT, "Username is already taken.");
        }
        AppUser user = appUserRepository.save(new AppUser(
                username,
                passwordEncoder.encode(request.password()),
                Role.USER
        ));
        return tokenFor(user);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username().trim(), request.password()));
        AppUser user = appUserRepository.findByUsernameIgnoreCase(request.username().trim())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials."));
        return tokenFor(user);
    }

    public AuthResponse me(UserPrincipal principal) {
        return new AuthResponse(
                jwtService.createToken(principal.getUsername(), principal.getRole()),
                principal.getUsername(),
                principal.getRole().name()
        );
    }

    private AuthResponse tokenFor(AppUser user) {
        return new AuthResponse(
                jwtService.createToken(user.getUsername(), user.getRole()),
                user.getUsername(),
                user.getRole().name()
        );
    }
}
