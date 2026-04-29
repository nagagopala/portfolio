package com.banking.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateAccountRequest {
    @NotBlank(message = "Account type is required") // SAVINGS or CURRENT
    private String accountType;

    @NotBlank(message = "Currency is required") // INR, USD, etc.
    private String currency;
}
