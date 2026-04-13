package com.bankingsim.app;

import com.bankingsim.exception.BankingException;
import com.bankingsim.model.BankMember;
import com.bankingsim.model.FundsAccount;
import com.bankingsim.model.LedgerEntry;
import com.bankingsim.repository.BankDataRepository;
import com.bankingsim.service.BankingOperationsService;
import com.bankingsim.service.MemberAuthenticationService;

import java.util.List;
import java.util.Scanner;

public class BankingAppRunner {

    private MemberAuthenticationService authService;
    private BankingOperationsService opsService;
    private Scanner scanner;

    public BankingAppRunner(MemberAuthenticationService authService,
                            BankingOperationsService opsService) {
        this.authService = authService;
        this.opsService = opsService;
        this.scanner = new Scanner(System.in);
    }

    public static void main(String[] args) {

        BankDataRepository repository = new BankDataRepository();
        MemberAuthenticationService authService =
                new MemberAuthenticationService(repository);
        BankingOperationsService opsService =
                new BankingOperationsService(repository);

        BankingAppRunner runner =
                new BankingAppRunner(authService, opsService);

        System.out.println("======================================");
        System.out.println("     Horizon Banking Application      ");
        System.out.println("======================================");

        runner.start();
    }

    private void start() {
        while (true) {
            try {
                if (!authService.isSessionActive()) {
                    if (showGuestMenu()) break;
                } else {
                    showUserMenu();
                }
            } catch (Exception e) {
                System.out.println("System error: " + e.getMessage());
            }
        }
        System.out.println("Exiting... Thank you!");
    }

    private boolean showGuestMenu() {
        System.out.println("\n1. Login");
        System.out.println("2. Register");
        System.out.println("3. Exit");
        System.out.print("Choice: ");

        String option = scanner.nextLine();

        if ("1".equals(option)) {
            login();
        } else if ("2".equals(option)) {
            register();
        } else if ("3".equals(option)) {
            return true;
        } else {
            System.out.println("Invalid input.");
        }
        return false;
    }

    private void showUserMenu() {
        BankMember user = authService.getActiveSessionMember();

        System.out.println("\n--- Dashboard (" + user.getUsername() + ") ---");
        System.out.println("1. Create Account");
        System.out.println("2. View Accounts");
        System.out.println("3. Deposit");
        System.out.println("4. Withdraw");
        System.out.println("5. Transfer");
        System.out.println("6. View Transactions");
        System.out.println("7. Logout");

        System.out.print("Choice: ");
        String option = scanner.nextLine();

        try {
            if ("1".equals(option)) createAccount(user);
            else if ("2".equals(option)) viewAccounts(user);
            else if ("3".equals(option)) deposit(user);
            else if ("4".equals(option)) withdraw(user);
            else if ("5".equals(option)) transfer(user);
            else if ("6".equals(option)) viewLedger(user);
            else if ("7".equals(option)) authService.logOut();
            else System.out.println("Invalid option.");

        } catch (BankingException e) {
            System.out.println("Operation failed: " + e.getMessage());
        }
    }

    private void login() {
        System.out.print("Username: ");
        String user = scanner.nextLine();

        System.out.print("Password: ");
        String pass = scanner.nextLine();

        try {
            authService.authenticateMember(user, pass);
            System.out.println("Login successful.");
        } catch (BankingException e) {
            System.out.println("Login failed: " + e.getMessage());
        }
    }

    private void register() {
        System.out.print("New Username: ");
        String user = scanner.nextLine();

        System.out.print("New Password: ");
        String pass = scanner.nextLine();

        try {
            authService.registerNewMember(user, pass);
            System.out.println("Registration complete.");
        } catch (BankingException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void createAccount(BankMember user) throws BankingException {
        System.out.println("1. Savings\n2. Current");
        System.out.print("Select type: ");
        String type = scanner.nextLine();

        String accType = type.equals("1") ? "SAVINGS" : "CURRENT";

        System.out.print("Initial amount: ");
        double amount = Double.parseDouble(scanner.nextLine());

        FundsAccount acc =
                opsService.openNewAccount(user.getMemberId(), accType, amount);

        System.out.println("Account created: " + acc.getAccountId());
    }

    private void viewAccounts(BankMember user) {
        List<FundsAccount> list =
                opsService.fetchMemberPortfolios(user.getMemberId());

        if (list.isEmpty()) {
            System.out.println("No accounts found.");
            return;
        }

        for (FundsAccount acc : list) {
            System.out.println(acc.getAccountId()
                    + " | Balance: $" + acc.getCurrentBalance());
        }
    }

    private void deposit(BankMember user) throws BankingException {
        System.out.print("Account ID: ");
        String id = scanner.nextLine();

        System.out.print("Amount: ");
        double amt = Double.parseDouble(scanner.nextLine());

        opsService.injectFunds(id, amt, user.getMemberId());
        System.out.println("Deposit successful.");
    }

    private void withdraw(BankMember user) throws BankingException {
        System.out.print("Account ID: ");
        String id = scanner.nextLine();

        System.out.print("Amount: ");
        double amt = Double.parseDouble(scanner.nextLine());

        opsService.extractFunds(id, amt, user.getMemberId());
        System.out.println("Withdrawal successful.");
    }

    private void transfer(BankMember user) throws BankingException {
        System.out.print("From Account: ");
        String from = scanner.nextLine();

        System.out.print("To Account: ");
        String to = scanner.nextLine();

        System.out.print("Amount: ");
        double amt = Double.parseDouble(scanner.nextLine());

        opsService.transferFunds(from, to, amt, user.getMemberId());
        System.out.println("Transfer completed.");
    }

    private void viewLedger(BankMember user) throws BankingException {
        System.out.print("Account ID: ");
        String id = scanner.nextLine();

        List<LedgerEntry> entries =
                opsService.pullAccountLedger(id, user.getMemberId());

        if (entries.isEmpty()) {
            System.out.println("No transactions.");
            return;
        }

        for (LedgerEntry e : entries) {
            System.out.println(e);
        }
    }
}