package com.example.library.auth;

import com.example.library.auth.dto.AuthResponse;
import com.example.library.auth.dto.LoginRequest;
import com.example.library.auth.dto.RegisterRequest;
import com.example.library.auth.dto.UserProfileResponse;
import com.example.library.common.BusinessException;
import com.example.library.security.CustomUserPrincipal;
import com.example.library.security.JwtTokenProvider;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public AuthResponse register(RegisterRequest request) {
        userRepository.findByPhoneNumber(request.phoneNumber()).ifPresent(user -> {
            throw new BusinessException("PHONE_ALREADY_EXISTS", "Phone number already exists", HttpStatus.CONFLICT);
        });

        String passwordHash = passwordEncoder.encode(request.password());
        UserAccount user = userRepository.register(request.phoneNumber(), passwordHash, request.userName(), "USER");
        String token = jwtTokenProvider.createToken(user.userId(), user.phoneNumber(), user.role());
        return new AuthResponse(token, toProfile(user));
    }

    public AuthResponse login(LoginRequest request) {
        UserAccount user = userRepository.findByPhoneNumber(request.phoneNumber())
                .orElseThrow(() -> invalidLogin());

        if (!"ACTIVE".equals(user.status()) || !passwordEncoder.matches(request.password(), user.passwordHash())) {
            throw invalidLogin();
        }

        userRepository.updateLastLoginTime(user.userId());
        String token = jwtTokenProvider.createToken(user.userId(), user.phoneNumber(), user.role());
        return new AuthResponse(token, toProfile(user));
    }

    public UserProfileResponse currentUser(CustomUserPrincipal principal) {
        UserAccount user = userRepository.findByPhoneNumber(principal.getUsername())
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "User not found", HttpStatus.NOT_FOUND));
        return toProfile(user);
    }

    private BusinessException invalidLogin() {
        return new BusinessException("INVALID_LOGIN", "Invalid phone number or password", HttpStatus.UNAUTHORIZED);
    }

    private UserProfileResponse toProfile(UserAccount user) {
        return new UserProfileResponse(user.userId(), user.phoneNumber(), user.userName(), user.role());
    }
}
