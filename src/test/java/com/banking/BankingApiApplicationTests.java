package com.banking;

import com.banking.dto.request.*;
import com.banking.dto.response.*;
import com.banking.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.*;
import java.math.BigDecimal;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BankingApiApplicationTests {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired UserRepository userRepository;

    static String jwtToken;
    static String accountNumber;

    @Test @Order(1)
    void contextLoads() {}

    @Test @Order(2)
    void testRegister() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setUsername("testnaga");
        req.setEmail("test@banking.com");
        req.setPassword("password123");

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andReturn();

        String response = result.getResponse().getContentAsString();
        jwtToken = objectMapper.readTree(response).at("/data/token").asText();
        Assertions.assertNotNull(jwtToken);
    }

    @Test @Order(3)
    void testLogin() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setUsername("testnaga");
        req.setPassword("password123");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").exists());
    }

    @Test @Order(4)
    void testCreateAccount() throws Exception {
        CreateAccountRequest req = new CreateAccountRequest();
        req.setAccountType("SAVINGS");
        req.setCurrency("INR");

        MvcResult result = mockMvc.perform(post("/api/accounts")
                .header("Authorization", "Bearer " + jwtToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();

        accountNumber = objectMapper.readTree(result.getResponse().getContentAsString())
                .at("/data/accountNumber").asText();
        Assertions.assertNotNull(accountNumber);
    }

    @Test @Order(5)
    void testDeposit() throws Exception {
        TransactionRequest req = new TransactionRequest();
        req.setAmount(new BigDecimal("5000.00"));
        req.setDescription("Initial deposit");

        mockMvc.perform(post("/api/transactions/" + accountNumber + "/deposit")
                .header("Authorization", "Bearer " + jwtToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.type").value("DEPOSIT"))
                .andExpect(jsonPath("$.data.status").value("SUCCESS"));
    }

    @Test @Order(6)
    void testWithdraw() throws Exception {
        TransactionRequest req = new TransactionRequest();
        req.setAmount(new BigDecimal("1000.00"));
        req.setDescription("ATM withdrawal");

        mockMvc.perform(post("/api/transactions/" + accountNumber + "/withdraw")
                .header("Authorization", "Bearer " + jwtToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.type").value("WITHDRAWAL"));
    }

    @Test @Order(7)
    void testTransactionHistory() throws Exception {
        mockMvc.perform(get("/api/transactions/" + accountNumber + "/history")
                .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").isArray());
    }

    @Test @Order(8)
    void testInsufficientBalance() throws Exception {
        TransactionRequest req = new TransactionRequest();
        req.setAmount(new BigDecimal("999999.00"));

        mockMvc.perform(post("/api/transactions/" + accountNumber + "/withdraw")
                .header("Authorization", "Bearer " + jwtToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Insufficient balance"));
    }
}
