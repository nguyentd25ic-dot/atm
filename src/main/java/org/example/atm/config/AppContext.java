package org.example.atm.config;

import org.example.atm.repository.AccountRepository;
import org.example.atm.repository.RoleRepository;
import org.example.atm.repository.TransactionRepository;
import org.example.atm.repository.impl.AccountRepositoryImpl;
import org.example.atm.repository.impl.RoleRepositoryImpl;
import org.example.atm.repository.impl.TransactionRepositoryImpl;
import org.example.atm.service.AccountService;
import org.example.atm.service.AuthService;
import org.example.atm.service.OtpService;
import org.example.atm.service.TransactionService;
import org.example.atm.service.impl.AccountServiceImpl;
import org.example.atm.service.impl.AuthServiceImpl;
import org.example.atm.service.impl.OtpServiceImpl;
import org.example.atm.service.impl.TransactionServiceImpl;

/**
 * Minimal manual dependency container used for wiring repositories and services.
 */
public final class AppContext {
    private static final DatabaseConfig DATABASE_CONFIG = new DatabaseConfig();
    private static final MailConfig MAIL_CONFIG = new MailConfig();

        private static final AccountRepository ACCOUNT_REPOSITORY = new AccountRepositoryImpl(DATABASE_CONFIG);
        private static final RoleRepository ROLE_REPOSITORY = new RoleRepositoryImpl(DATABASE_CONFIG);
        private static final TransactionRepository TRANSACTION_REPOSITORY = new TransactionRepositoryImpl(DATABASE_CONFIG);

        private static final AccountService ACCOUNT_SERVICE = new AccountServiceImpl(ACCOUNT_REPOSITORY, ROLE_REPOSITORY);
        private static final OtpService OTP_SERVICE = new OtpServiceImpl(MAIL_CONFIG);
        private static final AuthService AUTH_SERVICE = new AuthServiceImpl(ACCOUNT_SERVICE, OTP_SERVICE);
        private static final TransactionService TRANSACTION_SERVICE =
            new TransactionServiceImpl(ACCOUNT_REPOSITORY, TRANSACTION_REPOSITORY);

    private AppContext() {
    }

    public static AccountService accountService() {
        return ACCOUNT_SERVICE;
    }

    public static AuthService authService() {
        return AUTH_SERVICE;
    }

    public static TransactionService transactionService() {
        return TRANSACTION_SERVICE;
    }

    public static OtpService otpService() {
        return OTP_SERVICE;
    }
}
