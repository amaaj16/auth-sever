package com.softwhere.authseversartt.config;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserDetailsService userDetailsService;
    private final RegisteredClientRepository registeredClientRepository;




    @Bean
    SecurityFilterChain appFilterChain(HttpSecurity http,
                            AuthenticationEntryPoint rest401,
                            AccessDeniedHandler rest403) throws Exception {
        http
                // Rutas de tu API
                .securityMatcher("/auth/**", "/users/**", "/oauth2/**", "/.well-known/**", "/actuator/**")
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/auth/login", "/auth/refresh",
                                "/.well-known/**",
                                "/oauth2/token", "/oauth2/authorize",
                                "/actuator/health","/api/public/login"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .formLogin(Customizer.withDefaults())
                .httpBasic(AbstractHttpConfigurer::disable)
                .exceptionHandling(ex -> ex
                        .defaultAuthenticationEntryPointFor(rest401,
                                new MediaTypeRequestMatcher(MediaType.APPLICATION_JSON))
                        .authenticationEntryPoint(new LoginUrlAuthenticationEntryPoint("/login"))
                        .accessDeniedHandler(rest403)// solo si sirves HTML
                );

        return http.build();
    }

    @Bean
    AuthenticationEntryPoint rest401() {
        // 401 con JSON
        return (req, res, ex) -> {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.setContentType("application/json;charset=UTF-8");
            res.getWriter().write("""
          {"timestamp":"%s","status":401,"error":"Unauthorized","code":"AUTH-401-001","message":"No autenticado"}
        """.formatted(java.time.OffsetDateTime.now()));
        };
    }

    @Bean
    AccessDeniedHandler rest403() {
        return (req, res, ex) -> {
            res.setStatus(HttpServletResponse.SC_FORBIDDEN);
            res.setContentType("application/json;charset=UTF-8");
            res.getWriter().write("""
          {"timestamp":"%s","status":403,"error":"Forbidden","code":"AUTH-403-001","message":"Acceso denegado"}
        """.formatted(java.time.OffsetDateTime.now()));
        };
    }



}

