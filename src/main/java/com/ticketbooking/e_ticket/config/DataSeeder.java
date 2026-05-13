package com.ticketbooking.e_ticket.config;

import com.ticketbooking.e_ticket.entity.User;
import com.ticketbooking.e_ticket.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @EventListener(ContextRefreshedEvent.class)
    public void seedData() {
        seedAdminUser();
        seedStandardUser();
    }

    private void seedAdminUser() {
        String adminEmail = "admin@eticket.local";

        if (userRepository.existsByEmail(adminEmail)) {
            return;
        }

        User admin = User.builder()
                .email(adminEmail)
                .password(passwordEncoder.encode("Admin@123"))
                .fullName("System Admin")
                .phone("0900000001")
                .isActive(true)
                .role(User.UserRole.ADMIN)
                .build();

        userRepository.save(admin);
        log.info("Seeded admin account: {}", adminEmail);
    }

    private void seedStandardUser() {
        String userEmail = "user@eticket.local";

        if (userRepository.existsByEmail(userEmail)) {
            return;
        }

        User user = User.builder()
                .email(userEmail)
                .password(passwordEncoder.encode("User@123"))
                .fullName("Sample User")
                .phone("0900000002")
                .isActive(true)
                .role(User.UserRole.USER)
                .build();

        userRepository.save(user);
        log.info("Seeded user account: {}", userEmail);
    }
}