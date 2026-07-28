package defpackage;

import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.LayoutManager;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.util.List;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JTable;

/* loaded from: SetupWizard.jar:SetupWiz.class */
public class SetupWiz extends JDialog implements ActionListener {
    static int PanelWidth = 600;
    static int PanelHeight = 400;
    static int DialogWidth = 520;
    static int DialogHeight = 300;
    static int AddDialogWidth = 520;
    static int SplashTimer = 2000;
    static String IniFileName = "wdsw.ini";
    public static final String PROGRAM_VERSION = "1.1.2";
    Config conf;
    String title;
    Panel[] contents;
    int currentpage;
    JDialog devfinddlg;
    JDialog netfinddlg;
    JDialog submitdlg;
    JDialog netadddlg;
    JDialog interruptdlg;
    JDialog secattentdlg;
    JDialog conferrdlg;
    JDialog invlclerrdlg;
    JDialog commerrdlg;
    JDialog addrerrdlg;
    JDialog keyascerrdlg;
    JDialog keyhexerrdlg;
    JDialog retypeerrdlg;
    JDialog TKIPerrdlg;
    JDialog LEAPIDerrdlg;
    JDialog LEAPPWerrdlg;
    JDialog retypeerrpassdlg;
    Panel devfindpanel;
    Panel netfindpanel;
    Panel submitpanel;
    Panel netaddpanel;
    Panel interruptpanel;
    Panel secattentpanel;
    Panel conferrpanel;
    Panel invlclerrpanel;
    Panel commerrpanel;
    Panel addrerrpanel;
    Panel keyascerrpanel;
    Panel keyhexerrpanel;
    Panel retypeerrpanel;
    Panel TKIPerrpanel;
    Panel LEAPIDerrpanel;
    Panel LEAPPWerrpanel;
    Panel retypeerrpasspanel;
    NetIF nif;
    Device dev;
    Network net;
    Submit sub;
    Printer currentDevice;
    int currentDevIndex;
    int currentDevIFIndex;
    Sequence sinario;
    Message message;
    int netListIndex;
    boolean isOpenNetwork = false;  // Flag to show warning on confirmation page
    int curWLanMode;
    String currentSSID;
    int currentIpMethod;
    MacOSQuitHandler quitHandler;
    CardLayout cl = new CardLayout();
    InetAddress bindaddr = null;

    /**
     * Creates a modal dialog with standard settings.
     * @param width Dialog width
     * @return Configured JDialog
     */
    private JDialog createModalDialog(int width) {
        JDialog dialog = new JDialog(this, true);
        dialog.setDefaultCloseOperation(0);
        dialog.getContentPane().setLayout((LayoutManager) null);
        dialog.setSize(new Dimension(width, DialogHeight));
        dialog.setResizable(false);
        dialog.setLocationRelativeTo((Component) null);
        dialog.setTitle(this.title);
        return dialog;
    }

    public SetupWiz(String[] args) throws InterruptedException, java.io.IOException {
        setDefaultCloseOperation(0);
        Property prop = new Property(IniFileName);
        this.conf = new Config();
        this.conf.set(prop);
        this.conf.set(args);
        this.conf.loadDummyDataIfNeeded(prop);
        if (this.conf.get("RunningOS").length() == 0) {
            String os = System.getProperty("os.name");
            this.conf.set("RunningOS", os.substring(0, 3).equalsIgnoreCase("MAC") ? "Mac" : os);
        }
        this.conf.set("JavaVersion", System.getProperty("java.version"));
        if (this.conf.get("RunningOS").equalsIgnoreCase("MAC")) {
            this.quitHandler = new MacOSQuitHandler(this, this);
        }
        if (this.conf.hasConfig("DebugMode")) {
            if (this.conf.isDummy()) {
                DemoMode.enableConnectionSimulation();
            }
            if (this.conf.isDebug()) {
                DemoMode.enableAll();
            }
        }
        this.sinario = new Sequence(this);
        this.message = new Message(this.conf.get("Language"));
        this.title = this.message.getMessage("WS01000010");
        this.contents = new Panel[18];
        for (int i = 0; i < 18; i++) {
            this.contents[i] = new Panel(this, PanelWidth, PanelHeight);
            this.contents[i].setSize(PanelWidth, PanelHeight);
            this.contents[i].setLocation(0, 0);
            this.contents[i].LoadPanel(i);
        }
        getContentPane().setLayout(this.cl);
        for (int i = 0; i < 18; i++) {
            getContentPane().add(this.contents[i], String.valueOf(i));
        }

        // Set application icon for Dock and window
        try {
            Image appIcon = new ImageIcon(getClass().getResource("/app_icon.png")).getImage();
            // Set window icon
            setIconImage(appIcon);
            // Set Dock icon on macOS using reflection (works on Java 9+)
            try {
                Class<?> taskbarClass = Class.forName("java.awt.Taskbar");
                Method isSupported = taskbarClass.getMethod("isTaskbarSupported");
                if ((Boolean) isSupported.invoke(null)) {
                    Method getTaskbar = taskbarClass.getMethod("getTaskbar");
                    Object taskbar = getTaskbar.invoke(null);
                    Method setIconImage = taskbarClass.getMethod("setIconImage", Image.class);
                    setIconImage.invoke(taskbar, appIcon);
                }
            } catch (ClassNotFoundException e1) {
                // Java 8 - try Apple's Application class instead
                try {
                    Class<?> appClass = Class.forName("com.apple.eawt.Application");
                    Method getApp = appClass.getMethod("getApplication");
                    Object app = getApp.invoke(null);
                    Method setDockIcon = appClass.getMethod("setDockIconImage", Image.class);
                    setDockIcon.invoke(app, appIcon);
                } catch (Exception e2) {
                    // Not on macOS or API not available
                }
            }
        } catch (Exception e) {
            // Icon not found or not supported - continue without custom icon
        }

        // Device find dialog
        this.devfinddlg = createModalDialog(DialogWidth);
        this.devfindpanel = new Panel(this, DialogWidth, DialogHeight);
        this.devfindpanel.LoadPanel(100);
        this.devfinddlg.getContentPane().add(this.devfindpanel);
        this.dev = new Device(this, this.devfinddlg, this.devfindpanel.devbar);
        this.dev.SetResTimeout(Integer.parseInt(this.conf.get("SNMPResponseTimeOut")));
        this.dev.SetRetryCount(Integer.parseInt(this.conf.get("SNMPRetryCount")));
        this.dev.SetSCTimeout(Integer.parseInt(this.conf.get("WaitSetupConnect")));

        // Network find dialog
        this.netfinddlg = createModalDialog(DialogWidth);
        this.netfindpanel = new Panel(this, DialogWidth, DialogHeight);
        this.netfindpanel.LoadPanel(101);
        this.netfinddlg.getContentPane().add(this.netfindpanel);
        this.net = new Network(this, this.netfinddlg, this.netfindpanel.netbar);
        this.net.SetResTimeout(Integer.parseInt(this.conf.get("SNMPResponseTimeOut")));
        this.net.SetResRetry(Integer.parseInt(this.conf.get("SNMPRetryCount")));
        this.net.SetSearchWait(Integer.parseInt(this.conf.get("SNMPWaitTime")));
        this.net.SetWaitConnectMax(Integer.parseInt(this.conf.get("SNMPWaitConnectMax")));
        this.net.SetDefLanCount(Integer.parseInt(this.conf.get("AssumptiveWLanNetworkCount")));

        // Submit dialog
        this.submitdlg = createModalDialog(DialogWidth);
        this.submitpanel = new Panel(this, DialogWidth, DialogHeight);
        this.submitpanel.LoadPanel(102);
        this.submitdlg.getContentPane().add(this.submitpanel);
        this.sub = new Submit(this.submitdlg, this.submitpanel.subbar);
        this.sub.SetResTimeout(Integer.parseInt(this.conf.get("SNMPResponseTimeOut")));
        this.sub.SetResRetry(Integer.parseInt(this.conf.get("SNMPRetryCount")));

        // Network add dialog
        this.netadddlg = createModalDialog(AddDialogWidth);
        this.netaddpanel = new Panel(this, AddDialogWidth, DialogHeight);
        this.netaddpanel.LoadPanel(103);
        this.netadddlg.getContentPane().add(this.netaddpanel);

        // Interrupt dialog
        this.interruptdlg = createModalDialog(DialogWidth);
        this.interruptpanel = new Panel(this, DialogWidth, DialogHeight);
        this.interruptpanel.LoadPanel(104);
        this.interruptdlg.getContentPane().add(this.interruptpanel);

        // Security attention dialog
        this.secattentdlg = createModalDialog(DialogWidth);
        this.secattentpanel = new Panel(this, DialogWidth, DialogHeight);
        this.secattentpanel.LoadPanel(105);
        this.secattentdlg.getContentPane().add(this.secattentpanel);

        // Config error dialog
        this.conferrdlg = createModalDialog(DialogWidth);
        this.conferrpanel = new Panel(this, DialogWidth, DialogHeight);
        this.conferrpanel.LoadPanel(106);
        this.conferrdlg.getContentPane().add(this.conferrpanel);

        // Invalid clear error dialog
        this.invlclerrdlg = createModalDialog(DialogWidth);
        this.invlclerrpanel = new Panel(this, DialogWidth, DialogHeight);
        this.invlclerrpanel.LoadPanel(107);
        this.invlclerrdlg.getContentPane().add(this.invlclerrpanel);

        // Communication error dialog
        this.commerrdlg = createModalDialog(DialogWidth);
        this.commerrpanel = new Panel(this, DialogWidth, DialogHeight);
        this.commerrpanel.LoadPanel(108);
        this.commerrdlg.getContentPane().add(this.commerrpanel);

        // Address error dialog
        this.addrerrdlg = createModalDialog(DialogWidth);
        this.addrerrpanel = new Panel(this, DialogWidth, DialogHeight);
        this.addrerrpanel.LoadPanel(109);
        this.addrerrdlg.getContentPane().add(this.addrerrpanel);

        // Key ASCII error dialog
        this.keyascerrdlg = createModalDialog(DialogWidth);
        this.keyascerrpanel = new Panel(this, DialogWidth, DialogHeight);
        this.keyascerrpanel.LoadPanel(110);
        this.keyascerrdlg.getContentPane().add(this.keyascerrpanel);

        // Key hex error dialog
        this.keyhexerrdlg = createModalDialog(DialogWidth);
        this.keyhexerrpanel = new Panel(this, DialogWidth, DialogHeight);
        this.keyhexerrpanel.LoadPanel(111);
        this.keyhexerrdlg.getContentPane().add(this.keyhexerrpanel);

        // Retype error dialog
        this.retypeerrdlg = createModalDialog(DialogWidth);
        this.retypeerrpanel = new Panel(this, DialogWidth, DialogHeight);
        this.retypeerrpanel.LoadPanel(112);
        this.retypeerrdlg.getContentPane().add(this.retypeerrpanel);

        // TKIP error dialog
        this.TKIPerrdlg = createModalDialog(DialogWidth);
        this.TKIPerrpanel = new Panel(this, DialogWidth, DialogHeight);
        this.TKIPerrpanel.LoadPanel(113);
        this.TKIPerrdlg.getContentPane().add(this.TKIPerrpanel);

        // LEAP ID error dialog
        this.LEAPIDerrdlg = createModalDialog(DialogWidth);
        this.LEAPIDerrpanel = new Panel(this, DialogWidth, DialogHeight);
        this.LEAPIDerrpanel.LoadPanel(114);
        this.LEAPIDerrdlg.getContentPane().add(this.LEAPIDerrpanel);

        // LEAP password error dialog
        this.LEAPPWerrdlg = createModalDialog(DialogWidth);
        this.LEAPPWerrpanel = new Panel(this, DialogWidth, DialogHeight);
        this.LEAPPWerrpanel.LoadPanel(115);
        this.LEAPPWerrdlg.getContentPane().add(this.LEAPPWerrpanel);

        // Retype password error dialog
        this.retypeerrpassdlg = createModalDialog(DialogWidth);
        this.retypeerrpasspanel = new Panel(this, DialogWidth, DialogHeight);
        this.retypeerrpasspanel.LoadPanel(116);
        this.retypeerrpassdlg.getContentPane().add(this.retypeerrpasspanel);

        this.currentpage = 0;
        if (!DemoMode.isSequenceSimulated() && !this.conf.isTitle()) {
            if (this.conf.isWired()) {
                this.currentpage = 10;
            } else {
                this.currentpage = 12;
            }
        }
        setSize(PanelWidth, PanelHeight);
        setResizable(false);
        int x = this.conf.hasInitialX();
        int y = this.conf.hasInitialY();
        if (x >= 0 || y >= 0) {
            setLocation(x < 0 ? 0 : x, y < 0 ? 0 : y);
        } else {
            setLocationRelativeTo(null);
        }
        setTitle(this.title);
        setVisible(true);
        changePage(false);
    }

    public void actionPerformed(ActionEvent newEvent) {
    }

    public void changePage(boolean back) throws InterruptedException, java.io.UnsupportedEncodingException {
        String name;
        String name2;
        if (this.currentpage >= 18) {
            if (this.conf.isTitle()) {
                System.exit(0);
            } else {
                System.exit(SetupWizard.exitstatus);
            }
        } else {
            this.cl.show(getContentPane(), String.valueOf(this.currentpage));
        }
        getContentPane().revalidate();
        repaint();
        if (DemoMode.isSequenceSimulated()) {
            switch (this.currentpage) {
                case 1:
                    if (!back) {
                        int status = doDevFind(this.contents[1].devListModel, this.contents[1].p03jTable1);
                        if (status == 1) {
                            doCommError();
                            break;
                        } else if (status == 10) {
                            doInvalLocalAddrError();
                            break;
                        } else if (status == 11) {
                            doInvalAddrError();
                            break;
                        }
                    }
                    break;
                case 3:
                    String channelstr = MyUtility.getDecodedString((AsnOctets) this.currentDevice.getValue("1.3.6.1.4.1.2435.2.4.3.100.1.1.2.0"), this.conf.get("CharacterSet"));
                    this.sinario.refleshCombo(this.contents[3].p06jComboBox1, this.conf.getAvChannel(channelstr));
                    break;
                case 4:
                    if (!back) {
                        this.net.setOption(false, null, false, -1);
                        if (doNetFind(this.contents[4].netListModel, this.contents[4].netListIndList, this.contents[4].p07jTable1) > 0) {
                            doCommError();
                        }
                        this.netListIndex = -1;
                        break;
                    } else {
                        this.netListIndex = this.contents[4].p07jTable1.getSelectedRow();
                        break;
                    }
                case 5:
                    this.sinario.setupAuthCombo(this.contents[5].p08jComboBox1, this.contents[5].p08jComboBox2, this.contents[5].p08jTextField1, this.contents[5].p08jTextField2, null, null, null, this.contents[5].p08jButton1, 0);
                    break;
                case 6:
                    this.sinario.setupAuthCombo(this.contents[6].p16jComboBox1, this.contents[6].p16jComboBox2, this.contents[6].p16jTextField1, this.contents[6].p16jTextField2, null, null, null, this.contents[6].p16jButton1, 0);
                    break;
                case SnmpConstants.SNMP_ERR_WRONGTYPE /* 7 */:
                    this.sinario.setupAuthCombo(this.contents[7].p20jComboBox1, this.contents[7].p20jComboBox2, this.contents[7].p20jTextField1, this.contents[7].p20jTextField2, this.contents[7].p20jTextField3, this.contents[7].p20jTextField4, this.contents[7].p20jTextField5, this.contents[7].p20jButton1, 1);
                    break;
                case SnmpConstants.SNMP_ERR_WRONGENCODING /* 9 */:
                    this.sinario.setupSettingPage();
                    break;
                case SnmpConstants.SNMP_ERR_COMMITFAILED /* 14 */:
                    this.sinario.setupChangingSettingPage();
                    break;
            }
        }
        switch (this.currentpage) {
            case 1:
                if (!back) {
                    int status2 = doDevFind(this.contents[1].devListModel, this.contents[1].p03jTable1);
                    if (status2 == 1) {
                        doCommError();
                    } else if (status2 == 10) {
                        doInvalLocalAddrError();
                    } else if (status2 == 11) {
                        doInvalAddrError();
                    }
                    if (!this.conf.isManualMode() && this.contents[1].p03jTable1.getRowCount() == 1) {
                        this.currentDevice = (Printer) this.dev.prnlist.get(0);
                        this.currentDevIndex = 0;
                        this.currentpage = 4;
                        changePage(false);
                        break;
                    }
                }
                break;
            case 3:
                String channelstr2 = MyUtility.getDecodedString((AsnOctets) this.currentDevice.getValue("1.3.6.1.4.1.2435.2.4.3.100.1.1.2.0"), this.conf.get("CharacterSet"));
                this.sinario.refleshCombo(this.contents[3].p06jComboBox1, this.conf.getAvChannel(channelstr2));
                break;
            case 4:
                if (!back) {
                    this.net.setOption(false, null, false, -1);
                    if (doNetFind(this.contents[4].netListModel, this.contents[4].netListIndList, this.contents[4].p07jTable1) > 0) {
                        doCommError();
                    }
                    if (!this.conf.isManualMode()) {
                        if (this.net.numNet == 1) {
                            this.netListIndex = 0;
                            this.sinario.updateNetworkList(this.netListIndex);
                            String tmpname = this.currentDevice.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.1.3.0").toString();
                            if (tmpname.equalsIgnoreCase("SETUP")) {
                                if (this.conf.isADHOC()) {
                                    this.currentpage = 6;
                                    changePage(false);
                                    break;
                                } else {
                                    this.currentpage = 3;
                                    changePage(false);
                                    break;
                                }
                            }
                        } else if (this.net.numNetWoSetup == 1) {
                            int netindex = -1;
                            for (int i = 0; i < this.net.numNet; i++) {
                                String indstr = new StringBuilder().append(".").append(String.valueOf(i + 1)).toString();
                                String lanname = MyUtility.getDecodedString((AsnOctets) this.net.dev.getValue(new StringBuilder().append(MyOID.brpsAvailableWLanName).append(indstr).toString()), this.conf.get("CharacterSet"));
                                if (!lanname.equals("SETUP")) {
                                    netindex = i;
                                }
                            }
                            if (netindex >= 0) {
                                this.sinario.updateNetworkList(netindex);
                                this.netListIndex = netindex;
                            }
                            if (!this.conf.isWired()) {
                                if (this.conf.isADHOC()) {
                                    this.currentpage = 5;
                                    changePage(false);
                                    break;
                                } else {
                                    this.netListIndex = -1;
                                    break;
                                }
                            } else if (this.sinario.checkSecurity(this.netListIndex)) {
                                this.currentpage = 5;
                                changePage(false);
                                break;
                            }
                        } else {
                            this.netListIndex = -1;
                            break;
                        }
                    } else {
                        this.netListIndex = -1;
                        break;
                    }
                } else {
                    this.netListIndex = this.contents[4].p07jTable1.getSelectedRow();
                    break;
                }
                break;
            case 5:
                if (this.netListIndex >= 0) {
                    String indstr2 = new StringBuilder().append(".").append(String.valueOf(this.netListIndex + 1)).toString();
                    name2 = MyUtility.getDecodedString((AsnOctets) this.net.dev.getValue(new StringBuilder().append(MyOID.brpsAvailableWLanName).append(indstr2).toString()), this.conf.get("CharacterSet"));
                } else {
                    name2 = this.currentDevice.getValue(new StringBuilder().append(MyOID.brpsWLanName).append(".0").toString()).toString();
                }
                this.contents[5].p08jLabel7.setText(name2);
                this.sinario.setupAuthCombo(this.contents[5].p08jComboBox1, this.contents[5].p08jComboBox2, this.contents[5].p08jTextField1, this.contents[5].p08jTextField2, null, null, null, this.contents[5].p08jButton1, 0);
                break;
            case 6:
                this.sinario.setupAuthCombo(this.contents[6].p16jComboBox1, this.contents[6].p16jComboBox2, this.contents[6].p16jTextField1, this.contents[6].p16jTextField2, null, null, null, this.contents[6].p16jButton1, 0);
                break;
            case SnmpConstants.SNMP_ERR_WRONGTYPE /* 7 */:
                if (this.netListIndex >= 0) {
                    String indstr3 = new StringBuilder().append(".").append(String.valueOf(this.netListIndex + 1)).toString();
                    name = MyUtility.getDecodedString((AsnOctets) this.net.dev.getValue(new StringBuilder().append(MyOID.brpsAvailableWLanName).append(indstr3).toString()), this.conf.get("CharacterSet"));
                } else {
                    name = this.currentDevice.getValue(new StringBuilder().append(MyOID.brpsWLanName).append(".0").toString()).toString();
                }
                this.contents[7].p20jLabel1.setText(name);
                this.sinario.setupAuthCombo(this.contents[7].p20jComboBox1, this.contents[7].p20jComboBox2, this.contents[7].p20jTextField1, this.contents[7].p20jTextField2, this.contents[7].p20jTextField3, this.contents[7].p20jTextField4, this.contents[7].p20jTextField5, this.contents[7].p20jButton1, 1);
                break;
            case SnmpConstants.SNMP_ERR_WRONGLENGTH /* 8 */:
                String name3 = this.currentDevice.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.1.3.0").toString();
                this.contents[8].p21jLabel1.setText(name3);
                break;
            case SnmpConstants.SNMP_ERR_WRONGENCODING /* 9 */:
                this.sinario.setupSettingPage();
                break;
            case SnmpConstants.SNMP_ERR_COMMITFAILED /* 14 */:
                this.sinario.setupChangingSettingPage();
                break;
        }
    }

    /* loaded from: SetupWizard.jar:SetupWiz$Tick.class */
    class Tick implements ActionListener {
        private final SetupWiz this$0;

        Tick(SetupWiz setupWiz) {
            this.this$0 = setupWiz;
        }

        public void actionPerformed(ActionEvent e) {
            try {
                if (this.this$0.currentpage == 0) {
                    this.this$0.currentpage = 1;
                    this.this$0.changePage(false);
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            } catch (java.io.UnsupportedEncodingException ex) {
                if (SetupWizard.debugLevel > 0) {
                    System.err.println(ex);
                }
            }
        }
    }

    public void doNetIFReflesh(NetIFListModel list, JTable table) {
        this.nif.setTable(list, table);
        this.nif.reflesh();
    }

    public int doDevFind(DeviceListModel list, JTable table) throws InterruptedException {
        this.dev.StartSearch(list, table);
        setDialogLocation(this, this.devfinddlg);
        this.devfinddlg.show();
        try {
            Thread.sleep(100L);
        } catch (Exception e) {
        }
        return this.dev.getStatus();
    }

    public int doNetFind(NetworkListModel list, List<Integer> index, JTable table) {
        this.net.StartSearch(this.currentDevice, list, index, table);
        setDialogLocation(this, this.netfinddlg);
        this.netfinddlg.show();
        return this.net.getStatus();
    }

    public int doSubmit() {
        this.sub.StartSubmit(this, this.currentDevice);
        setDialogLocation(this, this.submitdlg);
        this.submitdlg.show();
        return this.sub.getStatus();
    }

    public void doNetAdd() {
        setDialogLocation(this, this.netadddlg);
        this.netadddlg.show();
    }

    public void doInterrupt() {
        setDialogLocation(this, this.interruptdlg);
        this.interruptdlg.show();
    }

    public void doInvalLocalAddrError() {
        showError(ErrorType.INVALID_LOCAL_ADDRESS);
    }

    public void doSecureAttention(String name) {
        this.secattentpanel.p105jLabel3.setText(name);
        setDialogLocation(this, this.secattentdlg);
        this.secattentdlg.show();
    }

    public void doRetypeMissError() {
        showError(ErrorType.RETYPE_MISMATCH);
    }

    public void doConfigError() {
        showError(ErrorType.CONFIG_ERROR);
    }

    public void doCommError() {
        showError(ErrorType.COMM_ERROR);
    }

    public void doInvalAddrError() {
        showError(ErrorType.INVALID_ADDRESS);
    }

    public void doInvalKeyASCError() {
        showError(ErrorType.INVALID_KEY_ASCII);
    }

    public void doInvalKeyHexError() {
        showError(ErrorType.INVALID_KEY_HEX);
    }

    public void doTKIPKeyError() {
        showError(ErrorType.TKIP_KEY_ERROR);
    }

    public void doLEAPIDError() {
        showError(ErrorType.LEAP_ID_ERROR);
    }

    public void doLEAPPWError() {
        showError(ErrorType.LEAP_PASSWORD_ERROR);
    }

    public void doRetypeMissPassError() {
        showError(ErrorType.RETYPE_PASSWORD_MISMATCH);
    }

    /**
     * Shows an error dialog of the specified type.
     * Consolidates error dialog display logic.
     *
     * @param errorType The type of error to display
     */
    public void showError(ErrorType errorType) {
        JDialog dialog;
        switch (errorType) {
            case INVALID_LOCAL_ADDRESS:
                dialog = this.invlclerrdlg;
                break;
            case CONFIG_ERROR:
                dialog = this.conferrdlg;
                break;
            case COMM_ERROR:
                dialog = this.commerrdlg;
                break;
            case INVALID_ADDRESS:
                dialog = this.addrerrdlg;
                break;
            case INVALID_KEY_ASCII:
                dialog = this.keyascerrdlg;
                break;
            case INVALID_KEY_HEX:
                dialog = this.keyhexerrdlg;
                break;
            case TKIP_KEY_ERROR:
                dialog = this.TKIPerrdlg;
                break;
            case LEAP_ID_ERROR:
                dialog = this.LEAPIDerrdlg;
                break;
            case LEAP_PASSWORD_ERROR:
                dialog = this.LEAPPWerrdlg;
                break;
            case RETYPE_MISMATCH:
                dialog = this.retypeerrdlg;
                break;
            case RETYPE_PASSWORD_MISMATCH:
                dialog = this.retypeerrpassdlg;
                break;
            default:
                return;
        }
        setDialogLocation(this, dialog);
        dialog.show();
    }

    public void setDialogLocation(JDialog parent, JDialog dlg) {
        Point p = parent.getLocation();
        Dimension pd = parent.getSize();
        Dimension d = dlg.getSize();
        dlg.setLocation(p.x + ((pd.width - d.width) / 2), p.y + ((pd.height - d.height) / 2));
    }

    /* loaded from: SetupWizard.jar:SetupWiz$WinHandler.class */
    class WinHandler implements WindowListener {
        SetupWiz parent;
        private final SetupWiz this$0;

        WinHandler(SetupWiz setupWiz, SetupWiz parent) {
            this.this$0 = setupWiz;
            this.parent = parent;
        }

        public void windowActivated(WindowEvent e) {
        }

        public void windowClosed(WindowEvent e) {
        }

        public void windowClosing(WindowEvent e) {
            this.this$0.doInterrupt();
        }

        public void windowDeactivated(WindowEvent e) {
        }

        public void windowDeiconified(WindowEvent e) {
        }

        public void windowIconified(WindowEvent e) {
        }

        public void windowOpened(WindowEvent e) {
        }
    }

    /* Modern macOS handler - uses reflection for Java 8 compatibility */
    class MacOSQuitHandler {
        SetupWiz parent;
        private final SetupWiz this$0;

        MacOSQuitHandler(SetupWiz setupWiz, SetupWiz parent) {
            this.this$0 = setupWiz;
            this.parent = parent;
            registerHandlers();
        }

        private void registerHandlers() {
            // Try Java 9+ Desktop API first via reflection
            try {
                Class<?> desktopClass = Class.forName("java.awt.Desktop");
                Object desktop = desktopClass.getMethod("getDesktop").invoke(null);

                // Get Desktop.Action enum
                Class<?> actionClass = Class.forName("java.awt.Desktop$Action");

                // Check and set quit handler
                try {
                    Object quitAction = Enum.valueOf((Class<Enum>) actionClass, "APP_QUIT_HANDLER");
                    Boolean supported = (Boolean) desktopClass.getMethod("isSupported", actionClass).invoke(desktop, quitAction);
                    if (supported) {
                        // Create quit handler using proxy
                        Class<?> quitHandlerClass = Class.forName("java.awt.desktop.QuitHandler");
                        Object quitHandler = java.lang.reflect.Proxy.newProxyInstance(
                            quitHandlerClass.getClassLoader(),
                            new Class<?>[] { quitHandlerClass },
                            (proxy, method, args) -> {
                                if ("handleQuitRequestWith".equals(method.getName())) {
                                    this$0.doInterrupt();
                                    // Cancel quit - call response.cancelQuit()
                                    Object response = args[1];
                                    response.getClass().getMethod("cancelQuit").invoke(response);
                                }
                                return null;
                            });
                        desktopClass.getMethod("setQuitHandler", quitHandlerClass).invoke(desktop, quitHandler);
                    }
                } catch (Exception e) {
                    // Quit handler not available
                }

                // Check and set about handler
                try {
                    Object aboutAction = Enum.valueOf((Class<Enum>) actionClass, "APP_ABOUT");
                    Boolean supported = (Boolean) desktopClass.getMethod("isSupported", actionClass).invoke(desktop, aboutAction);
                    if (supported) {
                        Class<?> aboutHandlerClass = Class.forName("java.awt.desktop.AboutHandler");
                        Object aboutHandler = java.lang.reflect.Proxy.newProxyInstance(
                            aboutHandlerClass.getClassLoader(),
                            new Class<?>[] { aboutHandlerClass },
                            (proxy, method, args) -> {
                                if ("handleAbout".equals(method.getName())) {
                                    new AboutDialog(this, this.parent);
                                }
                                return null;
                            });
                        desktopClass.getMethod("setAboutHandler", aboutHandlerClass).invoke(desktop, aboutHandler);
                    }
                } catch (Exception e) {
                    // About handler not available
                }
            } catch (Exception e) {
                // Desktop API not available (Java 8 or earlier), skip handler registration
                // App still works, just without macOS menu integration
            }
        }

        /* loaded from: SetupWizard.jar:SetupWiz$MacOSQuitHandler$AboutDialog.class */
        public class AboutDialog extends JDialog implements ActionListener {
            private final MacOSQuitHandler this$1;

            AboutDialog(MacOSQuitHandler macOSQuitHandler, JDialog parent) {
                this.this$1 = macOSQuitHandler;
                setModal(true);
                setResizable(false);
                setTitle("About SetupWizard");
                setSize(300, 200);
                getContentPane().setLayout((LayoutManager) null);
                setLocationRelativeTo(null);
                MultiLineLabel lbl = new MultiLineLabel();
                lbl.setLocation(20, 50);
                lbl.setSize(260, 50);
                lbl.setFont(new Font("Times", 0, 14));
                lbl.setText("@(#)$Id: SetupWizard,v 2.03 2005/09/08\nCopyright(C) 2004,2005 Brother Industries, Ltd.".substring(9));
                lbl.setVisible(true);
                JButton btn = new JButton();
                btn.setLocation(100, 130);
                btn.setSize(100, 30);
                btn.setFont(new Font("Times", 0, 14));
                btn.setText("OK");
                btn.setVisible(true);
                btn.addActionListener(this);
                getContentPane().add(lbl);
                getContentPane().add(btn);
                macOSQuitHandler.this$0.setDialogLocation(parent, this);
                setVisible(true);
            }

            public void actionPerformed(ActionEvent e) {
                setVisible(false);
            }
        }
    }
}
