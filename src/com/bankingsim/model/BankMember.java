package com.bankingsim.model;

import java.util.UUID;


public class BankMember {
    private final String memberId;
    private String username;
    private String passwordCipher; 

    public BankMember(String username, String passwordCipher) {
        this.memberId = UUID.randomUUID().toString();
        this.username = username;
        this.passwordCipher = passwordCipher;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public boolean verifyPassword(String inputPassword) {
        return this.passwordCipher.equals(inputPassword);
    }
}
