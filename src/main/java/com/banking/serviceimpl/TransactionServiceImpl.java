package com.banking.serviceimpl;

import com.banking.dto.request.TransactionRequest;
import com.banking.dto.response.TransactionResponse;
import com.banking.entity.Account;
import com.banking.entity.Transaction;
import com.banking.exception.BankingException;
import com.banking.repository.AccountRepository;
import com.banking.repository.TransactionRepository;
import com.banking.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    @Override
    @Transactional
    @CacheEvict(value = {"account", "userAccounts"}, allEntries = true)
    public TransactionResponse deposit(String accountNumber, TransactionRequest request, String username) {
        Account account = getOwnedAccount(accountNumber, username);
        account.setBalance(account.getBalance().add(request.getAmount()));
        accountRepository.save(account);

        Transaction txn = Transaction.builder()
                .transactionRef(UUID.randomUUID().toString())
                .type("DEPOSIT")
                .amount(request.getAmount())
                .status("SUCCESS")
                .description(request.getDescription())
                .toAccount(account)
                .build();
        return mapToResponse(transactionRepository.save(txn));
    }

    @Override
    @Transactional
    @CacheEvict(value = {"account", "userAccounts"}, allEntries = true)
    public TransactionResponse withdraw(String accountNumber, TransactionRequest request, String username) {
        Account account = getOwnedAccount(accountNumber, username);
        if (account.getBalance().compareTo(request.getAmount()) < 0)
            throw new BankingException("Insufficient balance", HttpStatus.BAD_REQUEST);

        account.setBalance(account.getBalance().subtract(request.getAmount()));
        accountRepository.save(account);

        Transaction txn = Transaction.builder()
                .transactionRef(UUID.randomUUID().toString())
                .type("WITHDRAWAL")
                .amount(request.getAmount())
                .status("SUCCESS")
                .description(request.getDescription())
                .fromAccount(account)
                .build();
        return mapToResponse(transactionRepository.save(txn));
    }

    @Override
    @Transactional
    @CacheEvict(value = {"account", "userAccounts"}, allEntries = true)
    public TransactionResponse transfer(String accountNumber, TransactionRequest request, String username) {
        if (request.getToAccountNumber() == null || request.getToAccountNumber().isBlank())
            throw new BankingException("Destination account number is required", HttpStatus.BAD_REQUEST);

        Account fromAccount = getOwnedAccount(accountNumber, username);
        Account toAccount = accountRepository.findByAccountNumber(request.getToAccountNumber())
                .orElseThrow(() -> new BankingException("Destination account not found", HttpStatus.NOT_FOUND));

        if (fromAccount.getAccountNumber().equals(toAccount.getAccountNumber()))
            throw new BankingException("Cannot transfer to the same account", HttpStatus.BAD_REQUEST);
        if (fromAccount.getBalance().compareTo(request.getAmount()) < 0)
            throw new BankingException("Insufficient balance", HttpStatus.BAD_REQUEST);

        fromAccount.setBalance(fromAccount.getBalance().subtract(request.getAmount()));
        toAccount.setBalance(toAccount.getBalance().add(request.getAmount()));
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        Transaction txn = Transaction.builder()
                .transactionRef(UUID.randomUUID().toString())
                .type("TRANSFER")
                .amount(request.getAmount())
                .status("SUCCESS")
                .description(request.getDescription())
                .fromAccount(fromAccount)
                .toAccount(toAccount)
                .build();
        return mapToResponse(transactionRepository.save(txn));
    }

    @Override
    public Page<TransactionResponse> getTransactionHistory(String accountNumber, String username, Pageable pageable) {
        Account account = getOwnedAccount(accountNumber, username);
        return transactionRepository.findByAccount(account, pageable).map(this::mapToResponse);
    }

    private Account getOwnedAccount(String accountNumber, String username) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new BankingException("Account not found", HttpStatus.NOT_FOUND));
        if (!account.getUser().getUsername().equals(username))
            throw new BankingException("Access denied", HttpStatus.FORBIDDEN);
        if (!account.getActive())
            throw new BankingException("Account is inactive", HttpStatus.BAD_REQUEST);
        return account;
    }

    private TransactionResponse mapToResponse(Transaction txn) {
        return TransactionResponse.builder()
                .id(txn.getId())
                .transactionRef(txn.getTransactionRef())
                .type(txn.getType())
                .amount(txn.getAmount())
                .status(txn.getStatus())
                .description(txn.getDescription())
                .fromAccountNumber(txn.getFromAccount() != null ? txn.getFromAccount().getAccountNumber() : null)
                .toAccountNumber(txn.getToAccount() != null ? txn.getToAccount().getAccountNumber() : null)
                .createdAt(txn.getCreatedAt())
                .build();
    }
}
