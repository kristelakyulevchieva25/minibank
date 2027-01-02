package com.minibank.minibank.integration.controller;

import com.minibank.minibank.controller.AuthController;
import com.minibank.minibank.dto.LoginResponse;
import com.minibank.minibank.exception.InvalidCredentialsException;
import com.minibank.minibank.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    private static final String VALID_BODY = "{\"email\":\"test@mail.com\",\"password\":\"password123\"}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    private ResultActions login(String body) throws Exception {
        return mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    @Test
    void login_whenDataIsCorrect_returns200() throws Exception {
        when(authService.login(any())).thenReturn(new LoginResponse("token", null));

        login(VALID_BODY)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token"));
    }

    @Test
    void login_whenDataIsWrong_returns401() throws Exception {
        when(authService.login(any())).thenThrow(new InvalidCredentialsException());

        login(VALID_BODY).andExpect(status().isUnauthorized());
    }

    @Test
    void login_whenEmailIsInvalid_returns400() throws Exception {
        login("{\"email\":\"abc\",\"password\":\"password123\"}")
                .andExpect(status().isBadRequest());
    }
}