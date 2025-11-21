package org.example.atm.service;

import java.util.Optional;
import org.example.atm.dto.Credentials;
import org.example.atm.model.Account;

public interface AuthService {
    Optional<Account> login(Credentials credentials);

    void logout();

    void sendOtp(String username);
}
