package com.bankingsim.model;

import com.bankingsim.exception.InsufficientFundsException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Base abstract class for different types of bank accounts.
 * Encapsulates common attributes and provides a template for transactional operations.
 */
public abstract class FundsAccount {
    protected final String accountId;
    protected final String ownerMemberId;
    protected double currentBalance;
    protected final List<LedgerEntry> accountLedger;

    public FundsAccount(String ownerMemberId, double initialDeposit) {
        this.accountId = UUID.randomUUID().toString().substring(0, 8); // Short ID for simulation
        this.ownerMemberId = ownerMemberId;
        this.currentBalance = initialDeposit;
        this.accountLedger = new ArrayList<>();
        
        if (initialDeposit > 0) {
            recordLedgerEntry("DEPOSIT", initialDeposit, "Initial Account Funding");
        }
    }

    public String getAccountId() {
        return accountId;
    }

    public String getOwnerMemberId() {
        return ownerMemberId;
    }

    public double getCurrentBalance() {
        return currentBalance;
    }

    public List<LedgerEntry> getAccountLedger() {
        return Collections.unmodifiableList(accountLedger);
    }

    public void processDeposit(double amount, String notes) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive.");
        }
        this.currentBalance += amount;
        recordLedgerEntry("DEPOSIT", amount, notes);
    }


    public abstract void processWithdrawal(double amount, String notes) throws InsufficientFundsException;


    protected void recordLedgerEntry(String type, double amount, String notes) {
        this.accountLedger.add(new LedgerEntry(this.accountId, type, amount, notes));
    }

    public abstract String fetchAccountTypeMarker();
}
