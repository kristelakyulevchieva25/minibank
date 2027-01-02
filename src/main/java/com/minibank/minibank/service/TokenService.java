package com.minibank.minibank.service;

import com.minibank.minibank.entity.User;
import com.minibank.minibank.exception.AuthServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

/**
 * Creates the JWT for a logged in user.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TokenService {

    private final JwtEncoder jwtEncoder;

    @Value("${jwt.expiration-minutes}")
    private long expirationMinutes;

    /**
     * Creates a signed token with the id and the role of the user.
     *
     * @param user the logged in user
     * @return the token
     * @throws AuthServiceException if the token cannot be created
     */
    public String createToken(User user) throws AuthServiceException {
        log.info("Creating token for user {}", user.getId());
        try {
            Instant now = Instant.now();
            JwtClaimsSet claims = JwtClaimsSet.builder()
                    .subject(String.valueOf(user.getId()))
                    .claim("role", user.getRole().name())
                    .issuedAt(now)
                    .expiresAt(now.plus(Duration.ofMinutes(expirationMinutes)))
                    .build();
            JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
            return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        } catch (Exception e) {
            log.error("Could not create token for user {}", user.getId(), e);
            throw new AuthServiceException("Could not create the token", e);
        }
    }
}