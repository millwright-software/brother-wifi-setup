package defpackage;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Properties;
import java.util.StringTokenizer;

/* loaded from: SetupWizard.jar:Config.class */
public class Config {
    public static final String CHARSET_RFC3808_UTF8 = "106";
    Properties list = new Properties();

    public void set(String key, String value) {
        if (key.length() > 0) {
            this.list.setProperty(key, value);
        }
    }

    public void set(String[] args) {
        boolean modelopt = false;
        for (int i = 0; i < args.length; i++) {
            if (modelopt) {
                StringTokenizer st = new StringTokenizer(args[i].trim(), ";");
                int index = 0;
                while (st.hasMoreTokens()) {
                    int i2 = index;
                    index++;
                    String key = "model" + i2;
                    String val = st.nextToken();
                    this.list.setProperty(key, val);
                }
                modelopt = false;
            } else if (args[i].equalsIgnoreCase("-ADHOC")) {
                this.list.setProperty("isWLanAPSetupMode", "FALSE");
                modelopt = false;
            } else if (args[i].equalsIgnoreCase("-WIRED")) {
                this.list.setProperty("isWLanAPSetupMode", "WIRED");
                modelopt = false;
            } else if (args[i].equalsIgnoreCase("-NOTITLE")) {
                this.list.setProperty("Title", "NO");
                modelopt = false;
            } else if (args[i].equalsIgnoreCase("-DRV")) {
                this.list.setProperty("SetupOnly", "YES");
                modelopt = false;
            } else if (args[i].equalsIgnoreCase("-MANUAL")) {
                this.list.setProperty("ManualMode", "YES");
                modelopt = false;
            } else if (args[i].equalsIgnoreCase("-NEXT")) {
                this.list.setProperty("NextMode", "YES");
                modelopt = false;
            } else if (args[i].equalsIgnoreCase("-DEMO")) {
                this.list.setProperty("DebugMode", "CHECK");
                modelopt = false;
            } else if (args[i].length() >= 6 && args[i].substring(0, 6).equalsIgnoreCase("-MODEL")) {
                if (args[i].length() == 6) {
                    modelopt = true;
                } else {
                    StringTokenizer st2 = new StringTokenizer(args[i].substring(6).trim(), ";");
                    int index2 = 0;
                    while (st2.hasMoreTokens()) {
                        int i3 = index2;
                        index2++;
                        String key2 = "model" + i3;
                        String val2 = st2.nextToken();
                        this.list.setProperty(key2, val2);
                    }
                }
            } else {
                StringTokenizer st3 = new StringTokenizer(args[i].trim(), "=");
                String key3 = st3.nextToken();
                if (st3.hasMoreTokens()) {
                    String val3 = st3.nextToken();
                    if (key3.length() > 0) {
                        this.list.setProperty(key3, val3);
                    }
                }
                modelopt = false;
            }
        }
    }

    public void set(Property prop) {
        this.list.setProperty("Language", prop.get("WDSW_SYSTEM", "Language"));
        if (prop.get("WDSW_SYSTEM", "CharacterSet").equals(CHARSET_RFC3808_UTF8)) {
            this.list.setProperty("CharacterSet", MyUtility.CHARASET_UTF8);
        }
        this.list.setProperty("RunningOS", prop.get("WDSW_SYSTEM", "RunningOS"));
        this.list.setProperty("DebugMode", prop.get("WDSW_SYSTEM", "DebugMode"));
        this.list.setProperty("Title", prop.get("WDSW_SYSTEM", "Title"));
        this.list.setProperty("SetupOnly", prop.get("WDSW_SYSTEM", "SetupOnly"));
        this.list.setProperty("FileMode", prop.get("WDSW_SYSTEM", "FileMode"));
        this.list.setProperty("ManualMode", prop.get("WDSW_SYSTEM", "ManualMode"));
        this.list.setProperty("NextMode", prop.get("WDSW_SYSTEM", "NextMode"));
        this.list.setProperty("ConfigView", prop.get("WDSW_SYSTEM", "ConfigView"));
        if (isDummy()) {
            getDummyDevice(prop);
            getDummyNetwork(prop);
            getDummyInterface(prop);
        }
        this.list.setProperty("IndicationTime", prop.get("WDSW_SYSTEM", "IndicationTime"));
        this.list.setProperty("SNMPResponseTimeOut", prop.get("WDSW_SYSTEM", "SNMPResponseTimeOut"));
        this.list.setProperty("SNMPRetryCount", prop.get("WDSW_SYSTEM", "SNMPRetryCount"));
        this.list.setProperty("WaitSetupConnect", prop.get("WDSW_SYSTEM", "WaitSetupConnect"));
        this.list.setProperty("SNMPWaitTime", prop.get("WDSW_SYSTEM", "SNMPWaitTime"));
        this.list.setProperty("SNMPWaitConnectMax", prop.get("WDSW_SYSTEM", "SNMPWaitConnectMax"));
        this.list.setProperty("AssumptiveWLanNetworkCount", prop.get("WDSW_SYSTEM", "AssumptiveWLanNetworkCount"));
        this.list.setProperty("HelpFile", prop.get("WDSW_SYSTEM", "HelpFile"));
        this.list.setProperty("HugeFont", prop.get("WDSW_SYSTEM", "HugeFont"));
        this.list.setProperty("HugeFontStyle", prop.get("WDSW_SYSTEM", "HugeFontStyle"));
        this.list.setProperty("HugeFontSize", prop.get("WDSW_SYSTEM", "HugeFontSize"));
        this.list.setProperty("LargeFont", prop.get("WDSW_SYSTEM", "LargeFont"));
        this.list.setProperty("LargeFontSize", prop.get("WDSW_SYSTEM", "LargeFontSize"));
        this.list.setProperty("MiddleFont", prop.get("WDSW_SYSTEM", "MiddleFont"));
        this.list.setProperty("MiddleFontSize", prop.get("WDSW_SYSTEM", "MiddleFontSize"));
        this.list.setProperty("SmallFont", prop.get("WDSW_SYSTEM", "SmallFont"));
        this.list.setProperty("SmallFontSize", prop.get("WDSW_SYSTEM", "SmallFontSize"));
        if (isFileMode()) {
            this.list.setProperty("isWLanAPSetupMode", prop.get("WDSW_DEVICE", "isWLanAPSetupMode"));
            this.list.setProperty("WLanNetSearchSupported", prop.get("WDSW_DEVICE", "WLanNetSearchSupported"));
            this.list.setProperty("isSecuredWLan", prop.get("WDSW_DEVICE", "isSecuredWLan"));
            this.list.setProperty("isSecuredMode", prop.get("WDSW_DEVICE", "isSecuredMode"));
            this.list.setProperty("isOnlydot11bModel", prop.get("WDSW_DEVICE", "isOnlydot11bModel"));
        }
        this.list.setProperty("ADHOpenSystemNone", prop.get("Ad-hoc", "OpenSystemNone"));
        this.list.setProperty("ADHOpenSystemWEP", prop.get("Ad-hoc", "OpenSystemWEP"));
        this.list.setProperty("ADHSharedKeyNone", prop.get("Ad-hoc", "SharedKeyNone"));
        this.list.setProperty("ADHSharedKeyWEP", prop.get("Ad-hoc", "SharedKeyWEP"));
        this.list.setProperty("ADHWPANoneTKIP", prop.get("Ad-hoc", "WPANoneTKIP"));
        this.list.setProperty("ADHWPANoneAES", prop.get("Ad-hoc", "WPANoneAES"));
        this.list.setProperty("INFOpenSystemNone", prop.get("Infrastructure", "OpenSystemNone"));
        this.list.setProperty("INFOpenSystemWEP", prop.get("Infrastructure", "OpenSystemWEP"));
        this.list.setProperty("INFSharedKeyNone", prop.get("Infrastructure", "SharedKeyNone"));
        this.list.setProperty("INFSharedKeyWEP", prop.get("Infrastructure", "SharedKeyWEP"));
        this.list.setProperty("INFWPAPSKTKIP", prop.get("Infrastructure", "WPAPSKTKIP"));
        this.list.setProperty("INFWPAPSKAES", prop.get("Infrastructure", "WPAPSKAES"));
        this.list.setProperty("INFLEAPCKIP", prop.get("Infrastructure", "LEAPCKIP"));
        this.list.setProperty("INFEAPFASTNONETKIP", prop.get("Infrastructure", "EAPFastNoneTKIP"));
        this.list.setProperty("INFEAPFASTNONEAES", prop.get("Infrastructure", "EAPFastNoneAES"));
        this.list.setProperty("INFEAPFASTMSCHAPV2TKIP", prop.get("Infrastructure", "EAPFastMSCHAPV2TKIP"));
        this.list.setProperty("INFEAPFASTMSCHAPV2AES", prop.get("Infrastructure", "EAPFastMSCHAPV2AES"));
        this.list.setProperty("INFEAPFASTGTCTKIP", prop.get("Infrastructure", "EAPFastGTCTKIP"));
        this.list.setProperty("INFEAPFASTGTCAES", prop.get("Infrastructure", "EAPFastGTCAES"));
        this.list.setProperty("INFEAPFASTTLSTKIP", prop.get("Infrastructure", "EAPFastTLSTKIP"));
        this.list.setProperty("INFEAPFASTTLSAES", prop.get("Infrastructure", "EAPFastTLSAES"));
        this.list.setProperty("WS99020100", prop.get("Authentication", "WS99020100"));
        this.list.setProperty("WS99020110", prop.get("Authentication", "WS99020110"));
        this.list.setProperty("WS99020120", prop.get("Authentication", "WS99020120"));
        this.list.setProperty("WS99020130", prop.get("Authentication", "WS99020130"));
        this.list.setProperty("WS99020140", prop.get("Authentication", "WS99020140"));
        this.list.setProperty("WS99020150", prop.get("Authentication", "WS99020150"));
        this.list.setProperty("WS99020160", prop.get("Authentication", "WS99020160"));
        this.list.setProperty("WS99020170", prop.get("Authentication", "WS99020170"));
        this.list.setProperty("WS99020180", prop.get("Authentication", "WS99020180"));
        this.list.setProperty("WS99020190", prop.get("Authentication", "WS99020190"));
        this.list.setProperty("WS99020500", prop.get("Authentication", "WS99020500"));
        this.list.setProperty("WS99020200", prop.get("Encryption", "WS99020200"));
        this.list.setProperty("WS99020210", prop.get("Encryption", "WS99020210"));
        this.list.setProperty("WS99020220", prop.get("Encryption", "WS99020220"));
        this.list.setProperty("WS99020230", prop.get("Encryption", "WS99020230"));
        this.list.setProperty("WS99020240", prop.get("Encryption", "WS99020240"));
        this.list.setProperty("WS99020300", prop.get("EAP", "WS99020300"));
        this.list.setProperty("WS99020310", prop.get("EAP", "WS99020310"));
        this.list.setProperty("WS99020320", prop.get("EAP", "WS99020320"));
        this.list.setProperty("WS99020330", prop.get("EAP", "WS99020330"));
        this.list.setProperty("WS99020340", prop.get("EAP", "WS99020340"));
        this.list.setProperty("WS99020350", prop.get("EAP", "WS99020350"));
        this.list.setProperty("WS99020350", prop.get("EAP", "WS99020360"));
        this.list.setProperty("WS99020350", prop.get("EAP", "WS99020370"));
        this.list.setProperty("WS99020350", prop.get("EAP", "WS99020380"));
        this.list.setProperty("WS02010HelpFile", prop.get("WDSW_SYSTEM", "WS02010HelpFile"));
        this.list.setProperty("WS03020HelpFile", prop.get("WDSW_SYSTEM", "WS03020HelpFile"));
        this.list.setProperty("WS04000HelpFile", prop.get("WDSW_SYSTEM", "WS04000HelpFile"));
        this.list.setProperty("WS05020HelpFile", prop.get("WDSW_SYSTEM", "WS05020HelpFile"));
        this.list.setProperty("WS05040HelpFile", prop.get("WDSW_SYSTEM", "WS05040HelpFile"));
        this.list.setProperty("WS05060HelpFile", prop.get("WDSW_SYSTEM", "WS05060HelpFile"));
        this.list.setProperty("WS06000HelpFile", prop.get("WDSW_SYSTEM", "WS06000HelpFile"));
        this.list.setProperty("WS07000HelpFile", prop.get("WDSW_SYSTEM", "WS07000HelpFile"));
        this.list.setProperty("WS08020HelpFile", prop.get("WDSW_SYSTEM", "WS08020HelpFile"));
        this.list.setProperty("WS16000HelpFile", prop.get("WDSW_SYSTEM", "WS16000HelpFile"));
        this.list.setProperty("WS20000HelpFile", prop.get("WDSW_SYSTEM", "WS20000HelpFile"));
        this.list.setProperty("WS21000HelpFile", prop.get("WDSW_SYSTEM", "WS21000HelpFile"));
        this.list.setProperty("WS25000HelpFile", prop.get("WDSW_SYSTEM", "WS25000HelpFile"));
        this.list.setProperty("WS26000HelpFile", prop.get("WDSW_SYSTEM", "WS26000HelpFile"));
        this.list.setProperty("WS40000HelpFile", prop.get("WDSW_SYSTEM", "WS40000HelpFile"));
        this.list.setProperty("WS40000HelpFile", prop.get("WDSW_SYSTEM", "WS41000HelpFile"));
        this.list.setProperty("WS09000HelpFile", prop.get("WDSW_SYSTEM", "WS09000HelpFile"));
        this.list.setProperty("WS98010HelpFile", prop.get("WDSW_SYSTEM", "WS98010HelpFile"));
        this.list.setProperty("WS98020HelpFile", prop.get("WDSW_SYSTEM", "WS98020HelpFile"));
        this.list.setProperty("WS98030HelpFile", prop.get("WDSW_SYSTEM", "WS98030HelpFile"));
        this.list.setProperty("WS98040HelpFile", prop.get("WDSW_SYSTEM", "WS98040HelpFile"));
        this.list.setProperty("WS98050HelpFile", prop.get("WDSW_SYSTEM", "WS98050HelpFile"));
        this.list.setProperty("WS98060HelpFile", prop.get("WDSW_SYSTEM", "WS98060HelpFile"));
        this.list.setProperty("WS98070HelpFile", prop.get("WDSW_SYSTEM", "WS98070HelpFile"));
        this.list.setProperty("WS98080HelpFile", prop.get("WDSW_SYSTEM", "WS98080HelpFile"));
        this.list.setProperty("WS98140HelpFile", prop.get("WDSW_SYSTEM", "WS98140HelpFile"));
    }

    public void getDummyDevice(Property prop) throws NumberFormatException {
        String str = prop.get("WDSW_SYSTEM", "DummyDeviceCount");
        if (str != "") {
            int num = Integer.parseInt(str);
            this.list.setProperty("DummyDeviceCount", prop.get("WDSW_SYSTEM", "DummyDeviceCount"));
            for (int i = 0; i < num; i++) {
                String n = String.valueOf(i + 1);
                this.list.setProperty("Ini_brAdminCapability" + n, prop.get("WDSW_SYSTEM", "Ini_brAdminCapability" + n));
                this.list.setProperty("Ini_sysName" + n, prop.get("WDSW_SYSTEM", "Ini_sysName" + n));
                this.list.setProperty("Ini_ifPhysAddress" + n, prop.get("WDSW_SYSTEM", "Ini_ifPhysAddress" + n));
                this.list.setProperty("Ini_brpsTCPIPAddress" + n, prop.get("WDSW_SYSTEM", "Ini_brpsTCPIPAddress" + n));
                this.list.setProperty("Ini_brpsTCPIPSubnetMask" + n, prop.get("WDSW_SYSTEM", "Ini_brpsTCPIPSubnetMask" + n));
                this.list.setProperty("Ini_hrDeviceDescr" + n, prop.get("WDSW_SYSTEM", "Ini_hrDeviceDescr" + n));
                this.list.setProperty("Ini_sysLocation" + n, prop.get("WDSW_SYSTEM", "Ini_sysLocation" + n));
                this.list.setProperty("Ini_brpsWLanAPSetupMode" + n, prop.get("WDSW_SYSTEM", "Ini_brpsWLanAPSetupMode" + n));
                this.list.setProperty("Ini_brpsWLanNetSearchSupported" + n, prop.get("WDSW_SYSTEM", "Ini_brpsWLanNetSearchSupported" + n));
                this.list.setProperty("Ini_brpsWLanDot11Supported" + n, prop.get("WDSW_SYSTEM", "Ini_brpsWLanDot11Supported" + n));
                this.list.setProperty("Ini_brpsWLanAvailableChannel" + n, prop.get("WDSW_SYSTEM", "Ini_brpsWLanAvailableChannel" + n));
            }
            return;
        }
        this.list.setProperty("DummyDeviceCount", "0");
    }

    public void getDummyNetwork(Property prop) throws NumberFormatException {
        String str = prop.get("WDSW_SYSTEM", "DummyNetworkCount");
        if (str != "") {
            int num = Integer.parseInt(str);
            this.list.setProperty("DummyNetworkCount", prop.get("WDSW_SYSTEM", "DummyNetworkCount"));
            for (int i = 0; i < num; i++) {
                String n = String.valueOf(i + 1);
                this.list.setProperty(new StringBuilder().append("Ini_brpsAvailableWLanName").append(n).toString(), prop.get("WDSW_SYSTEM", new StringBuilder().append("Ini_brpsAvailableWLanName").append(n).toString()));
                this.list.setProperty(new StringBuilder().append("Ini_brpsAvailableWLanMode").append(n).toString(), prop.get("WDSW_SYSTEM", new StringBuilder().append("Ini_brpsAvailableWLanMode").append(n).toString()));
                this.list.setProperty(new StringBuilder().append("Ini_brpsAvailableWLanCommMode").append(n).toString(), prop.get("WDSW_SYSTEM", new StringBuilder().append("Ini_brpsAvailableWLanCommMode").append(n).toString()));
                this.list.setProperty(new StringBuilder().append("Ini_brpsAvailableWLanChannel").append(n).toString(), prop.get("WDSW_SYSTEM", new StringBuilder().append("Ini_brpsAvailableWLanChannel").append(n).toString()));
                this.list.setProperty(new StringBuilder().append("Ini_brpsAvailableWLanPowerLevel").append(n).toString(), prop.get("WDSW_SYSTEM", new StringBuilder().append("Ini_brpsAvailableWLanPowerLevel").append(n).toString()));
                this.list.setProperty(new StringBuilder().append("Ini_brpsAvailableWLanAuthMode").append(n).toString(), prop.get("WDSW_SYSTEM", new StringBuilder().append("Ini_brpsAvailableWLanAuthMode").append(n).toString()));
                this.list.setProperty(new StringBuilder().append("Ini_brpsAvailableWLanEncryptMode").append(n).toString(), prop.get("WDSW_SYSTEM", new StringBuilder().append("Ini_brpsAvailableWLanEncryptMode").append(n).toString()));
            }
            return;
        }
        this.list.setProperty("DummyNetworkCount", "0");
    }

    public void getDummyInterface(Property prop) {
        this.list.setProperty("DummyMultiIF", prop.get("WDSW_SYSTEM", "DummyMultiIF"));
        this.list.setProperty("MultiIFSupported", prop.get("WDSW_SYSTEM", "MultiIFSupported"));
        this.list.setProperty("MultiIFCount", prop.get("WDSW_SYSTEM", "MultiIFCount"));
        this.list.setProperty("MultiIFWLanIndex", prop.get("WDSW_SYSTEM", "MultiIFWLanIndex"));
        this.list.setProperty("MultiIFWLanMAC", prop.get("WDSW_SYSTEM", "MultiIFWLanMAC"));
    }

    public void loadDummyDataIfNeeded(Property prop) {
        if (isDummy() && !hasConfig("DummyDeviceCount")) {
            getDummyDevice(prop);
            getDummyNetwork(prop);
            getDummyInterface(prop);
        }
    }

    public String get(String key) {
        String val;
        if (this.list != null && (val = this.list.getProperty(key)) != null) {
            return val;
        }
        return new String("");
    }

    public boolean hasConfig(String key) {
        String val = this.list.getProperty(key);
        return val != null && val.length() > 0;
    }

    public int hasInitialX() {
        String val = this.list.getProperty("-X");
        if (val == null) {
            return -1;
        }
        return Integer.valueOf(val).intValue();
    }

    public int hasInitialY() {
        String val = this.list.getProperty("-Y");
        if (val == null) {
            return -1;
        }
        return Integer.valueOf(val).intValue();
    }

    public boolean isDebug() {
        String val = this.list.getProperty("DebugMode");
        return val != null && val.equalsIgnoreCase("YES");
    }

    public boolean isDummy() {
        String val = this.list.getProperty("DebugMode");
        if (val == null) {
            return false;
        }
        return val.equalsIgnoreCase("CHECK") || val.equalsIgnoreCase("YES");
    }

    public boolean isManualMode() {
        String val = this.list.getProperty("ManualMode");
        return val != null && val.equalsIgnoreCase("YES");
    }

    public boolean isNextMode() {
        String val = this.list.getProperty("NextMode");
        return val != null && val.equalsIgnoreCase("YES");
    }

    public boolean isConfigView() {
        String val = this.list.getProperty("ConfigView");
        return val == null || !val.equalsIgnoreCase("NO");
    }

    public boolean isFileMode() {
        String val = this.list.getProperty("FileMode");
        return val != null && val.equalsIgnoreCase("YES");
    }

    public boolean isTitle() {
        String val = this.list.getProperty("Title");
        return (val == null || val.equalsIgnoreCase("NO")) ? false : true;
    }

    public boolean isSetupOnly() {
        String val = this.list.getProperty("SetupOnly");
        return val != null && val.equalsIgnoreCase("YES");
    }

    public boolean isAP() {
        String val = this.list.getProperty("isWLanAPSetupMode");
        return val == null || val.equalsIgnoreCase("TRUE");
    }

    public boolean isADHOC() {
        String val = this.list.getProperty("isWLanAPSetupMode");
        return val != null && val.equalsIgnoreCase("FALSE");
    }

    public boolean isWired() {
        String val = this.list.getProperty("isWLanAPSetupMode");
        return val != null && val.equalsIgnoreCase("WIRED");
    }

    public boolean isSupportNetSerach() {
        String val = this.list.getProperty("WLanNetSearchSupported");
        return val != null && val.equalsIgnoreCase("YES");
    }

    public boolean isOnlyDot11b() {
        String val = this.list.getProperty("isOnlydot11bModel");
        return val != null && val.equalsIgnoreCase("TRUE");
    }

    public boolean isSecured() {
        String val = this.list.getProperty("isSecuredWLan");
        return (val == null || val.equalsIgnoreCase("FALSE")) ? false : true;
    }

    public boolean isSecuredModeHigh() {
        String val = this.list.getProperty("isSecuredMode");
        return val != null && val.equalsIgnoreCase("HIGH");
    }

    public String[] getAvChannel() {
        String src = get("brpsWLanAvailableChannel");
        return getAvChannel(src);
    }

    public String[] getAvChannel(String src) throws NumberFormatException {
        ArrayList list = new ArrayList();
        StringTokenizer st = new StringTokenizer(src, ";,");
        while (st.hasMoreTokens()) {
            String token = st.nextToken();
            if (token.indexOf(45) > 0) {
                StringTokenizer st1 = new StringTokenizer(token, "-");
                String start = st1.nextToken();
                String end = st1.nextToken();
                for (int ch = Integer.parseInt(start); ch <= Integer.parseInt(end); ch++) {
                    list.add(String.valueOf(ch));
                }
            } else {
                list.add(token);
            }
        }
        String[] ret = new String[list.size()];
        for (int i = 0; i < list.size(); i++) {
            ret[i] = (String) list.get(i);
        }
        return ret;
    }

    public boolean isHexString(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ((c < '0' || c > '9') && ((c < 'a' || c > 'f') && (c < 'A' || c > 'F'))) {
                return false;
            }
        }
        return true;
    }

    public boolean isValidMyAddress(String s) {
        return (s.equals("0.0.0.0") || s.equals("127.0.0.1")) ? false : true;
    }

    public boolean isEqualSegment(String a, String b) {
        byte[] aAddr = getAddress(a);
        byte[] bAddr = getAddress(b);
        if (a.indexOf(47) < 0) {
            return (aAddr[0] < 0 || aAddr[0] > 127) ? (aAddr[0] < -128 || aAddr[0] > -65) ? aAddr[0] == bAddr[0] && aAddr[1] == bAddr[1] && aAddr[2] == bAddr[2] : aAddr[0] == bAddr[0] && aAddr[1] == bAddr[1] : aAddr[0] == bAddr[0];
        }
        byte[] aSubnet = getSubnetAddr(aAddr, getSubnetMask(a));
        byte[] bSubnet = getSubnetAddr(bAddr, getSubnetMask(b));
        if (aSubnet[0] == bSubnet[0] && aSubnet[1] == bSubnet[1] && aSubnet[2] == bSubnet[2] && aSubnet[3] == bSubnet[3]) {
            return true;
        }
        return false;
    }

    public byte[] getSubnetAddr(byte[] addr, byte[] mask) {
        byte[] subnet = new byte[4];
        for (int i = 0; i < 4; i++) {
            subnet[i] = (byte) (addr[i] & mask[i]);
        }
        return subnet;
    }

    public byte[] getSubnetMask(String addr) throws NumberFormatException {
        byte[] subchar = new byte[4];
        StringTokenizer st = new StringTokenizer(addr, "/");
        st.nextToken();
        String substr = st.nextToken();
        for (int i = 0; i < 4; i++) {
            subchar[i] = 0;
        }
        if (substr.indexOf(46) >= 0) {
            subchar = getAddress(substr);
        } else {
            int len = Integer.parseInt(substr);
            int i2 = 0;
            while (true) {
                if (i2 >= 4) {
                    break;
                }
                if (len <= 8) {
                    if (len == 8) {
                        subchar[i2] = -1;
                    } else {
                        subchar[i2] = (byte) (((1 << (8 - len)) - 1) ^ (-1));
                    }
                } else {
                    subchar[i2] = -1;
                    len -= 8;
                    i2++;
                }
            }
        }
        return subchar;
    }

    public byte[] getAddress(String str) {
        byte[] addr = new byte[4];
        for (int i = 0; i < 4; i++) {
            addr[i] = 0;
        }
        StringTokenizer st = new StringTokenizer(str, "./");
        for (int i2 = 0; i2 < 4; i2++) {
            try {
                addr[i2] = (byte) Integer.parseInt(st.nextToken());
            } catch (Exception e) {
            }
        }
        return addr;
    }

    public static boolean isConfiguredIP(String address) {
        if (!isIPAddress(address) || isDefaultIP(address) || isAPIPA(address)) {
            return false;
        }
        return true;
    }

    public static boolean canControl(String address) {
        boolean ret;
        if (!MyUtility.isDefaultIP(address) && MyUtility.isAPIPA(address)) {
            String myAddress = null;
            try {
                myAddress = InetAddress.getLocalHost().getHostAddress();
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (MyUtility.isAPIPA(myAddress)) {
                ret = false;
            } else {
                ret = true;
            }
        } else {
            ret = true;
        }
        return ret;
    }

    public static boolean isIPAddress(String address) {
        boolean ret = true;
        if (isDotIP(address)) {
            String[] addressArray = addressSplitter(address);
            for (int i = 0; i < 4; i++) {
                int temp = Integer.decode(addressArray[i]).intValue();
                if (0 > temp || temp > 255) {
                    ret = false;
                }
            }
        } else {
            ret = false;
        }
        return ret;
    }

    public static boolean isDefaultIP(String address) {
        if (address.equals("192.0.0.192")) {
            return true;
        }
        return false;
    }

    public static boolean isAPIPA(String address) {
        boolean ret;
        if (!isDotIP(address)) {
            ret = false;
        } else {
            String[] addressArray = addressSplitter(address);
            int[] intArray = new int[4];
            for (int i = 0; i < 4; i++) {
                intArray[i] = 0;
                intArray[i] = Integer.decode(addressArray[i]).intValue();
            }
            if (intArray[0] == 169 && intArray[1] == 254 && 0 <= intArray[2] && intArray[2] <= 255 && 1 <= intArray[3] && intArray[3] <= 254) {
                ret = true;
            } else {
                ret = false;
            }
        }
        return ret;
    }

    static boolean isDotIP(String address) {
        boolean ret;
        byte[] b = address.getBytes();
        int piliod = 0;
        for (int i = 0; i < b.length; i++) {
            if (b[i] != 46) {
                if (47 >= b[i] || b[i] >= 58) {
                    break;
                }
            } else {
                piliod++;
            }
        }
        if (piliod == 3) {
            ret = true;
        } else {
            ret = false;
        }
        return ret;
    }

    public static String[] addressSplitter(String s) {
        String[] ret = new String[4];
        byte[] b = s.getBytes();
        int p = 0;
        for (int i = 0; i < 4; i++) {
            int k = 0;
            while (b[p + k] != 46) {
                k++;
                if (p + k == b.length) {
                    break;
                }
            }
            byte[] b2 = new byte[k];
            for (int j = 0; j < k; j++) {
                int i2 = p;
                p++;
                b2[j] = b[i2];
            }
            ret[i] = new String(b2);
            p++;
        }
        return ret;
    }

    String convertToString(InetAddress addr) {
        String ret = "";
        byte[] b = addr.getAddress();
        for (int i = 0; i < 4; i++) {
            int ival = ((b[i] >> 4) & 15) * 16;
            ret = new StringBuilder().append(ret).append(String.valueOf(ival + (b[i] & 15))).toString();
            if (i < 3) {
                ret = new StringBuilder().append(ret).append(".").toString();
            }
        }
        return ret;
    }
}
