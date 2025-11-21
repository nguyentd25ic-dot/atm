package org.example.atm.dto;

import java.time.Instant;
import org.example.atm.model.enums.TransactionType;

public class TransactionFilter {
    private Instant from;
    private Instant to;
    private TransactionType type;

    public Instant getFrom() {
        return from;
    }

    public void setFrom(Instant from) {
        this.from = from;
    }

    public Instant getTo() {
        return to;
    }

    public void setTo(Instant to) {
        this.to = to;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }
}
