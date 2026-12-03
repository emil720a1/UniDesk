package ua.edu.duit.passwordvault.password;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class PasswordGeneratorTest {
    @Test
    public void generatesRequestedLengthAndRequiredCharacterGroups() {
        String password = PasswordGenerator.generate(20);
        assertEquals(20, password.length());
        assertTrue(password.matches(".*[a-z].*"));
        assertTrue(password.matches(".*[A-Z].*"));
        assertTrue(password.matches(".*[2-9].*"));
        assertTrue(password.matches(".*[!@#$%&*+\\-_=.?].*"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsWeakGeneratorLength() {
        PasswordGenerator.generate(8);
    }
}
