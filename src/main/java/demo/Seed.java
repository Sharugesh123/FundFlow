package demo;

import java.sql.*;
import java.util.*;

final class Seed {
    static void load(Connection db) throws SQLException {
        if (!Database.LOCAL || !Database.rows(db,"SELECT id FROM accounts LIMIT 1").isEmpty()) return;
        var dao = new AccountDao(db);
        for (String[] u : new String[][]{{"arjun","Arjun Rao"},{"maya","Maya Sen"},{"kabir","Kabir Shah"},{"isha","Isha Nair"}}) {
            dao.create(u[0],u[1],Passwords.hash(Passwords.practice(u[0])));
            dao.post(dao.find(u[0],false), 5000000, "FundFlow","Demo opening credit",UUID.randomUUID().toString());
        }
        payment(dao,"arjun","isha",125000,"Weekend stay");
        payment(dao,"kabir","arjun",320000,"Project payment");
        payment(dao,"arjun","maya",85000,"Dinner split");
        payment(dao,"isha","arjun",150000,"Trip refund");
    }

    private static void payment(AccountDao dao, String a, String b, long value, String memo) throws SQLException {
        String ref = UUID.randomUUID().toString();
        Account from = dao.find(a,false), to = dao.find(b,false);
        dao.post(from,-value,to.name(),memo,ref);
        dao.post(to,value,from.name(),memo,ref);
    }
}
