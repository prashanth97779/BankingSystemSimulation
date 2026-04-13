package com.bankingsim.repository;

import com.bankingsim.model.BankMember;
import com.bankingsim.model.FundsAccount;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory repository leveraging Collections to hold application state.
 * Encapsulates the HashMap data structures from the service logic.
 */
public class BankDataRepository {
    
    // Map of username -> BankMember
    private final Map<String, BankMember> memberDirectory;
    
    // Map of accountId -> FundsAccount
    private final Map<String, FundsAccount> accountDirectory;
    
    public BankDataRepository() {
        this.memberDirectory = new HashMap<>();
        this.accountDirectory = new HashMap<>();
    }

    // --- Member Storage Operations ---

    public void saveMember(BankMember member) {
        memberDirectory.put(member.getUsername(), member);
    }

    public Optional<BankMember> findMemberByUsername(String username) {
        return Optional.ofNullable(memberDirectory.get(username));
    }

    public boolean doesMemberExist(String username) {
        return memberDirectory.containsKey(username);
    }

    // --- Account Storage Operations ---

    public void saveAccount(FundsAccount account) {
        accountDirectory.put(account.getAccountId(), account);
    }

    public Optional<FundsAccount> findAccountById(String accountId) {
        return Optional.ofNullable(accountDirectory.get(accountId));
    }

    public List<FundsAccount> fetchAccountsForMember(String memberId) {
        List<FundsAccount> memberAccounts = new ArrayList<>();
        for (FundsAccount acc : accountDirectory.values()) {
            if (acc.getOwnerMemberId().equals(memberId)) {
                memberAccounts.add(acc);
            }
        }
        return memberAccounts;
    }
}
