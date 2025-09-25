package com.bank.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class BankAccountDto {
    private UUID id;
    private String iban;
    private String ownerName;
    private BigDecimal balance;
    private String type;
    private Instant createdAt;
    private Instant updatedAt;

}
