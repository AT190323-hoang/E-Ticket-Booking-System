package com.ticketbooking.e_ticket.service.impl;

import com.ticketbooking.e_ticket.dto.UserDTO;
import com.ticketbooking.e_ticket.dto.RegisterUserRequest;
import com.ticketbooking.e_ticket.dto.LoginRequest;
import com.ticketbooking.e_ticket.dto.UpdateUserRequest;
import com.ticketbooking.e_ticket.entity.User;
import com.ticketbooking.e_ticket.exception.AuthenticationException;
import com.ticketbooking.e_ticket.exception.ResourceNotFoundException;
import com.ticketbooking.e_ticket.repository.UserRepository;
import com.ticketbooking.e_ticket.service.UserService;
import com.ticketbooking.e_ticket.util.JwtProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    @Override
    @Cacheable(value = "user", key = "#id")
    public UserDTO getUserById(UUID id) {
        log.debug("Fetching user with id: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return convertToDTO(user);
    }

    @Override
    @Cacheable(value = "userEmail", key = "#email")
    public UserDTO getUserByEmail(String email) {
        log.debug("Fetching user with email: {}", email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        return convertToDTO(user);
    }

    @Override
    @Transactional
    public UserDTO registerUser(RegisterUserRequest request) {
        log.info("Registering new user with email: {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .isActive(true)
                .role(User.UserRole.USER)
                .build();

        User savedUser = userRepository.save(user);
        log.info("User registered successfully: {}", request.getEmail());

        return convertToDTO(savedUser);
    }

    @Override
    public String loginUser(LoginRequest request) {
        log.info("User login attempt for email: {}", request.getEmail());

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AuthenticationException("Invalid credentials"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new AuthenticationException("Invalid credentials");
        }

        if (!user.getIsActive()) {
            throw new AuthenticationException("User account is inactive");
        }

        String token = jwtProvider.generateToken(user.getId(), user.getEmail(), user.getRole().toString());
        log.info("User logged in successfully: {}", request.getEmail());

        return token;
    }

    @Override
    @Transactional
    @CacheEvict(value = {"user", "userEmail"}, allEntries = true)
    public UserDTO updateUser(UUID id, UpdateUserRequest request) {
        log.info("Updating user with id: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        user.setFullName(request.getFullName());
        user.setPhone(request.getPhone());

        User updatedUser = userRepository.save(user);
        return convertToDTO(updatedUser);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"user", "userEmail"}, allEntries = true)
    public void deleteUser(UUID id) {
        log.info("Deleting user with id: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        user.setIsActive(false);
        userRepository.save(user);
    }

    @Override
    public boolean validateToken(String token) {
        try {
            return jwtProvider.validateToken(token);
        } catch (Exception e) {
            log.debug("Token validation failed", e);
            return false;
        }
    }

    private UserDTO convertToDTO(User user) {
        return UserDTO.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .phone(user.getPhone())
                .isActive(user.getIsActive())
                .role(user.getRole().toString())
                .build();
    }
}
