package com.minibank.minibank.integration.controller;

import com.minibank.minibank.controller.UserController;
import com.minibank.minibank.dto.UserResponse;
import com.minibank.minibank.entity.Role;
import com.minibank.minibank.exception.EmailAlreadyExistsException;
import com.minibank.minibank.exception.UserNotFoundException;
import com.minibank.minibank.exception.UserServiceException;
import com.minibank.minibank.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
class UserControllerTest {

    private static final String VALID_BODY =
            "{\"email\":\"ana@mail.com\",\"password\":\"secret123\",\"fullName\":\"Ana Petrova\"}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void registerUser_whenValidRequest_returns201WithoutPassword() throws Exception {
        // given
        when(userService.registerUser(any())).thenReturn(
                new UserResponse(1L, "ana@mail.com", "Ana Petrova", Role.USER, Instant.now()));

        // when and then
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("ana@mail.com"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void registerUser_whenEmailIsInvalid_returns400() throws Exception {
        // when and then
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"not-an-email\",\"password\":\"secret123\",\"fullName\":\"Ana\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"));
    }

    @Test
    void registerUser_whenPasswordIsTooShort_returns400() throws Exception {
        // when and then
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ana@mail.com\",\"password\":\"123\",\"fullName\":\"Ana\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registerUser_whenFullNameIsMissing_returns400() throws Exception {
        // when and then
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ana@mail.com\",\"password\":\"secret123\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registerUser_whenEmailExists_returns409() throws Exception {
        // given
        when(userService.registerUser(any())).thenThrow(new EmailAlreadyExistsException("ana@mail.com"));

        // when and then
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void registerUser_whenServiceFails_returns500WithErrorResponse() throws Exception {
        // given
        when(userService.registerUser(any())).thenThrow(
                new UserServiceException("Could not register user", new DataAccessResourceFailureException("db down")));

        // when and then
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Could not register user"));
    }

    @Test
    void registerUser_whenUnexpectedErrorInController_returns500() throws Exception {
        // given
        when(userService.registerUser(any())).thenThrow(new IllegalStateException("boom"));

        // when and then
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Something went wrong while registering the user"));
    }

    @Test
    void getUser_whenUserExists_returns200() throws Exception {
        // given
        when(userService.getUser(1L)).thenReturn(
                new UserResponse(1L, "ana@mail.com", "Ana Petrova", Role.USER, Instant.now()));

        // when and then
        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Ana Petrova"));
    }

    @Test
    void getUser_whenUserNotFound_returns404() throws Exception {
        // given
        when(userService.getUser(999L)).thenThrow(new UserNotFoundException(999L));

        // when and then
        mockMvc.perform(get("/users/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User with id 999 not found"));
    }
}
