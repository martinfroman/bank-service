package com.bank.controller;

import com.bank.dto.BankAccountDto;
import com.bank.dto.CreateBankAccountRequest;
import com.bank.service.BankAccountService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BankAccountController.class)
class BankAccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BankAccountService service;

    @Autowired
    private ObjectMapper objectMapper;

    private BankAccountDto accountDto;
    private CreateBankAccountRequest createReq;

    private UUID accountId;

    @BeforeEach
    void setUp() {
        accountId = UUID.randomUUID();

        accountDto = BankAccountDto.builder()
                .id(accountId)
                .ownerName("Juan")
                .iban("ES111")
                .balance(BigDecimal.valueOf(1000))
                .type("checking")
                .build();

        createReq = CreateBankAccountRequest.builder()
                .ownerName("Juan")
                .iban("ES111")
                .balance(BigDecimal.valueOf(1000))
                .type("checking")
                .build();
    }

    @Test
    void createAccount_shouldReturnCreated() throws Exception {
        Mockito.when(service.create(any(CreateBankAccountRequest.class))).thenReturn(accountDto);

        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/accounts/" + accountDto.getId()))
                .andExpect(jsonPath("$.id").value(accountDto.getId().toString()))
                .andExpect(jsonPath("$.ownerName").value("Juan"));
    }

    @Test
    void listAccounts_shouldReturnList() throws Exception {
        Mockito.when(service.list()).thenReturn(List.of(accountDto));

        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(accountDto.getId().toString()))
                .andExpect(jsonPath("$[0].ownerName").value("Juan"));
    }

    @Test
    void getById_shouldReturnAccount() throws Exception {
        Mockito.when(service.getById(accountId)).thenReturn(accountDto);

        mockMvc.perform(get("/api/accounts/{id}", accountId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(accountDto.getId().toString()))
                .andExpect(jsonPath("$.ownerName").value("Juan"));
    }

    @Test
    void updateAccount_shouldReturnUpdated() throws Exception {
        CreateBankAccountRequest updateReq = CreateBankAccountRequest.builder()
                .ownerName("Pedro")
                .iban("ES111")
                .balance(BigDecimal.valueOf(1500))
                .type("checking")
                .build();

        BankAccountDto updatedDto = BankAccountDto.builder()
                .id(accountId)
                .ownerName("Pedro")
                .iban("ES111")
                .balance(BigDecimal.valueOf(1500))
                .type("checking")
                .build();

        Mockito.when(service.update(eq(accountId), any(CreateBankAccountRequest.class))).thenReturn(updatedDto);

        mockMvc.perform(put("/api/accounts/{id}", accountId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ownerName").value("Pedro"))
                .andExpect(jsonPath("$.balance").value(1500.0));
    }

    @Test
    void deleteAccount_shouldReturnNoContent() throws Exception {
        Mockito.doNothing().when(service).delete(accountId);

        mockMvc.perform(delete("/api/accounts/{id}", accountId))
                .andExpect(status().isNoContent());
    }

    @Test
    void selfCall_shouldReturnAccount() throws Exception {
        Mockito.when(service.getAndCallSelf(accountId)).thenReturn(accountDto);

        mockMvc.perform(get("/api/accounts/{id}/selfcall", accountId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(accountDto.getId().toString()))
                .andExpect(jsonPath("$.ownerName").value("Juan"));
    }
}
