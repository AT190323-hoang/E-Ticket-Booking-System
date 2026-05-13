package com.ticketbooking.e_ticket.service;

import com.ticketbooking.e_ticket.dto.UserDTO;
import com.ticketbooking.e_ticket.dto.RegisterUserRequest;
import com.ticketbooking.e_ticket.dto.LoginRequest;
import com.ticketbooking.e_ticket.dto.UpdateUserRequest;
import java.util.UUID;

public interface UserService {
    UserDTO getUserById(UUID id);
    UserDTO getUserByEmail(String email);
    UserDTO registerUser(RegisterUserRequest request);
    String loginUser(LoginRequest request);
    UserDTO updateUser(UUID id, UpdateUserRequest request);
    void deleteUser(UUID id);
    boolean validateToken(String token);
}
