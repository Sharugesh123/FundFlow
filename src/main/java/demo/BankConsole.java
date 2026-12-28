package demo;

import java.sql.*;
import java.math.BigDecimal;
import java.util.*;

public class BankConsole {
    private static final Scanner INPUT = new Scanner(System.in);
    static String ask(String label) {
        System.out.print(label + " > ");
        return INPUT.nextLine().strip();
    }
    static String money(Object value) {
        return "INR " + BigDecimal.valueOf(((Number)value).longValue(),2);
    }
    public static void main(String[] args) throws Exception {
        Database.init();
        System.out.println("FundFlow | Simulated funds only. Use fictional details.");
        try (var db = Database.open()) {
            var service = new BankService(db);
            var dao = new AccountDao(db);
            String user = null;
            while (true) {
                try {
                    if (user == null) {
                        String choice = ask("1 Sign in   2 Register   0 Exit");
                        if (choice.equals("0")) return;
                        if (!Set.of("1","2").contains(choice)) continue;
                        String id = ask("Username").toLowerCase(Locale.ROOT);
                        String password = System.console() == null ? ask("Demo password") :
                            new String(System.console().readPassword("Demo password > "));
                        if (choice.equals("2")) service.register(id,password,ask("Name"));
                        service.authenticate(id,password);
                        user = id;
                    } else {
                        Account account = dao.find(user,false);
                        switch (ask("1 Balance   2 Transfer   3 Statement   0 Sign out")) {
                            case "0" -> user = null;
                            case "1" -> System.out.println(money(account.balance()));
                            case "2" -> {
                                service.transfer(user,ask("Recipient username"),ask("Amount in INR"),
                                    ask("Note"),UUID.randomUUID().toString());
                                System.out.println("Transfer complete.");
                            }
                            case "3" -> {
                                for (var row : dao.history(account.id()))
                                    System.out.printf("%s | %s | %s | balance %s%n",row.get("created_at"),
                                        row.get("party"),money(row.get("amount")),money(row.get("running_balance")));
                            }
                        }
                    }
                } catch (NoSuchElementException eof) { return; }
                catch (IllegalArgumentException e) { System.out.println(e.getMessage()); }
                catch (SQLException e) { System.out.println("Database error. Check your statement before retrying."); }
            }
        }
    }
}
