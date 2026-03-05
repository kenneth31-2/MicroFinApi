package com.example.microFin.services.impl;

import com.example.microFin.dto.request.AuthRequest;
import com.example.microFin.dto.response.Responses.AuthResponse;
import com.example.microFin.dto.response.Responses.UserResponse;
import com.example.microFin.entity.Token;
import com.example.microFin.entity.User;
import com.example.microFin.exception.BusinessException;
import com.example.microFin.repositories.TokenRepository;
import com.example.microFin.repositories.UserRepository;
import com.example.microFin.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final TokenRepository tokenRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthResponse login(AuthRequest.Login request) {
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        if (!user.isEnabled()) {
            throw new BadCredentialsException("Account is disabled");
        }

        String accessToken = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);
        revokeAllUserTokens(user);
        saveToken(user, accessToken);
        return new AuthResponse(accessToken, refreshToken, toUserResponse(user));
    }

    public AuthResponse refreshToken(String refreshToken) {
        String username = jwtService.extractUsername(refreshToken);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> BusinessException.notFound("User not found"));
        if (!jwtService.isTokenValid(refreshToken, user)) {
            throw BusinessException.badRequest("Invalid refresh token");
        }
        String accessToken = jwtService.generateToken(user);
        revokeAllUserTokens(user);
        saveToken(user, accessToken);
        return new AuthResponse(accessToken, refreshToken, toUserResponse(user));
    }

    @Transactional
    public UserResponse createUser(AuthRequest.CreateUser request) {
        if (userRepository.existsByEmail(request.email())) {
            throw BusinessException.conflict("Email already in use");
        }
        if (userRepository.existsByUsername(request.username())) {
            throw BusinessException.conflict("Username already in use");
        }
        User user = User.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .role(request.role())
                .extraPermissions(request.extraPermissions() != null ? new HashSet<>(request.extraPermissions()) : new HashSet<>())
                .build();
        return toUserResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse updateUser(Long userId, AuthRequest.UpdateUser request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> BusinessException.notFound("User not found"));
        if (request.firstName() != null) user.setFirstName(request.firstName());
        if (request.lastName() != null) user.setLastName(request.lastName());
        if (request.email() != null) {
            if (userRepository.existsByEmail(request.email()) && !user.getEmail().equals(request.email())) {
                throw BusinessException.conflict("Email already in use");
            }
            user.setEmail(request.email());
        }
        if (request.role() != null) user.setRole(request.role());
        if (request.extraPermissions() != null) user.setExtraPermissions(new HashSet<>(request.extraPermissions()));
        if (request.enabled() != null) user.setEnabled(request.enabled());
        return toUserResponse(userRepository.save(user));
    }

    @Transactional
    public void changePassword(String username, AuthRequest.ChangePassword request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> BusinessException.notFound("User not found"));
        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw BusinessException.badRequest("Current password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        revokeAllUserTokens(user);
    }

    public Page<UserResponse> getUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::toUserResponse);
    }

    public UserResponse getUserById(Long id) {
        return userRepository.findById(id)
                .map(this::toUserResponse)
                .orElseThrow(() -> BusinessException.notFound("User not found"));
    }

    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw BusinessException.notFound("User not found");
        }
        userRepository.deleteById(id);
    }

    private void revokeAllUserTokens(User user) {
        var tokens = tokenRepository.findAllValidTokensByUser(user.getId());
        if (!tokens.isEmpty()) {
            tokens.forEach(t -> { t.setExpired(true); t.setRevoked(true); });
            tokenRepository.saveAll(tokens);
        }
    }

    private void saveToken(User user, String jwtToken) {
        tokenRepository.save(Token.builder()
                .user(user)
                .token(jwtToken)
                .expired(false)
                .revoked(false)
                .expiresAt(LocalDateTime.now().plusDays(1))
                .build());
    }

    public UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.getId(), user.getFirstName(), user.getLastName(),
                user.getEmail(), user.getUsername(), user.getRole(),
                user.getExtraPermissions(), user.isEnabled(), user.getCreatedAt()
        );
    }
}