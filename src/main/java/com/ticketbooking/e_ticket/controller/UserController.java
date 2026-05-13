package com.ticketbooking.e_ticket.controller;

import com.ticketbooking.e_ticket.dto.*;
import com.ticketbooking.e_ticket.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<UserDTO> registerUser(@Valid @RequestBody RegisterUserRequest request) {
        log.info("Registering new user with email: {}", request.getEmail());
        UserDTO userDTO = userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(userDTO);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> loginUser(@Valid @RequestBody LoginRequest request) {
        log.info("User login attempt for email: {}", request.getEmail());
        String token = userService.loginUser(request);
        UserDTO userDTO = userService.getUserByEmail(request.getEmail());
        LoginResponse response = LoginResponse.builder()
                .token(token)
                .user(userDTO)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<UserDTO> getUserProfile(@PathVariable UUID id) {
        log.info("Fetching user profile for id: {}", id);
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PutMapping("/profile/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<UserDTO> updateUserProfile(@PathVariable UUID id, @Valid @RequestBody UpdateUserRequest request) {
        log.info("Updating user profile for id: {}", id);
        return ResponseEntity.ok(userService.updateUser(id, request));
    }

    @DeleteMapping("/profile/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> deleteUserAccount(@PathVariable UUID id) {
        log.info("Deleting user account for id: {}", id);
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
