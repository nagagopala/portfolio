package com.banking.service;

import com.banking.dto.request.TransactionRequest;
import com.banking.dto.response.TransactionResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TransactionService {
    TransactionResponse deposit(String accountNumber, TransactionRequest request, String username);
    TransactionResponse withdraw(String accountNumber, TransactionRequest request, String username);
    TransactionResponse transfer(String accountNumber, TransactionRequest request, String username);
    Page<TransactionResponse> getTransactionHistory(String accountNumber, String username, Pageable pageable);
}
