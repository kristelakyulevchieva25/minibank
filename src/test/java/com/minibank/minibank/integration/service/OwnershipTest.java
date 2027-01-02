package com.minibank.minibank.integration.service;

import com.jayway.jsonpath.JsonPath;
import com.minibank.minibank.entity.Role;
import com.minibank.minibank.entity.User;
import com.minibank.minibank.repository.AccountRepository;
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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OwnershipTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccountRepository accountRepository;

    private String ownerToken;
    private String otherToken;
    private int accountId;

    @BeforeEach
    void setUp() throws Exception {
        register("owner@mail.com");
        register("other@mail.com");
        ownerToken = login("owner@mail.com");
        otherToken = login("other@mail.com");
        accountId = openAccount(ownerToken);
        openAccount(otherToken);
    }

    @AfterEach
    void cleanUp() {
        accountRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void owner_canReadOwnAccount() throws Exception {
        mockMvc.perform(withToken(get("/accounts/" + accountId), ownerToken))
                .andExpect(status().isOk());
    }

    @Test
    void otherUser_cannotReadTheAccount() throws Exception {
        mockMvc.perform(withToken(get("/accounts/" + accountId), otherToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void otherUser_cannotWithdrawFromTheAccount() throws Exception {
        mockMvc.perform(withToken(post("/accounts/" + accountId + "/withdraw"), otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":10}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void otherUser_cannotReadTheHistory() throws Exception {
        mockMvc.perform(withToken(get("/accounts/" + accountId + "/transactions"), otherToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void myAccounts_returnsOnlyOwnAccounts() throws Exception {
        mockMvc.perform(withToken(get("/me/accounts"), ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(accountId));
    }

    @Test
    void user_cannotReadAnotherProfile() throws Exception {
        Long ownerId = userRepository.findByEmail("owner@mail.com").orElseThrow().getId();

        mockMvc.perform(withToken(get("/users/" + ownerId), otherToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void user_cannotOpenAccountForAnyUser() throws Exception {
        mockMvc.perform(withToken(post("/accounts"), otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":1,\"type\":\"SAVINGS\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void admin_canReadButCannotDepositToAnotherAccount() throws Exception {
        User other = userRepository.findByEmail("other@mail.com").orElseThrow();
        other.setRole(Role.ADMIN);
        userRepository.save(other);
        String adminToken = login("other@mail.com");

        mockMvc.perform(withToken(get("/accounts/" + accountId), adminToken))
                .andExpect(status().isOk());
        mockMvc.perform(withToken(post("/accounts/" + accountId + "/deposit"), adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":10}"))
                .andExpect(status().isForbidden());
    }

    private MockHttpServletRequestBuilder withToken(MockHttpServletRequestBuilder request, String token) {
        return request.header("Authorization", "Bearer " + token);
    }

    private void register(String email) throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"password123\",\"fullName\":\"Test User\"}"))
                .andExpect(status().isCreated());
    }

    private String login(String email) throws Exception {
        String response = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"password123\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.token");
    }

    private int openAccount(String token) throws Exception {
        String response = mockMvc.perform(withToken(post("/me/accounts"), token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"CHECKING\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.id");
    }
}