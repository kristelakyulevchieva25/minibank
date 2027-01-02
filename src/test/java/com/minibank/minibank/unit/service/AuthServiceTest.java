package com.minibank.minibank.unit.service;

import com.minibank.minibank.constant.Constants;
import com.minibank.minibank.dto.LoginRequest;
import com.minibank.minibank.dto.LoginResponse;
import com.minibank.minibank.entity.User;
import com.minibank.minibank.exception.AuthServiceException;
import com.minibank.minibank.exception.InvalidCredentialsException;
import com.minibank.minibank.exception.UserLockedException;
import com.minibank.minibank.repository.UserRepository;
import com.minibank.minibank.service.AuthService;
import com.minibank.minibank.service.TokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final LoginRequest REQUEST = new LoginRequest("Test@mail.com", "password123");

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private AuthService authService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("test@mail.com");
        user.setPasswordHash("hashed");
        user.setFullName("Test User");
    }

    private void userExists() {
        when(userRepository.findByEmail("test@mail.com")).thenReturn(Optional.of(user));
    }

    private void passwordMatches(boolean matches) {
        when(passwordEncoder.matches("password123", "hashed")).thenReturn(matches);
    }

    @Test
    void login_whenPasswordIsCorrect_returnsTokenAndResetsCounter() throws Exception {
        user.setFailedLoginAttempts(3);
        userExists();
        passwordMatches(true);
        when(tokenService.createToken(user)).thenReturn("token");

        LoginResponse response = authService.login(REQUEST);

        assertEquals("token", response.token());
        assertEquals(0, user.getFailedLoginAttempts());
        verify(userRepository).save(user);
    }

    @Test
    void login_whenEmailIsUnknown_throwsInvalidCredentials() {
        when(userRepository.findByEmail("test@mail.com")).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class, () -> authService.login(REQUEST));
    }

    @Test
    void login_whenPasswordIsWrong_countsTheAttempt() {
        userExists();
        passwordMatches(false);

        assertThrows(InvalidCredentialsException.class, () -> authService.login(REQUEST));
        assertEquals(1, user.getFailedLoginAttempts());
        verify(userRepository).save(user);
    }

    @Test
    void login_whenPasswordIsWrongForTheLastTime_locksTheUser() {
        user.setFailedLoginAttempts(Constants.MAX_FAILED_LOGINS - 1);
        userExists();
        passwordMatches(false);

        assertThrows(InvalidCredentialsException.class, () -> authService.login(REQUEST));
        assertTrue(user.getLockedUntil().isAfter(Instant.now()));
    }

    @Test
    void login_whenUserIsLocked_doesNotCheckThePassword() {
        user.setLockedUntil(Instant.now().plusSeconds(60));
        userExists();

        assertThrows(UserLockedException.class, () -> authService.login(REQUEST));
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void login_whenReadingTheUserFails_throwsServiceException() {
        when(userRepository.findByEmail("test@mail.com"))
                .thenThrow(new DataAccessResourceFailureException("down"));

        assertThrows(AuthServiceException.class, () -> authService.login(REQUEST));
    }

    @Test
    void login_whenSavingFails_throwsServiceException() {
        userExists();
        passwordMatches(true);
        when(userRepository.save(any())).thenThrow(new DataAccessResourceFailureException("down"));

        assertThrows(AuthServiceException.class, () -> authService.login(REQUEST));
    }
}