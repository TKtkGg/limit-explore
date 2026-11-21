package com.example.backend.service;

import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.backend.dto.LoginRequest;
import com.example.backend.dto.RegisterRequest;
import com.example.backend.entity.User;
import com.example.backend.exception.DuplicateEmailException;
import com.example.backend.exception.InvalidCredentialsException;
import com.example.backend.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service 
public class AuthService {
    private final UserService userService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
        UserService userService,
        UserRepository userRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    public UserPrincipal authenticate(LoginRequest request) {
        String email = normalizeEmail(request.getEmail());

        User user = userService.findByEmail(email);
        if (user == null ||
            !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        return new UserPrincipal(user);
    }

    @Transactional 
    public void register(RegisterRequest request) {
        String email = normalizeEmail(request.getEmail());

        if (userService.findByEmail(email) != null) {
            throw new DuplicateEmailException();
        }

        User user = new User();
        user.setUsername(request.getUsername().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        userRepository.save(user);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
