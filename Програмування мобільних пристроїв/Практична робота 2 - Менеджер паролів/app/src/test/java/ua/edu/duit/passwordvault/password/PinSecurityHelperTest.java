package ua.edu.duit.passwordvault.password;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PinSecurityHelperTest {
    @Test
    public void acceptsOnlyFourToEightDigitPins() {
        assertTrue(PinSecurityHelper.isValidPin("4821"));
        assertTrue(PinSecurityHelper.isValidPin("12345678"));
        assertFalse(PinSecurityHelper.isValidPin("123"));
        assertFalse(PinSecurityHelper.isValidPin("123456789"));
        assertFalse(PinSecurityHelper.isValidPin("12a4"));
    }
}
