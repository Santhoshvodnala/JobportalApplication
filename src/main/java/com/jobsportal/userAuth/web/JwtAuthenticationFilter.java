// package com.jobsportal.userAuth.web;

// import com.jobsportal.userAuth.service.JwtService;
// import io.jsonwebtoken.Claims;
// import io.jsonwebtoken.Jws;
// import jakarta.servlet.FilterChain;
// import jakarta.servlet.ServletException;
// import jakarta.servlet.http.HttpServletRequest;
// import jakarta.servlet.http.HttpServletResponse;
// import org.springframework.http.HttpHeaders;
// import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
// import org.springframework.security.core.context.SecurityContextHolder;
// import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
// import org.springframework.stereotype.Component;
// import org.springframework.util.StringUtils;
// import org.springframework.web.filter.OncePerRequestFilter;

// import java.io.IOException;
// import java.util.List;

// @Component
// public class JwtAuthenticationFilter extends OncePerRequestFilter {

//     private final JwtService jwtService;

//     public JwtAuthenticationFilter(JwtService jwtService) {
//         this.jwtService = jwtService;
//     }

//     @Override
//     protected void doFilterInternal(HttpServletRequest request,
//             HttpServletResponse response,
//             FilterChain chain) throws ServletException, IOException {

//         String path = request.getServletPath();
//         // Skip H2 console + auth endpoints from JWT processing
//         if (path != null && (path.startsWith("/h2-console") || path.startsWith("/api/auth/"))) {
//             chain.doFilter(request, response);
//             return;
//         }

//         String header = request.getHeader(HttpHeaders.AUTHORIZATION);
//         if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
//             String token = header.substring(7);
//             try {
//                 Jws<Claims> jws = jwtService.parse(token);
//                 Claims claims = jws.getBody();
//                 String email = claims.getSubject();
//                 String role = claims.get("role", String.class);

//                 var auth = new UsernamePasswordAuthenticationToken(
//                         email, null, List.of(() -> "ROLE_" + (role == null ? "USER" : role)));
//                 auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
//                 SecurityContextHolder.getContext().setAuthentication(auth);
//             } catch (Exception ex) {
//                 // token invalid/expired -> don't set authentication (proceed unauthenticated)
//                 // optionally log here
//             }
//         }
//         chain.doFilter(request, response);
//     }
// }

package com.jobsportal.userAuth.web;

import com.jobsportal.userAuth.service.JwtService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        log.debug("[JwtFilter] Authorization header: {}", authHeader);

        if (!StringUtils.hasText(authHeader) || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7).trim();
        if (!StringUtils.hasText(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        Optional<io.jsonwebtoken.Jws<io.jsonwebtoken.Claims>> parsed = jwtService.tryParseWithLogging(token);
        if (parsed.isEmpty()) {
            log.warn("[JwtFilter] token parse failed — skipping authentication");
            filterChain.doFilter(request, response);
            return;
        }

        Claims claims = parsed.get().getBody();
        String email = claims.getSubject();
        String role = claims.get("role", String.class);

        if (!StringUtils.hasText(email)) {
            log.warn("[JwtFilter] token has no subject/email");
            filterChain.doFilter(request, response);
            return;
        }

        List<SimpleGrantedAuthority> authorities = (role != null && !role.isBlank())
                ? List.of(new SimpleGrantedAuthority("ROLE_" + role))
                : List.of();

        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(email, null, authorities);

        // attach claims as details if needed later
        auth.setDetails(claims);

        SecurityContextHolder.getContext().setAuthentication(auth);
        log.debug("[JwtFilter] Authentication set for principal: {}", email);

        filterChain.doFilter(request, response);
    }
}
