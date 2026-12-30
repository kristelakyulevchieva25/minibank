package com.minibank.minibank.unit.service;

import com.minibank.minibank.dto.RegisterUserRequest;
import com.minibank.minibank.dto.UserResponse;
import com.minibank.minibank.entity.Role;
import com.minibank.minibank.entity.User;
import com.minibank.minibank.exception.EmailAlreadyExistsException;
import com.minibank.minibank.exception.UserNotFoundException;
import com.minibank.minibank.exception.UserServiceException;
import com.minibank.minibank.repository.UserRepository;
import com.minibank.minibank.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Captor
    private ArgumentCaptor<User> userCaptor;

    private final RegisterUserRequest request =
            new RegisterUserRequest(" Ana@Mail.com ", "secret123", " Ana Petrova ");

    @Test
    void registerUser_whenValidRequest_savesUserWithHashedPasswordAndRoleUser() {
        // given
        when(userRepository.existsByEmail("ana@mail.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // when
        UserResponse response = userService.registerUser(request);

        // then
        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();
        assertEquals("hashed", savedUser.getPasswordHash());
        assertEquals("ana@mail.com", savedUser.getEmail());
        assertEquals("Ana Petrova", savedUser.getFullName());
        assertEquals(Role.USER, savedUser.getRole());
        assertEquals("ana@mail.com", response.email());
    }

    @Test
    void registerUser_whenEmailExists_throwsEmailAlreadyExistsExceptionWithStatus409() {
        // given
        when(userRepository.existsByEmail("ana@mail.com")).thenReturn(true);

        // when
        EmailAlreadyExistsException exception = assertThrows(EmailAlreadyExistsException.class,
                () -> userService.registerUser(request));

        // then
        assertEquals(409, exception.getErrorResponse().status());
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerUser_whenDatabaseFailsOnSave_throwsUserServiceExceptionWithStatus500() {
        // given
        when(userRepository.existsByEmail("ana@mail.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenThrow(new DataAccessResourceFailureException("db down"));

        // when
        UserServiceException exception = assertThrows(UserServiceException.class,
                () -> userService.registerUser(request));

        // then
        assertEquals("Could not register user", exception.getMessage());
        assertEquals(500, exception.getErrorResponse().status());
    }

    @Test
    void registerUser_whenDatabaseFailsOnEmailCheck_throwsUserServiceException() {
        // given
        when(userRepository.existsByEmail("ana@mail.com"))
                .thenThrow(new DataAccessResourceFailureException("db down"));

        // when and then
        assertThrows(UserServiceException.class, () -> userService.registerUser(request));
    }

    @Test
    void getUser_whenUserExists_returnsUserWithoutPassword() {
        // given
        User user = new User();
        user.setId(1L);
        user.setEmail("ana@mail.com");
        user.setFullName("Ana Petrova");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        // when
        UserResponse response = userService.getUser(1L);

        // then
        assertEquals(1L, response.id());
        assertEquals("ana@mail.com", response.email());
        assertEquals(Role.USER, response.role());
    }

    @Test
    void getUser_whenUserNotFound_throwsUserNotFoundExceptionWithStatus404() {
        // given
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // when
        UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                () -> userService.getUser(999L));

        // then
        assertEquals("User with id 999 not found", exception.getMessage());
        assertEquals(404, exception.getErrorResponse().status());
    }

    @Test
    void getUser_whenDatabaseFails_throwsUserServiceException() {
        // given
        when(userRepository.findById(1L)).thenThrow(new DataAccessResourceFailureException("db down"));

        // when
        UserServiceException exception = assertThrows(UserServiceException.class,
                () -> userService.getUser(1L));

        // then
        assertEquals("Could not get user with id 1", exception.getMessage());
    }

    @Test
    void registerUser_whenUnexpectedErrorOnSave_throwsUserServiceException() {
        // given
        when(userRepository.existsByEmail("ana@mail.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenThrow(new IllegalStateException("boom"));

        // when
        UserServiceException exception = assertThrows(UserServiceException.class,
                () -> userService.registerUser(request));

        // then
        assertEquals("Unexpected error while registering user", exception.getMessage());
    }

    @Test
    void registerUser_whenUnexpectedErrorOnEmailCheck_throwsUserServiceException() {
        // given
        when(userRepository.existsByEmail("ana@mail.com")).thenThrow(new IllegalStateException("boom"));

        // when
        UserServiceException exception = assertThrows(UserServiceException.class,
                () -> userService.registerUser(request));

        // then
        assertEquals("Unexpected error while checking the email", exception.getMessage());
    }

    @Test
    void getUser_whenUnexpectedError_throwsUserServiceException() {
        // given
        when(userRepository.findById(1L)).thenThrow(new IllegalStateException("boom"));

        // when
        UserServiceException exception = assertThrows(UserServiceException.class,
                () -> userService.getUser(1L));

        // then
        assertEquals("Unexpected error while getting user with id 1", exception.getMessage());
    }
}