package org.example.atm.util;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import org.example.atm.model.Account;

/**
 * Keeps the currently authenticated account in memory for the running desktop session.
 */
public final class SessionContext {
    private static final AtomicReference<Account> CURRENT_ACCOUNT = new AtomicReference<>();

    private SessionContext() {
    }

    public static void set(Account account) {
        CURRENT_ACCOUNT.set(account);
    }

    public static Optional<Account> currentAccount() {
        return Optional.ofNullable(CURRENT_ACCOUNT.get());
    }

    public static void clear() {
        CURRENT_ACCOUNT.set(null);
    }
}
