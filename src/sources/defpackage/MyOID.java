package defpackage;

/**
 * SNMP OID constants for Brother device communication.
 * Base OIDs are stored without instance suffix (.0).
 * Use withInstance() or withIndex() helpers to append suffixes.
 */
public interface MyOID {

    /**
     * Appends ".0" instance suffix to an OID.
     * @param baseOid The base OID
     * @return OID with ".0" suffix
     */
    static String withInstance(String baseOid) {
        return baseOid + ".0";
    }

    /**
     * Appends an index suffix to an OID.
     * @param baseOid The base OID
     * @param index The index value
     * @return OID with index suffix
     */
    static String withIndex(String baseOid, int index) {
        return baseOid + "." + index;
    }

    // System Information (MIB-2 Standard)
    public static final String sysName = "1.3.6.1.2.1.1.5";
    public static final String sysLocation = "1.3.6.1.2.1.1.6";
    public static final String ifPhysAddress = "1.3.6.1.2.1.2.2.1.6";
    public static final String hrDeviceDescr = "1.3.6.1.2.1.25.3.2.1.3";
    public static final String brAdminCapability = "1.3.6.1.4.1.2435.2.4.3.1.99.1";
    public static final String brBasicSettingConfigured = "1.3.6.1.4.1.2435.2.4.3.1.1.1";
    public static final String brpsTCPIPAddress = "1.3.6.1.4.1.2435.2.4.3.1240.5.2.3";
    public static final String brpsTCPIPSubnetMask = "1.3.6.1.4.1.2435.2.4.3.1240.5.2.4";
    public static final String brpsTCPIPGateway = "1.3.6.1.4.1.2435.2.4.3.1240.5.2.5";
    public static final String brpsTCPIPMethod = "1.3.6.1.4.1.2435.2.4.3.1240.5.2.6";
    public static final String brTCPIPUpdate = "1.3.6.1.4.1.2435.2.4.3.1240.5.2.12";
    public static final String brpsVerifyPhysAddress = "1.3.6.1.4.1.2435.2.4.3.1.101.1";
    public static final String brpsWLanAPSetupMode = "1.3.6.1.4.1.2435.2.4.3.100.11.1.1";
    public static final String brpsWLanNetSearchSupported = "1.3.6.1.4.1.2435.2.4.3.100.1.11.1";
    public static final String brpsWLanDot11Supported = "1.3.6.1.4.1.2435.2.4.3.100.1.1.1";
    public static final String brpsWLanMode = "1.3.6.1.4.1.2435.2.4.3.100.11.1.2";
    public static final String brpsWLanName = "1.3.6.1.4.1.2435.2.4.3.100.11.1.3";
    public static final String brpsWLanCommMode = "1.3.6.1.4.1.2435.2.4.3.100.11.1.4";
    public static final String brpsWLanAvailableChannel = "1.3.6.1.4.1.2435.2.4.3.100.1.1.2";
    public static final String brpsWLanChannel = "1.3.6.1.4.1.2435.2.4.3.100.11.1.5";
    public static final String brpsWLanEncryptMode = "1.3.6.1.4.1.2435.2.4.3.100.11.11.1";
    public static final String brpsWLanWepKeyDefaultIndex = "1.3.6.1.4.1.2435.2.4.3.100.11.11.101.1";
    public static final String brpsWLanWepKeyIndex = "1.3.6.1.4.1.2435.2.4.3.100.11.11.101.11.1.1";
    public static final String brpsWLanWepKeySize = "1.3.6.1.4.1.2435.2.4.3.100.11.11.101.11.1.2";
    public static final String brpsWLanWepKeyType = "1.3.6.1.4.1.2435.2.4.3.100.11.11.101.11.1.3";
    public static final String brpsWLanWepKey = "1.3.6.1.4.1.2435.2.4.3.100.11.11.101.11.1.4";
    public static final String brpsWLanNetworkKey = "1.3.6.1.4.1.2435.2.4.3.100.11.11.102.1";
    public static final String brpsWLanAuthMode = "1.3.6.1.4.1.2435.2.4.3.100.11.11.11";
    public static final String brpsWLanAuthEAP = "1.3.6.1.4.1.2435.2.4.3.100.11.11.12";
    public static final String brpsWLanAuthUserID = "1.3.6.1.4.1.2435.2.4.3.100.11.11.13";
    public static final String brpsWLanAuthUserPass = "1.3.6.1.4.1.2435.2.4.3.100.11.11.14";
    public static final String brpsWLanAssociate = "1.3.6.1.4.1.2435.2.4.3.100.11.11.21";
    public static final String brpsWLanAssociateTestResult = "1.3.6.1.4.1.2435.2.4.3.100.11.11.22";
    public static final String brpsWLanAssociateResult = "1.3.6.1.4.1.2435.2.4.3.100.11.11.23";
    public static final String brpsAvailableWLanScan = "1.3.6.1.4.1.2435.2.4.3.100.1.11.2";
    public static final String brpsAvailableWLanCount = "1.3.6.1.4.1.2435.2.4.3.100.1.11.10";
    public static final String brpsAvailableWLanIndex = "1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.1";
    public static final String brpsAvailableWLanName = "1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.2";
    public static final String brpsAvailableWLanMode = "1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.3";
    public static final String brpsAvailableWLanCommMode = "1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.4";
    public static final String brpsAvailableWLanChannel = "1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.5";
    public static final String brpsAvailableWLanPowerLevel = "1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.6";
    public static final String brpsAvailableWLanAuthMode = "1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.7";
    public static final String brpsAvailableWLanEncryptMode = "1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.8";
    public static final String brMultiIFTCPIPAddress = "1.3.6.1.4.1.2435.2.4.4.1240.5.2.1.1.1";
    public static final String brMultiIFTCPIPSubnetMask = "1.3.6.1.4.1.2435.2.4.4.1240.5.2.1.1.2";
    public static final String brMultiIFTCPIPGateway = "1.3.6.1.4.1.2435.2.4.4.1240.5.2.1.1.3";
    public static final String brMultiIFTCPIPMethod = "1.3.6.1.4.1.2435.2.4.4.1240.5.2.1.1.4";
    public static final String brMultiIFTCPIPUpdate = "1.3.6.1.4.1.2435.2.4.4.1240.5.2.12";
    public static final String brMultiIFType = "1.3.6.1.4.1.2435.2.4.4.1240.1.5.1.2";
    public static final String brMultiIFSupported = "1.3.6.1.4.1.2435.2.4.4.1240.1.1";
    public static final String brMultiIFCount = "1.3.6.1.4.1.2435.2.4.4.1240.1.4";
    public static final String brMultiIFInterfaceEnable_Wired = "1.3.6.1.4.1.2435.2.4.4.1240.1.5.1.9.1";
    public static final String brMultiIFInterfaceEnable_Wireless = "1.3.6.1.4.1.2435.2.4.4.1240.1.5.1.9.2";
    public static final String brpsAvailableWLanScanWaitTime = "1.3.6.1.4.1.2435.2.4.3.100.1.11.3";
    public static final String brpsWLanCapabilityEncryptModeCount = "1.3.6.1.4.1.2435.2.4.3.100.1.1.3";
    public static final String brpsWLanCapabilityEncryptModeSupported = "1.3.6.1.4.1.2435.2.4.3.100.1.1.4.1.4";
    public static final String brpsWLanCapabilityAuthModeCount = "1.3.6.1.4.1.2435.2.4.3.100.1.1.5";
    public static final String brpsWLanCapabilityAuthModeSupported = "1.3.6.1.4.1.2435.2.4.3.100.1.1.6.1.4";
    public static final String brpsWLanCapabilityAuthEAPCount = "1.3.6.1.4.1.2435.2.4.3.100.1.1.7";
    public static final String brpsWLanCapabilityAuthEAPSupported = "1.3.6.1.4.1.2435.2.4.3.100.1.1.8.1.4";
}
