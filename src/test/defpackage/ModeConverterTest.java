package defpackage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for ModeConverter utility class.
 */
public class ModeConverterTest {

    private Config conf;
    private Message message;

    @BeforeEach
    void setUp() {
        // Create minimal Config with test values
        conf = new Config();
        // Auth modes
        conf.set("WS99020100", "0");   // Mode 1
        conf.set("WS99020110", "1");   // Mode 2
        conf.set("WS99020120", "2");   // Mode 3
        conf.set("WS99020130", "3");   // Mode 4
        conf.set("WS99020140", "4");   // Mode 5
        conf.set("WS99020150", "5");   // Mode 6
        conf.set("WS99020160", "6");   // Mode 7
        conf.set("WS99020170", "7");   // Mode 8
        conf.set("WS99020180", "8");   // Mode 9
        conf.set("WS99020190", "9");   // Mode 10
        conf.set("WS99020500", "10");  // Mode 11

        // Enc modes
        conf.set("WS99020200", "0");   // Mode 1
        conf.set("WS99020210", "1");   // Mode 2
        conf.set("WS99020220", "2");   // Mode 3
        conf.set("WS99020230", "3");   // Mode 4
        conf.set("WS99020240", "4");   // Mode 5

        // EAP modes
        conf.set("WS99020300", "0");   // Mode 1
        conf.set("WS99020310", "1");   // Mode 2
        conf.set("WS99020320", "2");   // Mode 3
        conf.set("WS99020330", "3");   // Mode 4
        conf.set("WS99020340", "4");   // Mode 5
        conf.set("WS99020350", "5");   // Mode 6
    }

    @Test
    @DisplayName("authValueToMode converts raw values to mode indices")
    void testAuthValueToMode() {
        assertEquals(1, ModeConverter.authValueToMode(conf, 0));
        assertEquals(2, ModeConverter.authValueToMode(conf, 1));
        assertEquals(11, ModeConverter.authValueToMode(conf, 10));
        assertEquals(0, ModeConverter.authValueToMode(conf, 999)); // Not found
    }

    @Test
    @DisplayName("encValueToMode converts raw values to mode indices")
    void testEncValueToMode() {
        assertEquals(1, ModeConverter.encValueToMode(conf, 0));
        assertEquals(2, ModeConverter.encValueToMode(conf, 1));
        assertEquals(5, ModeConverter.encValueToMode(conf, 4));
        assertEquals(0, ModeConverter.encValueToMode(conf, 999)); // Not found
    }

    @Test
    @DisplayName("eapValueToMode converts raw values to mode indices")
    void testEapValueToMode() {
        assertEquals(1, ModeConverter.eapValueToMode(conf, 0));
        assertEquals(2, ModeConverter.eapValueToMode(conf, 1));
        assertEquals(6, ModeConverter.eapValueToMode(conf, 5));
        assertEquals(0, ModeConverter.eapValueToMode(conf, 999)); // Not found
    }

    @Test
    @DisplayName("returns 0 when config value not found")
    void testMissingConfigValue() {
        Config emptyConf = new Config();
        assertEquals(0, ModeConverter.authValueToMode(emptyConf, 0));
        assertEquals(0, ModeConverter.encValueToMode(emptyConf, 0));
        assertEquals(0, ModeConverter.eapValueToMode(emptyConf, 0));
    }
}
