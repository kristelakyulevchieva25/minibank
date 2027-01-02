package com.minibank.minibank.integration.service;

import com.jayway.jsonpath.JsonPath;
import com.minibank.minibank.entity.Role;
import com.minibank.minibank.entity.User;
import com.minibank.minibank.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityTest {

    private static final String EMAIL = "security@mail.com";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void register() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + EMAIL + "\",\"password\":\"password123\",\"fullName\":\"Test User\"}"))
                .andExpect(status().isCreated());
    }

    @AfterEach
    void cleanUp() {
        userRepository.deleteAll();
    }

    @Test
    void request_withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/accounts/1")).andExpect(status().isUnauthorized());
    }

    @Test
    void request_withInvalidToken_returns401() throws Exception {
        mockMvc.perform(get("/accounts/1").header("Authorization", "Bearer wrong"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void request_withValidToken_passesSecurity() throws Exception {
        String token = loginAndGetToken();

        mockMvc.perform(get("/accounts/999").header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void listAccounts_whenUserIsNotAdmin_returns403() throws Exception {
        String token = loginAndGetToken();

        mockMvc.perform(get("/accounts").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void listAccounts_whenUserIsAdmin_returns200() throws Exception {
        User user = userRepository.findByEmail(EMAIL).orElseThrow();
        user.setRole(Role.ADMIN);
        userRepository.save(user);
        String token = loginAndGetToken();

        mockMvc.perform(get("/accounts").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void login_afterFiveWrongPasswords_locksTheUser() throws Exception {
        for (int i = 0; i < 5; i++) {
            login("wrong-password").andExpect(status().isUnauthorized());
        }

        login("password123").andExpect(status().isForbidden());
    }

    private ResultActions login(String password) throws Exception {
        return mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + EMAIL + "\",\"password\":\"" + password + "\"}"));
    }

    private String loginAndGetToken() throws Exception {
        String response = login("password123")
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.token");
    }
}