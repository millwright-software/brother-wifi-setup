package defpackage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import static org.junit.jupiter.api.Assertions.*;
import static defpackage.SecurityKeyValidator.ValidationResult.*;

/**
 * Tests for SecurityKeyValidator utility class.
 */
public class SecurityKeyValidatorTest {

    // Use Config.isHexString as the hex validator
    private final Config config = new Config();
    private final SecurityKeyValidator.HexValidator hexValidator = config::isHexString;

    // ========== WEP Key Validation ==========

    @Nested
    @DisplayName("WEP Key Validation")
    class WepKeyTests {

        @Test
        @DisplayName("accepts 5-char ASCII key (40-bit WEP)")
        void accepts5CharAscii() {
            assertEquals(VALID, SecurityKeyValidator.validateWepKey("abcde", hexValidator));
            assertEquals(VALID, SecurityKeyValidator.validateWepKey("12345", hexValidator));
            assertEquals(VALID, SecurityKeyValidator.validateWepKey("!@#$%", hexValidator));
        }

        @Test
        @DisplayName("accepts 13-char ASCII key (104-bit WEP)")
        void accepts13CharAscii() {
            assertEquals(VALID, SecurityKeyValidator.validateWepKey("abcdefghijklm", hexValidator));
            assertEquals(VALID, SecurityKeyValidator.validateWepKey("1234567890123", hexValidator));
        }

        @Test
        @DisplayName("accepts 10-char hex key (40-bit WEP)")
        void accepts10CharHex() {
            assertEquals(VALID, SecurityKeyValidator.validateWepKey("0123456789", hexValidator));
            assertEquals(VALID, SecurityKeyValidator.validateWepKey("AABBCCDDEE", hexValidator));
            assertEquals(VALID, SecurityKeyValidator.validateWepKey("aabbccddee", hexValidator));
        }

        @Test
        @DisplayName("accepts 26-char hex key (104-bit WEP)")
        void accepts26CharHex() {
            assertEquals(VALID, SecurityKeyValidator.validateWepKey("0123456789AABBCCDDEEFF0011", hexValidator));
            assertEquals(VALID, SecurityKeyValidator.validateWepKey("abcdef0123456789abcdef0123", hexValidator));
        }

        @Test
        @DisplayName("rejects 10-char non-hex key")
        void rejects10CharNonHex() {
            // 'g', 'h', 'i', 'j' are not hex digits
            assertEquals(INVALID_WEP_HEX_FORMAT, SecurityKeyValidator.validateWepKey("abcdefghij", hexValidator));
            assertEquals(INVALID_WEP_HEX_FORMAT, SecurityKeyValidator.validateWepKey("0123456xyz", hexValidator));
        }

        @Test
        @DisplayName("rejects 26-char non-hex key")
        void rejects26CharNonHex() {
            assertEquals(INVALID_WEP_HEX_FORMAT,
                SecurityKeyValidator.validateWepKey("abcdefghijklmnopqrstuvwxyz", hexValidator));
        }

        @Test
        @DisplayName("rejects invalid length keys")
        void rejectsInvalidLength() {
            assertEquals(INVALID_WEP_ASCII_LENGTH, SecurityKeyValidator.validateWepKey("abc", hexValidator));
            assertEquals(INVALID_WEP_ASCII_LENGTH, SecurityKeyValidator.validateWepKey("abcdef", hexValidator));
            assertEquals(INVALID_WEP_ASCII_LENGTH, SecurityKeyValidator.validateWepKey("abcdefgh", hexValidator));
            assertEquals(INVALID_WEP_ASCII_LENGTH, SecurityKeyValidator.validateWepKey("", hexValidator));
        }

        @Test
        @DisplayName("rejects null key")
        void rejectsNull() {
            assertEquals(INVALID_WEP_ASCII_LENGTH, SecurityKeyValidator.validateWepKey(null, hexValidator));
        }
    }

    // ========== WPA Key Validation ==========

    @Nested
    @DisplayName("WPA/WPA2 Key Validation")
    class WpaKeyTests {

        @Test
        @DisplayName("accepts 8-char passphrase (minimum)")
        void accepts8CharMin() {
            assertEquals(VALID, SecurityKeyValidator.validateWpaKey("password", hexValidator));
            assertEquals(VALID, SecurityKeyValidator.validateWpaKey("12345678", hexValidator));
        }

        @Test
        @DisplayName("accepts 63-char passphrase (maximum for non-hex)")
        void accepts63CharMax() {
            String key63 = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"; // 63 chars
            assertEquals(VALID, SecurityKeyValidator.validateWpaKey(key63, hexValidator));
        }

        @Test
        @DisplayName("accepts 64-char hex PSK")
        void accepts64CharHexPsk() {
            String hexPsk = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef"; // 64 hex chars
            assertEquals(VALID, SecurityKeyValidator.validateWpaKey(hexPsk, hexValidator));
        }

        @Test
        @DisplayName("rejects 64-char non-hex string")
        void rejects64CharNonHex() {
            String nonHex64 = "gggggggggggggggggggggggggggggggggggggggggggggggggggggggggggggggg"; // 64 'g' chars
            assertEquals(INVALID_WPA_HEX_FORMAT, SecurityKeyValidator.validateWpaKey(nonHex64, hexValidator));
        }

        @Test
        @DisplayName("rejects key shorter than 8 chars")
        void rejectsTooShort() {
            assertEquals(INVALID_WPA_LENGTH, SecurityKeyValidator.validateWpaKey("short", hexValidator));
            assertEquals(INVALID_WPA_LENGTH, SecurityKeyValidator.validateWpaKey("1234567", hexValidator));
            assertEquals(INVALID_WPA_LENGTH, SecurityKeyValidator.validateWpaKey("", hexValidator));
        }

        @Test
        @DisplayName("rejects key longer than 64 chars")
        void rejectsTooLong() {
            String tooLong = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"; // 65 chars
            assertEquals(INVALID_WPA_LENGTH, SecurityKeyValidator.validateWpaKey(tooLong, hexValidator));
        }

        @Test
        @DisplayName("rejects null key")
        void rejectsNull() {
            assertEquals(INVALID_WPA_LENGTH, SecurityKeyValidator.validateWpaKey(null, hexValidator));
        }
    }

    // ========== Key Match Validation ==========

    @Nested
    @DisplayName("Key Match (Retype) Validation")
    class KeyMatchTests {

        @Test
        @DisplayName("matching keys return true")
        void matchingKeys() {
            assertTrue(SecurityKeyValidator.keysMatch("password", "password"));
            assertTrue(SecurityKeyValidator.keysMatch("", ""));
        }

        @Test
        @DisplayName("mismatched keys return false")
        void mismatchedKeys() {
            assertFalse(SecurityKeyValidator.keysMatch("password", "Password"));
            assertFalse(SecurityKeyValidator.keysMatch("password", "password1"));
            assertFalse(SecurityKeyValidator.keysMatch("password", ""));
        }

        @Test
        @DisplayName("null handling")
        void nullHandling() {
            assertTrue(SecurityKeyValidator.keysMatch(null, null));
            assertFalse(SecurityKeyValidator.keysMatch("password", null));
            assertFalse(SecurityKeyValidator.keysMatch(null, "password"));
        }
    }
}
