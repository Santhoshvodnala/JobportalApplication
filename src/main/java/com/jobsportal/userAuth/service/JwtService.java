// 

package com.jobsportal.userAuth.service;

import com.jobsportal.userAuth.entity.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.WeakKeyException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.Optional;

@Service
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);

    private final Key key;
    private final long ttlMillis;
    private final String issuer;
    private final JwtParser parser;

    public JwtService(
            @Value("${app.jwt.secret}") String secretRaw,
            @Value("${app.jwt.access-ttl-seconds:900}") long ttlSecs,
            @Value("${app.jwt.issuer:jobs-portal}") String issuer) {

        String secret = secretRaw == null ? "" : secretRaw.trim();
        if (secret.isEmpty()) {
            throw new IllegalStateException("app.jwt.secret must be provided and non-empty");
        }

        this.ttlMillis = ttlSecs * 1000L;
        this.issuer = issuer;

        try {
            byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
            this.key = Keys.hmacShaKeyFor(keyBytes);
            log.info("JwtService initialized - signing key length: {} bytes (masked)", keyBytes.length);
        } catch (WeakKeyException wke) {
            throw new IllegalStateException(
                    "The provided app.jwt.secret is too weak/short for HS256. Provide a 32+ byte secret.", wke);
        }

        this.parser = Jwts.parserBuilder()
                .setSigningKey(this.key)
                .setAllowedClockSkewSeconds(60) // allow 60s skew
                .build();
    }

    public String generateToken(User user) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .setIssuer(issuer)
                .setSubject(user.getEmail())
                .claim("role", user.getRole())
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + ttlMillis))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public Jws<Claims> parse(String token) throws JwtException {
        return parser.parseClaimsJws(token);
    }

    public Optional<Jws<Claims>> tryParseWithLogging(String token) {
        if (token == null)
            return Optional.empty();
        try {
            return Optional.of(parser.parseClaimsJws(token));
        } catch (JwtException | IllegalArgumentException ex) {
            log.warn("JWT parse failed: {} (tokenLen={})", ex.getClass().getSimpleName(),
                    token == null ? 0 : token.length());
            log.debug("JWT parse exception:", ex);
            return Optional.empty();
        }
    }

    public Claims getClaimsIfValid(String token) {
        return tryParseWithLogging(token).map(Jws::getBody).orElse(null);
    }

    public boolean validate(String token) {
        return tryParseWithLogging(token).isPresent();
    }

    public String extractEmail(String token) {
        return parse(token).getBody().getSubject();
    }

    public String extractRole(String token) {
        return parse(token).getBody().get("role", String.class);
    }
}
