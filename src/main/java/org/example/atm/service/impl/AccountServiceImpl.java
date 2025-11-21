package org.example.atm.service.impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.example.atm.dto.AccountRegistrationRequest;
import org.example.atm.model.Account;
import org.example.atm.model.enums.AccountStatus;
import org.example.atm.repository.AccountRepository;
import org.example.atm.repository.RoleRepository;
import org.example.atm.service.AccountService;
import org.example.atm.util.BCryptUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AccountServiceImpl implements AccountService {
    private static final Logger log = LoggerFactory.getLogger(AccountServiceImpl.class);
    private final AccountRepository accountRepository;
    private final RoleRepository roleRepository;

    public AccountServiceImpl(AccountRepository accountRepository, RoleRepository roleRepository) {
        this.accountRepository = accountRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    public Account register(AccountRegistrationRequest request) {
        Account account = new Account();
        account.setUsername(request.getUsername());
        account.setEmail(request.getEmail());
        account.setHashedPassword(BCryptUtils.hash(request.getPassword()));
        account.setHashedPin(BCryptUtils.hash(request.getPin()));
        account.setBalance(BigDecimal.ZERO);
        account.setStatus(AccountStatus.ACTIVE);
        Account saved = accountRepository.save(account);
        saved.getRoles().addAll(roleRepository.findRolesForAccount(saved.getId()));
        log.info("Registered account {}", saved.getUsername());
        return saved;
    }

    @Override
    public Optional<Account> findByUsername(String username) {
        return accountRepository.findByUsername(username)
                .map(account -> {
                    account.getRoles().addAll(roleRepository.findRolesForAccount(account.getId()));
                    return account;
                });
    }

    @Override
    public List<Account> findAll() {
        return accountRepository.findAll();
    }

    @Override
    public void updatePassword(long accountId, String rawPassword) {
        accountRepository.findAll().stream()
                .filter(acc -> acc.getId() == accountId)
                .findFirst()
                .ifPresent(account -> {
                    account.setHashedPassword(BCryptUtils.hash(rawPassword));
                    accountRepository.update(account);
                });
    }

    @Override
    public void updatePin(long accountId, String rawPin) {
        accountRepository.findAll().stream()
                .filter(acc -> acc.getId() == accountId)
                .findFirst()
                .ifPresent(account -> {
                    account.setHashedPin(BCryptUtils.hash(rawPin));
                    accountRepository.update(account);
                });
    }
}
