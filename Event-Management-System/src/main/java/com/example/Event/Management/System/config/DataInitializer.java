package com.example.Event.Management.System.config;

import com.example.Event.Management.System.entity.User;
import com.example.Event.Management.System.enums.Role;
import com.example.Event.Management.System.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initDefaultUsers(UserRepository userRepository,
                                              PasswordEncoder passwordEncoder) {
        return args -> {
            if (!userRepository.existsByEmail("admin@ems.com")) {
                User admin = User.builder()
                        .fullName("System Admin")
                        .email("admin@ems.com")
                        .password(passwordEncoder.encode("Admin@123"))
                        .roles(Set.of(Role.ADMIN))
                        .build();
                userRepository.save(admin);
            }

            if (!userRepository.existsByEmail("organizer@ems.com")) {
                User organizer = User.builder()
                        .fullName("Default Organizer")
                        .email("organizer@ems.com")
                        .password(passwordEncoder.encode("Organizer@123"))
                        .roles(Set.of(Role.ORGANIZER))
                        .build();
                userRepository.save(organizer);
            }
        };
    }
}

