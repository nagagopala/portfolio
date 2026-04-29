package com.banking.serviceimpl;

import com.banking.dto.request.CreateAccountRequest;
import com.banking.dto.response.AccountResponse;
import com.banking.entity.Account;
import com.banking.entity.User;
import com.banking.exception.BankingException;
import com.banking.repository.AccountRepository;
import com.banking.repository.UserRepository;
import com.banking.service.AccountService;
import com.banking.util.AccountNumberGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final AccountNumberGenerator accountNumberGenerator;

    @Override
    public AccountResponse createAccount(CreateAccountRequest request, String username) {
        User user = getUser(username);
        String accountNumber;
        do {
            accountNumber = accountNumberGenerator.generate();
        } while (accountRepository.existsByAccountNumber(accountNumber));

        Account account = Account.builder()
                .accountNumber(accountNumber)
                .accountType(request.getAccountType().toUpperCase())
                .balance(BigDecimal.ZERO)
                .currency(request.getCurrency().toUpperCase())
                .active(true)
                .user(user)
                .build();
        Account saved = accountRepository.save(account);
        return mapToResponse(saved);
    }

    @Override
    @Cacheable(value = "userAccounts", key = "#username")
    public List<AccountResponse> getUserAccounts(String username) {
        User user = getUser(username);
        return accountRepository.findByUser(user)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "account", key = "#accountNumber")
    public AccountResponse getAccountByNumber(String accountNumber, String username) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new BankingException("Account not found", HttpStatus.NOT_FOUND));
        if (!account.getUser().getUsername().equals(username))
            throw new BankingException("Access denied", HttpStatus.FORBIDDEN);
        return mapToResponse(account);
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new BankingException("User not found", HttpStatus.NOT_FOUND));
    }

    public AccountResponse mapToResponse(Account account) {
        return AccountResponse.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .accountType(account.getAccountType())
                .balance(account.getBalance())
                .currency(account.getCurrency())
                .active(account.getActive())
//                .createdAt(account.getCreatedAt())
                .build();
    }
}
