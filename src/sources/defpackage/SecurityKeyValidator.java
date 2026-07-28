package defpackage;

/**
 * Validates WEP and WPA/WPA2 security keys.
 * Extracted from Sequence.java to consolidate duplicate validation logic.
 */
public class SecurityKeyValidator {

    /**
     * Result of key validation.
     */
    public enum ValidationResult {
        VALID,
        INVALID_WEP_ASCII_LENGTH,   // WEP key not 5 or 13 chars (ASCII)
        INVALID_WEP_HEX_FORMAT,     // WEP key is 10/26 chars but not valid hex
        INVALID_WPA_LENGTH,         // WPA key not 8-64 chars
        INVALID_WPA_HEX_FORMAT      // WPA key is 64 chars but not valid hex
    }

    /**
     * Interface for hex string validation (allows injection of Config.isHexString).
     */
    public interface HexValidator {
        boolean isHexString(String s);
    }

    /**
     * Validates a WEP key.
     *
     * WEP keys can be:
     * - ASCII: 5 chars (40-bit) or 13 chars (104-bit)
     * - Hex: 10 chars (40-bit) or 26 chars (104-bit)
     *
     * @param key The key to validate
     * @param hexValidator Function to check if string is valid hex
     * @return ValidationResult indicating success or specific failure
     */
    public static ValidationResult validateWepKey(String key, HexValidator hexValidator) {
        if (key == null) {
            return ValidationResult.INVALID_WEP_ASCII_LENGTH;
        }

        int len = key.length();

        // Valid ASCII lengths
        if (len == 5 || len == 13) {
            return ValidationResult.VALID;
        }

        // Valid hex lengths - must also be valid hex
        if (len == 10 || len == 26) {
            if (hexValidator.isHexString(key)) {
                return ValidationResult.VALID;
            } else {
                return ValidationResult.INVALID_WEP_HEX_FORMAT;
            }
        }

        // Invalid length for either format
        return ValidationResult.INVALID_WEP_ASCII_LENGTH;
    }

    /**
     * Validates a WPA/WPA2/TKIP key (passphrase or PSK).
     *
     * WPA keys can be:
     * - Passphrase: 8-63 printable ASCII characters
     * - PSK: exactly 64 hexadecimal characters
     *
     * @param key The key to validate
     * @param hexValidator Function to check if string is valid hex
     * @return ValidationResult indicating success or specific failure
     */
    public static ValidationResult validateWpaKey(String key, HexValidator hexValidator) {
        if (key == null) {
            return ValidationResult.INVALID_WPA_LENGTH;
        }

        int len = key.length();

        // Too short or too long
        if (len < 8 || len > 64) {
            return ValidationResult.INVALID_WPA_LENGTH;
        }

        // Exactly 64 chars must be valid hex (PSK format)
        if (len == 64) {
            if (!hexValidator.isHexString(key)) {
                return ValidationResult.INVALID_WPA_HEX_FORMAT;
            }
        }

        return ValidationResult.VALID;
    }

    /**
     * Checks if two keys match (for retype confirmation).
     *
     * @param key Original key
     * @param retype Retyped key for confirmation
     * @return true if keys match
     */
    public static boolean keysMatch(String key, String retype) {
        if (key == null || retype == null) {
            return key == retype;
        }
        return key.equals(retype);
    }
}
