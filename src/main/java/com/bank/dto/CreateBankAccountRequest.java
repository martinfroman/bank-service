package com.bank.dto;

import lombok.Builder;
import lombok.Data;

import javax.validation.constraints.*;
import java.math.BigDecimal;

@Data
@Builder
public class CreateBankAccountRequest {

    @NotBlank
    private String iban;

    @NotBlank
    private String ownerName;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal balance;

    @NotBlank
    private String type;

}
