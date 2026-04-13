package com.bankingsim.model;

import com.bankingsim.exception.InsufficientFundsException;


public class VaultSavingsAccount extends FundsAccount {

    private static final double REQUIRED_MIN_BALANCE = 500.00;

    public VaultSavingsAccount(String ownerMemberId, double initialDeposit) {
        super(ownerMemberId, initialDeposit);
    }

    @Override
    public void processWithdrawal(double amount, String notes) throws InsufficientFundsException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
        }
        
        if ((this.currentBalance - amount) < REQUIRED_MIN_BALANCE) {
            throw new InsufficientFundsException(
                String.format("Withdrawal denied: Must maintain a minimum vault balance of $%.2f. Current Balance: $%.2f", 
                REQUIRED_MIN_BALANCE, this.currentBalance)
            );
        }

        this.currentBalance -= amount;
        recordLedgerEntry("WITHDRAWAL", amount, notes);
    }

    @Override
    public String fetchAccountTypeMarker() {
        return "VAULT_SAVINGS";
    }
}
