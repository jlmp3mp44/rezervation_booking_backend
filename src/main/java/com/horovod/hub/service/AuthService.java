package com.horovod.hub.service;

import com.horovod.hub.config.HorovodProperties;
import com.horovod.hub.domain.User;
import com.horovod.hub.repository.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;
import java.util.Optional;

@Service
public class AuthService {

    private final HorovodProperties properties;
    private final UserRepository userRepository;

    // In production, this should be an environment variable. Using a fixed key for simplicity.
    private final SecretKey jwtSecretKey = Keys.secretKeyFor(SignatureAlgorithm.HS256);
    private final long jwtExpirationMs = 86400000; // 24 hours

    public AuthService(HorovodProperties properties, UserRepository userRepository) {
        this.properties = properties;
        this.userRepository = userRepository;
    }

    public Map<String, Object> register(String email, String password) {
        Optional<User> existingUser = userRepository.findByEmail(email);
        if (existingUser.isPresent()) {
            throw new IllegalArgumentException("User with this email already exists");
        }

        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
        boolean isAdmin = properties.isAdminEmail(email);

        User user = new User(email, hashedPassword, isAdmin);
        userRepository.save(user);

        return Map.of("success", true);
    }

    public Optional<Map<String, Object>> login(String email, String password) {
        Optional<User> userOptional = userRepository.findByEmail(email);

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            if (BCrypt.checkpw(password, user.getPassword())) {
                String token = generateJwtToken(user);
                return Optional.of(Map.of(
                        "access_token", token,
                        "user", Map.of("email", user.getEmail(), "isAdmin", user.isAdmin())
                ));
            }
        }

        return Optional.empty();
    }

    public Map<String, Object> validateToken(String token) {
        if (token == null || token.isBlank()) {
            return java.util.Collections.singletonMap("session", null);
        }

        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(jwtSecretKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            String email = claims.getSubject();
            boolean isAdmin = claims.get("isAdmin", Boolean.class);

            return Map.of("session", Map.of(
                    "access_token", token,
                    "user", Map.of("email", email, "isAdmin", isAdmin)
            ));
        } catch (Exception e) {
            return java.util.Collections.singletonMap("session", null);
        }
    }

    private String generateJwtToken(User user) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        return Jwts.builder()
                .setSubject(user.getEmail())
                .claim("isAdmin", user.isAdmin())
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(jwtSecretKey)
                .compact();
    }
}
