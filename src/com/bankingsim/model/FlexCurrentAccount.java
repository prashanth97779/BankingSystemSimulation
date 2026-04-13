package com.bankingsim.model;

import com.bankingsim.exception.InsufficientFundsException;


public class FlexCurrentAccount extends FundsAccount {

    private static final double OVERDRAFT_LIMIT = 1000.00;

    public FlexCurrentAccount(String ownerMemberId, double initialDeposit) {
        super(ownerMemberId, initialDeposit);
    }

    @Override
    public void processWithdrawal(double amount, String notes) throws InsufficientFundsException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
        }

        // The effective available balance is the actual balance plus the overdraft limit
        if ((this.currentBalance - amount) < -OVERDRAFT_LIMIT) {
            throw new InsufficientFundsException(
                String.format("Withdrawal denied: Exceeds flexible overdraft limit. Max permitted negative balance is -$%.2f. Current Balance: $%.2f", 
                OVERDRAFT_LIMIT, this.currentBalance)
            );
        }

        this.currentBalance -= amount;
        recordLedgerEntry("WITHDRAWAL", amount, notes);
    }

    @Override
    public String fetchAccountTypeMarker() {
        return "FLEX_CURRENT";
    }
}
