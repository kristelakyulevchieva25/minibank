package com.minibank.minibank.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Provides the encoder that hashes passwords before they are saved.
 */
@Configuration
public class PasswordConfig {

    /**
     * Creates the BCrypt encoder. BCrypt adds a random salt, so the same password gives different hashes.
     *
     * @return the password encoder
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
