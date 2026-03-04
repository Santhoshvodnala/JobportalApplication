// 

package com.jobsportal.config;

import com.jobsportal.userAuth.service.JwtService;
import com.jobsportal.userAuth.web.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

        private final JwtService jwtService;

        @Bean
        public JwtAuthenticationFilter jwtAuthenticationFilter() {
                return new JwtAuthenticationFilter(jwtService);
        }

        @Bean
        @Order(2)
        public SecurityFilterChain appSecurity(HttpSecurity http,
                        JwtAuthenticationFilter jwtFilter) throws Exception {

                http
                                .csrf(csrf -> csrf.disable())
                                .cors(cors -> cors.configurationSource(corsSource()))
                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                                .authorizeHttpRequests(auth -> auth
                                                // allow public auth endpoints only
                                                .requestMatchers("/api/auth/login",
                                                                "/api/auth/register",
                                                                "/api/auth/send-otp",
                                                                "/api/auth/verify-otp")
                                                .permitAll()
                                                // public static resources
                                                .requestMatchers("/public/**", "/static/**", "/favicon.ico").permitAll()
                                                // allow swagger / openapi during dev
                                                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**",
                                                                "/swagger-ui.html")
                                                .permitAll()
                                                // explicitly allow OPTIONS preflight
                                                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                                                // everything else must be authenticated (this includes /api/auth/me and
                                                // updateProfile)
                                                .anyRequest().authenticated());

                // Add JWT filter before the username/password filter
                http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

                return http.build();
        }

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        /** CORS for frontend */
        @Bean
        public CorsConfigurationSource corsSource() {
                CorsConfiguration cfg = new CorsConfiguration();

                cfg.setAllowedOriginPatterns(List.of(
                                "http://localhost:*",
                                "https://*.netlify.app",
                                "https://jobsportalreact.netlify.app"));

                cfg.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
                cfg.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept", "X-Requested-With"));
                cfg.setExposedHeaders(List.of("Authorization", "Content-Disposition"));
                cfg.setAllowCredentials(true);

                UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                source.registerCorsConfiguration("/**", cfg);
                return source;
        }
}
