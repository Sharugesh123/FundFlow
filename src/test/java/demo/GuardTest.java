package demo;

import org.junit.Test;
import static org.junit.Assert.*;

public class GuardTest {
    @Test public void limitsResetAfterOneMinute() {
        var limits = new AttemptLimit();
        for (int i=0;i<6;i++) assertTrue(limits.allow("user",6,100));
        assertFalse(limits.allow("user",6,60099));
        assertTrue(limits.allow("different",6,60100));
        assertTrue(limits.allow("user",6,60100));
    }
    @Test public void rolesAreExplicitlyAllowed() {
        assertTrue(AccessFilter.allowed("Customer","transfer"));
        assertFalse(AccessFilter.allowed("Guest","transfer"));
        assertFalse(AccessFilter.allowed("Admin","unlisted"));
        for (String action : new String[]{"transfer","patient","discharge","pay","admit","stock","staff"})
            assertFalse(AccessFilter.allowed("Visitor",action));
    }
    @Test public void passwordHashesUseIndependentSalts() {
        String p = "Test-only value";
        String first = Passwords.hash(p);
        assertNotEquals(first, Passwords.hash(p));
        assertTrue(Passwords.matches(p, first));
        assertFalse(Passwords.matches("wrong", first));
    }
}
