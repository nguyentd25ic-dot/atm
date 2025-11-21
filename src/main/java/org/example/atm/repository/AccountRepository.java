package org.example.atm.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.example.atm.model.Account;

public interface AccountRepository {
    Optional<Account> findByUsername(String username);

    Optional<Account> findByEmail(String email);

    List<Account> findAll();

    Account save(Account account);

    void update(Account account);

    void updateBalance(long accountId, BigDecimal newBalance);
}
