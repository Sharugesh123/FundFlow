package demo;

import java.sql.*;
import java.util.*;
import static demo.Database.*;

class AccountDao {
    private final Connection db;
    AccountDao(Connection db) { this.db = db; }

    Account find(String username, boolean lock) throws SQLException {
        String sql = "SELECT id,username,full_name,balance FROM accounts WHERE username=?";
        try (var st = bind(db, sql + (lock ? " FOR UPDATE" : ""), username);
             var rs = st.executeQuery()) {
            if (!rs.next()) throw new BankException("Account not found. Check the username.");
            return new Account(rs.getLong(1),rs.getString(2),rs.getString(3),rs.getLong(4));
        }
    }

    void create(String user, String name, String hash) throws SQLException {
        update(db, "INSERT INTO accounts(username,full_name,password_hash,balance) VALUES(?,?,?,0)",
               user, name, hash);
    }

    String passwordHash(String user) throws SQLException {
        var result = rows(db, "SELECT password_hash FROM accounts WHERE username=?", user);
        return result.isEmpty() ? null : (String)result.get(0).get("password_hash");
    }

    void post(Account account, long amount, String party, String memo, String reference) throws SQLException {
        long after = Math.addExact(account.balance(), amount);
        update(db, "UPDATE accounts SET balance=? WHERE id=?", after, account.id());
        update(db, """
            INSERT INTO entries(account_id,reference_id,party,memo,amount,running_balance)
            VALUES(?,?,?,?,?,?)
            """, account.id(),reference,party,memo,amount,after);
    }

    List<Map<String,Object>> history(long id) throws SQLException {
        return rows(db, """
            SELECT reference_id,party,memo,amount,running_balance,created_at
            FROM entries WHERE account_id=? ORDER BY id DESC
            """, id);
    }
}
