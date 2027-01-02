package com.minibank.minibank.service;

import com.minibank.minibank.constant.Constants;
import com.minibank.minibank.dto.LoginRequest;
import com.minibank.minibank.dto.LoginResponse;
import com.minibank.minibank.dto.UserResponse;
import com.minibank.minibank.entity.User;
import com.minibank.minibank.exception.AuthServiceException;
import com.minibank.minibank.exception.InvalidCredentialsException;
import com.minibank.minibank.exception.UserLockedException;
import com.minibank.minibank.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

/**
 * Business logic for logging in.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    /**
     * Checks the email and the password and returns a token.
     *
     * @param request the email and the password
     * @return the token and the user
     * @throws InvalidCredentialsException if the email or the password is wrong
     * @throws UserLockedException         if the user is locked
     * @throws AuthServiceException        if the login cannot be done
     */
    public LoginResponse login(LoginRequest request)
            throws InvalidCredentialsException, UserLockedException, AuthServiceException {
        log.info("Login request");
        User user = findUser(request.email().trim().toLowerCase());
        checkNotLocked(user);
        try {
            if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
                registerFailedAttempt(user);
                throw new InvalidCredentialsException();
            }
            user.setFailedLoginAttempts(0);
            user.setLockedUntil(null);
            userRepository.save(user);
            return new LoginResponse(tokenService.createToken(user), UserResponse.from(user));
        } catch (AuthServiceException e) {
            throw e;
        } catch (DataAccessException e) {
            log.error("Database error while logging in user {}", user.getId(), e);
            throw new AuthServiceException("Could not log in", e);
        } catch (Exception e) {
            log.error("Unexpected error while logging in user {}", user.getId(), e);
            throw new AuthServiceException("Unexpected error while logging in", e);
        }
    }

    private User findUser(String email) throws InvalidCredentialsException, AuthServiceException {
        log.info("Looking for the user");
        Optional<User> user;
        try {
            user = userRepository.findByEmail(email);
        } catch (DataAccessException e) {
            log.error("Database error while looking for a user", e);
            throw new AuthServiceException("Could not log in", e);
        } catch (Exception e) {
            log.error("Unexpected error while looking for a user", e);
            throw new AuthServiceException("Unexpected error while logging in", e);
        }
        if (user.isEmpty()) {
            log.warn("Login failed: unknown email");
            throw new InvalidCredentialsException();
        }
        return user.get();
    }

    private void checkNotLocked(User user) throws UserLockedException {
        log.info("Checking that user {} is not locked", user.getId());
        boolean temporaryLock = user.getLockedUntil() != null && user.getLockedUntil().isAfter(Instant.now());
        if (user.isLocked() || temporaryLock) {
            log.warn("Login rejected: user {} is locked", user.getId());
            throw new UserLockedException();
        }
    }

    private void registerFailedAttempt(User user) {
        log.info("Registering a failed login for user {}", user.getId());
        int attempts = user.getFailedLoginAttempts() + 1;
        if (attempts >= Constants.MAX_FAILED_LOGINS) {
            log.warn("User {} is locked after {} wrong passwords", user.getId(), attempts);
            user.setLockedUntil(Instant.now().plus(Duration.ofMinutes(Constants.LOCK_MINUTES)));
            attempts = 0;
        }
        user.setFailedLoginAttempts(attempts);
        try {
            userRepository.save(user);
        } catch (DataAccessException e) {
            log.error("Database error while saving failed login of user {}", user.getId(), e);
            throw new AuthServiceException("Could not log in", e);
        } catch (Exception e) {
            log.error("Unexpected error while saving failed login of user {}", user.getId(), e);
            throw new AuthServiceException("Unexpected error while logging in", e);
        }
    }
}