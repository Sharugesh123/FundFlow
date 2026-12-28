package demo;

import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import java.util.function.Function;

class BankService {
    private final Connection db;
    private final AccountDao dao;

    BankService(Connection db) {
        this.db = db;
        dao = new AccountDao(db);
    }

    private String username(String value) {
        String user = Objects.toString(value,"").strip().toLowerCase(Locale.ROOT);
        if (!user.matches("[a-z][a-z0-9_]{2,23}"))
            throw new BankException("Use 3–24 letters, numbers or underscores. Start with a letter.");
        return user;
    }

    String authenticate(String user, String password) throws SQLException {
        String hash = dao.passwordHash(username(user));
        if (!Passwords.matches(password, hash))
            throw new BankException("Incorrect username or password.");
        return "Customer";
    }

    void register(String user, String password, String name) throws SQLException {
        user = username(user);
        if (name == null || name.isBlank() || name.length() > 60) throw new BankException("Enter your name.");
        try {
            db.setAutoCommit(false);
            dao.create(user, name.strip(), Passwords.hash(password));
            dao.post(dao.find(user, false), 100000, "FundFlow", "Demo opening credit", UUID.randomUUID().toString());
            db.commit();
        } catch (SQLException | RuntimeException ex) {
            db.rollback();
            if (ex instanceof SQLException sql && ("23000".equals(sql.getSQLState()) || "23505".equals(sql.getSQLState())))
                throw new BankException("Username already taken.");
            throw ex;
        } finally {
            db.setAutoCommit(true);
        }
    }

    static long paise(String amount) {
        if (amount == null || !amount.matches("[0-9]{1,8}(\\.[0-9]{1,2})?"))
            throw new BankException("Use a positive amount with up to two decimal places.");
        long value = new BigDecimal(amount).movePointRight(2).longValueExact();
        if (value == 0) throw new BankException("Amount must be greater than zero.");
        return value;
    }

    void transfer(String sender, String recipient, String amount, String note, String reference) throws SQLException {
        sender = username(sender);
        recipient = username(recipient);
        long value = paise(amount);
        if (sender.equals(recipient)) throw new BankException("Select another account.");
        if (note == null || note.isBlank()) note = "Transfer";
        if (note.length() > 90) throw new BankException("Note too long.");
        if (reference == null || !reference.matches("[a-f0-9]{8}-[a-f0-9]{4}-4[a-f0-9]{3}-[89ab][a-f0-9]{3}-[a-f0-9]{12}")) throw new BankException("Invalid reference.");

        db.setAutoCommit(false);
        try {
            // Always lock in the same order, even when two users pay each other.
            boolean senderFirst = sender.compareTo(recipient) < 0;
            Account first = dao.find(senderFirst ? sender : recipient, true);
            Account second = dao.find(senderFirst ? recipient : sender, true);
            Account from = senderFirst ? first : second;
            Account to = senderFirst ? second : first;
            if (from.balance() < value) throw new BankException("Insufficient balance.");

            Savepoint beforePosting = db.setSavepoint();
            try {
                dao.post(from, -value, to.name(), note, reference);
                dao.post(to, value, from.name(), note, reference);
            } catch (SQLException e) {
                db.rollback(beforePosting);
                throw e;
            }
            db.commit();
        } catch (SQLException | RuntimeException e) {
            db.rollback();
            throw e;
        } finally {
            db.setAutoCommit(true);
        }
    }

    void execute(String action, String user, Function<String,String> field) throws SQLException {
        if (!action.equals("transfer")) throw new BankException("Unknown action.");
        transfer(user, field.apply("recipient"), field.apply("amount"), field.apply("memo"), field.apply("reference"));
    }

    Map<String,Object> snapshot(String user, String role) throws SQLException {
        db.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
        db.setAutoCommit(false);
        try {
            Account account = dao.find(user, false);
            var history = dao.history(account.id());
            db.commit();
            return Map.of("signedIn",true,"account",account,"entries",history);
        } catch (SQLException | RuntimeException ex) {
            db.rollback();
            throw ex;
        } finally {
            db.setAutoCommit(true);
        }
    }
}
