package org.example.atm.service;

import java.math.BigDecimal;
import java.util.List;
import org.example.atm.dto.TransactionFilter;
import org.example.atm.model.Account;
import org.example.atm.model.Transaction;

public interface TransactionService {
    Transaction deposit(Account account, BigDecimal amount);

    Transaction withdraw(Account account, BigDecimal amount);

    Transaction balanceInquiry(Account account);

    List<Transaction> history(Account account, TransactionFilter filter);
}
