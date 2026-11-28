package defpackage;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JTextField;

/* loaded from: SetupWizard.jar:Sequence.class */
public class Sequence implements ActionListener, Runnable {
    SetupWiz parent;
    Thread timer;
    int remain;
    boolean back;
    static final int AuthUnknownValue = 0;
    static final int AuthOpenSystemValue = 1;
    static final int AuthSharedValue = 2;
    static final int AuthWPAPSKValue = 3;
    static final int AuthWPA1xValue = 4;
    static final int AuthWPA11iValue = 5;
    static final int AuthWPA2Value = 6;
    static final int AuthLEAPValue = 7;
    static final int AuthEAPFastNoneValue = 8;
    static final int AuthEAPFastMSCHAPv2Value = 9;
    static final int AuthEAPFastGTCValue = 10;
    static final int AuthEAPFastTLSValue = 11;
    static final int EncUnknownValue = 0;
    static final int EncNoneValue = 1;
    static final int EncWEPValue = 2;
    static final int EncTKIPValue = 3;
    static final int EncAESValue = 4;
    static final int EncCKIPValue = 5;
    static final int EapUnknownValue = 0;
    static final int EapMD5Value = 1;
    static final int EapTLSValue = 2;
    static final int EapTTLSValue = 3;
    static final int EapPEAPValue = 4;
    static final int EapLEAPValue = 5;
    static final int EapFastValue = 6;

    Sequence(SetupWiz par) {
        this.parent = par;
    }

    public void actionPerformed(ActionEvent ev) {
        try {
            int change = 1;
            int page = this.parent.currentpage;
            switch (page) {
                case 0:
                    change = procWelcome(ev);
                    break;
                case 1:
                    change = procDevlistAP(ev);
                    break;
                case 2:
                    change = procIpAddress(ev);
                    break;
                case 3:
                    change = procNetworkName(ev);
                    break;
                case 4:
                    change = procNetworkList(ev);
                    break;
                case 5:
                    change = procAssociation(ev);
                    break;
                case 6:
                    change = procAdhocAss(ev);
                    break;
                case 7:
                    change = procAssociationWEP(ev);
                    break;
                case 8:
                    change = procEAPAuth(ev);
                    break;
                case 9:
                    change = procSubmitSetting(ev);
                    break;
                case 10:
                    change = procConnectEth(ev);
                    break;
                case 11:
                    change = procDisconnEth(ev);
                    break;
                case SnmpConstants.SNMP_ERR_INCONSISTENTVALUE /* 12 */:
                    change = procChangeSetting1(ev);
                    break;
                case SnmpConstants.SNMP_ERR_RESOURCEUNAVAILABLE /* 13 */:
                    change = procChangeSetting2(ev);
                    break;
                case SnmpConstants.SNMP_ERR_COMMITFAILED /* 14 */:
                    change = procChangeSetting3(ev);
                    break;
                case SnmpConstants.SNMP_ERR_UNDOFAILED /* 15 */:
                    change = procComplete(ev);
                    break;
                case 16:
                    change = procConfigView(ev);
                    break;
                case 17:
                    change = procPleaseRetry(ev);
                    break;
            }
            if (change != 0) {
                this.parent.changePage(change == 2);
            }
        } catch (Exception e) {
            if (SetupWizard.debugLevel > 0) {
                System.err.println(e);
            }
        }
    }

    private void setIPAddrPageNextState() {
        Panel p = this.parent.contents[2];
        if (p.p05jRadioButton1.isSelected()) {
            p.p05jButton1.setEnabled(true);
            return;
        }
        int[] lenlist = p.IPText1.getLength();
        for (int i = 0; i < 4; i++) {
            Panel.IPAddrlen[i] = lenlist[i];
        }
        int[] lenlist2 = p.IPText2.getLength();
        for (int i2 = 0; i2 < 4; i2++) {
            Panel.IPAddrlen[i2 + 4] = lenlist2[i2];
        }
        if (Panel.IPAddrlen[0] > 0 && Panel.IPAddrlen[1] > 0 && Panel.IPAddrlen[2] > 0 && Panel.IPAddrlen[3] > 0 && Panel.IPAddrlen[4] > 0 && Panel.IPAddrlen[5] > 0 && Panel.IPAddrlen[6] > 0 && Panel.IPAddrlen[7] > 0) {
            p.p05jButton1.setEnabled(true);
        } else {
            p.p05jButton1.setEnabled(false);
        }
    }

    public void refleshCombo(JComboBox combo, String[] list) {
        combo.removeAllItems();
        for (String str : list) {
            combo.addItem(str);
        }
    }

    public void setupSettingPageLocation(Panel p, int auto) {
        // Simplified layout - no longer need dynamic repositioning
        // The Panel now has fixed positions for Printer/Network/Security rows
        // Just hide the unused legacy fields
        p.p09TjLabel4b.setVisible(false);
        p.p09TjLabel4c.setVisible(false);
        p.p09jLabel2b.setVisible(false);
        p.p09jLabel2c.setVisible(false);
    }

    public void setupIPAddress() {
        Panel p = this.parent.contents[2];
        Printer dev = this.parent.currentDevice;
        try {
            int automode = ((AsnInteger) dev.getValue("1.3.6.1.4.1.2435.2.4.3.1240.5.2.6.0")).getValue();
            if (automode == 0) {
                p.p05jRadioButton1.setSelected(true);
                p.IPText1.clear();
                p.IPText2.clear();
                p.IPText3.clear();
                p.IPText1.setEnabled(false);
                p.IPText2.setEnabled(false);
                p.IPText3.setEnabled(false);
            } else if (automode == 7) {
                p.p05jRadioButton2.setSelected(true);
                p.IPText1.setText(dev.getValue("1.3.6.1.4.1.2435.2.4.3.1240.5.2.3.0").toString());
                p.IPText2.setText(dev.getValue("1.3.6.1.4.1.2435.2.4.3.1240.5.2.4.0").toString());
                p.IPText3.setText(dev.getValue("1.3.6.1.4.1.2435.2.4.3.1240.5.2.5.0").toString());
                p.IPText1.setEnabled(true);
                p.IPText2.setEnabled(true);
                p.IPText3.setEnabled(true);
            }
        } catch (Exception e) {
        }
    }

    public void setupSettingPage() {
        Panel p = this.parent.contents[9];
        Printer dev = this.parent.currentDevice;
        if (SetupWizard.debugLevel > 0) {
            dev.printVars();
        }
        // Use hrDeviceDescr (model name like "Brother HL-5370DW series") instead of sysName (node ID)
        try {
            p.p09jLabel1.setText(MyUtility.getDecodedString((AsnOctets) dev.getValue("1.3.6.1.2.1.25.3.2.1.3.1"), this.parent.conf.get("CharacterSet")));
        } catch (Exception e) {
            // Fallback to sysName if hrDeviceDescr not available
            try {
                p.p09jLabel1.setText(MyUtility.getDecodedString((AsnOctets) dev.getValue("1.3.6.1.2.1.1.5.0"), this.parent.conf.get("CharacterSet")));
            } catch (Exception e2) {
                p.p09jLabel1.setText("");
            }
        }
        try {
            int automode = ((AsnInteger) dev.getValue("1.3.6.1.4.1.2435.2.4.3.1240.5.2.6.0")).getValue();
            setupSettingPageLocation(p, automode);
            if (automode == 0) {
                p.p09jLabel2.setText(this.parent.message.getMessage("WS07000150"));
            } else if (automode == 7) {
                p.p09jLabel2.setText(dev.getValue("1.3.6.1.4.1.2435.2.4.3.1240.5.2.3.0").toString());
                p.p09jLabel2b.setText(dev.getValue("1.3.6.1.4.1.2435.2.4.3.1240.5.2.4.0").toString());
                p.p09jLabel2c.setText(dev.getValue("1.3.6.1.4.1.2435.2.4.3.1240.5.2.5.0").toString());
            }
        } catch (Exception e2) {
            setupSettingPageLocation(p, 0);
            p.p09jLabel2.setText("");
        }
        try {
            int commmode = ((AsnInteger) dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.1.4.0")).getValue();
            if (commmode == 1) {
                p.p09jLabel3.setText(this.parent.message.getMessage("WS07000070"));
            } else {
                p.p09jLabel3.setText(new StringBuilder().append(this.parent.message.getMessage("WS07000080")).append(" (").append(this.parent.message.getMessage("WS07000220")).append(((AsnInteger) dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.1.5.0")).toString()).append(")").toString());
            }
        } catch (Exception e3) {
            if (DemoMode.isConnectionSimulated()) {
                if (this.parent.conf.isADHOC()) {
                    p.p09jLabel3.setText(new StringBuilder().append(this.parent.message.getMessage("WS07000080")).append(" (").append(this.parent.message.getMessage("WS07000220")).append("6)").toString());
                } else {
                    p.p09jLabel3.setText(this.parent.message.getMessage("WS07000070"));
                }
            } else {
                p.p09jLabel3.setText("");
            }
        }
        // Set network name
        try {
            String tmpname = MyUtility.getDecodedString((AsnOctets) dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.1.3.0"), this.parent.conf.get("CharacterSet"));
            p.p09jLabel4.setText(tmpname.replace((char) 0, ' ').trim());
        } catch (Exception e4) {
            if (DemoMode.isConnectionSimulated()) {
                p.p09jLabel4.setText("HELLO");
            } else {
                p.p09jLabel4.setText("");
            }
        }
        // Set security status - simple, clear descriptions
        try {
            int authmode = getAuthMode(this.parent, dev);
            int encmode = getEncMode(this.parent, dev);
            String securityText;
            boolean isOpenNetwork = (authmode == 1 && encmode == 1);
            if (isOpenNetwork) {
                securityText = "Open (no password)";
            } else if (authmode == 6) {
                securityText = "WPA2";
            } else if (authmode == 3) {
                securityText = "WPA";
            } else if (authmode == 2 || encmode == 2) {
                securityText = "WEP";
            } else if (authmode >= 7) {
                securityText = "Enterprise";
            } else {
                securityText = "Protected";
            }
            p.p09jLabel5.setText(securityText);
            // Show security warning for open networks
            p.p09SecurityIcon.setVisible(isOpenNetwork);
            p.p09SecurityWarning.setVisible(isOpenNetwork);
        } catch (Exception e5) {
            p.p09jLabel5.setText("");
            p.p09SecurityIcon.setVisible(false);
            p.p09SecurityWarning.setVisible(false);
        }
    }

    public void setupChangingSettingPage() {
        Panel p = this.parent.contents[14];
        Printer dev = this.parent.currentDevice;
        if (SetupWizard.debugLevel > 0) {
            dev.printVars();
        }
        try {
            int commmode = ((AsnInteger) dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.1.4.0")).getValue();
            if (commmode == 1) {
                p.p29jLabel4.setText(this.parent.message.getMessage("WS07000070"));
                p.p29jLabel5.setText("");
            } else {
                p.p29jLabel4.setText(this.parent.message.getMessage("WS07000080"));
                p.p29jLabel5.setText(((AsnInteger) dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.1.5.0")).toString());
            }
        } catch (Exception e) {
            p.p29jLabel4.setText("");
            p.p29jLabel5.setText("");
        }
        try {
            String tmpname = new StringBuilder().append(MyUtility.getDecodedString((AsnOctets) dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.1.3.0"), this.parent.conf.get("CharacterSet"))).append("\n").toString();
            p.p29jLabel6.setText(tmpname.replace((char) 0, ' '));
        } catch (Exception e2) {
            if (DemoMode.isConnectionSimulated()) {
                p.p29jLabel6.setText("HELLO");
            } else {
                p.p29jLabel6.setText("");
            }
        }
        try {
            int authmode = ((AsnInteger) dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.11.11.0")).getValue();
            if (Integer.parseInt(this.parent.conf.get("WS99020100")) == authmode) {
                p.p29jLabel7.setText(this.parent.message.getMessage("WS99020100"));
            }
            if (Integer.parseInt(this.parent.conf.get("WS99020110")) == authmode) {
                p.p29jLabel7.setText(this.parent.message.getMessage("WS99020110"));
            }
            if (Integer.parseInt(this.parent.conf.get("WS99020120")) == authmode) {
                p.p29jLabel7.setText(this.parent.message.getMessage("WS99020120"));
            }
            if (Integer.parseInt(this.parent.conf.get("WS99020130")) == authmode) {
                p.p29jLabel7.setText(this.parent.message.getMessage("WS99020130"));
            }
            if (Integer.parseInt(this.parent.conf.get("WS99020140")) == authmode) {
                p.p29jLabel7.setText(this.parent.message.getMessage("WS99020140"));
            }
            if (Integer.parseInt(this.parent.conf.get("WS99020150")) == authmode) {
                p.p29jLabel7.setText(this.parent.message.getMessage("WS99020150"));
            }
            if (Integer.parseInt(this.parent.conf.get("WS99020160")) == authmode) {
                p.p29jLabel7.setText(this.parent.message.getMessage("WS99020160"));
            }
            if (Integer.parseInt(this.parent.conf.get("WS99020170")) == authmode) {
                p.p29jLabel7.setText(this.parent.message.getMessage("WS99020170"));
            }
            if (Integer.parseInt(this.parent.conf.get("WS99020180")) == authmode) {
                p.p29jLabel7.setText(this.parent.message.getMessage("WS99020180"));
            }
            if (Integer.parseInt(this.parent.conf.get("WS99020190")) == authmode) {
                p.p29jLabel7.setText(this.parent.message.getMessage("WS99020190"));
            }
            if (Integer.parseInt(this.parent.conf.get("WS99020500")) == authmode) {
                p.p29jLabel7.setText(this.parent.message.getMessage("WS99020500"));
            }
        } catch (Exception e3) {
            p.p29jLabel7.setText("");
        }
        try {
            int encmode = getEncMode(this.parent, dev);
            if (encmode == 1) {
                p.p29jLabel8.setText(this.parent.message.getMessage("WS99020200"));
            }
            if (encmode == 2) {
                p.p29jLabel8.setText(this.parent.message.getMessage("WS99020210"));
            }
            if (encmode == 3) {
                p.p29jLabel8.setText(this.parent.message.getMessage("WS99020220"));
            }
            if (encmode == 4) {
                p.p29jLabel8.setText(this.parent.message.getMessage("WS99020230"));
            }
            if (encmode == 5) {
                p.p29jLabel8.setText(this.parent.message.getMessage("WS99020240"));
            }
        } catch (Exception e4) {
            p.p29jLabel8.setText("");
        }
        p.p29jLabel9.setText("");
    }

    public void updateIPAddress() {
        Panel p = this.parent.contents[2];
        String ip = p.IPText1.getText();
        String subnet = p.IPText2.getText();
        String gateway = p.IPText3.getText();
        int automode = p.p05jRadioButton1.isSelected() ? 0 : 7;
        try {
            this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.1240.5.2.3.0", new AsnOctets(InetAddress.getByName(ip))));
            this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.1240.5.2.4.0", new AsnOctets(InetAddress.getByName(subnet))));
            this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.1240.5.2.5.0", new AsnOctets(InetAddress.getByName(gateway))));
        } catch (UnknownHostException e) {
        }
        this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.1240.5.2.6.0", new AsnInteger(automode)));
    }

    public void updateNetworkName() throws NumberFormatException, UnsupportedEncodingException {
        String name = this.parent.contents[3].p06jTextField1.getText();
        byte[] bname = MyUtility.getEncodedBytes(name, this.parent.conf.get("CharacterSet"));
        int adhoc = this.parent.contents[3].p06jCheckBox1.isSelected() ? 2 : 1;
        int channel = Integer.parseInt((String) this.parent.contents[3].p06jComboBox1.getSelectedItem());
        this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.1.2.0", new AsnInteger(1)));
        this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.1.3.0", new AsnOctets(bname)));
        this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.1.4.0", new AsnInteger(adhoc)));
        this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.1.5.0", new AsnInteger(channel)));
        this.parent.netListIndex = -1;
    }

    public void updateNetworkList(int index) throws java.io.UnsupportedEncodingException {
        String indstr = new StringBuilder().append(".").append(String.valueOf(index + 1)).toString();
        String lanname = MyUtility.getDecodedString((AsnOctets) this.parent.net.dev.getValue(new StringBuilder().append(MyOID.brpsAvailableWLanName).append(indstr).toString()), this.parent.conf.get("CharacterSet"));
        int lanmode = Integer.decode(this.parent.net.dev.getValue(new StringBuilder().append(MyOID.brpsAvailableWLanMode).append(indstr).toString()).toString()).intValue();
        int commode = Integer.decode(this.parent.net.dev.getValue(new StringBuilder().append(MyOID.brpsAvailableWLanCommMode).append(indstr).toString()).toString()).intValue();
        int channel = 0;
        if (commode >= 2) {
            channel = Integer.decode(this.parent.net.dev.getValue(new StringBuilder().append(MyOID.brpsAvailableWLanChannel).append(indstr).toString()).toString()).intValue();
        }
        int authmode = Integer.decode(this.parent.net.dev.getValue(new StringBuilder().append(MyOID.brpsAvailableWLanAuthMode).append(indstr).toString()).toString()).intValue();
        int encmode = Integer.decode(this.parent.net.dev.getValue(new StringBuilder().append(MyOID.brpsAvailableWLanEncryptMode).append(indstr).toString()).toString()).intValue();
        // Network is secured if auth > 1 (not Open) or encrypt > 1 (not None)
        // Auth: 1=Open, 2=Shared/WEP, 3=WPA-PSK, 6=WPA2, etc.
        // Encrypt: 1=None, 2=WEP, 3=TKIP, 4=AES
        if (authmode > 1 || encmode > 1) {
            this.parent.currentDevice.isSecuredWirelessNetwork = true;
        } else {
            this.parent.currentDevice.isSecuredWirelessNetwork = false;
        }
        byte[] bname = MyUtility.getEncodedBytes(lanname, this.parent.conf.get("CharacterSet"));
        this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.1.3.0", new AsnOctets(bname)));
        this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.1.2.0", new AsnInteger(lanmode)));
        this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.1.4.0", new AsnInteger(commode)));
        if (commode >= 2) {
            this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.1.5.0", new AsnInteger(channel)));
        }
        // Store detected auth/enc modes so Association page can auto-select them
        this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.11.0", new AsnInteger(authmode)));
        this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.1.0", new AsnInteger(encmode)));
    }

    public void updateAssociation() throws UnsupportedEncodingException {
        byte[] bkey;
        String modestr = (String) this.parent.contents[5].p08jComboBox1.getSelectedItem();
        int assmode = getAuthValue(this.parent, modestr);
        String encstr = (String) this.parent.contents[5].p08jComboBox2.getSelectedItem();
        int encmode = getEncValue(this.parent, encstr);
        String key = this.parent.contents[5].p08jTextField1.getText();
        int keysize = -1;
        int keytype = -1;
        if (encmode == Integer.parseInt(this.parent.conf.get("WS99020220")) || encmode == Integer.parseInt(this.parent.conf.get("WS99020230"))) {
            keytype = 2;
        } else {
            int l = key.length();
            if (l == 5 || l == 10) {
                keysize = 1;
            } else if (l == 13 || l == 26) {
                keysize = 2;
            }
            if (l == 5 || l == 13) {
                keytype = 2;
            } else if (l == 10 || l == 26) {
                keytype = 1;
            }
        }
        if (keytype == 1) {
            bkey = encodeBSES(encodeHex(key));
        } else {
            byte[] bname = MyUtility.getEncodedBytes(key, this.parent.conf.get("CharacterSet"));
            bkey = encodeBSES(bname);
        }
        this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.11.0", new AsnInteger(assmode)));
        this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.1.0", new AsnInteger(encmode)));
        if (encmode == Integer.parseInt(this.parent.conf.get("WS99020210")) || (encmode == Integer.parseInt(this.parent.conf.get("WS99020200")) && assmode == Integer.parseInt(this.parent.conf.get("WS99020110")))) {
            this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.101.11.1.1.0", new AsnInteger(1)));
            this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.101.11.1.2.1", new AsnInteger(keysize)));
            this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.101.11.1.3.1", new AsnInteger(keytype)));
            this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.101.11.1.4.1", new AsnOctets(bkey)));
            this.parent.currentDevice.WEPKey[0] = key;
        } else if (encmode != Integer.parseInt(this.parent.conf.get("WS99020240")) && assmode != Integer.parseInt(this.parent.conf.get("WS99020170")) && assmode != Integer.parseInt(this.parent.conf.get("WS99020180")) && assmode != Integer.parseInt(this.parent.conf.get("WS99020190")) && assmode != Integer.parseInt(this.parent.conf.get("WS99020500"))) {
            this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.102.1.0", new AsnOctets(bkey)));
            this.parent.currentDevice.NetKey = key;
        }
        this.parent.currentSSID = MyUtility.getDecodedString((AsnOctets) this.parent.currentDevice.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.1.3.0"), this.parent.conf.get("CharacterSet"));
    }

    public void updateAdAssociation() throws UnsupportedEncodingException {
        byte[] bkey;
        String name = this.parent.contents[6].p16jTextField3.getText();
        byte[] bname = MyUtility.getEncodedBytes(name, this.parent.conf.get("CharacterSet"));
        String modestr = (String) this.parent.contents[6].p16jComboBox1.getSelectedItem();
        int assmode = getAuthValue(this.parent, modestr);
        String encstr = (String) this.parent.contents[6].p16jComboBox2.getSelectedItem();
        int encmode = getEncValue(this.parent, encstr);
        String key = this.parent.contents[6].p16jTextField1.getText();
        int keysize = -1;
        int keytype = -1;
        if (encmode == Integer.parseInt(this.parent.conf.get("WS99020220")) || encmode == Integer.parseInt(this.parent.conf.get("WS99020230"))) {
            keytype = 2;
        } else {
            int l = key.length();
            if (l == 5 || l == 10) {
                keysize = 1;
            } else if (l == 13 || l == 26) {
                keysize = 2;
            }
            if (l == 5 || l == 13) {
                keytype = 2;
            } else if (l == 10 || l == 26) {
                keytype = 1;
            }
        }
        if (keytype == 1) {
            bkey = encodeBSES(encodeHex(key));
        } else {
            byte[] bkname = MyUtility.getEncodedBytes(key, this.parent.conf.get("CharacterSet"));
            bkey = encodeBSES(bkname);
        }
        this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.1.3.0", new AsnOctets(bname)));
        this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.11.0", new AsnInteger(assmode)));
        this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.1.0", new AsnInteger(encmode)));
        if (encmode == 2 || (encmode == 1 && assmode == 2)) {
            this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.101.11.1.1.0", new AsnInteger(1)));
            this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.101.11.1.2.1", new AsnInteger(keysize)));
            this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.101.11.1.3.1", new AsnInteger(keytype)));
            this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.101.11.1.4.1", new AsnOctets(bkey)));
            this.parent.currentDevice.WEPKey[0] = key;
        } else if (encmode == Integer.parseInt(this.parent.conf.get("WS99020240")) || assmode == Integer.parseInt(this.parent.conf.get("WS99020170")) || assmode == Integer.parseInt(this.parent.conf.get("WS99020180")) || assmode == Integer.parseInt(this.parent.conf.get("WS99020190")) || assmode == Integer.parseInt(this.parent.conf.get("WS99020500"))) {
            String id = this.parent.contents[5].p21jTextField1.getText();
            String pw = this.parent.contents[5].p21jTextField2.getText();
            byte[] id_byte = MyUtility.getEncodedBytes(id, this.parent.conf.get("CharacterSet"));
            this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.13.0", new AsnOctets(id_byte)));
            byte[] pw_byte = MyUtility.getEncodedBytes(pw, this.parent.conf.get("CharacterSet"));
            this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.14.0", new AsnOctets(pw_byte)));
        } else {
            this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.102.1.0", new AsnOctets(bkey)));
            this.parent.currentDevice.NetKey = key;
        }
        this.parent.currentSSID = MyUtility.getDecodedString((AsnOctets) this.parent.currentDevice.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.1.3.0"), this.parent.conf.get("CharacterSet"));
    }

    public void updateAssociationWEP() throws UnsupportedEncodingException {
        byte[] bkey;
        Panel p = this.parent.contents[7];
        String modestr = (String) p.p20jComboBox1.getSelectedItem();
        int assmode = getAuthValue(this.parent, modestr);
        String encstr = (String) p.p20jComboBox2.getSelectedItem();
        int encmode = getEncValue(this.parent, encstr);
        int wepind = 0;
        String key = "";
        if (encmode == 1 || encmode == 2) {
            if (p.p20jRadioButton1.isSelected()) {
                key = p.p20jTextField1.getText();
                wepind = 1;
            } else if (p.p20jRadioButton2.isSelected()) {
                key = p.p20jTextField2.getText();
                wepind = 2;
            } else if (p.p20jRadioButton3.isSelected()) {
                key = p.p20jTextField3.getText();
                wepind = 3;
            } else if (p.p20jRadioButton4.isSelected()) {
                key = p.p20jTextField4.getText();
                wepind = 4;
            }
        } else if (encmode == 3 || encmode == 4) {
            if (assmode != 8 && assmode != 9 && assmode != 10 && assmode != 11) {
                key = p.p20jTextField5.getText();
            }
        } else {
            key = "";
        }
        int keysize = -1;
        int keytype = -1;
        if (encmode == Integer.parseInt(this.parent.conf.get("WS99020220")) || encmode == Integer.parseInt(this.parent.conf.get("WS99020230"))) {
            if (assmode != 8 && assmode != 9 && assmode != 10 && assmode != 11) {
                keytype = 2;
            }
        } else {
            int l = key.length();
            if (l == 5 || l == 10) {
                keysize = 1;
            } else if (l == 13 || l == 26) {
                keysize = 2;
            }
            if (l == 5 || l == 13) {
                keytype = 2;
            } else if (l == 10 || l == 26) {
                keytype = 1;
            }
        }
        if (keytype == 1) {
            bkey = encodeBSES(encodeHex(key));
        } else {
            byte[] bname = MyUtility.getEncodedBytes(key, this.parent.conf.get("CharacterSet"));
            bkey = encodeBSES(bname);
        }
        this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.11.0", new AsnInteger(assmode)));
        this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.1.0", new AsnInteger(encmode)));
        if (encmode == Integer.parseInt(this.parent.conf.get("WS99020210")) || (encmode == Integer.parseInt(this.parent.conf.get("WS99020200")) && assmode == Integer.parseInt(this.parent.conf.get("WS99020110")))) {
            this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.101.11.1.1.0", new AsnInteger(wepind)));
            String wepindstr = String.valueOf(wepind);
            this.parent.currentDevice.set(new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.11.11.101.11.1.2.").append(wepindstr).toString(), new AsnInteger(keysize)));
            this.parent.currentDevice.set(new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.11.11.101.11.1.3.").append(wepindstr).toString(), new AsnInteger(keytype)));
            this.parent.currentDevice.set(new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.11.11.101.11.1.4.").append(wepindstr).toString(), new AsnOctets(bkey)));
            this.parent.currentDevice.WEPKey[wepind - 1] = key;
        } else if ((encmode == Integer.parseInt(this.parent.conf.get("WS99020220")) || encmode == Integer.parseInt(this.parent.conf.get("WS99020230"))) && assmode != Integer.parseInt(this.parent.conf.get("WS99020170")) && assmode != Integer.parseInt(this.parent.conf.get("WS99020180")) && assmode != Integer.parseInt(this.parent.conf.get("WS99020190")) && assmode != Integer.parseInt(this.parent.conf.get("WS99020500"))) {
            this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.102.1.0", new AsnOctets(bkey)));
            this.parent.currentDevice.NetKey = key;
        }
        this.parent.currentSSID = MyUtility.getDecodedString((AsnOctets) this.parent.currentDevice.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.1.3.0"), this.parent.conf.get("CharacterSet"));
    }

    public void updateEAP() throws UnsupportedEncodingException {
        Panel p = this.parent.contents[8];
        String eapID = p.p21jTextField1.getText();
        String eapPW = p.p21jTextField2.getText();
        byte[] bid = MyUtility.getEncodedBytes(eapID, this.parent.conf.get("CharacterSet"));
        byte[] eid = encodeBSES(bid);
        byte[] bpw = MyUtility.getEncodedBytes(eapPW, this.parent.conf.get("CharacterSet"));
        byte[] epw = encodeBSES(bpw);
        this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.13.0", new AsnOctets(eid)));
        this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.14.0", new AsnOctets(epw)));
        this.parent.currentDevice.EapID = eapID;
        this.parent.currentDevice.EapPW = eapPW;
        this.parent.currentSSID = MyUtility.getDecodedString((AsnOctets) this.parent.currentDevice.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.1.3.0"), this.parent.conf.get("CharacterSet"));
    }

    private void setTmpAddressMode(Printer dev) {
        int automode = -1;
        try {
            automode = ((AsnInteger) dev.getValue("1.3.6.1.4.1.2435.2.4.3.1240.5.2.6.0")).getValue();
        } catch (Exception e) {
        }
        if (automode < 0) {
            dev.set(new varbind("1.3.6.1.4.1.2435.2.4.3.1240.5.2.6.0", new AsnInteger(0)));
        }
    }

    private void pageHelp() throws IOException {
        String helpfile = "";
        switch (this.parent.currentpage) {
            case 0:
                helpfile = "WS02010HelpFile";
                break;
            case 1:
                helpfile = "WS03020HelpFile";
                break;
            case 2:
                helpfile = "WS04000HelpFile";
                break;
            case 3:
                helpfile = "WS05020HelpFile";
                break;
            case 4:
                helpfile = "WS05040HelpFile";
                break;
            case 5:
                helpfile = "WS06000HelpFile";
                break;
            case 6:
                helpfile = "WS16000HelpFile";
                break;
            case 7:
                helpfile = "WS20000HelpFile";
                break;
            case 8:
                helpfile = "WS21000HelpFile";
                break;
            case 9:
                helpfile = "WS07000HelpFile";
                break;
            case 10:
                helpfile = "WS25000HelpFile";
                break;
            case 11:
                helpfile = "WS26000HelpFile";
                break;
            case SnmpConstants.SNMP_ERR_INCONSISTENTVALUE /* 12 */:
                helpfile = "WS27000HelpFile";
                break;
            case SnmpConstants.SNMP_ERR_RESOURCEUNAVAILABLE /* 13 */:
                helpfile = "WS28000HelpFile";
                break;
            case SnmpConstants.SNMP_ERR_COMMITFAILED /* 14 */:
                helpfile = "WS29000HelpFile";
                break;
        }
        if (helpfile != "") {
            doHelp(this.parent.conf.get(helpfile));
        }
    }

    private int pageChange(ActionEvent ev) throws IOException {
        int nextpage = -1;
        String cmd = ev.getActionCommand();
        if ("CANCEL".equals(cmd)) {
            this.parent.doInterrupt();
        } else if ("HELP".equals(cmd)) {
            pageHelp();
        } else if ("INTRRESUME".equals(cmd)) {
            this.parent.interruptdlg.hide();
        } else if ("INTREXIT".equals(cmd)) {
            this.parent.interruptdlg.hide();
            nextpage = 18;
            SetupWizard.exitstatus = 2;
        } else if ("ERROK".equals(cmd)) {
            this.parent.invlclerrdlg.hide();
            this.parent.commerrdlg.hide();
            this.parent.invlclerrdlg.hide();
            this.parent.retypeerrdlg.hide();
            this.parent.conferrdlg.hide();
            this.parent.commerrdlg.hide();
            this.parent.retypeerrpassdlg.hide();
        } else if ("ADDRERROK".equals(cmd)) {
            this.parent.addrerrdlg.hide();
        } else if ("SECATTOK".equals(cmd) || "SECATTCAN".equals(cmd)) {
            this.parent.secattentdlg.hide();
        } else if ("ASCERROK".equals(cmd)) {
            this.parent.keyascerrdlg.hide();
        } else if ("HEXERROK".equals(cmd)) {
            this.parent.keyhexerrdlg.hide();
        } else if ("TKIPERROK".equals(cmd)) {
            this.parent.TKIPerrdlg.hide();
        } else if ("LEAPIDERROK".equals(cmd)) {
            this.parent.LEAPIDerrdlg.hide();
        } else if ("LEAPPWERROK".equals(cmd)) {
            this.parent.LEAPPWerrdlg.hide();
        } else if ("ERRDLG".equals(cmd)) {
            this.parent.doInvalLocalAddrError();
            this.parent.doRetypeMissError();
            this.parent.doConfigError();
            this.parent.doCommError();
            this.parent.doInvalAddrError();
            this.parent.doInvalKeyASCError();
            this.parent.doInvalKeyHexError();
            this.parent.doTKIPKeyError();
            this.parent.doLEAPIDError();
            this.parent.doLEAPPWError();
            this.parent.doRetypeMissPassError();
        } else if ("NEXT".equals(cmd)) {
            if (DemoMode.isSequenceSimulated()) {
                switch (this.parent.currentpage) {
                    case 0:
                        nextpage = 10;
                        break;
                    case 1:
                        nextpage = 2;
                        break;
                    case 2:
                        nextpage = 3;
                        break;
                    case 3:
                        nextpage = 4;
                        break;
                    case 4:
                        nextpage = 5;
                        break;
                    case 5:
                        nextpage = 6;
                        break;
                    case 6:
                        nextpage = 7;
                        break;
                    case 7:
                        nextpage = 8;
                        break;
                    case 8:
                        nextpage = 9;
                        break;
                    case 9:
                        nextpage = 16;
                        break;
                    case 10:
                        nextpage = 12;
                        break;
                    case 11:
                        nextpage = 14;
                        break;
                    case SnmpConstants.SNMP_ERR_INCONSISTENTVALUE /* 12 */:
                        nextpage = 13;
                        break;
                    case SnmpConstants.SNMP_ERR_RESOURCEUNAVAILABLE /* 13 */:
                        nextpage = 1;
                        break;
                    case SnmpConstants.SNMP_ERR_COMMITFAILED /* 14 */:
                        nextpage = 15;
                        break;
                    case SnmpConstants.SNMP_ERR_UNDOFAILED /* 15 */:
                        nextpage = 18;
                        SetupWizard.exitstatus = 1;
                        break;
                    case 16:
                        nextpage = 17;
                        break;
                    case 17:
                        nextpage = 11;
                        break;
                }
            } else if (this.parent.conf.isADHOC()) {
                switch (this.parent.currentpage) {
                    case 0:
                        nextpage = 12;
                        break;
                    case 1:
                        nextpage = 4;
                        break;
                    case 2:
                        nextpage = 9;
                        break;
                    case 3:
                        nextpage = 5;
                        break;
                    case 4:
                        nextpage = 5;
                        break;
                    case 5:
                        setTmpAddressMode(this.parent.currentDevice);
                        nextpage = 9;
                        break;
                    case 6:
                        setTmpAddressMode(this.parent.currentDevice);
                        nextpage = 9;
                        break;
                    case 7:
                        setTmpAddressMode(this.parent.currentDevice);
                        nextpage = 9;
                        break;
                    case 8:
                        setTmpAddressMode(this.parent.currentDevice);
                        nextpage = 9;
                        break;
                    case 9:
                        if (this.parent.conf.isConfigView()) {
                            nextpage = 16;
                            break;
                        } else {
                            nextpage = 14;
                            break;
                        }
                    case SnmpConstants.SNMP_ERR_INCONSISTENTVALUE /* 12 */:
                        nextpage = 13;
                        break;
                    case SnmpConstants.SNMP_ERR_RESOURCEUNAVAILABLE /* 13 */:
                        nextpage = 1;
                        break;
                    case SnmpConstants.SNMP_ERR_COMMITFAILED /* 14 */:
                        nextpage = 18;
                        SetupWizard.exitstatus = 1;
                        break;
                    case SnmpConstants.SNMP_ERR_UNDOFAILED /* 15 */:
                        nextpage = 18;
                        SetupWizard.exitstatus = 1;
                        break;
                    case 16:
                        nextpage = 14;
                        break;
                    case 17:
                        nextpage = 18;
                        SetupWizard.exitstatus = 2;
                        break;
                }
            } else if (this.parent.conf.isAP()) {
                switch (this.parent.currentpage) {
                    case 0:
                        nextpage = 12;
                        break;
                    case 1:
                        nextpage = 4;
                        break;
                    case 2:
                        nextpage = 9;
                        break;
                    case 3:
                        nextpage = 5;
                        break;
                    case 4:
                        nextpage = 5;
                        break;
                    case 5:
                        setTmpAddressMode(this.parent.currentDevice);
                        nextpage = 9;
                        break;
                    case 7:
                        setTmpAddressMode(this.parent.currentDevice);
                        nextpage = 9;
                        break;
                    case 8:
                        setTmpAddressMode(this.parent.currentDevice);
                        nextpage = 9;
                        break;
                    case 9:
                        if (this.parent.conf.isConfigView()) {
                            nextpage = 16;
                            break;
                        } else {
                            nextpage = 15;
                            break;
                        }
                    case SnmpConstants.SNMP_ERR_INCONSISTENTVALUE /* 12 */:
                        nextpage = 13;
                        break;
                    case SnmpConstants.SNMP_ERR_RESOURCEUNAVAILABLE /* 13 */:
                        nextpage = 1;
                        break;
                    case SnmpConstants.SNMP_ERR_UNDOFAILED /* 15 */:
                        nextpage = 18;
                        SetupWizard.exitstatus = 1;
                        break;
                    case 16:
                        nextpage = 15;
                        break;
                    case 17:
                        nextpage = 18;
                        SetupWizard.exitstatus = 2;
                        break;
                }
            } else if (this.parent.conf.isWired()) {
                switch (this.parent.currentpage) {
                    case 0:
                        nextpage = 10;
                        break;
                    case 1:
                        nextpage = 4;
                        break;
                    case 2:
                        nextpage = 9;
                        break;
                    case 3:
                        nextpage = 5;
                        break;
                    case 4:
                        nextpage = 5;
                        break;
                    case 5:
                        setTmpAddressMode(this.parent.currentDevice);
                        nextpage = 9;
                        break;
                    case 7:
                        setTmpAddressMode(this.parent.currentDevice);
                        nextpage = 9;
                        break;
                    case 8:
                        setTmpAddressMode(this.parent.currentDevice);
                        nextpage = 9;
                        break;
                    case 9:
                        if (this.parent.conf.isConfigView()) {
                            nextpage = 16;
                            break;
                        } else {
                            nextpage = 11;
                            break;
                        }
                    case 10:
                        nextpage = 1;
                        break;
                    case 11:
                        nextpage = 18;
                        SetupWizard.exitstatus = 1;
                        break;
                    case 16:
                        nextpage = 11;
                        break;
                    case 17:
                        nextpage = 18;
                        SetupWizard.exitstatus = 2;
                        break;
                }
            } else {
                nextpage = 18;
                SetupWizard.exitstatus = 0;
            }
        } else if ("BACK".equals(cmd)) {
            if (DemoMode.isSequenceSimulated()) {
                switch (this.parent.currentpage) {
                    case 0:
                        nextpage = 0;
                        break;
                    case 1:
                        nextpage = 0;
                        break;
                    case 2:
                        nextpage = 1;
                        break;
                    case 3:
                        nextpage = 2;
                        break;
                    case 4:
                        nextpage = 3;
                        break;
                    case 5:
                        nextpage = 4;
                        break;
                    case 6:
                        nextpage = 5;
                        break;
                    case 7:
                        nextpage = 6;
                        break;
                    case 8:
                        nextpage = 7;
                        break;
                    case 9:
                        nextpage = 8;
                        break;
                    case 10:
                        nextpage = 9;
                        break;
                    case 11:
                        nextpage = 10;
                        break;
                    case SnmpConstants.SNMP_ERR_INCONSISTENTVALUE /* 12 */:
                        nextpage = 11;
                        break;
                    case SnmpConstants.SNMP_ERR_RESOURCEUNAVAILABLE /* 13 */:
                        nextpage = 12;
                        break;
                    case SnmpConstants.SNMP_ERR_COMMITFAILED /* 14 */:
                        nextpage = 13;
                        break;
                    case SnmpConstants.SNMP_ERR_UNDOFAILED /* 15 */:
                        nextpage = 14;
                        break;
                }
            } else if (this.parent.conf.isADHOC()) {
                switch (this.parent.currentpage) {
                    case 0:
                        nextpage = 0;
                        break;
                    case 1:
                        nextpage = 13;
                        break;
                    case 2:
                        nextpage = 9;
                        break;
                    case 3:
                        nextpage = 4;
                        break;
                    case 4:
                        nextpage = 1;
                        break;
                    case 5:
                        nextpage = 4;
                        break;
                    case 6:
                        nextpage = 4;
                        break;
                    case 7:
                        nextpage = 5;
                        break;
                    case 8:
                        nextpage = 7;
                        break;
                    case 9:
                        nextpage = 4;
                        break;
                    case SnmpConstants.SNMP_ERR_INCONSISTENTVALUE /* 12 */:
                        if (!this.parent.conf.isTitle()) {
                            nextpage = 18;
                            SetupWizard.exitstatus = 3;
                            break;
                        } else {
                            nextpage = 0;
                            break;
                        }
                    case SnmpConstants.SNMP_ERR_RESOURCEUNAVAILABLE /* 13 */:
                        nextpage = 12;
                        break;
                }
            } else if (this.parent.conf.isAP()) {
                switch (this.parent.currentpage) {
                    case 0:
                        nextpage = 0;
                        break;
                    case 1:
                        nextpage = 13;
                        break;
                    case 2:
                        nextpage = 9;
                        break;
                    case 3:
                        nextpage = 4;
                        break;
                    case 4:
                        nextpage = 1;
                        break;
                    case 5:
                        nextpage = 3;
                        break;
                    case 7:
                        nextpage = 5;
                        break;
                    case 8:
                        nextpage = 7;
                        break;
                    case 9:
                        nextpage = 4;
                        break;
                    case SnmpConstants.SNMP_ERR_INCONSISTENTVALUE /* 12 */:
                        if (!this.parent.conf.isTitle()) {
                            nextpage = 18;
                            SetupWizard.exitstatus = 3;
                            break;
                        } else {
                            nextpage = 0;
                            break;
                        }
                    case SnmpConstants.SNMP_ERR_RESOURCEUNAVAILABLE /* 13 */:
                        nextpage = 12;
                        break;
                }
            } else if (this.parent.conf.isWired()) {
                switch (this.parent.currentpage) {
                    case 0:
                        nextpage = 10;
                        break;
                    case 1:
                        nextpage = 10;
                        break;
                    case 2:
                        nextpage = 9;
                        break;
                    case 3:
                        nextpage = 4;
                        break;
                    case 4:
                        nextpage = 1;
                        break;
                    case 5:
                        nextpage = 3;
                        break;
                    case 7:
                        nextpage = 5;
                        break;
                    case 8:
                        nextpage = 7;
                        break;
                    case 9:
                        nextpage = 4;
                        break;
                    case 10:
                        if (!this.parent.conf.isTitle()) {
                            nextpage = 18;
                            SetupWizard.exitstatus = 3;
                            break;
                        } else {
                            nextpage = 0;
                            break;
                        }
                    case 11:
                        nextpage = 9;
                        break;
                }
            } else {
                nextpage = 18;
                SetupWizard.exitstatus = 0;
            }
        }
        return nextpage;
    }

    private int procWelcome(ActionEvent ev) throws IOException {
        int change = 1;
        int nextpage = pageChange(ev);
        if (nextpage < 0) {
            change = 0;
        } else {
            this.parent.currentpage = nextpage;
        }
        return change;
    }

    private int procDevlistAP(ActionEvent ev) throws InterruptedException, IOException {
        int change = 1;
        if ("REFRESH".equals(ev.getActionCommand())) {
            int status = this.parent.doDevFind(this.parent.contents[1].devListModel, this.parent.contents[1].p03jTable1);
            if (status == 1) {
                this.parent.doCommError();
            } else if (status == 10) {
                this.parent.doInvalLocalAddrError();
            } else if (status == 11) {
                this.parent.doInvalAddrError();
            }
            if (!this.parent.conf.isManualMode() && this.parent.contents[1].p03jTable1.getRowCount() == 1) {
                this.parent.currentDevice = (Printer) this.parent.dev.prnlist.get(0);
                this.parent.currentDevIndex = 0;
                this.parent.currentSSID = "";
                this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.1240.5.2.6.0"));
                this.parent.currentpage = 4;
            } else {
                change = 0;
            }
        } else {
            int nextpage = pageChange(ev);
            if (nextpage < 0) {
                change = 0;
            } else {
                this.parent.currentpage = nextpage;
                int index = this.parent.contents[1].p03jTable1.getSelectedRow();
                if (index >= 0) {
                    this.parent.currentDevice = (Printer) this.parent.dev.prnlist.get(index);
                    this.parent.currentDevIndex = index;
                    this.parent.currentSSID = "";
                    this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.1240.5.2.6.0"));
                }
            }
        }
        return change;
    }

    private int procIpAddress(ActionEvent ev) throws IOException, NumberFormatException {
        boolean netsearch;
        int change = 1;
        int nextpage = pageChange(ev);
        if (nextpage < 0) {
            Panel p = this.parent.contents[this.parent.currentpage];
            if ("DHCP".equals(ev.getActionCommand())) {
                p.IPText1.setEnabled(false);
                p.IPText2.setEnabled(false);
                p.IPText3.setEnabled(false);
                setIPAddrPageNextState();
            } else if ("STATIC".equals(ev.getActionCommand())) {
                p.IPText1.setEnabled(true);
                p.IPText2.setEnabled(true);
                p.IPText3.setEnabled(true);
                setIPAddrPageNextState();
            }
            change = 0;
        } else {
            Panel p2 = this.parent.contents[2];
            this.parent.currentpage = nextpage;
            if ("NEXT".equals(ev.getActionCommand())) {
                if (!DemoMode.isSequenceSimulated()) {
                    updateIPAddress();
                    if (p2.p05jRadioButton1.isSelected()) {
                        p2.IPText1.clear();
                        p2.IPText2.clear();
                        p2.IPText3.clear();
                    }
                    if (((AsnInteger) this.parent.currentDevice.getValue("1.3.6.1.4.1.2435.2.4.3.100.1.11.1.0")).getValue() == 1) {
                        netsearch = true;
                    } else {
                        netsearch = false;
                    }
                    if (this.parent.conf.isFileMode() && this.parent.conf.hasConfig("WLanNetSearchSupported")) {
                        netsearch = this.parent.conf.isSupportNetSerach();
                    }
                    if (!netsearch) {
                        int bit = Integer.parseInt(this.parent.currentDevice.getValue("1.3.6.1.4.1.2435.2.4.3.100.1.1.1.0").toString());
                        boolean only11b = (bit & 10) == 0;
                        if (this.parent.conf.isFileMode() && this.parent.conf.hasConfig("isOnlydot11bModel")) {
                            only11b = this.parent.conf.isOnlyDot11b();
                        }
                        if (only11b) {
                            this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.1.1.1.0", new AsnInteger(4)));
                            this.parent.currentpage = 3;
                            String channelstr = MyUtility.getDecodedString((AsnOctets) this.parent.currentDevice.getValue("1.3.6.1.4.1.2435.2.4.3.100.1.1.2.0"), this.parent.conf.get("CharacterSet"));
                            refleshCombo(this.parent.contents[3].p06jComboBox1, this.parent.conf.getAvChannel(channelstr));
                        }
                    }
                }
            } else if ("BACK".equals(ev.getActionCommand())) {
                if (p2.p05jRadioButton1.isSelected()) {
                    p2.IPText1.clear();
                    p2.IPText2.clear();
                    p2.IPText3.clear();
                }
                change = 2;
            }
        }
        return change;
    }

    private int procNetworkName(ActionEvent ev) throws IOException, NumberFormatException {
        int change = 1;
        int nextpage = pageChange(ev);
        if (nextpage < 0) {
            if ("ADHOC".equals(ev.getActionCommand())) {
                if (this.parent.contents[this.parent.currentpage].p06jCheckBox1.isSelected()) {
                    this.parent.contents[this.parent.currentpage].p06jComboBox1.setEnabled(true);
                } else {
                    this.parent.contents[this.parent.currentpage].p06jComboBox1.setEnabled(false);
                }
            }
            change = 0;
        } else {
            this.parent.currentpage = nextpage;
            if ("NEXT".equals(ev.getActionCommand())) {
                if (!DemoMode.isSequenceSimulated()) {
                    updateNetworkName();
                    boolean issec = true;
                    if (this.parent.conf.isFileMode() && this.parent.conf.hasConfig("isSecuredWLan")) {
                        issec = this.parent.conf.isSecured();
                    }
                    if (!issec) {
                        this.parent.doSecureAttention(this.parent.contents[3].p06jTextField1.getText());
                        change = 0;
                    }
                }
            } else if ("BACK".equals(ev.getActionCommand())) {
                if (!DemoMode.isSequenceSimulated()) {
                    int bit = Integer.parseInt(this.parent.currentDevice.getValue("1.3.6.1.4.1.2435.2.4.3.100.1.1.1.0").toString());
                    boolean only11b = (bit & 10) == 0;
                    if (this.parent.conf.isFileMode() && this.parent.conf.hasConfig("isOnlydot11bModel")) {
                        only11b = this.parent.conf.isOnlyDot11b();
                    }
                    if (only11b) {
                        setIPAddrPageNextState();
                    }
                }
                change = 2;
            }
        }
        return change;
    }

    private int procNetworkList(ActionEvent ev) throws IOException, NumberFormatException {
        int change = 1;
        int nextpage = pageChange(ev);
        if (nextpage < 0) {
            change = 0;
            if ("REFRESH".equals(ev.getActionCommand())) {
                this.parent.contents[4].netListModel.removeAll();
                this.parent.net.setOption(false, null, false, -1);
                if (this.parent.doNetFind(this.parent.contents[4].netListModel, this.parent.contents[4].netListIndList, this.parent.contents[4].p07jTable1) > 0) {
                    this.parent.doCommError();
                }
                this.parent.netListIndex = -1;
            } else if ("ADD".equals(ev.getActionCommand())) {
                if (DemoMode.isSequenceSimulated()) {
                    // In demo mode, show the add network dialog
                    this.parent.doNetAdd();
                } else {
                    nextpage = 3;
                    change = 1;
                }
            } else if ("DLGOK".equals(ev.getActionCommand())) {
                this.parent.netadddlg.hide();
                this.parent.contents[4].netListModel.removeAll();
                String name = this.parent.netaddpanel.p103jTextField1.getText();
                boolean adhoc = this.parent.netaddpanel.p103jCheckBox1.isSelected();
                int ch = Integer.parseInt((String) this.parent.netaddpanel.p103jComboBox1.getSelectedItem());
                this.parent.net.setOption(true, name, adhoc, ch);
                if (this.parent.doNetFind(this.parent.contents[4].netListModel, this.parent.contents[4].netListIndList, this.parent.contents[4].p07jTable1) > 0) {
                    this.parent.doCommError();
                }
                this.parent.netListIndex = -1;
            } else if ("DLGCANCEL".equals(ev.getActionCommand())) {
                this.parent.netadddlg.hide();
            } else if ("DLGCHECK".equals(ev.getActionCommand())) {
                if (this.parent.netaddpanel.p103jCheckBox1.isSelected()) {
                    this.parent.netaddpanel.p103jComboBox1.setEnabled(true);
                } else {
                    this.parent.netaddpanel.p103jComboBox1.setEnabled(false);
                }
            } else if ("SECATTOK".equals(ev.getActionCommand())) {
                this.parent.secattentdlg.hide();
                int assmode = Integer.parseInt(this.parent.conf.get("WS99020100"));
                int encmode = Integer.parseInt(this.parent.conf.get("WS99020200"));
                this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.11.0", new AsnInteger(assmode)));
                this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.1.0", new AsnInteger(encmode)));
                setTmpAddressMode(this.parent.currentDevice);
                setupSettingPage();
                nextpage = 9;
                change = 1;
            } else if ("SECATTCAN".equals(ev.getActionCommand())) {
                this.parent.secattentdlg.hide();
            }
        } else if ("NEXT".equals(ev.getActionCommand())) {
            if (!DemoMode.isSequenceSimulated()) {
                int row = this.parent.contents[4].p07jTable1.getSelectedRow();
                int index = ((Integer) this.parent.contents[4].netListIndList.get(row)).intValue();
                updateNetworkList(index);
                change = checkSecurity(index) ? 1 : 0;
                // For open networks, skip password page and go directly to confirmation
                if (change == 1 && this.parent.isOpenNetwork) {
                    int authmode = Integer.parseInt(this.parent.conf.get("WS99020100"));
                    int encmode = Integer.parseInt(this.parent.conf.get("WS99020200"));
                    this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.11.0", new AsnInteger(authmode)));
                    this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.1.0", new AsnInteger(encmode)));
                    setTmpAddressMode(this.parent.currentDevice);
                    setupSettingPage();
                    nextpage = 9;
                }
            } else {
                // Demo mode - check actual network's security from mock data
                int row2 = this.parent.contents[4].p07jTable1.getSelectedRow();
                int index2 = ((Integer) this.parent.contents[4].netListIndList.get(row2)).intValue();
                String indstr = "." + (index2 + 1);
                // Read actual auth and encrypt modes from the selected network
                int netAuthMode = Integer.decode(this.parent.net.dev.getValue(MyOID.brpsAvailableWLanAuthMode + indstr).toString()).intValue();
                int netEncMode = Integer.decode(this.parent.net.dev.getValue(MyOID.brpsAvailableWLanEncryptMode + indstr).toString()).intValue();
                // Open network = auth mode 1 (Open System) and encrypt mode 1 (None)
                this.parent.isOpenNetwork = (netAuthMode == 1 && netEncMode == 1);
                if (this.parent.isOpenNetwork) {
                    // Open network - skip to confirmation with no security
                    this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.11.0", new AsnInteger(netAuthMode)));
                    this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.1.0", new AsnInteger(netEncMode)));
                    // Also set the network name and other properties
                    String lanname = this.parent.net.dev.getValue(MyOID.brpsAvailableWLanName + indstr).toString();
                    int lanmode = Integer.decode(this.parent.net.dev.getValue(MyOID.brpsAvailableWLanMode + indstr).toString()).intValue();
                    int commode = Integer.decode(this.parent.net.dev.getValue(MyOID.brpsAvailableWLanCommMode + indstr).toString()).intValue();
                    byte[] bname = MyUtility.getEncodedBytes(lanname, this.parent.conf.get("CharacterSet"));
                    this.parent.currentDevice.set(new varbind(MyOID.brpsWLanName, new AsnOctets(bname)));
                    this.parent.currentDevice.set(new varbind(MyOID.brpsWLanMode, new AsnInteger(lanmode)));
                    this.parent.currentDevice.set(new varbind(MyOID.brpsWLanCommMode, new AsnInteger(commode)));
                    this.parent.netListIndex = index2;
                    setTmpAddressMode(this.parent.currentDevice);
                    setupSettingPage();
                    nextpage = 9;
                    change = 1;
                } else {
                    // Secured network - set up network info and go to password page
                    String lanname = this.parent.net.dev.getValue(MyOID.brpsAvailableWLanName + indstr).toString();
                    int lanmode = Integer.decode(this.parent.net.dev.getValue(MyOID.brpsAvailableWLanMode + indstr).toString()).intValue();
                    int commode = Integer.decode(this.parent.net.dev.getValue(MyOID.brpsAvailableWLanCommMode + indstr).toString()).intValue();
                    byte[] bname = MyUtility.getEncodedBytes(lanname, this.parent.conf.get("CharacterSet"));
                    this.parent.currentDevice.set(new varbind(MyOID.brpsWLanName, new AsnOctets(bname)));
                    this.parent.currentDevice.set(new varbind(MyOID.brpsWLanMode, new AsnInteger(lanmode)));
                    this.parent.currentDevice.set(new varbind(MyOID.brpsWLanCommMode, new AsnInteger(commode)));
                    this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.11.0", new AsnInteger(netAuthMode)));
                    this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.1.0", new AsnInteger(netEncMode)));
                    this.parent.currentDevice.isSecuredWirelessNetwork = true;
                    this.parent.netListIndex = index2;
                    nextpage = 5;
                    change = 1;
                }
            }
        } else if ("BACK".equals(ev.getActionCommand())) {
            setIPAddrPageNextState();
            change = 2;
        }
        if (change != 0) {
            this.parent.currentpage = nextpage;
        }
        return change;
    }

    private int procAssociation(ActionEvent ev) throws IOException, NumberFormatException {
        boolean netsearch;
        int change = 1;
        Panel p = this.parent.contents[5];
        int nextpage = pageChange(ev);
        if (nextpage < 0) {
            change = 0;
            if ("AUTH".equals(ev.getActionCommand())) {
                manageAuthCombo();
                change = 0;
            } else if ("SUB".equals(ev.getActionCommand())) {
                manageEncCombo();
            } else if ("ADVANCED".equals(ev.getActionCommand())) {
                // Toggle advanced settings visibility on the same page
                p.toggleAdvancedAssociation();
            }
        } else if ("NEXT".equals(ev.getActionCommand())) {
            if (!DemoMode.isSequenceSimulated()) {
                if (p.p08jTextField1.isEnabled()) {
                    String key = p.p08jTextField1.getText();
                    String retype = p.p08jTextField2.getText();
                    if (!key.equals(retype)) {
                        this.parent.doRetypeMissError();
                        change = 0;
                    } else {
                        int check = 0;
                        if (p.p08jComboBox2.getItemCount() > 0) {
                            String encstr = (String) p.p08jComboBox2.getSelectedItem();
                            String authstr = (String) p.p08jComboBox1.getSelectedItem();
                            int encmode = getEncValue(this.parent, encstr);
                            int authmode = getAuthValue(this.parent, authstr);
                            if (encmode == 2) {
                                check = 1;
                            }
                            if ((encmode == 3 || encmode == 4) && authmode != 8 && authmode != 9 && authmode != 10 && authmode != 11) {
                                check = 2;
                            }
                            if (((String) p.p08jComboBox1.getSelectedItem()).equals(this.parent.message.getMessage("WS99020110")) && ((String) p.p08jComboBox2.getSelectedItem()).equals(this.parent.message.getMessage("WS99020200"))) {
                                check = 1;
                            }
                            if (check == 1) {
                                SecurityKeyValidator.ValidationResult result = SecurityKeyValidator.validateWepKey(key, this.parent.conf::isHexString);
                                if (result == SecurityKeyValidator.ValidationResult.INVALID_WEP_HEX_FORMAT) {
                                    this.parent.doInvalKeyHexError();
                                    change = 0;
                                } else if (result == SecurityKeyValidator.ValidationResult.INVALID_WEP_ASCII_LENGTH) {
                                    this.parent.doInvalKeyASCError();
                                    change = 0;
                                }
                            } else if (check == 2) {
                                SecurityKeyValidator.ValidationResult result = SecurityKeyValidator.validateWpaKey(key, this.parent.conf::isHexString);
                                if (result != SecurityKeyValidator.ValidationResult.VALID) {
                                    this.parent.doTKIPKeyError();
                                    change = 0;
                                }
                            }
                        }
                    }
                }
                if (change != 0) {
                    updateAssociation();
                    if (!p.p08jTextField1.isEnabled()) {
                        p.p08jTextField1.setText("");
                        p.p08jTextField2.setText("");
                        if (p.p08jComboBox1.getItemCount() == 0 && p.p08jComboBox2.getItemCount() == 0) {
                            p.p08jButton1.setEnabled(false);
                        } else {
                            p.p08jButton1.setEnabled(true);
                        }
                    }
                    setupSettingPage();
                    SetupWizard.securityRoute = 1;
                    int authmodeval = ((AsnInteger) this.parent.currentDevice.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.11.11.0")).getValue();
                    if (authmodeval == Integer.parseInt(this.parent.conf.get("WS99020160")) || authmodeval == Integer.parseInt(this.parent.conf.get("WS99020170")) || authmodeval == Integer.parseInt(this.parent.conf.get("WS99020180")) || authmodeval == Integer.parseInt(this.parent.conf.get("WS99020190")) || authmodeval == Integer.parseInt(this.parent.conf.get("WS99020500"))) {
                        SetupWizard.securityRoute = 3;
                        nextpage = 8;
                    }
                }
            }
        } else if ("BACK".equals(ev.getActionCommand()) && !DemoMode.isSequenceSimulated()) {
            if (!p.p08jTextField1.isEnabled()) {
                p.p08jTextField1.setText("");
                p.p08jTextField2.setText("");
                if (p.p08jComboBox1.getItemCount() == 0 && p.p08jComboBox2.getItemCount() == 0) {
                    p.p08jButton1.setEnabled(false);
                } else {
                    p.p08jButton1.setEnabled(true);
                }
            }
            if (((AsnInteger) this.parent.currentDevice.getValue("1.3.6.1.4.1.2435.2.4.3.100.1.11.1.0")).getValue() == 1) {
                netsearch = true;
            } else {
                netsearch = false;
            }
            if (this.parent.conf.isFileMode() && this.parent.conf.hasConfig("WLanNetSearchSupported")) {
                netsearch = this.parent.conf.isSupportNetSerach();
            }
            if (netsearch) {
                nextpage = 4;
                this.back = true;
            } else {
                nextpage = 3;
            }
            change = 2;
        }
        if (change != 0) {
            this.parent.currentpage = nextpage;
        }
        return change;
    }

    private int procAdhocAss(ActionEvent ev) throws IOException, NumberFormatException {
        boolean netsearch;
        Panel p = this.parent.contents[6];
        int change = 1;
        int nextpage = pageChange(ev);
        if (nextpage < 0) {
            if ("AUTH".equals(ev.getActionCommand())) {
                manageAdAuthCombo();
            } else if ("SUB".equals(ev.getActionCommand())) {
                manageAdEncCombo();
            }
            change = 0;
        } else {
            if ("NEXT".equals(ev.getActionCommand())) {
                if (!DemoMode.isSequenceSimulated()) {
                    if (p.p16jTextField1.isEnabled()) {
                        String key = p.p16jTextField1.getText();
                        String retype = p.p16jTextField2.getText();
                        if (!key.equals(retype)) {
                            this.parent.doRetypeMissError();
                            change = 0;
                        } else {
                            int check = 0;
                            if (p.p16jComboBox2.getItemCount() > 0) {
                                String encstr = (String) p.p16jComboBox2.getSelectedItem();
                                String authstr = (String) p.p16jComboBox1.getSelectedItem();
                                int encmode = getEncValue(this.parent, encstr);
                                int authmode = getAuthValue(this.parent, authstr);
                                if (encmode == 2) {
                                    check = 1;
                                }
                                if ((encmode == 3 || encmode == 4) && authmode != 8 && authmode != 9 && authmode != 10 && authmode != 11) {
                                    check = 2;
                                }
                                if (((String) p.p16jComboBox1.getSelectedItem()).equals(this.parent.message.getMessage("WS99020110")) && ((String) p.p16jComboBox2.getSelectedItem()).equals(this.parent.message.getMessage("WS99020200"))) {
                                    check = 1;
                                }
                                if (check == 1) {
                                    SecurityKeyValidator.ValidationResult result = SecurityKeyValidator.validateWepKey(key, this.parent.conf::isHexString);
                                    if (result == SecurityKeyValidator.ValidationResult.INVALID_WEP_HEX_FORMAT) {
                                        this.parent.doInvalKeyHexError();
                                        change = 0;
                                    } else if (result == SecurityKeyValidator.ValidationResult.INVALID_WEP_ASCII_LENGTH) {
                                        this.parent.doInvalKeyASCError();
                                        change = 0;
                                    }
                                } else if (check == 2) {
                                    SecurityKeyValidator.ValidationResult result = SecurityKeyValidator.validateWpaKey(key, this.parent.conf::isHexString);
                                    if (result != SecurityKeyValidator.ValidationResult.VALID) {
                                        this.parent.doTKIPKeyError();
                                        change = 0;
                                    }
                                }
                            }
                        }
                    }
                    if (change != 0) {
                        updateAdAssociation();
                        if (!p.p16jTextField1.isEnabled()) {
                            p.p16jTextField1.setText("");
                            p.p16jTextField2.setText("");
                            if (p.p16jComboBox1.getItemCount() == 0 && p.p16jComboBox2.getItemCount() == 0) {
                                p.p16jButton1.setEnabled(false);
                            } else {
                                p.p16jButton1.setEnabled(true);
                            }
                        }
                        setupSettingPage();
                    }
                }
            } else if ("BACK".equals(ev.getActionCommand()) && !DemoMode.isSequenceSimulated()) {
                if (!p.p16jTextField1.isEnabled()) {
                    p.p16jTextField1.setText("");
                    p.p16jTextField2.setText("");
                    if (p.p16jComboBox1.getItemCount() == 0 && p.p16jComboBox2.getItemCount() == 0) {
                        p.p16jButton1.setEnabled(false);
                    } else {
                        p.p16jButton1.setEnabled(true);
                    }
                }
                if (((AsnInteger) this.parent.currentDevice.getValue("1.3.6.1.4.1.2435.2.4.3.100.1.11.1.0")).getValue() == 1) {
                    netsearch = true;
                } else {
                    netsearch = false;
                }
                if (this.parent.conf.isFileMode() && this.parent.conf.hasConfig("WLanNetSearchSupported")) {
                    netsearch = this.parent.conf.isSupportNetSerach();
                }
                if (netsearch) {
                    nextpage = 4;
                    this.back = true;
                } else {
                    nextpage = 3;
                }
                change = 2;
            }
            if (change != 0) {
                this.parent.currentpage = nextpage;
            }
        }
        return change;
    }

    private int procAssociationWEP(ActionEvent ev) throws IOException, NumberFormatException {
        Panel p = this.parent.contents[7];
        int change = 1;
        int nextpage = pageChange(ev);
        if (nextpage < 0) {
            if ("AUTH".equals(ev.getActionCommand())) {
                manageWEPAuthCombo();
            } else if ("SUB".equals(ev.getActionCommand())) {
                manageWEPEncCombo();
            } else if ("SELECT".equals(ev.getActionCommand()) && p.p20jRadioButton1.isEnabled()) {
                p.p20jTextField1.setEnabled(false);
                p.p20jTextField2.setEnabled(false);
                p.p20jTextField3.setEnabled(false);
                p.p20jTextField4.setEnabled(false);
                if (p.p20jRadioButton1.isSelected()) {
                    p.p20jTextField1.setEnabled(true);
                }
                if (p.p20jRadioButton2.isSelected()) {
                    p.p20jTextField2.setEnabled(true);
                }
                if (p.p20jRadioButton3.isSelected()) {
                    p.p20jTextField3.setEnabled(true);
                }
                if (p.p20jRadioButton4.isSelected()) {
                    p.p20jTextField4.setEnabled(true);
                }
            }
            change = 0;
        } else {
            if ("NEXT".equals(ev.getActionCommand())) {
                if (!DemoMode.isSequenceSimulated()) {
                    if (p.p20jTextField1.isEnabled() || p.p20jTextField2.isEnabled() || p.p20jTextField3.isEnabled() || p.p20jTextField4.isEnabled() || p.p20jTextField5.isEnabled()) {
                        int check = 0;
                        String key = "";
                        if (p.p20jComboBox2.getItemCount() > 0) {
                            String encstr = (String) p.p20jComboBox2.getSelectedItem();
                            String authstr = (String) p.p20jComboBox1.getSelectedItem();
                            int encmode = getEncValue(this.parent, encstr);
                            int authmode = getAuthValue(this.parent, authstr);
                            if (encmode == 1 || encmode == 2) {
                                check = 1;
                                if (p.p20jRadioButton1.isSelected()) {
                                    key = p.p20jTextField1.getText();
                                } else if (p.p20jRadioButton2.isSelected()) {
                                    key = p.p20jTextField2.getText();
                                } else if (p.p20jRadioButton3.isSelected()) {
                                    key = p.p20jTextField3.getText();
                                } else if (p.p20jRadioButton4.isSelected()) {
                                    key = p.p20jTextField4.getText();
                                }
                            } else if ((encmode == Integer.parseInt(this.parent.conf.get("WS99020220")) || encmode == Integer.parseInt(this.parent.conf.get("WS99020230"))) && authmode != Integer.parseInt(this.parent.conf.get("WS99020170")) && authmode != Integer.parseInt(this.parent.conf.get("WS99020180")) && authmode != Integer.parseInt(this.parent.conf.get("WS99020190")) && authmode != Integer.parseInt(this.parent.conf.get("WS99020500"))) {
                                check = 2;
                                key = p.p20jTextField5.getText();
                            }
                            if (((String) p.p20jComboBox1.getSelectedItem()).equals(this.parent.message.getMessage("WS99020110")) && ((String) p.p20jComboBox2.getSelectedItem()).equals(this.parent.message.getMessage("WS99020200"))) {
                                check = 1;
                            }
                            if (check == 1) {
                                SecurityKeyValidator.ValidationResult result = SecurityKeyValidator.validateWepKey(key, this.parent.conf::isHexString);
                                if (result == SecurityKeyValidator.ValidationResult.INVALID_WEP_HEX_FORMAT) {
                                    this.parent.doInvalKeyHexError();
                                    change = 0;
                                } else if (result == SecurityKeyValidator.ValidationResult.INVALID_WEP_ASCII_LENGTH) {
                                    this.parent.doInvalKeyASCError();
                                    change = 0;
                                }
                            } else if (check == 2) {
                                SecurityKeyValidator.ValidationResult result = SecurityKeyValidator.validateWpaKey(key, this.parent.conf::isHexString);
                                if (result != SecurityKeyValidator.ValidationResult.VALID) {
                                    this.parent.doTKIPKeyError();
                                    change = 0;
                                }
                            }
                        }
                    }
                    if (change != 0) {
                        updateAssociationWEP();
                        if (!p.p20jTextField1.isEnabled()) {
                            p.p20jTextField1.setText("");
                            p.p20jTextField2.setText("");
                            p.p20jTextField3.setText("");
                            p.p20jTextField4.setText("");
                            p.p20jTextField5.setText("");
                            if (p.p20jComboBox1.getItemCount() == 0 && p.p20jComboBox2.getItemCount() == 0) {
                                p.p20jButton1.setEnabled(false);
                            } else {
                                p.p20jButton1.setEnabled(true);
                            }
                        }
                        setupSettingPage();
                        SetupWizard.securityRoute = 2;
                        int authval = ((AsnInteger) this.parent.currentDevice.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.11.11.0")).getValue();
                        if (authval == Integer.parseInt(this.parent.conf.get("WS99020160")) || authval == Integer.parseInt(this.parent.conf.get("WS99020170")) || authval == Integer.parseInt(this.parent.conf.get("WS99020180")) || authval == Integer.parseInt(this.parent.conf.get("WS99020190")) || authval == Integer.parseInt(this.parent.conf.get("WS99020500"))) {
                            SetupWizard.securityRoute = 4;
                            nextpage = 8;
                        }
                    }
                }
            } else if ("BACK".equals(ev.getActionCommand()) && !DemoMode.isSequenceSimulated()) {
                if (!p.p20jRadioButton1.isSelected()) {
                    this.parent.currentDevice.WEPKey[1] = "";
                    this.parent.currentDevice.WEPKey[2] = "";
                    this.parent.currentDevice.WEPKey[3] = "";
                }
                nextpage = 5;
                change = 2;
            }
            if (change != 0) {
                this.parent.currentpage = nextpage;
            }
        }
        return change;
    }

    private int procEAPAuth(ActionEvent ev) throws IOException {
        Panel p = this.parent.contents[8];
        int change = 1;
        int nextpage = pageChange(ev);
        if (nextpage < 0) {
            change = 0;
        } else {
            if ("NEXT".equals(ev.getActionCommand())) {
                if (!DemoMode.isSequenceSimulated()) {
                    p.p21jTextField1.getText();
                    String pw = p.p21jTextField2.getText();
                    String retype = p.p21jTextField3.getText();
                    if (!pw.equals(retype)) {
                        this.parent.doRetypeMissPassError();
                        change = 0;
                    }
                    if (change != 0) {
                        updateEAP();
                        setupSettingPage();
                    }
                }
            } else if ("BACK".equals(ev.getActionCommand()) && !DemoMode.isSequenceSimulated()) {
                change = 2;
                nextpage = SetupWizard.securityRoute == 3 ? 5 : 7;
            }
            if (change != 0) {
                this.parent.currentpage = nextpage;
            }
        }
        return change;
    }

    private int procConnectEth(ActionEvent ev) throws IOException {
        int change = 1;
        int nextpage = pageChange(ev);
        if (nextpage < 0) {
            change = 0;
        } else {
            this.parent.currentpage = nextpage;
        }
        return change;
    }

    private int procDisconnEth(ActionEvent ev) throws IOException {
        int change = 1;
        int nextpage = pageChange(ev);
        if (nextpage < 0) {
            change = 0;
        } else {
            this.parent.currentpage = nextpage;
        }
        return change;
    }

    private int procSubmitSetting(ActionEvent ev) throws IOException {
        int change = 1;
        int nextpage = pageChange(ev);
        if (nextpage < 0) {
            change = 0;
            if ("SETIP".equals(ev.getActionCommand())) {
                setupIPAddress();
                nextpage = 2;
                change = 1;
            }
        } else if ("NEXT".equals(ev.getActionCommand())) {
            if (!DemoMode.isSequenceSimulated()) {
                int printtest = 1;
                if (this.parent.contents[9].p09jCheckBox1.isSelected()) {
                    printtest = 2;
                }
                if (this.parent.conf.isConfigView()) {
                    printtest = 2;
                }
                this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.21.0", new AsnInteger(printtest)));
                int status = this.parent.doSubmit();
                if (status == 1) {
                    this.parent.doConfigError();
                    change = 0;
                } else if (status == 2) {
                    this.parent.doCommError();
                    change = 0;
                } else {
                    if (((AsnInteger) this.parent.currentDevice.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.1.1.0")).getValue() == 2) {
                    }
                    if (this.parent.conf.isFileMode() && this.parent.conf.hasConfig("isWLanAPSetupMode") && !this.parent.conf.isAP()) {
                    }
                    setupChangingSettingPage();
                }
            }
        } else if ("BACK".equals(ev.getActionCommand())) {
            if (!DemoMode.isSequenceSimulated()) {
                boolean issec = this.parent.currentDevice.isSecuredWirelessNetwork;
                if (issec) {
                    if (SetupWizard.securityRoute == 2) {
                        nextpage = 7;
                    } else if (SetupWizard.securityRoute == 3 || SetupWizard.securityRoute == 4) {
                        nextpage = 8;
                    } else {
                        nextpage = 5;
                    }
                } else {
                    nextpage = 4;
                }
            }
            change = 2;
        }
        if (change != 0) {
            this.parent.currentpage = nextpage;
        }
        return change;
    }

    private int procChangeSetting1(ActionEvent ev) throws IOException {
        int change = 1;
        pageChange(ev);
        int nextpage = pageChange(ev);
        if (nextpage < 0) {
            change = 0;
        } else {
            this.parent.currentpage = nextpage;
        }
        return change;
    }

    private int procChangeSetting2(ActionEvent ev) throws IOException {
        int change = 1;
        int nextpage = pageChange(ev);
        if (nextpage < 0) {
            change = 0;
            if ("CONFIRMED".equals(ev.getActionCommand())) {
                if (this.parent.contents[13].p28jCheckBox1.isSelected()) {
                    this.parent.contents[13].p28jButton1.setEnabled(true);
                } else {
                    this.parent.contents[13].p28jButton1.setEnabled(false);
                }
            }
        } else {
            this.parent.currentpage = nextpage;
        }
        return change;
    }

    private int procChangeSetting3(ActionEvent ev) throws IOException {
        int change = 1;
        int nextpage = pageChange(ev);
        if (nextpage < 0) {
            change = 0;
            if ("CONFIRMED".equals(ev.getActionCommand())) {
                if (this.parent.contents[14].p29jCheckBox1.isSelected()) {
                    this.parent.contents[14].p29jButton1.setEnabled(true);
                } else {
                    this.parent.contents[14].p29jButton1.setEnabled(false);
                }
            }
        } else {
            this.parent.currentpage = nextpage;
        }
        return change;
    }

    private int procComplete(ActionEvent ev) throws IOException {
        int change = 1;
        int nextpage = pageChange(ev);
        if (nextpage < 0) {
            change = 0;
        } else {
            this.parent.currentpage = nextpage;
        }
        if ("CONFIRMED".equals(ev.getActionCommand())) {
            change = 0;
            if (this.parent.contents[15].p09jCheckBox2.isSelected()) {
                this.parent.contents[15].p09jButton1.setEnabled(true);
            } else {
                this.parent.contents[15].p09jButton1.setEnabled(false);
            }
        } else if ("NEXT".equals(ev.getActionCommand())) {
            this.parent.currentpage = 18;
            SetupWizard.exitstatus = 1;
        } else if ("HELP".equals(ev.getActionCommand())) {
            doHelp(this.parent.conf.get("WS09000HelpFile"));
            change = 0;
        }
        return change;
    }

    private int procConfigView(ActionEvent ev) throws IOException {
        int change = 1;
        int nextpage = pageChange(ev);
        if (nextpage < 0) {
            Panel p = this.parent.contents[this.parent.currentpage];
            if ("LINKOK".equals(ev.getActionCommand()) || "FAILTOASSOCIATE".equals(ev.getActionCommand())) {
                p.p400jButton1.setEnabled(true);
            }
            change = 0;
        } else {
            Panel p2 = this.parent.contents[this.parent.currentpage];
            if ("NEXT".equals(ev.getActionCommand()) && p2.p05jRadioButton2.isSelected()) {
                nextpage = 17;
            }
            this.parent.currentpage = nextpage;
        }
        return change;
    }

    private int procPleaseRetry(ActionEvent ev) throws IOException {
        // Handle Start Over button - skip welcome page, go to Connect Ethernet
        if ("STARTOVER".equals(ev.getActionCommand())) {
            this.parent.currentpage = 10;
            return 1;
        }
        // Handle other buttons (Cancel, Help)
        int nextpage = pageChange(ev);
        if (nextpage < 0) {
            return 0;
        }
        this.parent.currentpage = nextpage;
        return 1;
    }

    public boolean checkSecurity(int index) {
        // Simplified flow: skip security popup, just proceed
        // Open network warning will be shown on confirmation page
        boolean issec = this.parent.currentDevice.isSecuredWirelessNetwork;
        if (this.parent.conf.isFileMode() && this.parent.conf.hasConfig("isSecuredWLan")) {
            issec = this.parent.conf.isSecured();
        }
        this.parent.netListIndex = index;
        // Store whether network is unsecured for display on confirmation page
        this.parent.isOpenNetwork = !issec;
        return true;
    }

    /* loaded from: SetupWizard.jar:Sequence$UniqueArrayList.class */
    static class UniqueArrayList extends ArrayList {
        UniqueArrayList() {
        }

        boolean uniqueAdd(Object item) {
            if (!contains(item)) {
                return add(item);
            }
            return true;
        }
    }

    public void getAuthListFromIni(UniqueArrayList auth, int advanced) {
        if (this.parent.curWLanMode >= 2) {
            if (this.parent.conf.get("ADHOpenSystemNone").equalsIgnoreCase("yes")) {
                auth.uniqueAdd(this.parent.message.getMessage("WS99020100"));
            }
            if (this.parent.conf.get("ADHOpenSystemWEP").equalsIgnoreCase("yes")) {
                auth.uniqueAdd(this.parent.message.getMessage("WS99020100"));
            }
            if (this.parent.conf.get("ADHSharedKeyNone").equalsIgnoreCase("yes")) {
                auth.uniqueAdd(this.parent.message.getMessage("WS99020110"));
            }
            if (this.parent.conf.get("ADHSharedKeyWEP").equalsIgnoreCase("yes")) {
                auth.uniqueAdd(this.parent.message.getMessage("WS99020110"));
            }
            if (this.parent.conf.get("ADHWPAPSKTKIP").equalsIgnoreCase("yes")) {
                auth.uniqueAdd(this.parent.message.getMessage("WS99020120"));
            }
            if (this.parent.conf.get("ADHWPAPSKAES").equalsIgnoreCase("yes")) {
                auth.uniqueAdd(this.parent.message.getMessage("WS99020120"));
                return;
            }
            return;
        }
        // Simplified auth options for modern WiFi (2025)
        // Only show options relevant to home/small office users

        // Open System (for rare open networks)
        if (this.parent.conf.get("INFOpenSystemNone").equalsIgnoreCase("yes")) {
            auth.uniqueAdd(this.parent.message.getMessage("WS99020100"));
        }

        // WPA/WPA2-PSK (covers 99% of home networks)
        if (this.parent.conf.get("INFWPAPSKTKIP").equalsIgnoreCase("yes") ||
            this.parent.conf.get("INFWPAPSKAES").equalsIgnoreCase("yes")) {
            auth.uniqueAdd(this.parent.message.getMessage("WS99020120"));
        }

        // Note: Removed legacy/enterprise options:
        // - Shared Key (WEP) - obsolete, insecure
        // - LEAP - Cisco proprietary, deprecated
        // - EAP-FAST variants - enterprise only
    }

    public void getEncListFromIni(UniqueArrayList enc, int authmode, int wlanmode) {
        if (wlanmode >= 2) {
            if (authmode == 1) {
                if (this.parent.conf.get("ADHOpenSystemNone").equalsIgnoreCase("yes")) {
                    enc.uniqueAdd(this.parent.message.getMessage("WS99020200"));
                }
                if (this.parent.conf.get("ADHOpenSystemWEP").equalsIgnoreCase("yes")) {
                    enc.uniqueAdd(this.parent.message.getMessage("WS99020210"));
                    return;
                }
                return;
            }
            if (authmode == 2) {
                if (this.parent.conf.get("ADHSharedKeyNone").equalsIgnoreCase("yes")) {
                    enc.uniqueAdd(this.parent.message.getMessage("WS99020200"));
                }
                if (this.parent.conf.get("ADHSharedKeyWEP").equalsIgnoreCase("yes")) {
                    enc.uniqueAdd(this.parent.message.getMessage("WS99020210"));
                    return;
                }
                return;
            }
            if (authmode == 3) {
                if (this.parent.conf.get("ADHWPANoneTKIP").equalsIgnoreCase("yes")) {
                    enc.uniqueAdd(this.parent.message.getMessage("WS99020220"));
                }
                if (this.parent.conf.get("ADHWPANoneAES").equalsIgnoreCase("yes")) {
                    enc.uniqueAdd(this.parent.message.getMessage("WS99020230"));
                    return;
                }
                return;
            }
            return;
        }
        if (authmode == 1) {
            if (this.parent.conf.get("INFOpenSystemNone").equalsIgnoreCase("yes")) {
                enc.uniqueAdd(this.parent.message.getMessage("WS99020200"));
            }
            if (this.parent.conf.get("INFOpenSystemWEP").equalsIgnoreCase("yes")) {
                enc.uniqueAdd(this.parent.message.getMessage("WS99020210"));
                return;
            }
            return;
        }
        if (authmode == 2) {
            if (this.parent.conf.get("INFSharedKeyNone").equalsIgnoreCase("yes")) {
                enc.uniqueAdd(this.parent.message.getMessage("WS99020200"));
            }
            if (this.parent.conf.get("INFSharedKeyWEP").equalsIgnoreCase("yes")) {
                enc.uniqueAdd(this.parent.message.getMessage("WS99020210"));
                return;
            }
            return;
        }
        if (authmode == 3) {
            if (this.parent.conf.get("INFWPAPSKTKIP").equalsIgnoreCase("yes")) {
                enc.uniqueAdd(this.parent.message.getMessage("WS99020220"));
            }
            if (this.parent.conf.get("INFWPAPSKAES").equalsIgnoreCase("yes")) {
                enc.uniqueAdd(this.parent.message.getMessage("WS99020230"));
                return;
            }
            return;
        }
        // WPA2 (authmode 6) uses same encryption options as WPA-PSK
        if (authmode == 6) {
            if (this.parent.conf.get("INFWPAPSKTKIP").equalsIgnoreCase("yes")) {
                enc.uniqueAdd(this.parent.message.getMessage("WS99020220"));
            }
            if (this.parent.conf.get("INFWPAPSKAES").equalsIgnoreCase("yes")) {
                enc.uniqueAdd(this.parent.message.getMessage("WS99020230"));
                return;
            }
            return;
        }
        if (authmode == 7) {
            if (this.parent.conf.get("INFLEAPCKIP").equalsIgnoreCase("yes")) {
                enc.uniqueAdd(this.parent.message.getMessage("WS99020240"));
                return;
            }
            return;
        }
        if (authmode == 8) {
            if (this.parent.conf.get("INFEAPFASTNONETKIP").equalsIgnoreCase("yes")) {
                enc.uniqueAdd(this.parent.message.getMessage("WS99020220"));
            }
            if (this.parent.conf.get("INFEAPFASTNONEAES").equalsIgnoreCase("yes")) {
                enc.uniqueAdd(this.parent.message.getMessage("WS99020230"));
                return;
            }
            return;
        }
        if (authmode == 9) {
            if (this.parent.conf.get("INFEAPFASTMSCHAPV2TKIP").equalsIgnoreCase("yes")) {
                enc.uniqueAdd(this.parent.message.getMessage("WS99020220"));
            }
            if (this.parent.conf.get("INFEAPFASTMSCHAPV2AES").equalsIgnoreCase("yes")) {
                enc.uniqueAdd(this.parent.message.getMessage("WS99020230"));
                return;
            }
            return;
        }
        if (authmode == 10) {
            if (this.parent.conf.get("INFEAPFASTGTCTKIP").equalsIgnoreCase("yes")) {
                enc.uniqueAdd(this.parent.message.getMessage("WS99020220"));
            }
            if (this.parent.conf.get("INFEAPFASTGTCAES").equalsIgnoreCase("yes")) {
                enc.uniqueAdd(this.parent.message.getMessage("WS99020230"));
                return;
            }
            return;
        }
        if (authmode == 11) {
            if (this.parent.conf.get("INFEAPFASTTLSTKIP").equalsIgnoreCase("yes")) {
                enc.uniqueAdd(this.parent.message.getMessage("WS99020220"));
            }
            if (this.parent.conf.get("INFEAPFASTTLSAES").equalsIgnoreCase("yes")) {
                enc.uniqueAdd(this.parent.message.getMessage("WS99020230"));
            }
        }
    }

    public void getEAPListFromIni(UniqueArrayList eap) {
        eap.uniqueAdd(this.parent.message.getMessage("WS99020160"));
    }

    public void getAuthListFromMIB(Printer dev, UniqueArrayList auth, int advanced, int wlanmode) throws NumberFormatException {
        if (wlanmode >= 2) {
            auth.uniqueAdd(this.parent.message.getMessage("WS99020100"));
            return;
        }
        try {
            int authcnt = Integer.parseInt(dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.1.1.5.0").toString());
            for (int i = 0; i < authcnt; i++) {
                String ind = String.valueOf(i + 1);
                int val = Integer.parseInt(dev.getValue(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.1.6.1.4.").append(ind).toString()).toString());
                if (val == 1) {
                    switch (i + 1) {
                        case 1:
                            auth.uniqueAdd(this.parent.message.getMessage("WS99020100"));
                            break;
                        case 2:
                            auth.uniqueAdd(this.parent.message.getMessage("WS99020110"));
                            break;
                        case 3:
                            auth.uniqueAdd(this.parent.message.getMessage("WS99020120"));
                            break;
                        case 4:
                            auth.uniqueAdd(this.parent.message.getMessage("WS99020130"));
                            break;
                        case 5:
                            auth.uniqueAdd(this.parent.message.getMessage("WS99020140"));
                            break;
                        case 6:
                            auth.uniqueAdd(this.parent.message.getMessage("WS99020150"));
                            break;
                        case 7:
                            if (this.parent.conf.get("INFLEAPCKIP").equalsIgnoreCase("yes")) {
                                auth.uniqueAdd(this.parent.message.getMessage("WS99020160"));
                                break;
                            } else {
                                break;
                            }
                        case 8:
                            if (!this.parent.conf.get("INFEAPFASTNONETKIP").equalsIgnoreCase("yes") && !this.parent.conf.get("INFEAPFASTNONEAES").equalsIgnoreCase("yes")) {
                                break;
                            } else {
                                auth.uniqueAdd(this.parent.message.getMessage("WS99020170"));
                                break;
                            }
                        case 9:
                            if (!this.parent.conf.get("INFEAPFASTMSCHAPV2TKIP").equalsIgnoreCase("yes") && !this.parent.conf.get("INFEAPFASTMSCHAPV2AES").equalsIgnoreCase("yes")) {
                                break;
                            } else {
                                auth.uniqueAdd(this.parent.message.getMessage("WS99020180"));
                                break;
                            }
                        case 10:
                            if (!this.parent.conf.get("INFEAPFASTGTCTKIP").equalsIgnoreCase("yes") && !this.parent.conf.get("INFEAPFASTGTCAES").equalsIgnoreCase("yes")) {
                                break;
                            } else {
                                auth.uniqueAdd(this.parent.message.getMessage("WS99020190"));
                                break;
                            }
                        case 11:
                            if (!this.parent.conf.get("INFEAPFASTTLSTKIP").equalsIgnoreCase("yes") && !this.parent.conf.get("INFEAPFASTTLSAES").equalsIgnoreCase("yes")) {
                                break;
                            } else {
                                auth.uniqueAdd(this.parent.message.getMessage("WS99020500"));
                                break;
                            }
                    }
                }
            }
        } catch (Exception e) {
            getAuthListFromIni(auth, advanced);
        }
    }

    public void getEncListFromMIB(Printer dev, UniqueArrayList enc, int authmode, int wlanmode) throws NumberFormatException {
        try {
            int enccnt = Integer.parseInt(dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.1.1.3.0").toString());
            for (int i = 0; i < enccnt; i++) {
                String ind = String.valueOf(i + 1);
                int val = Integer.parseInt(dev.getValue(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.1.4.1.4.").append(ind).toString()).toString());
                if (val == 1) {
                    if (wlanmode >= 2) {
                        switch (i + 1) {
                            case 1:
                                if (authmode == 1) {
                                    enc.uniqueAdd(this.parent.message.getMessage("WS99020200"));
                                    break;
                                } else if (authmode == 2) {
                                    break;
                                }
                                break;
                            case 2:
                                if (authmode == 1 || authmode == 2) {
                                    enc.uniqueAdd(this.parent.message.getMessage("WS99020210"));
                                    break;
                                }
                                break;
                        }
                    } else {
                        switch (i + 1) {
                            case 1:
                                if (authmode == 1) {
                                    if (this.parent.conf.get("INFOpenSystemNone").equalsIgnoreCase("yes")) {
                                        enc.uniqueAdd(this.parent.message.getMessage("WS99020200"));
                                        break;
                                    } else {
                                        break;
                                    }
                                } else if (authmode != 2 || !this.parent.conf.get("INFSharedKeyNone").equalsIgnoreCase("yes")) {
                                    break;
                                } else {
                                    enc.uniqueAdd(this.parent.message.getMessage("WS99020200"));
                                    break;
                                }
                            case 2:
                                if (authmode == 1) {
                                    if (this.parent.conf.get("INFOpenSystemWEP").equalsIgnoreCase("yes")) {
                                        enc.uniqueAdd(this.parent.message.getMessage("WS99020210"));
                                        break;
                                    } else {
                                        break;
                                    }
                                } else if (authmode != 2 || !this.parent.conf.get("INFSharedKeyWEP").equalsIgnoreCase("yes")) {
                                    break;
                                } else {
                                    enc.uniqueAdd(this.parent.message.getMessage("WS99020210"));
                                    break;
                                }
                            case 3:
                                if (authmode == 3) {
                                    if (this.parent.conf.get("INFWPAPSKTKIP").equalsIgnoreCase("yes")) {
                                        enc.uniqueAdd(this.parent.message.getMessage("WS99020220"));
                                        break;
                                    } else {
                                        break;
                                    }
                                } else if (authmode == 8) {
                                    if (this.parent.conf.get("INFEAPFASTNONETKIP").equalsIgnoreCase("yes")) {
                                        enc.uniqueAdd(this.parent.message.getMessage("WS99020220"));
                                        break;
                                    } else {
                                        break;
                                    }
                                } else if (authmode == 9) {
                                    if (this.parent.conf.get("INFEAPFASTMSCHAPV2TKIP").equalsIgnoreCase("yes")) {
                                        enc.uniqueAdd(this.parent.message.getMessage("WS99020220"));
                                        break;
                                    } else {
                                        break;
                                    }
                                } else if (authmode == 10) {
                                    if (this.parent.conf.get("INFEAPFASTGTCTKIP").equalsIgnoreCase("yes")) {
                                        enc.uniqueAdd(this.parent.message.getMessage("WS99020220"));
                                        break;
                                    } else {
                                        break;
                                    }
                                } else if (authmode != 11 || !this.parent.conf.get("INFEAPFASTTLSTKIP").equalsIgnoreCase("yes")) {
                                    break;
                                } else {
                                    enc.uniqueAdd(this.parent.message.getMessage("WS99020220"));
                                    break;
                                }
                            case 4:
                                if (authmode == 3) {
                                    if (this.parent.conf.get("INFWPAPSKAES").equalsIgnoreCase("yes")) {
                                        enc.uniqueAdd(this.parent.message.getMessage("WS99020230"));
                                        break;
                                    } else {
                                        break;
                                    }
                                } else if (authmode == 8) {
                                    if (this.parent.conf.get("INFEAPFASTNONEAES").equalsIgnoreCase("yes")) {
                                        enc.uniqueAdd(this.parent.message.getMessage("WS99020230"));
                                        break;
                                    } else {
                                        break;
                                    }
                                } else if (authmode == 9) {
                                    if (this.parent.conf.get("INFEAPFASTMSCHAPV2AES").equalsIgnoreCase("yes")) {
                                        enc.uniqueAdd(this.parent.message.getMessage("WS99020230"));
                                        break;
                                    } else {
                                        break;
                                    }
                                } else if (authmode == 10) {
                                    if (this.parent.conf.get("INFEAPFASTGTCAES").equalsIgnoreCase("yes")) {
                                        enc.uniqueAdd(this.parent.message.getMessage("WS99020230"));
                                        break;
                                    } else {
                                        break;
                                    }
                                } else if (authmode != 11 || !this.parent.conf.get("INFEAPFASTTLSAES").equalsIgnoreCase("yes")) {
                                    break;
                                } else {
                                    enc.uniqueAdd(this.parent.message.getMessage("WS99020230"));
                                    break;
                                }
                            case 5:
                                if (authmode != 7 || !this.parent.conf.get("INFLEAPCKIP").equalsIgnoreCase("yes")) {
                                    break;
                                } else {
                                    enc.uniqueAdd(this.parent.message.getMessage("WS99020240"));
                                    break;
                                }
                        }
                    }
                }
            }
        } catch (Exception e) {
            getEncListFromIni(enc, authmode, wlanmode);
        }
    }

    public void getEAPListFromMIB(Printer dev, UniqueArrayList eap) throws NumberFormatException {
        try {
            int eapcnt = Integer.parseInt(dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.1.1.7.0").toString());
            for (int i = 0; i < eapcnt; i++) {
                String ind = String.valueOf(i + 1);
                int val = Integer.parseInt(dev.getValue(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.1.8.1.4.").append(ind).toString()).toString());
                if (val == 1) {
                    switch (i + 1) {
                        case 1:
                            eap.uniqueAdd(this.parent.message.getMessage("WS99020300"));
                            break;
                        case 2:
                            eap.uniqueAdd(this.parent.message.getMessage("WS99020310"));
                            break;
                        case 3:
                            eap.uniqueAdd(this.parent.message.getMessage("WS99020320"));
                            break;
                        case 4:
                            eap.uniqueAdd(this.parent.message.getMessage("WS99020330"));
                            break;
                        case 5:
                            eap.uniqueAdd(this.parent.message.getMessage("WS99020340"));
                            break;
                        case 6:
                            eap.uniqueAdd(this.parent.message.getMessage("WS99020350"));
                            break;
                    }
                }
            }
        } catch (Exception e) {
            getEAPListFromIni(eap);
        }
    }

    public void setupAuthCombo(JComboBox combo1, JComboBox combo2, JTextField text1, JTextField text2, JTextField text3, JTextField text4, JTextField text5, JButton button1, int advanced) {
        UniqueArrayList authList = new UniqueArrayList();
        UniqueArrayList encList = new UniqueArrayList();
        if (DemoMode.isSequenceSimulated()) {
            getAuthListFromIni(authList, 1);
            combo1.removeActionListener(this.parent.sinario);
            combo2.removeActionListener(this.parent.sinario);
            String[] a = new String[authList.size()];
            String[] e = new String[encList.size()];
            refleshCombo(combo1, (String[]) authList.toArray(a));
            refleshCombo(combo2, (String[]) encList.toArray(e));
            text1.setText("");
            text2.setText("");
            text1.setEnabled(false);
            text2.setEnabled(false);
            combo1.addActionListener(this.parent.sinario);
            combo2.addActionListener(this.parent.sinario);
            if (combo1.getItemCount() > 0) {
                combo1.setSelectedIndex(0);
                manageAuthCombo();
            }
            if (combo1.getItemCount() == 0 && combo2.getItemCount() == 0) {
                button1.setEnabled(false);
                return;
            }
            return;
        }
        int changed = 0;
        try {
            String name = MyUtility.getDecodedString((AsnOctets) this.parent.currentDevice.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.1.3.0"), this.parent.conf.get("CharacterSet"));
            if (!name.equals(this.parent.currentSSID)) {
                this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.1240.5.2.6.0"));
                changed = 1;
            }
            this.parent.curWLanMode = ((AsnInteger) this.parent.currentDevice.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.1.4.0")).getValue();
            if (this.parent.conf.isFileMode()) {
                getAuthListFromIni(authList, advanced);
                getEncListFromIni(encList, 1, this.parent.curWLanMode);
            } else {
                getAuthListFromMIB(this.parent.net.dev, authList, advanced, this.parent.curWLanMode);
                getEncListFromMIB(this.parent.net.dev, encList, 1, this.parent.curWLanMode);
            }
            combo1.removeActionListener(this.parent.sinario);
            combo2.removeActionListener(this.parent.sinario);
            String[] a2 = new String[authList.size()];
            String[] e2 = new String[encList.size()];
            refleshCombo(combo1, (String[]) authList.toArray(a2));
            refleshCombo(combo2, (String[]) encList.toArray(e2));
            text1.setText("");
            text1.setEnabled(false);
            text2.setText("");
            text2.setEnabled(false);
            if (text3 != null) {
                text3.setText("");
                text3.setEnabled(false);
            }
            if (text4 != null) {
                text4.setText("");
                text4.setEnabled(false);
            }
            if (text5 != null) {
                text5.setText("");
                text5.setEnabled(false);
            }
            combo1.addActionListener(this.parent.sinario);
            combo2.addActionListener(this.parent.sinario);
            if (combo1.getItemCount() > 0) {
                combo1.setSelectedIndex(0);
            }
            if (combo1.getItemCount() == 0 && combo2.getItemCount() == 0) {
                button1.setEnabled(false);
            }
            // Always try to auto-select auth/enc based on detected network security
            try {
                int auth = Integer.parseInt(((AsnInteger) this.parent.currentDevice.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.11.11.0")).toString());
                int enc = Integer.parseInt(((AsnInteger) this.parent.currentDevice.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.11.1.0")).toString());
                text1.setText("");
                text2.setText("");
                if (text3 != null) {
                    text3.setText("");
                }
                if (text4 != null) {
                    text4.setText("");
                }
                if (text5 != null) {
                    text5.setText("");
                }
                if (enc == 2) {
                    try {
                        int keyind = Integer.parseInt(((AsnInteger) this.parent.currentDevice.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.11.101.11.1.1.0")).toString());
                        String.valueOf(keyind);
                        String keystr = this.parent.currentDevice.WEPKey[keyind - 1];
                        if (advanced > 0) {
                            switch (keyind) {
                                case 1:
                                    text1.setText(keystr);
                                    break;
                                case 2:
                                    text2.setText(keystr);
                                    break;
                                case 3:
                                    text3.setText(keystr);
                                    break;
                                case 4:
                                    text4.setText(keystr);
                                    break;
                            }
                        } else {
                            text1.setText(keystr);
                            text2.setText(keystr);
                        }
                    } catch (Exception e3) {
                        text1.setText("");
                        text2.setText("");
                        if (text3 != null) {
                            text3.setText("");
                        }
                        if (text4 != null) {
                            text4.setText("");
                        }
                        if (text5 != null) {
                            text5.setText("");
                        }
                    }
                } else if (enc == 3) {
                    try {
                        String keystr2 = this.parent.currentDevice.NetKey;
                        if (advanced > 0) {
                            text5.setText(keystr2);
                        } else {
                            text1.setText(keystr2);
                        }
                    } catch (Exception e4) {
                        if (advanced > 0) {
                            text5.setText("");
                        } else {
                            text1.setText("");
                        }
                    }
                } else if (enc == 4) {
                    try {
                        String keystr3 = this.parent.currentDevice.NetKey;
                        if (advanced > 0) {
                            text5.setText(keystr3);
                        } else {
                            text1.setText(keystr3);
                        }
                    } catch (Exception e5) {
                        if (advanced > 0) {
                            text5.setText("");
                        } else {
                            text1.setText("");
                        }
                    }
                }
                String authstr = getAuthString(this.parent, auth);
                if (authstr != null) {
                    combo1.setSelectedItem(authstr);
                }
                String encstr = getEncString(this.parent, enc);
                if (encstr != null) {
                    combo2.setSelectedItem(encstr);
                }
            } catch (Exception e7) {
                // Auto-selection failed; the secured-network default below still applies
            }
            // The simplified password page has no auth/encryption controls, so
            // whatever is selected here is final. These printers' scans report
            // a modern WPA2 network as WEP (or as a mode the list does not
            // offer), which left the page validating the password as a WEP key.
            // For a secured infrastructure network, use WPA/WPA2-PSK: AES unless
            // the scan explicitly says TKIP.
            if (combo1 == this.parent.contents[5].p08jComboBox1
                    && this.parent.curWLanMode < 2
                    && this.parent.currentDevice.isSecuredWirelessNetwork) {
                String wpaPsk = this.parent.message.getMessage("WS99020120");
                combo1.setSelectedItem(wpaPsk);
                if (wpaPsk.equals(combo1.getSelectedItem())) {
                    manageAuthCombo();
                    int detectedEnc = 0;
                    try {
                        detectedEnc = ((AsnInteger) this.parent.currentDevice.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.11.1.0")).getValue();
                    } catch (Exception e8) {
                    }
                    String tkip = this.parent.message.getMessage("WS99020220");
                    String aes = this.parent.message.getMessage("WS99020230");
                    combo2.setSelectedItem(detectedEnc == Integer.parseInt(this.parent.conf.get("WS99020220")) ? tkip : aes);
                    manageEncCombo();
                }
            }
        } catch (Exception e6) {
        }
    }

    public void setupEAPAuthCombo(JComboBox combo1, JTextField text1, JTextField text2, JTextField text3) throws NumberFormatException {
        UniqueArrayList authList = new UniqueArrayList();
        if (DemoMode.isSequenceSimulated()) {
            authList.uniqueAdd(this.parent.message.getMessage("WS99020300"));
            authList.uniqueAdd(this.parent.message.getMessage("WS99020310"));
            authList.uniqueAdd(this.parent.message.getMessage("WS99020320"));
            authList.uniqueAdd(this.parent.message.getMessage("WS99020330"));
            authList.uniqueAdd(this.parent.message.getMessage("WS99020340"));
            authList.uniqueAdd(this.parent.message.getMessage("WS99020350"));
            String[] a = new String[authList.size()];
            refleshCombo(combo1, (String[]) authList.toArray(a));
            this.parent.contents[8].p21jButton1.setEnabled(true);
            return;
        }
        int changed = 0;
        if (this.parent.conf.isFileMode()) {
            getEAPListFromIni(authList);
        } else {
            getEAPListFromMIB(this.parent.net.dev, authList);
        }
        try {
            String name = MyUtility.getDecodedString((AsnOctets) this.parent.currentDevice.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.1.3.0"), this.parent.conf.get("CharacterSet"));
            if (!name.equals(this.parent.currentSSID)) {
                this.parent.currentDevice.set(new varbind("1.3.6.1.4.1.2435.2.4.3.1240.5.2.6.0"));
                changed = 1;
            }
            combo1.removeActionListener(this.parent.sinario);
            String[] a2 = new String[authList.size()];
            refleshCombo(combo1, (String[]) authList.toArray(a2));
            this.parent.contents[8].p21jTextField1.setText("");
            this.parent.contents[8].p21jTextField2.setText("");
            this.parent.contents[8].p21jTextField3.setText("");
            combo1.addActionListener(this.parent.sinario);
            if (combo1.getItemCount() > 0) {
                combo1.setSelectedIndex(0);
            } else {
                this.parent.contents[8].p21jButton1.setEnabled(false);
            }
            if (changed == 0) {
                try {
                    int eap = Integer.parseInt(this.parent.currentDevice.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.11.12.0").toString());
                    text1.setText("");
                    text2.setText("");
                    text3.setText("");
                    text1.setText(this.parent.currentDevice.EapID);
                    text2.setText(this.parent.currentDevice.EapPW);
                    text3.setText(this.parent.currentDevice.EapPW);
                    String eapstr = getEapString(this.parent, eap);
                    if (eapstr != null) {
                        combo1.setSelectedItem(eapstr);
                    }
                } catch (Exception e) {
                }
            }
        } catch (Exception e2) {
        }
    }

    public void manageAuthCombo() throws NumberFormatException {
        Panel p = this.parent.contents[5];
        UniqueArrayList encList = new UniqueArrayList();
        JComboBox combo1 = p.p08jComboBox1;
        JComboBox combo2 = p.p08jComboBox2;
        if (combo1.getItemCount() > 0) {
            String authStr = (String) combo1.getSelectedItem();
            int authMode = getAuthValue(this.parent, authStr);
            if (this.parent.conf.isFileMode()) {
                getEncListFromIni(encList, authMode, this.parent.curWLanMode);
            } else {
                getEncListFromMIB(this.parent.net.dev, encList, authMode, this.parent.curWLanMode);
            }
            String[] e = new String[encList.size()];
            combo2.removeActionListener(this.parent.sinario);
            refleshCombo(combo2, (String[]) encList.toArray(e));
            combo2.addActionListener(this.parent.sinario);
            if (combo2.getItemCount() > 0) {
                combo2.setSelectedIndex(0);
            }
            String encStr = (String) combo2.getSelectedItem();
            try {
                if (encStr.equals(this.parent.message.getMessage("WS99020200"))) {
                    if (authStr.equals(this.parent.message.getMessage("WS99020110"))) {
                        p.p08jTextField1.setEnabled(true);
                        p.p08jTextField2.setEnabled(true);
                        p.p08listener1.setLength(26);
                        p.p08listener2.setLength(26);
                        if (p.p08jTextField1.getText().length() > 0 && p.p08jTextField2.getText().length() > 0) {
                            if (combo1.getItemCount() == 0 && combo2.getItemCount() == 0) {
                                p.p08jButton1.setEnabled(false);
                            } else {
                                p.p08jButton1.setEnabled(true);
                            }
                        } else {
                            p.p08jButton1.setEnabled(false);
                        }
                    } else {
                        p.p08jTextField1.setEnabled(false);
                        p.p08jTextField2.setEnabled(false);
                        if (combo1.getItemCount() == 0 && combo2.getItemCount() == 0) {
                            p.p08jButton1.setEnabled(false);
                        } else {
                            p.p08jButton1.setEnabled(true);
                        }
                    }
                } else if (encStr.equals(this.parent.message.getMessage("WS99020240")) || authStr.equals(this.parent.message.getMessage("WS99020170")) || authStr.equals(this.parent.message.getMessage("WS99020180")) || authStr.equals(this.parent.message.getMessage("WS99020190")) || authStr.equals(this.parent.message.getMessage("WS99020500"))) {
                    p.p08jTextField1.setEnabled(false);
                    p.p08jTextField2.setEnabled(false);
                    p.p08jButton1.setEnabled(true);
                } else {
                    p.p08jTextField1.setEnabled(true);
                    p.p08jTextField2.setEnabled(true);
                    if (encStr.equals(this.parent.message.getMessage("WS99020210"))) {
                        p.p08listener1.setLength(26);
                        p.p08listener2.setLength(26);
                    } else {
                        p.p08listener1.setLength(64);
                        p.p08listener2.setLength(64);
                    }
                    if (p.p08jTextField1.getText().length() > 0 && p.p08jTextField2.getText().length() > 0) {
                        if (combo1.getItemCount() == 0 && combo2.getItemCount() == 0) {
                            p.p08jButton1.setEnabled(false);
                        } else {
                            p.p08jButton1.setEnabled(true);
                        }
                    } else {
                        p.p08jButton1.setEnabled(false);
                    }
                }
                return;
            } catch (Exception e2) {
                p.p08jButton1.setEnabled(false);
                return;
            }
        }
        p.p08jButton1.setEnabled(false);
    }

    public void manageEncCombo() {
        Panel p = this.parent.contents[5];
        String authstr = (String) p.p08jComboBox1.getSelectedItem();
        String encstr = (String) p.p08jComboBox2.getSelectedItem();
        if (encstr.equals(this.parent.message.getMessage("WS99020200"))) {
            if (authstr.equals(this.parent.message.getMessage("WS99020110"))) {
                p.p08jTextField1.setEnabled(true);
                p.p08jTextField2.setEnabled(true);
                p.p08listener1.setLength(26);
                p.p08listener2.setLength(26);
                if (p.p08jTextField1.getText().length() > 0 && p.p08jTextField2.getText().length() > 0) {
                    if (p.p08jComboBox1.getItemCount() == 0 && p.p08jComboBox2.getItemCount() == 0) {
                        p.p08jButton1.setEnabled(false);
                        return;
                    } else {
                        p.p08jButton1.setEnabled(true);
                        return;
                    }
                }
                p.p08jButton1.setEnabled(false);
                return;
            }
            p.p08jTextField1.setEnabled(false);
            p.p08jTextField2.setEnabled(false);
            if (p.p08jComboBox1.getItemCount() == 0 && p.p08jComboBox2.getItemCount() == 0) {
                p.p08jButton1.setEnabled(false);
                return;
            } else {
                p.p08jButton1.setEnabled(true);
                return;
            }
        }
        if (encstr.equals(this.parent.message.getMessage("WS99020240")) || authstr.equals(this.parent.message.getMessage("WS99020170")) || authstr.equals(this.parent.message.getMessage("WS99020180")) || authstr.equals(this.parent.message.getMessage("WS99020190")) || authstr.equals(this.parent.message.getMessage("WS99020500"))) {
            p.p08jTextField1.setEnabled(false);
            p.p08jTextField2.setEnabled(false);
            p.p08jButton1.setEnabled(true);
            return;
        }
        p.p08jTextField1.setEnabled(true);
        p.p08jTextField2.setEnabled(true);
        if (encstr.equals(this.parent.message.getMessage("WS99020210"))) {
            p.p08listener1.setLength(26);
            p.p08listener2.setLength(26);
        } else {
            p.p08listener1.setLength(64);
            p.p08listener2.setLength(64);
        }
        if (p.p08jTextField1.getText().length() > 0 && p.p08jTextField2.getText().length() > 0) {
            if (p.p08jComboBox1.getItemCount() == 0 && p.p08jComboBox2.getItemCount() == 0) {
                p.p08jButton1.setEnabled(false);
                return;
            } else {
                p.p08jButton1.setEnabled(true);
                return;
            }
        }
        p.p08jButton1.setEnabled(false);
    }

    public void manageAdAuthCombo() throws NumberFormatException {
        Panel p = this.parent.contents[6];
        UniqueArrayList encList = new UniqueArrayList();
        JComboBox combo1 = p.p16jComboBox1;
        JComboBox combo2 = p.p16jComboBox2;
        if (combo1.getItemCount() > 0) {
            String authModeStr = (String) combo1.getSelectedItem();
            int authMode = getAuthValue(this.parent, authModeStr);
            if (this.parent.conf.isFileMode()) {
                getEncListFromIni(encList, authMode, this.parent.curWLanMode);
            } else {
                getEncListFromMIB(this.parent.net.dev, encList, authMode, this.parent.curWLanMode);
            }
            String[] e = new String[encList.size()];
            combo2.removeActionListener(this.parent.sinario);
            refleshCombo(combo2, (String[]) encList.toArray(e));
            combo2.addActionListener(this.parent.sinario);
            if (combo2.getItemCount() > 0) {
                combo2.setSelectedIndex(0);
            }
            String authstr = (String) p.p16jComboBox1.getSelectedItem();
            String encstr = (String) p.p16jComboBox2.getSelectedItem();
            if (encstr.equals(this.parent.message.getMessage("WS99020200"))) {
                if (authstr.equals(this.parent.message.getMessage("WS99020110"))) {
                    p.p16jTextField1.setEnabled(true);
                    p.p16jTextField2.setEnabled(true);
                    p.p16listener1.setLength(26);
                    p.p16listener2.setLength(26);
                    if (p.p16jTextField1.getText().length() > 0 && p.p16jTextField2.getText().length() > 0) {
                        if (p.p16jComboBox1.getItemCount() == 0 && p.p16jComboBox2.getItemCount() == 0) {
                            p.p16jButton1.setEnabled(false);
                            return;
                        } else {
                            p.p16jButton1.setEnabled(true);
                            return;
                        }
                    }
                    p.p16jButton1.setEnabled(false);
                    return;
                }
                p.p16jTextField1.setEnabled(false);
                p.p16jTextField2.setEnabled(false);
                if (p.p16jComboBox1.getItemCount() == 0 && p.p16jComboBox2.getItemCount() == 0) {
                    p.p16jButton1.setEnabled(false);
                    return;
                } else {
                    p.p16jButton1.setEnabled(true);
                    return;
                }
            }
            if (encstr.equals(this.parent.message.getMessage("WS99020240")) || authstr.equals(this.parent.message.getMessage("WS99020170")) || authstr.equals(this.parent.message.getMessage("WS99020180")) || authstr.equals(this.parent.message.getMessage("WS99020190")) || authstr.equals(this.parent.message.getMessage("WS99020500"))) {
                p.p16jTextField1.setEnabled(false);
                p.p16jTextField2.setEnabled(false);
                p.p16jButton1.setEnabled(true);
                return;
            }
            p.p16jTextField1.setEnabled(true);
            p.p16jTextField2.setEnabled(true);
            if (encstr.equals(this.parent.message.getMessage("WS99020210"))) {
                p.p16listener1.setLength(26);
                p.p16listener2.setLength(26);
            } else {
                p.p16listener1.setLength(64);
                p.p16listener2.setLength(64);
            }
            if (p.p16jTextField1.getText().length() > 0 && p.p16jTextField2.getText().length() > 0) {
                if (p.p16jComboBox1.getItemCount() == 0 && p.p16jComboBox2.getItemCount() == 0) {
                    p.p16jButton1.setEnabled(false);
                    return;
                } else {
                    p.p16jButton1.setEnabled(true);
                    return;
                }
            }
            p.p16jButton1.setEnabled(false);
            return;
        }
        p.p16jButton1.setEnabled(false);
    }

    public void manageAdEncCombo() {
        Panel p = this.parent.contents[6];
        String authstr = (String) p.p16jComboBox1.getSelectedItem();
        String encstr = (String) p.p16jComboBox2.getSelectedItem();
        if (encstr.equals(this.parent.message.getMessage("WS99020200"))) {
            if (authstr.equals(this.parent.message.getMessage("WS99020110"))) {
                p.p16jTextField1.setEnabled(true);
                p.p16jTextField2.setEnabled(true);
                p.p16listener1.setLength(26);
                p.p16listener2.setLength(26);
                if (p.p16jTextField1.getText().length() > 0 && p.p16jTextField2.getText().length() > 0) {
                    if (p.p16jComboBox1.getItemCount() == 0 && p.p16jComboBox2.getItemCount() == 0) {
                        p.p16jButton1.setEnabled(false);
                        return;
                    } else {
                        p.p16jButton1.setEnabled(true);
                        return;
                    }
                }
                p.p16jButton1.setEnabled(false);
                return;
            }
            p.p16jTextField1.setEnabled(false);
            p.p16jTextField2.setEnabled(false);
            if (p.p16jComboBox1.getItemCount() == 0 && p.p16jComboBox2.getItemCount() == 0) {
                p.p16jButton1.setEnabled(false);
                return;
            } else {
                p.p16jButton1.setEnabled(true);
                return;
            }
        }
        if (encstr.equals(this.parent.message.getMessage("WS99020240")) || authstr.equals(this.parent.message.getMessage("WS99020170")) || authstr.equals(this.parent.message.getMessage("WS99020180")) || authstr.equals(this.parent.message.getMessage("WS99020190")) || authstr.equals(this.parent.message.getMessage("WS99020500"))) {
            p.p16jTextField1.setEnabled(false);
            p.p16jTextField2.setEnabled(false);
            p.p16jButton1.setEnabled(true);
            return;
        }
        p.p16jTextField1.setEnabled(true);
        p.p16jTextField2.setEnabled(true);
        if (encstr.equals(this.parent.message.getMessage("WS99020210"))) {
            p.p16listener1.setLength(26);
            p.p16listener2.setLength(26);
        } else {
            p.p16listener1.setLength(64);
            p.p16listener2.setLength(64);
        }
        if (p.p16jTextField1.getText().length() > 0 && p.p16jTextField2.getText().length() > 0) {
            if (p.p16jComboBox1.getItemCount() == 0 && p.p16jComboBox2.getItemCount() == 0) {
                p.p16jButton1.setEnabled(false);
                return;
            } else {
                p.p16jButton1.setEnabled(true);
                return;
            }
        }
        p.p16jButton1.setEnabled(false);
    }

    public void manageWEPAuthCombo() throws NumberFormatException {
        Panel p = this.parent.contents[7];
        UniqueArrayList encList = new UniqueArrayList();
        JComboBox combo1 = p.p20jComboBox1;
        JComboBox combo2 = p.p20jComboBox2;
        if (combo1.getItemCount() > 0) {
            String authModeStr = (String) combo1.getSelectedItem();
            int authMode = getAuthValue(this.parent, authModeStr);
            if (this.parent.conf.isFileMode()) {
                getEncListFromIni(encList, authMode, this.parent.curWLanMode);
            } else {
                getEncListFromMIB(this.parent.net.dev, encList, authMode, this.parent.curWLanMode);
            }
            String[] e = new String[encList.size()];
            combo2.removeActionListener(this.parent.sinario);
            refleshCombo(combo2, (String[]) encList.toArray(e));
            combo2.addActionListener(this.parent.sinario);
            if (combo2.getItemCount() > 0) {
                combo2.setEnabled(true);
                combo2.setSelectedIndex(0);
            } else {
                combo2.setEnabled(false);
            }
            String authstr = (String) p.p20jComboBox1.getSelectedItem();
            String encstr = (String) p.p20jComboBox2.getSelectedItem();
            if (encstr != null && encstr.equals(this.parent.message.getMessage("WS99020200"))) {
                if (authstr.equals(this.parent.message.getMessage("WS99020110"))) {
                    p.p20jTextField1.setEnabled(false);
                    p.p20jTextField2.setEnabled(false);
                    p.p20jTextField3.setEnabled(false);
                    p.p20jTextField4.setEnabled(false);
                    p.p20listener1.setLength(26);
                    p.p20listener2.setLength(26);
                    p.p20listener3.setLength(26);
                    p.p20listener4.setLength(26);
                    p.p20jRadioButton1.setEnabled(true);
                    p.p20jRadioButton2.setEnabled(true);
                    p.p20jRadioButton3.setEnabled(true);
                    p.p20jRadioButton4.setEnabled(true);
                    p.p20jTextField5.setEnabled(false);
                    p.p20jLabel5.setEnabled(false);
                    if (p.p20jRadioButton1.isSelected()) {
                        p.p20jTextField1.setEnabled(true);
                    }
                    if (p.p20jRadioButton2.isSelected()) {
                        p.p20jTextField2.setEnabled(true);
                    }
                    if (p.p20jRadioButton3.isSelected()) {
                        p.p20jTextField3.setEnabled(true);
                    }
                    if (p.p20jRadioButton4.isSelected()) {
                        p.p20jTextField4.setEnabled(true);
                    }
                    if ((p.p20jTextField1.getText().length() > 0 && p.p20jRadioButton1.isSelected()) || ((p.p20jTextField2.getText().length() > 0 && p.p20jRadioButton2.isSelected()) || ((p.p20jTextField3.getText().length() > 0 && p.p20jRadioButton3.isSelected()) || (p.p20jTextField4.getText().length() > 0 && p.p20jRadioButton4.isSelected())))) {
                        if (p.p20jComboBox1.getItemCount() == 0 && p.p20jComboBox2.getItemCount() == 0) {
                            p.p20jButton1.setEnabled(false);
                            return;
                        } else {
                            p.p20jButton1.setEnabled(true);
                            return;
                        }
                    }
                    p.p20jButton1.setEnabled(false);
                    return;
                }
                p.p20jTextField1.setEnabled(false);
                p.p20jTextField2.setEnabled(false);
                p.p20jTextField3.setEnabled(false);
                p.p20jTextField4.setEnabled(false);
                p.p20jRadioButton1.setEnabled(false);
                p.p20jRadioButton2.setEnabled(false);
                p.p20jRadioButton3.setEnabled(false);
                p.p20jRadioButton4.setEnabled(false);
                p.p20jTextField5.setEnabled(false);
                p.p20jLabel5.setEnabled(false);
                if (p.p20jComboBox1.getItemCount() == 0 && p.p20jComboBox2.getItemCount() == 0) {
                    p.p20jButton1.setEnabled(false);
                    return;
                } else {
                    p.p20jButton1.setEnabled(true);
                    return;
                }
            }
            if (encstr != null && encstr.equals(this.parent.message.getMessage("WS99020210"))) {
                p.p20jTextField1.setEnabled(false);
                p.p20jTextField2.setEnabled(false);
                p.p20jTextField3.setEnabled(false);
                p.p20jTextField4.setEnabled(false);
                p.p20jRadioButton1.setEnabled(true);
                p.p20jRadioButton2.setEnabled(true);
                p.p20jRadioButton3.setEnabled(true);
                p.p20jRadioButton4.setEnabled(true);
                p.p20jTextField5.setEnabled(false);
                p.p20jLabel5.setEnabled(false);
                p.p20listener1.setLength(26);
                p.p20listener2.setLength(26);
                if (p.p20jRadioButton1.isSelected()) {
                    p.p20jTextField1.setEnabled(true);
                }
                if (p.p20jRadioButton2.isSelected()) {
                    p.p20jTextField2.setEnabled(true);
                }
                if (p.p20jRadioButton3.isSelected()) {
                    p.p20jTextField3.setEnabled(true);
                }
                if (p.p20jRadioButton4.isSelected()) {
                    p.p20jTextField4.setEnabled(true);
                }
                if ((p.p20jTextField1.getText().length() > 0 && p.p20jRadioButton1.isSelected()) || ((p.p20jTextField2.getText().length() > 0 && p.p20jRadioButton2.isSelected()) || ((p.p20jTextField3.getText().length() > 0 && p.p20jRadioButton3.isSelected()) || (p.p20jTextField4.getText().length() > 0 && p.p20jRadioButton4.isSelected())))) {
                    if (p.p20jComboBox1.getItemCount() == 0 && p.p20jComboBox2.getItemCount() == 0) {
                        p.p20jButton1.setEnabled(false);
                        return;
                    } else {
                        p.p20jButton1.setEnabled(true);
                        return;
                    }
                }
                p.p20jButton1.setEnabled(false);
                return;
            }
            if (encstr == null || (!(encstr.equals(this.parent.message.getMessage("WS99020220")) || encstr.equals(this.parent.message.getMessage("WS99020230"))) || authstr.equals(this.parent.message.getMessage("WS99020170")) || authstr.equals(this.parent.message.getMessage("WS99020180")) || authstr.equals(this.parent.message.getMessage("WS99020190")) || authstr.equals(this.parent.message.getMessage("WS99020500")))) {
                if (authstr.equals(this.parent.message.getMessage("WS99020160")) || authstr.equals(this.parent.message.getMessage("WS99020170")) || authstr.equals(this.parent.message.getMessage("WS99020180")) || authstr.equals(this.parent.message.getMessage("WS99020190")) || authstr.equals(this.parent.message.getMessage("WS99020500"))) {
                    p.p20jTextField1.setEnabled(false);
                    p.p20jTextField2.setEnabled(false);
                    p.p20jTextField3.setEnabled(false);
                    p.p20jTextField4.setEnabled(false);
                    p.p20jRadioButton1.setEnabled(false);
                    p.p20jRadioButton2.setEnabled(false);
                    p.p20jRadioButton3.setEnabled(false);
                    p.p20jRadioButton4.setEnabled(false);
                    p.p20jTextField5.setEnabled(false);
                    p.p20jLabel5.setEnabled(false);
                    p.p20jButton1.setEnabled(true);
                    return;
                }
                return;
            }
            p.p20jTextField1.setEnabled(false);
            p.p20jTextField2.setEnabled(false);
            p.p20jTextField3.setEnabled(false);
            p.p20jTextField4.setEnabled(false);
            p.p20jRadioButton1.setEnabled(false);
            p.p20jRadioButton2.setEnabled(false);
            p.p20jRadioButton3.setEnabled(false);
            p.p20jRadioButton4.setEnabled(false);
            p.p20jTextField5.setEnabled(true);
            p.p20jLabel5.setEnabled(true);
            p.p20listener5.setLength(64);
            if (p.p20jTextField5.getText().length() > 0) {
                if (p.p20jComboBox1.getItemCount() == 0 && p.p20jComboBox2.getItemCount() == 0) {
                    p.p20jButton1.setEnabled(false);
                    return;
                } else {
                    p.p20jButton1.setEnabled(true);
                    return;
                }
            }
            p.p20jButton1.setEnabled(false);
            return;
        }
        p.p20jButton1.setEnabled(false);
    }

    public void manageWEPEncCombo() {
        Panel p = this.parent.contents[7];
        String authstr = (String) p.p20jComboBox1.getSelectedItem();
        String encstr = (String) p.p20jComboBox2.getSelectedItem();
        if (encstr.equals(this.parent.message.getMessage("WS99020200"))) {
            if (authstr.equals(this.parent.message.getMessage("WS99020110"))) {
                p.p20jTextField1.setEnabled(false);
                p.p20jTextField2.setEnabled(false);
                p.p20jTextField3.setEnabled(false);
                p.p20jTextField4.setEnabled(false);
                p.p20listener1.setLength(26);
                p.p20listener2.setLength(26);
                p.p20listener3.setLength(26);
                p.p20listener4.setLength(26);
                p.p20jRadioButton1.setEnabled(true);
                p.p20jRadioButton2.setEnabled(true);
                p.p20jRadioButton3.setEnabled(true);
                p.p20jRadioButton4.setEnabled(true);
                p.p20jTextField5.setEnabled(false);
                p.p20jLabel5.setEnabled(false);
                if (p.p20jRadioButton1.isSelected()) {
                    p.p20jTextField1.setEnabled(true);
                }
                if (p.p20jRadioButton2.isSelected()) {
                    p.p20jTextField2.setEnabled(true);
                }
                if (p.p20jRadioButton3.isSelected()) {
                    p.p20jTextField3.setEnabled(true);
                }
                if (p.p20jRadioButton4.isSelected()) {
                    p.p20jTextField4.setEnabled(true);
                }
                if ((p.p20jTextField1.getText().length() > 0 && p.p20jRadioButton1.isSelected()) || ((p.p20jTextField2.getText().length() > 0 && p.p20jRadioButton2.isSelected()) || ((p.p20jTextField3.getText().length() > 0 && p.p20jRadioButton3.isSelected()) || (p.p20jTextField4.getText().length() > 0 && p.p20jRadioButton4.isSelected())))) {
                    if (p.p20jComboBox1.getItemCount() == 0 && p.p20jComboBox2.getItemCount() == 0) {
                        p.p20jButton1.setEnabled(false);
                        return;
                    } else {
                        p.p20jButton1.setEnabled(true);
                        return;
                    }
                }
                p.p20jButton1.setEnabled(false);
                return;
            }
            p.p20jTextField1.setEnabled(false);
            p.p20jTextField2.setEnabled(false);
            p.p20jTextField3.setEnabled(false);
            p.p20jTextField4.setEnabled(false);
            p.p20jRadioButton1.setEnabled(false);
            p.p20jRadioButton2.setEnabled(false);
            p.p20jRadioButton3.setEnabled(false);
            p.p20jRadioButton4.setEnabled(false);
            p.p20jTextField5.setEnabled(false);
            p.p20jLabel5.setEnabled(false);
            if (p.p20jComboBox1.getItemCount() == 0 && p.p20jComboBox2.getItemCount() == 0) {
                p.p20jButton1.setEnabled(false);
                return;
            } else {
                p.p20jButton1.setEnabled(true);
                return;
            }
        }
        if (encstr.equals(this.parent.message.getMessage("WS99020210"))) {
            p.p20jTextField1.setEnabled(false);
            p.p20jTextField2.setEnabled(false);
            p.p20jTextField3.setEnabled(false);
            p.p20jTextField4.setEnabled(false);
            p.p20listener1.setLength(26);
            p.p20listener2.setLength(26);
            p.p20listener3.setLength(26);
            p.p20listener4.setLength(26);
            p.p20jRadioButton1.setEnabled(true);
            p.p20jRadioButton2.setEnabled(true);
            p.p20jRadioButton3.setEnabled(true);
            p.p20jRadioButton4.setEnabled(true);
            p.p20jTextField5.setEnabled(false);
            p.p20jLabel5.setEnabled(false);
            if (p.p20jRadioButton1.isSelected()) {
                p.p20jTextField1.setEnabled(true);
            }
            if (p.p20jRadioButton2.isSelected()) {
                p.p20jTextField2.setEnabled(true);
            }
            if (p.p20jRadioButton3.isSelected()) {
                p.p20jTextField3.setEnabled(true);
            }
            if (p.p20jRadioButton4.isSelected()) {
                p.p20jTextField4.setEnabled(true);
            }
            if ((p.p20jTextField1.getText().length() > 0 && p.p20jRadioButton1.isSelected()) || ((p.p20jTextField2.getText().length() > 0 && p.p20jRadioButton2.isSelected()) || ((p.p20jTextField3.getText().length() > 0 && p.p20jRadioButton3.isSelected()) || (p.p20jTextField4.getText().length() > 0 && p.p20jRadioButton4.isSelected())))) {
                if (p.p20jComboBox1.getItemCount() == 0 && p.p20jComboBox2.getItemCount() == 0) {
                    p.p20jButton1.setEnabled(false);
                    return;
                } else {
                    p.p20jButton1.setEnabled(true);
                    return;
                }
            }
            p.p20jButton1.setEnabled(false);
            return;
        }
        if (!encstr.equals(this.parent.message.getMessage("WS99020220")) && !encstr.equals(this.parent.message.getMessage("WS99020230"))) {
            if (encstr.equals(this.parent.message.getMessage("WS99020240"))) {
                p.p20jTextField1.setEnabled(false);
                p.p20jTextField2.setEnabled(false);
                p.p20jTextField3.setEnabled(false);
                p.p20jTextField4.setEnabled(false);
                p.p20jTextField5.setEnabled(false);
                p.p20jButton1.setEnabled(true);
                return;
            }
            return;
        }
        if (authstr.equals(this.parent.message.getMessage("WS99020170")) || authstr.equals(this.parent.message.getMessage("WS99020180")) || authstr.equals(this.parent.message.getMessage("WS99020190")) || authstr.equals(this.parent.message.getMessage("WS99020500"))) {
            p.p20jTextField1.setEnabled(false);
            p.p20jTextField2.setEnabled(false);
            p.p20jTextField3.setEnabled(false);
            p.p20jTextField4.setEnabled(false);
            p.p20jRadioButton1.setEnabled(false);
            p.p20jRadioButton2.setEnabled(false);
            p.p20jRadioButton3.setEnabled(false);
            p.p20jRadioButton4.setEnabled(false);
            p.p20jTextField5.setEnabled(false);
            p.p20jLabel5.setEnabled(false);
            if (p.p20jComboBox1.getItemCount() == 0 && p.p20jComboBox2.getItemCount() == 0) {
                p.p20jButton1.setEnabled(false);
                return;
            } else {
                p.p20jButton1.setEnabled(true);
                return;
            }
        }
        p.p20jTextField1.setEnabled(false);
        p.p20jTextField2.setEnabled(false);
        p.p20jTextField3.setEnabled(false);
        p.p20jTextField4.setEnabled(false);
        p.p20jTextField5.setEnabled(true);
        p.p20jLabel5.setEnabled(true);
        p.p20listener5.setLength(64);
        if (p.p20jTextField5.getText().length() > 0) {
            if (p.p20jComboBox1.getItemCount() == 0 && p.p20jComboBox2.getItemCount() == 0) {
                p.p20jButton1.setEnabled(false);
                return;
            } else {
                p.p20jButton1.setEnabled(true);
                return;
            }
        }
        p.p20jButton1.setEnabled(false);
    }

    public static int getAuthMode(SetupWiz parent, Printer dev) {
        int authmode = 0;
        try {
            authmode = ((AsnInteger) dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.11.11.0")).getValue();
            if (Integer.parseInt(parent.conf.get("WS99020100")) == authmode) {
                authmode = 1;
            } else if (Integer.parseInt(parent.conf.get("WS99020110")) == authmode) {
                authmode = 2;
            } else if (Integer.parseInt(parent.conf.get("WS99020120")) == authmode) {
                authmode = 3;
            } else if (Integer.parseInt(parent.conf.get("WS99020130")) == authmode) {
                authmode = 4;
            } else if (Integer.parseInt(parent.conf.get("WS99020140")) == authmode) {
                authmode = 5;
            } else if (Integer.parseInt(parent.conf.get("WS99020150")) == authmode) {
                authmode = 6;
            } else if (Integer.parseInt(parent.conf.get("WS99020160")) == authmode) {
                authmode = 7;
            } else if (Integer.parseInt(parent.conf.get("WS99020170")) == authmode) {
                authmode = 8;
            } else if (Integer.parseInt(parent.conf.get("WS99020180")) == authmode) {
                authmode = 9;
            } else if (Integer.parseInt(parent.conf.get("WS99020190")) == authmode) {
                authmode = 10;
            } else if (Integer.parseInt(parent.conf.get("WS99020500")) == authmode) {
                authmode = 11;
            }
        } catch (Exception e) {
        }
        return authmode;
    }

    public static int getEncMode(SetupWiz parent, Printer dev) {
        int encmode = 0;
        try {
            encmode = ((AsnInteger) dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.11.1.0")).getValue();
            if (Integer.parseInt(parent.conf.get("WS99020200")) == encmode) {
                encmode = 1;
            } else if (Integer.parseInt(parent.conf.get("WS99020210")) == encmode) {
                encmode = 2;
            } else if (Integer.parseInt(parent.conf.get("WS99020220")) == encmode) {
                encmode = 3;
            } else if (Integer.parseInt(parent.conf.get("WS99020230")) == encmode) {
                encmode = 4;
            } else if (Integer.parseInt(parent.conf.get("WS99020240")) == encmode) {
                encmode = 5;
            }
        } catch (Exception e) {
        }
        return encmode;
    }

    public static int getEapMode(SetupWiz parent, Printer dev) {
        int eapmode = 0;
        try {
            eapmode = ((AsnInteger) dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.11.12.0")).getValue();
            if (Integer.parseInt(parent.conf.get("WS99020300")) == eapmode) {
                eapmode = 1;
            } else if (Integer.parseInt(parent.conf.get("WS99020310")) == eapmode) {
                eapmode = 2;
            } else if (Integer.parseInt(parent.conf.get("WS99020320")) == eapmode) {
                eapmode = 3;
            } else if (Integer.parseInt(parent.conf.get("WS99020330")) == eapmode) {
                eapmode = 4;
            } else if (Integer.parseInt(parent.conf.get("WS99020340")) == eapmode) {
                eapmode = 5;
            } else if (Integer.parseInt(parent.conf.get("WS99020350")) == eapmode) {
                eapmode = 6;
            }
        } catch (Exception e) {
        }
        return eapmode;
    }

    public static int getAuthValue(SetupWiz parent, String authstr) {
        int authmode = 0;
        try {
            if (authstr.equals(parent.message.getMessage("WS99020100"))) {
                authmode = 1;
            } else if (authstr.equals(parent.message.getMessage("WS99020110"))) {
                authmode = 2;
            } else if (authstr.equals(parent.message.getMessage("WS99020120"))) {
                authmode = 3;
            } else if (authstr.equals(parent.message.getMessage("WS99020130"))) {
                authmode = 4;
            } else if (authstr.equals(parent.message.getMessage("WS99020140"))) {
                authmode = 5;
            } else if (authstr.equals(parent.message.getMessage("WS99020150"))) {
                authmode = 6;
            } else if (authstr.equals(parent.message.getMessage("WS99020160"))) {
                authmode = 7;
            } else if (authstr.equals(parent.message.getMessage("WS99020170"))) {
                authmode = 8;
            } else if (authstr.equals(parent.message.getMessage("WS99020180"))) {
                authmode = 9;
            } else if (authstr.equals(parent.message.getMessage("WS99020190"))) {
                authmode = 10;
            } else if (authstr.equals(parent.message.getMessage("WS99020500"))) {
                authmode = 11;
            }
        } catch (Exception e) {
        }
        return authmode;
    }

    public static int getEncValue(SetupWiz parent, String encstr) {
        int encmode = 0;
        try {
            if (encstr.equals(parent.message.getMessage("WS99020200"))) {
                encmode = 1;
            } else if (encstr.equals(parent.message.getMessage("WS99020210"))) {
                encmode = 2;
            } else if (encstr.equals(parent.message.getMessage("WS99020220"))) {
                encmode = 3;
            } else if (encstr.equals(parent.message.getMessage("WS99020230"))) {
                encmode = 4;
            } else if (encstr.equals(parent.message.getMessage("WS99020240"))) {
                encmode = 5;
            }
        } catch (Exception e) {
        }
        return encmode;
    }

    public static int getEapValue(SetupWiz parent, String eapstr) throws NumberFormatException {
        int eapmode = 0;
        try {
            if (eapstr.equals(parent.message.getMessage("WS99020300"))) {
                eapmode = Integer.parseInt(parent.conf.get("WS99020300"));
            }
            if (eapstr.equals(parent.message.getMessage("WS99020310"))) {
                eapmode = Integer.parseInt(parent.conf.get("WS99020310"));
            }
            if (eapstr.equals(parent.message.getMessage("WS99020320"))) {
                eapmode = Integer.parseInt(parent.conf.get("WS99020320"));
            }
            if (eapstr.equals(parent.message.getMessage("WS99020330"))) {
                eapmode = Integer.parseInt(parent.conf.get("WS99020330"));
            }
            if (eapstr.equals(parent.message.getMessage("WS99020340"))) {
                eapmode = Integer.parseInt(parent.conf.get("WS99020340"));
            }
            if (eapstr.equals(parent.message.getMessage("WS99020350"))) {
                eapmode = Integer.parseInt(parent.conf.get("WS99020350"));
            }
        } catch (Exception e) {
        }
        return eapmode;
    }

    public static String getAuthString(SetupWiz parent, int auth) {
        String ret = null;
        switch (auth) {
            case 1:
                ret = parent.message.getMessage("WS99020100");
                break;
            case 2:
                ret = parent.message.getMessage("WS99020110");
                break;
            case 3:
                ret = parent.message.getMessage("WS99020120");
                break;
            case 4:
                ret = parent.message.getMessage("WS99020130");
                break;
            case 5:
                ret = parent.message.getMessage("WS99020140");
                break;
            case 6:
                // WPA2 maps to WPA/WPA2-PSK for simplified dropdown
                ret = parent.message.getMessage("WS99020120");
                break;
            case 7:
                ret = parent.message.getMessage("WS99020160");
                break;
            case 8:
                ret = parent.message.getMessage("WS99020170");
                break;
            case 9:
                ret = parent.message.getMessage("WS99020180");
                break;
            case 10:
                ret = parent.message.getMessage("WS99020190");
                break;
            case 11:
                ret = parent.message.getMessage("WS99020500");
                break;
        }
        return ret;
    }

    public static String getEncString(SetupWiz parent, int enc) {
        String ret = null;
        switch (enc) {
            case 1:
                ret = parent.message.getMessage("WS99020200");
                break;
            case 2:
                ret = parent.message.getMessage("WS99020210");
                break;
            case 3:
                ret = parent.message.getMessage("WS99020220");
                break;
            case 4:
                ret = parent.message.getMessage("WS99020230");
                break;
            case 5:
                ret = parent.message.getMessage("WS99020240");
                break;
        }
        return ret;
    }

    public static String getEapString(SetupWiz parent, int eap) {
        String ret = null;
        switch (eap) {
            case 1:
                ret = parent.message.getMessage("WS99020300");
                break;
            case 2:
                ret = parent.message.getMessage("WS99020310");
                break;
            case 3:
                ret = parent.message.getMessage("WS99020320");
                break;
            case 4:
                ret = parent.message.getMessage("WS99020330");
                break;
            case 5:
                ret = parent.message.getMessage("WS99020340");
                break;
            case 6:
                ret = parent.message.getMessage("WS99020350");
                break;
        }
        return ret;
    }

    public void resetConfig() {
    }

    public byte[] encodeHex(String str) {
        byte[] ret = new byte[str.length() / 2];
        byte[] src = str.getBytes();
        for (int i = 0; i < ret.length; i++) {
            byte c0 = src[i * 2];
            if (c0 >= 48 && c0 <= 57) {
                c0 = (byte) (c0 - 48);
            } else if (c0 >= 97 && c0 <= 102) {
                c0 = (byte) ((c0 - 97) + 10);
            } else if (c0 >= 65 && c0 <= 70) {
                c0 = (byte) ((c0 - 65) + 10);
            }
            ret[i] = (byte) (c0 << 4);
            byte c02 = src[(i * 2) + 1];
            if (c02 >= 48 && c02 <= 57) {
                c02 = (byte) (c02 - 48);
            } else if (c02 >= 97 && c02 <= 102) {
                c02 = (byte) ((c02 - 97) + 10);
            } else if (c02 >= 65 && c02 <= 70) {
                c02 = (byte) ((c02 - 65) + 10);
            }
            int i2 = i;
            ret[i2] = (byte) (ret[i2] + ((byte) (c02 & 15)));
        }
        return ret;
    }

    public byte[] encodeBSES(String src) {
        return encodeBSES(src.getBytes());
    }

    public byte[] encodeBSES(byte[] src) {
        byte[] key = {76, -20, -51, 113, 122, 23, 91, 114, 94, 38, 127, -117, -95, -28, -82, 13};
        byte[] ret = new byte[src.length];
        int keyind = 0;
        for (int i = 0; i < src.length; i++) {
            ret[i] = (byte) (src[i] ^ key[keyind]);
            keyind++;
            if (keyind >= key.length) {
                keyind = 0;
            }
        }
        return ret;
    }

    public void doHelp(String helpfile) throws IOException {
        if (helpfile != null && helpfile.length() > 0) {
            try {
                // Create help dialog
                javax.swing.JDialog helpDialog = new javax.swing.JDialog(this.parent, "Help", true);
                helpDialog.setSize(650, 500);
                helpDialog.setLocationRelativeTo(this.parent);

                // Create HTML viewer
                javax.swing.JEditorPane htmlPane = new javax.swing.JEditorPane();
                htmlPane.setEditable(false);
                htmlPane.setContentType("text/html");

                // Load HTML file
                java.io.File file = new java.io.File(AppDir.path(helpfile));
                if (file.exists()) {
                    htmlPane.setPage(file.toURI().toURL());
                } else {
                    htmlPane.setText("<html><body><h2>Help not available</h2><p>The help file could not be found.</p></body></html>");
                }

                // Add scroll pane
                javax.swing.JScrollPane scrollPane = new javax.swing.JScrollPane(htmlPane);
                scrollPane.setVerticalScrollBarPolicy(javax.swing.JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

                // Add close button
                javax.swing.JButton closeButton = new javax.swing.JButton("Close");
                closeButton.addActionListener(e -> helpDialog.dispose());
                javax.swing.JPanel buttonPanel = new javax.swing.JPanel();
                buttonPanel.add(closeButton);

                // Layout
                helpDialog.getContentPane().setLayout(new java.awt.BorderLayout());
                helpDialog.getContentPane().add(scrollPane, java.awt.BorderLayout.CENTER);
                helpDialog.getContentPane().add(buttonPanel, java.awt.BorderLayout.SOUTH);

                helpDialog.setVisible(true);
            } catch (Exception e) {
                // Fallback to opening in browser
                String[] cmd = {"open", AppDir.path(helpfile)};
                Runtime.getRuntime().exec(cmd);
            }
        }
    }

    public void StartTimer(int msec) {
        this.remain = msec;
        this.timer = new Thread(this);
        this.timer.start();
    }

    public void StopTimer() {
        this.timer = null;
    }

    @Override // java.lang.Runnable
    public void run() {
        while (this.timer != null) {
            try {
                Thread.sleep(100L);
                this.remain -= 100;
            } catch (InterruptedException e) {
            }
            if (this.remain < 0) {
                break;
            }
        }
        if (this.timer != null) {
            this.timer = null;
        }
    }
}
