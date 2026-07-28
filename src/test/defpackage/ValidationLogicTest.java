package defpackage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for validation logic currently in Config.java and Sequence.java.
 * These tests capture existing behavior BEFORE refactoring to utility classes.
 */
public class ValidationLogicTest {

    // ========== Config.isHexString() tests ==========

    @Nested
    @DisplayName("Config.isHexString()")
    class HexStringTests {

        Config config = new Config();

        @Test
        @DisplayName("accepts lowercase hex digits")
        void acceptsLowercaseHex() {
            assertTrue(config.isHexString("0123456789abcdef"));
        }

        @Test
        @DisplayName("accepts uppercase hex digits")
        void acceptsUppercaseHex() {
            assertTrue(config.isHexString("0123456789ABCDEF"));
        }

        @Test
        @DisplayName("accepts mixed case hex")
        void acceptsMixedCaseHex() {
            assertTrue(config.isHexString("aAbBcCdDeEfF"));
        }

        @Test
        @DisplayName("rejects non-hex characters")
        void rejectsNonHex() {
            assertFalse(config.isHexString("ghijkl"));
            assertFalse(config.isHexString("0123456789abcdefg"));
        }

        @Test
        @DisplayName("accepts empty string")
        void acceptsEmptyString() {
            assertTrue(config.isHexString(""));
        }

        @Test
        @DisplayName("rejects special characters")
        void rejectsSpecialChars() {
            assertFalse(config.isHexString("12:34:56"));
            assertFalse(config.isHexString("12-34-56"));
            assertFalse(config.isHexString("12 34 56"));
        }
    }

    // ========== Config.isValidMyAddress() tests ==========

    @Nested
    @DisplayName("Config.isValidMyAddress()")
    class ValidAddressTests {

        Config config = new Config();

        @Test
        @DisplayName("rejects 0.0.0.0")
        void rejectsAllZeros() {
            assertFalse(config.isValidMyAddress("0.0.0.0"));
        }

        @Test
        @DisplayName("rejects localhost 127.0.0.1")
        void rejectsLocalhost() {
            assertFalse(config.isValidMyAddress("127.0.0.1"));
        }

        @Test
        @DisplayName("accepts normal IP addresses")
        void acceptsNormalIPs() {
            assertTrue(config.isValidMyAddress("192.168.1.1"));
            assertTrue(config.isValidMyAddress("10.0.0.1"));
            assertTrue(config.isValidMyAddress("172.16.0.1"));
        }
    }

    // ========== WEP Key Validation tests ==========
    // Logic from Sequence.java lines 1460-1470

    @Nested
    @DisplayName("WEP Key Validation Logic")
    class WepKeyValidationTests {

        Config config = new Config();

        /**
         * WEP key validation logic (extracted from Sequence.java):
         * - ASCII keys: 5 chars (40-bit) or 13 chars (104-bit)
         * - Hex keys: 10 chars (40-bit) or 26 chars (104-bit), must be valid hex
         */
        private int validateWepKey(String key) {
            // Returns: 0=valid, 1=invalid ASCII length, 2=invalid hex
            if (key.length() == 5 || key.length() == 13) {
                return 0; // Valid ASCII key
            }
            if (key.length() == 10 || key.length() == 26) {
                if (config.isHexString(key)) {
                    return 0; // Valid hex key
                } else {
                    return 2; // Invalid hex format
                }
            }
            return 1; // Invalid length for ASCII
        }

        @Test
        @DisplayName("accepts 5-char ASCII key (40-bit WEP)")
        void accepts5CharAscii() {
            assertEquals(0, validateWepKey("abcde"));
            assertEquals(0, validateWepKey("12345"));
        }

        @Test
        @DisplayName("accepts 13-char ASCII key (104-bit WEP)")
        void accepts13CharAscii() {
            assertEquals(0, validateWepKey("abcdefghijklm"));
            assertEquals(0, validateWepKey("1234567890123"));
        }

        @Test
        @DisplayName("accepts 10-char hex key (40-bit WEP)")
        void accepts10CharHex() {
            assertEquals(0, validateWepKey("0123456789"));
            assertEquals(0, validateWepKey("AABBCCDDEE"));
            assertEquals(0, validateWepKey("aabbccddee"));
        }

        @Test
        @DisplayName("accepts 26-char hex key (104-bit WEP)")
        void accepts26CharHex() {
            assertEquals(0, validateWepKey("0123456789AABBCCDDEEFF0011"));
        }

        @Test
        @DisplayName("rejects 10-char non-hex key")
        void rejects10CharNonHex() {
            assertEquals(2, validateWepKey("abcdefghij")); // 'g', 'h', 'i', 'j' not hex
        }

        @Test
        @DisplayName("rejects invalid length keys")
        void rejectsInvalidLength() {
            assertEquals(1, validateWepKey("abc"));     // Too short
            assertEquals(1, validateWepKey("abcdef"));  // 6 chars - invalid
            assertEquals(1, validateWepKey("abcdefgh")); // 8 chars - invalid
        }
    }

    // ========== WPA Key Validation tests ==========
    // Logic from Sequence.java lines 1471-1479

    @Nested
    @DisplayName("WPA/TKIP Key Validation Logic")
    class WpaKeyValidationTests {

        Config config = new Config();

        /**
         * WPA key validation logic (extracted from Sequence.java):
         * - 8-63 chars: passphrase (any printable ASCII)
         * - 64 chars: must be valid hex (PSK)
         */
        private int validateWpaKey(String key) {
            // Returns: 0=valid, 1=invalid
            if (key.length() < 8 || key.length() > 64) {
                return 1; // Invalid length
            }
            if (key.length() == 64 && !config.isHexString(key)) {
                return 1; // 64 chars must be hex
            }
            return 0; // Valid
        }

        @Test
        @DisplayName("accepts 8-char passphrase (minimum)")
        void accepts8CharMin() {
            assertEquals(0, validateWpaKey("password"));
            assertEquals(0, validateWpaKey("12345678"));
        }

        @Test
        @DisplayName("accepts 63-char passphrase (maximum for non-hex)")
        void accepts63CharMax() {
            String key63 = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"; // 63 chars
            assertEquals(0, validateWpaKey(key63));
        }

        @Test
        @DisplayName("accepts 64-char hex PSK")
        void accepts64CharHexPsk() {
            String hexPsk = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef"; // 64 hex chars
            assertEquals(0, validateWpaKey(hexPsk));
        }

        @Test
        @DisplayName("rejects 64-char non-hex string")
        void rejects64CharNonHex() {
            String nonHex64 = "gggggggggggggggggggggggggggggggggggggggggggggggggggggggggggggggg"; // 64 'g' chars
            assertEquals(1, validateWpaKey(nonHex64));
        }

        @Test
        @DisplayName("rejects key shorter than 8 chars")
        void rejectsTooShort() {
            assertEquals(1, validateWpaKey("short"));
            assertEquals(1, validateWpaKey("1234567")); // 7 chars
        }

        @Test
        @DisplayName("rejects key longer than 64 chars")
        void rejectsTooLong() {
            String tooLong = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"; // 65 chars
            assertEquals(1, validateWpaKey(tooLong));
        }
    }

    // ========== IP Address validation tests ==========

    @Nested
    @DisplayName("IP Address Format Validation")
    class IpAddressTests {

        @Test
        @DisplayName("isIPAddress accepts valid IPs")
        void acceptsValidIPs() {
            assertTrue(Config.isIPAddress("192.168.1.1"));
            assertTrue(Config.isIPAddress("0.0.0.0"));
            assertTrue(Config.isIPAddress("255.255.255.255"));
            assertTrue(Config.isIPAddress("10.0.0.1"));
        }

        @Test
        @DisplayName("isIPAddress rejects invalid formats")
        void rejectsInvalidFormats() {
            assertFalse(Config.isIPAddress("192.168.1"));      // Missing octet
            assertFalse(Config.isIPAddress("192.168.1.1.1"));  // Extra octet
            assertFalse(Config.isIPAddress("abc.def.ghi.jkl")); // Not numbers
        }

        @Test
        @DisplayName("isIPAddress rejects out-of-range octets")
        void rejectsOutOfRange() {
            assertFalse(Config.isIPAddress("256.1.1.1"));
            assertFalse(Config.isIPAddress("1.1.1.256"));
        }

        @Test
        @DisplayName("isDefaultIP detects Brother default")
        void detectsDefaultIP() {
            assertTrue(Config.isDefaultIP("192.0.0.192"));
            assertFalse(Config.isDefaultIP("192.168.1.1"));
        }

        @Test
        @DisplayName("isAPIPA detects link-local addresses")
        void detectsAPIPA() {
            assertTrue(Config.isAPIPA("169.254.1.1"));
            assertTrue(Config.isAPIPA("169.254.100.200"));
            assertFalse(Config.isAPIPA("192.168.1.1"));
            assertFalse(Config.isAPIPA("10.0.0.1"));
        }
    }
}
