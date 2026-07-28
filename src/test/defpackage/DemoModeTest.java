package defpackage;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DemoModeTest {

    @BeforeEach
    void setUp() {
        // Reset flags before each test
        DemoMode.disableAll();
    }

    @Test
    void testInitialState() {
        assertFalse(DemoMode.isConnectionSimulated());
        assertFalse(DemoMode.isSequenceSimulated());
        assertFalse(DemoMode.isActive());
    }

    @Test
    void testEnableConnectionSimulation() {
        DemoMode.enableConnectionSimulation();
        assertTrue(DemoMode.isConnectionSimulated());
        assertFalse(DemoMode.isSequenceSimulated());
        assertTrue(DemoMode.isActive());
    }

    @Test
    void testEnableSequenceSimulation() {
        DemoMode.enableSequenceSimulation();
        assertFalse(DemoMode.isConnectionSimulated());
        assertTrue(DemoMode.isSequenceSimulated());
        assertTrue(DemoMode.isActive());
    }

    @Test
    void testEnableAll() {
        DemoMode.enableAll();
        assertTrue(DemoMode.isConnectionSimulated());
        assertTrue(DemoMode.isSequenceSimulated());
        assertTrue(DemoMode.isActive());
    }

    @Test
    void testDisableAll() {
        DemoMode.enableAll();
        DemoMode.disableAll();
        assertFalse(DemoMode.isConnectionSimulated());
        assertFalse(DemoMode.isSequenceSimulated());
        assertFalse(DemoMode.isActive());
    }
}
