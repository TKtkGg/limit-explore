package com.example.backend.controller;

import java.util.Map;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.web.context.SecurityContextRepository;

import com.example.backend.dto.LoginRequest;
import com.example.backend.service.AuthService;
import com.example.backend.service.UserPrincipal;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@RestController
public class LoginController {
    private final AuthService authService;
    private final SecurityContextRepository securityContextRepository;

    public LoginController(
        AuthService authService,
        SecurityContextRepository securityContextRepository
    ) {
        this.authService = authService;
        this.securityContextRepository = securityContextRepository;
    }

    @PostMapping("/auth/login")
    public ResponseEntity<Map<String, String>> login(
        @RequestBody @Valid LoginRequest loginRequest,
        HttpServletRequest request,
        HttpServletResponse response
    ) {
        UserPrincipal principal = authService.authenticate(loginRequest);

        UsernamePasswordAuthenticationToken authentication = 
            new UsernamePasswordAuthenticationToken(
                principal, null, principal.getAuthorities()
            );
        
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        
        request.getSession(true);
        request.changeSessionId();

        securityContextRepository.saveContext(context, request, response);

        return ResponseEntity.ok(Map.of("message", "ok"));
    }

    @GetMapping("/auth/user")
    public ResponseEntity<?> user(@AuthenticationPrincipal UserPrincipal principal) {
        if (principal == null) {
            return ResponseEntity.ok(Map.of("authenticated", false));
        }

        return ResponseEntity.ok(Map.of(
            "authenticated", true,
            "email", principal.getEmail()
        ));
    }

    @PostMapping("/auth/logout")
    public Map<String, String> logout(HttpServletRequest request, HttpServletResponse response) {
        SecurityContextHolder.clearContext();

        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        return Map.of("message", "ok");
    }
}
