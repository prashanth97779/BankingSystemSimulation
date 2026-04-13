package com.bankingsim.model;

import java.time.LocalDateTime;
import java.util.UUID;


public class LedgerEntry {
    private final String entryId;
    private final String accountId;
    private final String entryType; 
    private final double amount;
    private final LocalDateTime timestamp;
    private final String description;

    public LedgerEntry(String accountId, String entryType, double amount, String description) {
        this.entryId = UUID.randomUUID().toString();
        this.accountId = accountId;
        this.entryType = entryType;
        this.amount = amount;
        this.timestamp = LocalDateTime.now();
        this.description = description;
    }

    public String getEntryId() {
        return entryId;
    }

    public String getAccountId() {
        return accountId;
    }

    public String getEntryType() {
        return entryType;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | Abs. Amount: $%.2f | Details: %s",
                timestamp.toLocalDate() + " " + timestamp.toLocalTime().withNano(0),
                entryType, amount, description);
    }
}
