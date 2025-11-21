package org.example.atm.service.impl;

import java.util.Optional;
import org.example.atm.dto.Credentials;
import org.example.atm.model.Account;
import org.example.atm.service.AccountService;
import org.example.atm.service.AuthService;
import org.example.atm.service.OtpService;
import org.example.atm.util.BCryptUtils;
import org.example.atm.util.SessionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AuthServiceImpl implements AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);
    private final AccountService accountService;
    private final OtpService otpService;

    public AuthServiceImpl(AccountService accountService, OtpService otpService) {
        this.accountService = accountService;
        this.otpService = otpService;
    }

    @Override
    public Optional<Account> login(Credentials credentials) {
        Optional<Account> account = accountService.findByUsername(credentials.getUsername())
                .filter(acc -> BCryptUtils.matches(credentials.getPassword(), acc.getHashedPassword()));
        account.ifPresent(acc -> {
            SessionContext.set(acc);
            log.info("{} authenticated", acc.getUsername());
        });
        return account;
    }

    @Override
    public void logout() {
        SessionContext.currentAccount().ifPresent(acc -> log.info("{} logged out", acc.getUsername()));
        SessionContext.clear();
    }

    @Override
    public void sendOtp(String username) {
        accountService.findByUsername(username).ifPresent(otpService::sendOtp);
    }
}
