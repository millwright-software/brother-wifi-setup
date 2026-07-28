package defpackage;

/**
 * Enumeration of error dialog types shown by SetupWizard.
 * Used to consolidate error dialog handling.
 */
public enum ErrorType {
    INVALID_LOCAL_ADDRESS,   // Invalid local network address
    CONFIG_ERROR,            // Configuration error
    COMM_ERROR,              // Communication error with device
    INVALID_ADDRESS,         // Invalid IP address entered
    INVALID_KEY_ASCII,       // WEP key invalid ASCII length
    INVALID_KEY_HEX,         // WEP key invalid hex format
    TKIP_KEY_ERROR,          // WPA/TKIP key validation failed
    LEAP_ID_ERROR,           // LEAP user ID missing
    LEAP_PASSWORD_ERROR,     // LEAP password missing
    RETYPE_MISMATCH,         // Key retype doesn't match
    RETYPE_PASSWORD_MISMATCH // Password retype doesn't match
}
