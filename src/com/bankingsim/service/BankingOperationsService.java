package com.bankingsim.service;

import com.bankingsim.exception.BankingException;
import com.bankingsim.exception.InsufficientFundsException;
import com.bankingsim.model.FlexCurrentAccount;
import com.bankingsim.model.FundsAccount;
import com.bankingsim.model.LedgerEntry;
import com.bankingsim.model.VaultSavingsAccount;
import com.bankingsim.repository.BankDataRepository;

import java.util.List;
import java.util.Optional;


public class BankingOperationsService {

    private final BankDataRepository repository;

    public BankingOperationsService(BankDataRepository repository) {
        this.repository = repository;
    }

    public FundsAccount openNewAccount(String ownerMemberId, String type, double initialDeposit) throws BankingException {
        if (initialDeposit < 0) {
            throw new BankingException("Initial deposit cannot be negative.");
        }

        FundsAccount newAcc;
        if (type.equalsIgnoreCase("SAVINGS")) {
            if (initialDeposit < 500) {
                throw new BankingException("Vault Savings Requires a minimum initial deposit of $500.");
            }
            newAcc = new VaultSavingsAccount(ownerMemberId, initialDeposit);
        } else if (type.equalsIgnoreCase("CURRENT")) {
            newAcc = new FlexCurrentAccount(ownerMemberId, initialDeposit);
        } else {
            throw new BankingException("Unrecognized Account Type Requested.");
        }

        repository.saveAccount(newAcc);
        return newAcc;
    }

    public List<FundsAccount> fetchMemberPortfolios(String memberId) {
        return repository.fetchAccountsForMember(memberId);
    }

    public void injectFunds(String accountId, double amount, String memberId) throws BankingException {
        FundsAccount acc = retrieveAuthorizedAccount(accountId, memberId);
        acc.processDeposit(amount, "Client Terminal Deposit");
    }

    public void extractFunds(String accountId, double amount, String memberId) throws BankingException {
        FundsAccount acc = retrieveAuthorizedAccount(accountId, memberId);
        try {
            acc.processWithdrawal(amount, "Client Terminal Withdrawal");
        } catch (InsufficientFundsException ex) {
            throw new BankingException("Transaction Blocked: " + ex.getMessage());
        }
    }

    public void transferFunds(String sourceAccountId, String targetAccountId, double amount, String memberId) throws BankingException {
        FundsAccount sourceAcc = retrieveAuthorizedAccount(sourceAccountId, memberId);
        
        Optional<FundsAccount> targetAccOpt = repository.findAccountById(targetAccountId);
        if (targetAccOpt.isEmpty()) {
            throw new BankingException("Transfer failed: The target routing account does not exist built-in.");
        }
        FundsAccount targetAcc = targetAccOpt.get();

        if (sourceAccountId.equals(targetAccountId)) {
            throw new BankingException("Transfer failed: Cannot loop transfer to the same account origin.");
        }

        try {
            sourceAcc.processWithdrawal(amount, "Initiated Transfer to [" + targetAccountId + "]");
            targetAcc.processDeposit(amount, "Received Transfer from [" + sourceAccountId + "]");
        } catch (InsufficientFundsException ex) {
            throw new BankingException("Transfer Cancelled: Source " + ex.getMessage());
        }
    }

    public List<LedgerEntry> pullAccountLedger(String accountId, String memberId) throws BankingException {
        FundsAccount acc = retrieveAuthorizedAccount(accountId, memberId);
        return acc.getAccountLedger();
    }

    private FundsAccount retrieveAuthorizedAccount(String accountId, String expectedOwnerId) throws BankingException {
        Optional<FundsAccount> accOpt = repository.findAccountById(accountId);
        if (accOpt.isEmpty()) {
            throw new BankingException("Identifier Invalid: Account not found in our registry.");
        }
        
        FundsAccount acc = accOpt.get();
        if (!acc.getOwnerMemberId().equals(expectedOwnerId)) {
            throw new BankingException("Unauthorized: This account does not belong to your session profile.");
        }
        return acc;
    }
}
