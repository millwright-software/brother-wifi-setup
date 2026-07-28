package defpackage;

/**
 * Converts between authentication/encryption mode values and their internal representations.
 * Replaces repetitive if-else chains in Sequence.java with array-based lookups.
 */
public class ModeConverter {

    // Config keys for authentication modes (maps to internal values 1-11)
    private static final String[] AUTH_CONFIG_KEYS = {
        "WS99020100", // 1 - Open System
        "WS99020110", // 2 - Shared Key
        "WS99020120", // 3 - WPA-PSK
        "WS99020130", // 4 - WPA2-PSK
        "WS99020140", // 5 - (reserved)
        "WS99020150", // 6 - (reserved)
        "WS99020160", // 7 - LEAP
        "WS99020170", // 8 - EAP-FAST/NONE
        "WS99020180", // 9 - EAP-FAST/MS-CHAPv2
        "WS99020190", // 10 - EAP-FAST/GTC
        "WS99020500"  // 11 - (additional)
    };

    // Config keys for encryption modes (maps to internal values 1-5)
    private static final String[] ENC_CONFIG_KEYS = {
        "WS99020200", // 1 - None
        "WS99020210", // 2 - WEP
        "WS99020220", // 3 - TKIP
        "WS99020230", // 4 - AES
        "WS99020240"  // 5 - (reserved)
    };

    // Config keys for EAP modes (maps to internal values 1-6)
    private static final String[] EAP_CONFIG_KEYS = {
        "WS99020300", // 1
        "WS99020310", // 2
        "WS99020320", // 3
        "WS99020330", // 4
        "WS99020340", // 5
        "WS99020350"  // 6
    };

    /**
     * Converts a raw auth mode value from device to internal mode index (1-11).
     * @param conf Config to look up mode values
     * @param rawValue Raw value from device SNMP response
     * @return Internal mode index (1-11), or 0 if not found
     */
    public static int authValueToMode(Config conf, int rawValue) {
        return valueToMode(conf, AUTH_CONFIG_KEYS, rawValue);
    }

    /**
     * Converts a raw enc mode value from device to internal mode index (1-5).
     * @param conf Config to look up mode values
     * @param rawValue Raw value from device SNMP response
     * @return Internal mode index (1-5), or 0 if not found
     */
    public static int encValueToMode(Config conf, int rawValue) {
        return valueToMode(conf, ENC_CONFIG_KEYS, rawValue);
    }

    /**
     * Converts a raw EAP mode value from device to internal mode index (1-6).
     * @param conf Config to look up mode values
     * @param rawValue Raw value from device SNMP response
     * @return Internal mode index (1-6), or 0 if not found
     */
    public static int eapValueToMode(Config conf, int rawValue) {
        return valueToMode(conf, EAP_CONFIG_KEYS, rawValue);
    }

    /**
     * Converts an auth mode string (from UI) to internal mode index (1-11).
     * @param message Message provider for localized strings
     * @param authStr String from UI combo box
     * @return Internal mode index (1-11), or 0 if not found
     */
    public static int authStringToMode(Message message, String authStr) {
        return stringToMode(message, AUTH_CONFIG_KEYS, authStr);
    }

    /**
     * Converts an enc mode string (from UI) to internal mode index (1-5).
     * @param message Message provider for localized strings
     * @param encStr String from UI combo box
     * @return Internal mode index (1-5), or 0 if not found
     */
    public static int encStringToMode(Message message, String encStr) {
        return stringToMode(message, ENC_CONFIG_KEYS, encStr);
    }

    /**
     * Converts an EAP mode string (from UI) to config value.
     * Note: Unlike other methods, this returns the config value, not the mode index.
     * @param conf Config to look up mode values
     * @param message Message provider for localized strings
     * @param eapStr String from UI combo box
     * @return Config value for the EAP mode, or 0 if not found
     */
    public static int eapStringToConfigValue(Config conf, Message message, String eapStr) {
        for (String key : EAP_CONFIG_KEYS) {
            try {
                if (eapStr.equals(message.getMessage(key))) {
                    return Integer.parseInt(conf.get(key));
                }
            } catch (Exception e) {
                // Continue to next key
            }
        }
        return 0;
    }

    // Helper method for value-to-mode conversion
    private static int valueToMode(Config conf, String[] configKeys, int rawValue) {
        for (int i = 0; i < configKeys.length; i++) {
            try {
                if (Integer.parseInt(conf.get(configKeys[i])) == rawValue) {
                    return i + 1; // Mode indices are 1-based
                }
            } catch (Exception e) {
                // Continue to next key
            }
        }
        return 0;
    }

    // Helper method for string-to-mode conversion
    private static int stringToMode(Message message, String[] configKeys, String str) {
        for (int i = 0; i < configKeys.length; i++) {
            try {
                if (str.equals(message.getMessage(configKeys[i]))) {
                    return i + 1; // Mode indices are 1-based
                }
            } catch (Exception e) {
                // Continue to next key
            }
        }
        return 0;
    }
}
