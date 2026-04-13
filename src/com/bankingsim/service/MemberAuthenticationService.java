package com.bankingsim.service;

import com.bankingsim.exception.BankingException;
import com.bankingsim.exception.InvalidLoginException;
import com.bankingsim.model.BankMember;
import com.bankingsim.repository.BankDataRepository;
import java.util.Optional;


public class MemberAuthenticationService {

    private final BankDataRepository repository;
    private BankMember activeSessionMember = null;

    public MemberAuthenticationService(BankDataRepository repository) {
        this.repository = repository;
    }

    public void registerNewMember(String username, String password) throws BankingException {
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            throw new BankingException("Username and password cannot be firmly empty.");
        }
        if (repository.doesMemberExist(username)) {
            throw new BankingException("A member with this username is already registered.");
        }
        
        BankMember newMember = new BankMember(username, password);
        repository.saveMember(newMember);
    }

    public BankMember authenticateMember(String username, String password) throws InvalidLoginException {
        Optional<BankMember> memberOpt = repository.findMemberByUsername(username);
        
        if (memberOpt.isPresent()) {
            BankMember member = memberOpt.get();
            if (member.verifyPassword(password)) {
                this.activeSessionMember = member; // Start session
                return member;
            }
        }
        throw new InvalidLoginException("Authentication Failed: Supplied credentials did not match any active records.");
    }

    public void logOut() {
        this.activeSessionMember = null;
    }

    public BankMember getActiveSessionMember() {
        return activeSessionMember;
    }

    public boolean isSessionActive() {
        return activeSessionMember != null;
    }
}
