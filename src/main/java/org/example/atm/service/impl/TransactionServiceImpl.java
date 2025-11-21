package org.example.atm.service.impl;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.example.atm.dto.TransactionFilter;
import org.example.atm.model.Account;
import org.example.atm.model.Transaction;
import org.example.atm.model.enums.TransactionStatus;
import org.example.atm.model.enums.TransactionType;
import org.example.atm.repository.AccountRepository;
import org.example.atm.repository.TransactionRepository;
import org.example.atm.service.TransactionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TransactionServiceImpl implements TransactionService {
    private static final Logger log = LoggerFactory.getLogger(TransactionServiceImpl.class);
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public TransactionServiceImpl(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Override
    public Transaction deposit(Account account, BigDecimal amount) {
        validateAmount(amount);
        BigDecimal newBalance = account.getBalance().add(amount);
        account.setBalance(newBalance);
        accountRepository.updateBalance(account.getId(), newBalance);
        Transaction tx = buildTransaction(account, amount, TransactionType.DEPOSIT, "Nạp tiền thành công");
        log.info("Deposit {} for {} -> {}", amount, account.getUsername(), newBalance);
        return transactionRepository.save(tx);
    }

    @Override
    public Transaction withdraw(Account account, BigDecimal amount) {
        validateAmount(amount);
        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Số dư không đủ");
        }
        BigDecimal newBalance = account.getBalance().subtract(amount);
        account.setBalance(newBalance);
        accountRepository.updateBalance(account.getId(), newBalance);
        Transaction tx = buildTransaction(account, amount.negate(), TransactionType.WITHDRAWAL, "Rút tiền thành công");
        log.info("Withdraw {} for {} -> {}", amount, account.getUsername(), newBalance);
        return transactionRepository.save(tx);
    }

    @Override
    public Transaction balanceInquiry(Account account) {
        Transaction tx = buildTransaction(account, BigDecimal.ZERO, TransactionType.BALANCE_CHECK, "Tra cứu số dư");
        tx.setStatus(TransactionStatus.SUCCESS);
        return transactionRepository.save(tx);
    }

    @Override
    public List<Transaction> history(Account account, TransactionFilter filter) {
        TransactionFilter effectiveFilter = filter == null ? new TransactionFilter() : filter;
        return transactionRepository.search(account.getId(), effectiveFilter);
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Số tiền không hợp lệ");
        }
    }

    private Transaction buildTransaction(Account account, BigDecimal amount, TransactionType type, String message) {
        Transaction tx = new Transaction();
        tx.setAccountId(account.getId());
        tx.setType(type);
        tx.setAmount(amount);
        tx.setBalanceSnapshot(account.getBalance());
        tx.setStatus(TransactionStatus.SUCCESS);
        tx.setMessage(message);
        tx.setCreatedAt(Instant.now());
        return tx;
    }
}
