package defpackage;

/**
 * Utility class for demo mode operations.
 * Centralizes demo mode flag checks and provides descriptive API.
 *
 * Demo mode allows running the application without actual network/printer hardware:
 * - dummyConnect: simulates SNMP communication (device discovery, network scanning)
 * - dummySequence: simulates configuration sequences (settings submission)
 */
public final class DemoMode {

    private DemoMode() {
        // Utility class - prevent instantiation
    }

    /**
     * @return true if SNMP communication should be simulated
     */
    public static boolean isConnectionSimulated() {
        return SetupWizard.dummyConnect;
    }

    /**
     * @return true if configuration sequences should be simulated
     */
    public static boolean isSequenceSimulated() {
        return SetupWizard.dummySequence;
    }

    /**
     * @return true if any demo mode is active
     */
    public static boolean isActive() {
        return SetupWizard.dummyConnect || SetupWizard.dummySequence;
    }

    /**
     * Enable demo mode for both connection and sequence simulation
     */
    public static void enableAll() {
        SetupWizard.dummyConnect = true;
        SetupWizard.dummySequence = true;
    }

    /**
     * Disable all demo modes (use real hardware)
     */
    public static void disableAll() {
        SetupWizard.dummyConnect = false;
        SetupWizard.dummySequence = false;
    }

    /**
     * Enable connection simulation only
     */
    public static void enableConnectionSimulation() {
        SetupWizard.dummyConnect = true;
    }

    /**
     * Enable sequence simulation only
     */
    public static void enableSequenceSimulation() {
        SetupWizard.dummySequence = true;
    }
}
