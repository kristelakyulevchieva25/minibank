package com.minibank.minibank.service;

import com.minibank.minibank.dto.RegisterUserRequest;
import com.minibank.minibank.dto.UserResponse;
import com.minibank.minibank.entity.Role;
import com.minibank.minibank.entity.User;
import com.minibank.minibank.exception.EmailAlreadyExistsException;
import com.minibank.minibank.exception.UserNotFoundException;
import com.minibank.minibank.exception.UserServiceException;
import com.minibank.minibank.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Business logic for working with users.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Registers a new user with the role USER. The password is saved only as a hash.
     *
     * @param request the request containing the email, the password and the full name
     * @return the created user, without the password
     * @throws EmailAlreadyExistsException if a user with this email already exists
     * @throws UserServiceException        if the user cannot be created
     */
    public UserResponse registerUser(RegisterUserRequest request)
            throws EmailAlreadyExistsException, UserServiceException {
        log.info("Registering user");
        String email = request.email().trim().toLowerCase();
        checkEmailIsFree(email);
        try {
            User user = new User();
            user.setEmail(email);
            user.setPasswordHash(passwordEncoder.encode(request.password()));
            user.setFullName(request.fullName().trim());
            user.setRole(Role.USER);
            User savedUser = userRepository.save(user);
            log.info("User {} registered", savedUser.getId());
            return UserResponse.from(savedUser);
        } catch (DataAccessException e) {
            log.error("Database error while registering user", e);
            throw new UserServiceException("Could not register user", e);
        } catch (Exception e) {
            log.error("Unexpected error while registering user", e);
            throw new UserServiceException("Unexpected error while registering user", e);
        }
    }

    /**
     * Finds a user by id.
     *
     * @param id the id of the user
     * @return the found user, without the password
     * @throws UserNotFoundException if no user with this id exists
     * @throws UserServiceException  if the user cannot be read
     */
    public UserResponse getUser(Long id) throws UserNotFoundException, UserServiceException {
        log.info("Getting user with id {}", id);
        Optional<User> user;
        try {
            user = userRepository.findById(id);
        } catch (DataAccessException e) {
            log.error("Database error while getting user with id {}", id, e);
            throw new UserServiceException("Could not get user with id " + id, e);
        } catch (Exception e) {
            log.error("Unexpected error while getting user with id {}", id, e);
            throw new UserServiceException("Unexpected error while getting user with id " + id, e);
        }
        if (user.isEmpty()) {
            log.warn("User with id {} not found", id);
            throw new UserNotFoundException(id);
        }
        return UserResponse.from(user.get());
    }

    /**
     * Checks that no user uses this email yet.
     *
     * @param email the email to check
     * @throws EmailAlreadyExistsException if the email is already used
     * @throws UserServiceException        if the check cannot be done
     */
    private void checkEmailIsFree(String email) throws EmailAlreadyExistsException, UserServiceException {
        boolean exists;
        try {
            exists = userRepository.existsByEmail(email);
        } catch (DataAccessException e) {
            log.error("Database error while checking email", e);
            throw new UserServiceException("Could not check the email", e);
        } catch (Exception e) {
            log.error("Unexpected error while checking email", e);
            throw new UserServiceException("Unexpected error while checking the email", e);
        }
        if (exists) {
            log.warn("Registration rejected: email already exists");
            throw new EmailAlreadyExistsException(email);
        }
    }
}
