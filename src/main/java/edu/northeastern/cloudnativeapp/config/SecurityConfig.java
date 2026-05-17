package edu.northeastern.cloudnativeapp.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.northeastern.cloudnativeapp.entity.UserEntity;
import edu.northeastern.cloudnativeapp.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final UserRepository userRepository;

    public SecurityConfig(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/healthz").permitAll()
                        .requestMatchers("/v1/user/").permitAll()
                        .requestMatchers("/v1/user/verify").permitAll()
                        .requestMatchers("/v1/metadata").permitAll()
                        .anyRequest().authenticated()
                )
                .httpBasic(httpBasic -> {})

                // ── Add verified check filter after Basic Auth runs ────────
                .addFilterAfter(verifiedCheckFilter(), BasicAuthenticationFilter.class)

                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(401);
                            response.setContentType("application/json");
                            response.getWriter().write(
                                    new ObjectMapper().writeValueAsString(
                                            Map.of("message", "Unauthorized: Invalid or missing credentials")
                                    )
                            );
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(403);
                            response.setContentType("application/json");
                            response.getWriter().write(
                                    new ObjectMapper().writeValueAsString(
                                            Map.of("message", "Forbidden: Account not verified. Please check your email.")
                                    )
                            );
                        })
                );

        return http.build();
    }

    // ── Filter: runs after Basic Auth, checks if user is verified ─────────────
    @Bean
    public OncePerRequestFilter verifiedCheckFilter() {
        return new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request,
                                            HttpServletResponse response,
                                            FilterChain filterChain)
                    throws IOException, jakarta.servlet.ServletException {

                Authentication auth = SecurityContextHolder.getContext().getAuthentication();

                // Only check authenticated users — skip public endpoints
                if (auth != null && auth.isAuthenticated()
                        && !auth.getPrincipal().equals("anonymousUser")) {

                    Optional<UserEntity> userOpt = userRepository.findByEmail(auth.getName());

                    if (userOpt.isPresent() && !userOpt.get().isVerified()) {
                        // User is authenticated but not verified → 403
                        response.setStatus(403);
                        response.setContentType("application/json");
                        response.getWriter().write(
                                new ObjectMapper().writeValueAsString(
                                        Map.of("message", "Forbidden: Account not verified. Please check your email.")
                                )
                        );
                        return;  // stop here — do not continue filter chain
                    }
                }

                filterChain.doFilter(request, response);
            }
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}