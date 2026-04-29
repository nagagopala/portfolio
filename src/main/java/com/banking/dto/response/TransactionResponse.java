package com.banking.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @AllArgsConstructor @Builder
public class TransactionResponse {
    private Long id;
    private String transactionRef;
    private String type;
    private BigDecimal amount;
    private String status;
    private String description;
    private String fromAccountNumber;
    private String toAccountNumber;
    private LocalDateTime createdAt;
}
