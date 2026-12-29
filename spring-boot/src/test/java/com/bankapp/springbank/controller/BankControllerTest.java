package com.bankapp.springbank.controller;

import com.bankapp.springbank.entity.Bank;
import com.bankapp.springbank.exception.BankNotFoundException;
import com.bankapp.springbank.service.BankService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@WebMvcTest(BankController.class)
class BankControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BankService bankService;
    @Test
    void deleteBank_returns404_whenBankNotFound() throws Exception {
        doThrow(new BankNotFoundException("No bank found with id: 999"))
                .when(bankService).deleteBank(999);

        mockMvc.perform(delete("/banks/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getBankById_returns200_whenBankExists() throws Exception {
        Bank bank = new Bank("Chase", "CHASE01");
        bank.setId(4);
        when(bankService.findBankById(4)).thenReturn(Optional.of(bank));

        mockMvc.perform(get("/banks/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bankCode").value("CHASE01"));
    }

    @Test
    void getBankById_returns404_whenBankMissing() throws Exception {
        when(bankService.findBankById(999)).thenReturn(Optional.empty());

        mockMvc.perform(get("/banks/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void listBanks_returnsBanks() throws Exception {
        Bank bank = new Bank("Chase", "CHASE01");
        bank.setId(1);

        when(bankService.listBanks()).thenReturn(List.of(bank));

        mockMvc.perform(get("/banks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].bankCode").value("CHASE01"));
    }

    @Test
    void createBank_returns201() throws Exception {
        Bank bank = new Bank("Chase", "CHASE01");
        bank.setId(1);

        when(bankService.createBank("Chase", "CHASE01"))
                .thenReturn(bank);

        mockMvc.perform(post("/banks")
                        .contentType("application/json")
                        .content("""
                            {
                              "name": "Chase",
                              "bankCode": "CHASE01"
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.bankCode").value("CHASE01"));
    }
}