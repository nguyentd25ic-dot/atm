package org.example.atm.service;

import java.util.List;
import java.util.Optional;
import org.example.atm.dto.AccountRegistrationRequest;
import org.example.atm.model.Account;

public interface AccountService {
    Account register(AccountRegistrationRequest request);

    Optional<Account> findByUsername(String username);

    List<Account> findAll();

    void updatePassword(long accountId, String rawPassword);

    void updatePin(long accountId, String rawPin);
}
