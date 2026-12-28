package demo;

import org.junit.*;
import java.sql.*;
import java.util.*;
import static org.junit.Assert.*;

public class BankTest {
    private Connection db;
    private AccountDao dao;
    private BankService service;
    @BeforeClass public static void start() throws Exception {
        assertTrue(Database.LOCAL);
        Database.init();
    }
    @Before public void open() throws Exception {
        db = Database.open(); dao = new AccountDao(db); service = new BankService(db);
        for (String user : List.of("first","second")) {
            if (dao.passwordHash(user)==null) service.register(user,"Testing123!",user);
        }
    }
    @After public void close() throws Exception { db.close(); }
    @Test public void rejectsInvalidPayments() throws Exception {
        for (String value : List.of("-1","0","0.001","1e3","99999999"))
            assertThrows(BankException.class, () -> send("second",value));
        assertThrows(BankException.class, () -> send("first","1"));
        assertThrows(BankException.class, () -> send("unknown","1"));
    }
    void send(String user,String value) throws Exception {
        service.transfer("first",user,value,"Test",UUID.randomUUID().toString());
    }
    @Test public void loginAndDuplicates() throws Exception {
        assertEquals("Customer",service.authenticate("first","Testing123!"));
        assertThrows(BankException.class, () -> service.authenticate("first","wrong"));
        assertThrows(BankException.class, () -> service.register("FIRST","Testing123!","Other"));
    }
    @Test public void creditsAndDebits() throws Exception {
        Account a = dao.find("first",false), b = dao.find("second",false);
        send("second","10.05");
        assertEquals(a.balance()-1005,dao.find("first",false).balance());
        assertEquals(b.balance()+1005,dao.find("second",false).balance());
        assertEquals(a.balance()-1005,dao.history(a.id()).get(0).get("running_balance"));
        assertEquals(dao.history(a.id()).get(0).get("reference_id"),dao.history(b.id()).get(0).get("reference_id"));
    }
    @Test public void rollsBackAfterDebit() throws Exception {
        String ref = UUID.randomUUID().toString();
        Account a = dao.find("first",false), b = dao.find("second",false);
        // Force a duplicate reference only on the second insert, after the debit.
        dao.post(b,0,"Test","Fixture",ref);
        var before = dao.history(a.id());
        var other = dao.history(b.id());
        assertThrows(SQLException.class, () -> service.transfer("first","second","25","Retry",ref));
        assertEquals(a,dao.find("first",false));
        assertEquals(b,dao.find("second",false));
        assertEquals(before,dao.history(a.id()));
        assertEquals(other,dao.history(b.id()));
    }
}
