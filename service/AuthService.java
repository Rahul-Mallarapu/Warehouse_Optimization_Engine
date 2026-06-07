package com.woe.user_service.service;

import com.woe.user_service.jwt.JWTService;
import com.woe.user_service.model.Role;
import com.woe.user_service.model.User;
import com.woe.user_service.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JWTService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JWTService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public String register(User user) {

        if (user.getRole() == null) {
            return "Role is required";
        }

        String role = user.getRole().name().replaceAll("\\s+", "");

        List<String> roleList = Arrays.stream(Role.values())
                .map(Role::name)
                .toList();

        if (!roleList.contains(role)) {
            return "Invalid Role. Try: USER or ADMIN or STAFF or SUPPLIER";
        }

        if (userRepository.findByEmailId(user.getEmailId()).isPresent()) {
            return "User already registered";
        }

        user.setRole(Role.valueOf(role));
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);

        return switch (user.getRole()) {
            case ADMIN -> "Admin registered successfully";
            case STAFF -> "Staff registered successfully";
            case SUPPLIER -> "Supplier registered successfully";
            case USER -> "User registered successfully";
        };
    }

    public String verify(String email, String password) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(userDetails);

        User loggedInUser = userRepository.findByEmailId(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return switch (loggedInUser.getRole()) {
            case ADMIN -> "Admin logged in successfully\n\nToken: " + token;
            case STAFF -> "Staff logged in successfully\n\nToken: " + token;
            case SUPPLIER -> "Supplier logged in successfully\n\nToken: " + token;
            case USER -> "User logged in successfully\n\nToken: " + token;
        };
    }
}