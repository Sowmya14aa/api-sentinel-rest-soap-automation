package com.apisentinel.app.service;

import com.apisentinel.app.dto.LoginRequest;
import com.apisentinel.app.dto.LoginResponse;
import com.apisentinel.app.dto.UserProfileResponse;
import com.apisentinel.app.entity.UserAccount;
import com.apisentinel.app.exception.ResourceNotFoundException;
import com.apisentinel.app.repository.UserAccountRepository;
import com.apisentinel.app.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserAccountRepository userRepo;
    private final JwtService jwtService;

    public AuthService(
            AuthenticationManager authenticationManager,
            UserAccountRepository userRepo,
            JwtService jwtService
    ) {
        this.authenticationManager = authenticationManager;
        this.userRepo = userRepo;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().trim(), request.password())
        );
        UserAccount user = userRepo.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new ResourceNotFoundException("User account not found"));

        String token = jwtService.generateToken(user.getEmail(), user.getRole().name());
        return new LoginResponse(token, "Bearer", jwtService.getExpirationMs(), toProfile(user));
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUser(String email) {
        UserAccount user = userRepo.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found"));
        return toProfile(user);
    }

    private UserProfileResponse toProfile(UserAccount user) {
        return new UserProfileResponse(user.getId(), user.getEmail(), user.getFullName(), user.getRole().name());
    }
}
