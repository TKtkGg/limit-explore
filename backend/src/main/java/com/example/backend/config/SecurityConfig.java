package com.example.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.context.DelegatingSecurityContextRepository;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;

import com.example.backend.service.GameRateLimiter;

import jakarta.servlet.DispatcherType;

import org.springframework.security.config.Customizer;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean 
    public SecurityContextRepository securityContextRepository() {
        return new DelegatingSecurityContextRepository(
            new RequestAttributeSecurityContextRepository(),
            new HttpSessionSecurityContextRepository()
        );
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
        HttpSecurity http,
        SecurityContextRepository securityContextRepository,
        GameRateLimiter gameRateLimiter
    ) throws Exception {
        http
            .securityContext(context -> context
                .securityContextRepository(securityContextRepository)
            )
            // 制限超過リクエストをControllerまで進ませないため、
            // AuthorizationFilter より先に GameRateLimitFilter を検証する
            .addFilterBefore(
                new GameRateLimitFilter(gameRateLimiter),
                AuthorizationFilter.class
            )
            .authorizeHttpRequests(authorizeHttpRequests -> authorizeHttpRequests
                // ゲストでも遊べる（ゲーム進行・閲覧）
                .requestMatchers(
                    "/auth/**",
                    "/start",
                    "/move", "/move/**",
                    "/battle", "/battle/**",
                    "/treasure", "/treasure/**",
                    "/shop", "/shop/**",
                    "/status",
                    "/equipment", "/equipment/**",
                    "/card", "/card/**", "/cards",
                    "/items",
                    "/gameover",
                    "/progress",
                    "/progress/continue"
                ).permitAll()
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                // ログイン必須（セーブ・ランキング登録）
                .requestMatchers("/save/**", "/score/register", "/ranking").authenticated()
                .anyRequest().denyAll()
            )
            .exceptionHandling((ex -> ex
                .authenticationEntryPoint((req, res, authEx) -> {
                    res.setStatus(401);
                    res.setContentType("application/json");
                    res.getWriter().write("{\"authenticated\":false}");
                })
            ))
            .csrf(csrf -> csrf.csrfTokenRepository(new HttpSessionCsrfTokenRepository()))
            .cors(Customizer.withDefaults())
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable())
            .logout(logout -> logout.disable());
        return http.build();
    }
}
