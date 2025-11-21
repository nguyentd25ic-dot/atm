package org.example.atm.repository;

import java.util.List;
import org.example.atm.dto.TransactionFilter;
import org.example.atm.model.Transaction;

public interface TransactionRepository {
    Transaction save(Transaction tx);

    List<Transaction> search(long accountId, TransactionFilter filter);
}
