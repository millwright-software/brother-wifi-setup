package defpackage;

import java.awt.Component;
import java.awt.Font;
import java.awt.LayoutManager;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ButtonGroup;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.PlainDocument;

/* loaded from: SetupWizard.jar:Panel.class */
public class Panel extends JPanel {
    static final int MaxPage = 18;
    static final int WelcomePage = 0;
    static final int DevlistAPPage = 1;
    static final int IpAddressPage = 2;
    static final int NetworkNamePage = 3;
    static final int NetworkListPage = 4;
    static final int AssociationPage = 5;
    static final int AdhocAssPage = 6;
    static final int AssociationWEPPage = 7;
    static final int EAPAuthPage = 8;
    static final int SubmitSettingPage = 9;
    static final int ConnectEthPage = 10;
    static final int DisconnEthPage = 11;
    static final int ChangeSetting1Page = 12;
    static final int ChangeSetting2Page = 13;
    static final int ChangeSetting3Page = 14;
    static final int CompletePage = 15;
    static final int ConfigViewPage = 16;
    static final int PleaseRetryPage = 17;
    static final int DevFindPage = 100;
    static final int NetFindPage = 101;
    static final int SubmitPage = 102;
    static final int NetAddPage = 103;
    static final int InterruptPage = 104;
    static final int NetAttentionPage = 105;
    static final int ConfigErrorPage = 106;
    static final int InvLocalErrorPage = 107;
    static final int CommErrorPage = 108;
    static final int InvAddrErrorPage = 109;
    static final int KeyAscErrorPage = 110;
    static final int KeyHexErrorPage = 111;
    static final int RetypeErrorPage = 112;
    static final int TKIPErrorPage = 113;
    static final int LEAPIDErrorPage = 114;
    static final int LEAPPWErrorPage = 115;
    static final int RetypeErrorPassPage = 116;
    static final int l0pos = 15;
    static final int l0width = 565;
    static final int l0w = 360;
    static final int tblwidth = 540;
    static final int l1pos = 30;
    static final int l1width = 545;
    static final int l2pos = 30;
    static final int l2width = 440;
    static final int l3pos = 55;
    static final int l3width = 190;
    static final int l4pos = 285;
    static final int l4width = 185;
    static final int t0pos = 10;
    static final int t0h = 48;
    static final int t1pos = 65;
    static final int b0xpos = 25;
    static final int b1xpos = 200;
    static final int b2xpos = 330;
    static final int b3xpos = 460;
    static final int b0ypos = 340;
    static final int b0width = 125;
    static final int b0height = 30;
    static final int BoaderLeft = 15;
    static final int BoarderWidth = 570;
    static final int BoarderHeight = 2;
    static final int ImgTop = 0;
    static final int ImgLeft = 370;
    static final int ImgWidth = 230;
    static final int ImgHeight = 59;
    static final int WhiteTop = 0;
    static final int WhiteLeft = 0;
    static final int WhiteWidth = 370;
    static final int WhiteHeight = 59;
    static final String BmpName = "header.gif";
    static final String WhiteName = "white.gif";
    static final String NoticeName = "notice.gif";
    static final String ExclamName = "07attention.gif";
    static final String ConnectImg = "17pc_device_cable.gif";
    static final String DisconImg = "18pc_device_wireless.gif";
    static final String KeyMarkImg = "37key.gif";
    static final String NotePCImg = "31laptop_accesspoint.gif";
    static final String BoarderImg = "boarder.gif";
    static final String ConfigViewImg = "linkok_image.gif";
    static final int dlgTitleLen = 380;
    static final int dlgTitlePos = 65;
    static final int dlgLabelLen = 430;
    static final int dlgLabelPos = 50;
    static final int dlgBtnPos = 205;
    static final int dlgBtnWidth = 110;
    static final int dlg2BtnPos0 = 120;
    static final int dlg2BtnPos1 = 290;
    SetupWiz parent;
    Font hugefont;
    Font largefont;
    Font middlefont;
    Font smallfont;
    JProgressBar devbar;
    JProgressBar netbar;
    JProgressBar subbar;
    NetIFListModel nifListModel;
    DeviceListModel devListModel;
    NetworkListModel netListModel;
    List<Integer> netListIndList;
    MultiLineLabel p03jLabel1;
    JTable p03jTable1;
    JButton p03jButton1;
    MultiLineLabel p03jLabel3;
    IPText IPText1;
    IPText IPText2;
    IPText IPText3;
    JRadioButton p05jRadioButton1;
    JRadioButton p05jRadioButton2;
    JButton p05jButton1;
    LimitedText p06jTextField1;
    JComboBox p06jComboBox1;
    JCheckBox p06jCheckBox1;
    JButton p06jButton1;
    LimitedPasswd p16jTextField1;
    LimitedPasswd p16jTextField2;
    LimitedText p16jTextField3;
    JComboBox p16jComboBox1;
    JComboBox p16jComboBox2;
    JComboBox p16jComboBox3;
    JButton p16jButton1;
    KeyTextListener p16listener1;
    KeyTextListener p16listener2;
    JButton p07jButton1;
    JTable p07jTable1;
    JButton p08jButton1;
    JLabel p08jLabel7;
    JComboBox p08jComboBox1;
    JComboBox p08jComboBox2;
    LimitedPasswd p08jTextField1;
    LimitedPasswd p08jTextField2;
    KeyTextListener p08listener1;
    KeyTextListener p08listener2;
    // Advanced settings components (hidden by default for simplified UX)
    JLabel p08AuthLabel;
    JLabel p08EncLabel;
    JLabel p08PassLabel;
    JLabel p08ConfirmLabel;
    JButton p08AdvancedBtn;
    boolean p08AdvancedVisible = false;
    JLabel p20jLabel1;
    JComboBox p20jComboBox1;
    JComboBox p20jComboBox2;
    LimitedPasswd p20jTextField1;
    LimitedPasswd p20jTextField2;
    LimitedPasswd p20jTextField3;
    LimitedPasswd p20jTextField4;
    LimitedPasswd p20jTextField5;
    JLabel p20jLabel5;
    JButton p20jButton1;
    JRadioButton p20jRadioButton1;
    JRadioButton p20jRadioButton2;
    JRadioButton p20jRadioButton3;
    JRadioButton p20jRadioButton4;
    KeyTextListener p20listener1;
    KeyTextListener p20listener2;
    KeyTextListener p20listener3;
    KeyTextListener p20listener4;
    KeyTextListener p20listener5;
    JLabel p21jLabel1;
    JButton p21jButton1;
    LimitedText p21jTextField1;
    LimitedPasswd p21jTextField2;
    LimitedPasswd p21jTextField3;
    KeyTextListener p21listener1;
    KeyTextListener p21listener2;
    KeyTextListener p21listener3;
    JLabel p09TjLabel4b;
    JLabel p09TjLabel4c;
    JLabel p09TjLabel5;
    JLabel p09TjLabel6;
    JLabel p09TjLabel7;
    JLabel p09TjLabel8;
    JLabel p09jLabel1;
    JLabel p09jLabel2;
    JLabel p09jLabel2b;
    JLabel p09jLabel2c;
    JLabel p09jLabel3;
    JLabel p09jLabel4;
    JLabel p09jLabel5;
    JLabel p09jLabel6;
    JCheckBox p09jCheckBox1;
    JButton p09jButton1;
    // Open network security warning
    JLabel p09SecurityWarning;
    JLabel p09SecurityIcon;
    JCheckBox p09jCheckBox2;
    JLabel p28jLabel4;
    JLabel p28jLabel5;
    JLabel p28jLabel6;
    JLabel p28jLabel7;
    JLabel p28jLabel8;
    JButton p28jButton1;
    JCheckBox p28jCheckBox1;
    JLabel p29jLabel4;
    JLabel p29jLabel5;
    JLabel p29jLabel6;
    JLabel p29jLabel7;
    JLabel p29jLabel8;
    JLabel p29jLabel9;
    JButton p29jButton1;
    JCheckBox p29jCheckBox1;
    LimitedText p103jTextField1;
    JCheckBox p103jCheckBox1;
    JComboBox p103jComboBox1;
    JButton p103jButton1;
    JLabel p105jLabel3;
    JButton p400jButton1;
    static int[] IPAddrlen = new int[8];
    final String FontName = "Times New Roman";
    Icon icon = new ImageIcon(AppDir.path(BmpName));
    Icon white = new ImageIcon(AppDir.path(WhiteName));
    Icon notice = new ImageIcon(AppDir.path(NoticeName));
    Icon exclam = new ImageIcon(AppDir.path(ExclamName));
    Icon keymark = new ImageIcon(AppDir.path(KeyMarkImg));
    Icon notepc = new ImageIcon(AppDir.path(NotePCImg));
    Icon boarder = new ImageIcon(AppDir.path(BoarderImg));

    Panel(SetupWiz par, int w, int h) {
        this.parent = par;
        int hugesize = (int) (Float.parseFloat(this.parent.conf.get("HugeFontSize")) * 1.25f);
        int largesize = (int) (Float.parseFloat(this.parent.conf.get("LargeFontSize")) * 1.25f);
        int middlesize = (int) (Float.parseFloat(this.parent.conf.get("MiddleFontSize")) * 1.25f);
        int smallsize = (int) (Float.parseFloat(this.parent.conf.get("SmallFontSize")) * 1.25f);
        if (this.parent.conf.get("HugeFontStyle").equalsIgnoreCase("BOLD")) {
            this.hugefont = new Font(this.parent.conf.get("HugeFont"), 1, hugesize);
        } else {
            this.hugefont = new Font(this.parent.conf.get("HugeFont"), 0, hugesize);
        }
        this.largefont = new Font(this.parent.conf.get("LargeFont"), 0, largesize);
        this.middlefont = new Font(this.parent.conf.get("MiddleFont"), 0, middlesize);
        this.smallfont = new Font(this.parent.conf.get("SmallFont"), 0, smallsize);
        setLayout(null);
        setSize(w, h);
    }

    public void LoadPanel(int page) {
        try {
            switch (page) {
                case 0:
                    panelWelcome();
                    break;
                case 1:
                    panelDevlistAP();
                    break;
                case 2:
                    panelIpAddress();
                    break;
                case 3:
                    panelNetworkName();
                    break;
                case 4:
                    panelNetworkList();
                    break;
                case 5:
                    panelAssociation();
                    break;
                case 6:
                    panelAdhocAssociation();
                    break;
                case 7:
                    panelAssociationWEP();
                    break;
                case 8:
                    panelEAPAuth();
                    break;
                case 9:
                    panelSubmitSetting();
                    break;
                case SnmpConstants.SNMP_ERR_WRONGVALUE /* 10 */:
                    panelConnectEth();
                    break;
                case 11:
                    panelDisconnEth();
                    break;
                case 12:
                    panelChangeSetting1();
                    break;
                case 13:
                    panelChangeSetting2();
                    break;
                case 14:
                    panelChangeSetting3();
                    break;
                case SnmpConstants.SNMP_ERR_UNDOFAILED /* 15 */:
                    panelComplete();
                    break;
                case 16:
                    panelConfigView();
                    break;
                case 17:
                    panelPleaseRetry();
                    break;
                case DevFindPage /* 100 */:
                    panelDevFind();
                    break;
                case NetFindPage /* 101 */:
                    panelNetFind();
                    break;
                case SubmitPage /* 102 */:
                    panelSubmit();
                    break;
                case NetAddPage /* 103 */:
                    panelNetAdd();
                    break;
                case InterruptPage /* 104 */:
                    panelInterrupt();
                    break;
                case NetAttentionPage /* 105 */:
                    panelNetSecAtt();
                    break;
                case ConfigErrorPage /* 106 */:
                    panelConfigError();
                    break;
                case InvLocalErrorPage /* 107 */:
                    panelInvalLocal();
                    break;
                case CommErrorPage /* 108 */:
                    panelCommError();
                    break;
                case InvAddrErrorPage /* 109 */:
                    panelInvAddr();
                    break;
                case 110:
                    panelKeyAscError();
                    break;
                case KeyHexErrorPage /* 111 */:
                    panelKeyHexError();
                    break;
                case RetypeErrorPage /* 112 */:
                    panelRetypeError();
                    break;
                case TKIPErrorPage /* 113 */:
                    panelTKIPError();
                    break;
                case LEAPIDErrorPage /* 114 */:
                    panelLEAPIDError();
                    break;
                case LEAPPWErrorPage /* 115 */:
                    panelLEAPPWError();
                    break;
                case RetypeErrorPassPage /* 116 */:
                    panelRetypeErrorPass();
                    break;
            }
        } catch (Exception e) {
            if (SetupWizard.debugLevel > 0) {
                System.err.println(e);
            }
        }
    }

    private void panelWelcome() {
        String verstr;
        String ver = this.parent.conf.get("RunningOS");
        if (ver.equalsIgnoreCase("WINDOWS")) {
            verstr = this.parent.message.getMessage("WS01000020");
        } else {
            verstr = ver.substring(0, 3).equalsIgnoreCase("MAC") ? this.parent.message.getMessage("WS01000030") : "Unknown OS";
        }
        MultiLineLabel jLabel1 = multiline(15, 10, l0w, 48, this.hugefont, this.parent.message.getMessage("WS02010010"));
        MultiLineLabel jLabel2 = multiline(30, 65, l1width, 40, this.middlefont, new StringBuilder().append(this.parent.message.getMessage("WS02010020")).append("\n").append(verstr).toString());
        MultiLineLabel jLabel3 = multiline(30, dlg2BtnPos0, l1width, dlgLabelPos, this.middlefont, this.parent.message.getMessage("WS02010030"));
        MultiLineLabel jLabel4 = multiline(30, 170, l1width, 32, this.middlefont, this.parent.message.getMessage("WS02010040"));
        MultiLineLabel jLabel5 = multiline(30, 202, l1width, 32, this.middlefont, this.parent.message.getMessage("WS02010050"));
        MultiLineLabel jLabel6 = multiline(30, 234, l1width, 32, this.middlefont, this.parent.message.getMessage("WS02010060"));
        MultiLineLabel jLabel7 = multiline(30, 266, l1width, 32, this.middlefont, this.parent.message.getMessage("WS02010070"));
        Font font = this.middlefont;
        StringBuilder stringBufferAppend = new StringBuilder().append("Program Version : ");
        SetupWiz setupWiz = this.parent;
        MultiLineLabel jLabel8 = multiline(30, dlg2BtnPos1, l1width, 32, font, stringBufferAppend.append(SetupWiz.PROGRAM_VERSION).append("  Resource Version : ").append(this.parent.message.getMessage("WS01000040")).toString());
        JButton jButton1 = button(b2xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010050"));
        JButton jButton2 = button(b1xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010040"));
        JButton jButton3 = button(b3xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010020"));
        JButton jButton4 = button(b0xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        JButton jButton5 = button(b0xpos, 310, b0width, 30, this.middlefont, "Dialog");
        JLabel bmp = bitmap(370, 0, ImgWidth, 59, this.icon);
        JLabel lbmp = bitmap(0, 0, 370, 59, this.white);
        JLabel bdr = bitmap(15, 110, BoarderWidth, 2, this.boarder);
        jButton1.setActionCommand("NEXT");
        jButton2.setActionCommand("BACK");
        jButton3.setActionCommand("CANCEL");
        jButton4.setActionCommand("HELP");
        jButton5.setActionCommand("ERRDLG");
        jButton1.addActionListener(this.parent.sinario);
        jButton2.addActionListener(this.parent.sinario);
        jButton3.addActionListener(this.parent.sinario);
        jButton4.addActionListener(this.parent.sinario);
        jButton5.addActionListener(this.parent.sinario);
        add(jLabel1);
        add(jLabel2);
        add(jLabel3);
        add(jLabel4);
        add(jLabel5);
        add(jLabel6);
        add(jLabel7);
        add(jLabel8);
        if (SetupWizard.debugLevel > 1) {
            add(jButton2);
        }
        add(jButton1);
        add(jButton3);
        if (DemoMode.isSequenceSimulated()) {
            add(jButton5);
        }
        if (this.parent.conf.get("WS02010HelpFile").length() > 0) {
            add(jButton4);
        }
        add(bmp);
        add(lbmp);
        add(bdr);
    }

    private void panelDevlistAP() {
        String[] title = {this.parent.message.getMessage("WS03020040"), this.parent.message.getMessage("WS03020050"), this.parent.message.getMessage("WS03020060"), this.parent.message.getMessage("WS03020070"), this.parent.message.getMessage("WS03020080")};
        this.devListModel = new DeviceListModel(title);
        this.p03jLabel1 = multiline(15, 10, l0w, 48, this.hugefont, this.parent.message.getMessage("WS03020010"));
        this.p03jLabel3 = multiline(15, 65, l0width, 37, this.middlefont, new StringBuilder().append(this.parent.message.getMessage("WS03020020")).append("\n").append(this.parent.message.getMessage("WS03020030")).toString());
        this.p03jTable1 = table(30, NetAttentionPage, tblwidth, LEAPPWErrorPage, this.smallfont, this.devListModel);
        JButton jButton4 = button(b0xpos, 220, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010070"));
        JLabel notIcon = bitmap(b0xpos, 257, 26, 26, this.notice);
        JLabel jLabel4 = label(75, 260, l1width, 20, this.middlefont, 2, this.parent.message.getMessage("WS03020090"));
        MultiLineLabel jLabel2 = multiline(DevFindPage, 280, 480, dlgLabelPos, this.middlefont, this.parent.message.getMessage("WS03020100"));
        this.p03jButton1 = button(b2xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010050"));
        JButton jButton2 = button(b1xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010040"));
        JButton jButton3 = button(b3xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010020"));
        JButton jButton5 = button(b0xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        JLabel bmp = bitmap(370, 0, ImgWidth, 59, this.icon);
        JLabel lbmp = bitmap(0, 0, 370, 59, this.white);
        JScrollPane scroll = new JScrollPane(this.p03jTable1);
        scroll.setLocation(30, NetAttentionPage);
        scroll.setSize(tblwidth, LEAPPWErrorPage);
        scroll.setOpaque(false);
        JTableHeader header = this.p03jTable1.getTableHeader();
        header.setFont(this.smallfont);
        this.p03jTable1.setColumnSelectionAllowed(false);
        this.p03jTable1.setSelectionMode(0);
        this.p03jButton1.setActionCommand("NEXT");
        jButton2.setActionCommand("BACK");
        jButton3.setActionCommand("CANCEL");
        jButton4.setActionCommand("REFRESH");
        jButton5.setActionCommand("HELP");
        this.p03jButton1.addActionListener(this.parent.sinario);
        jButton2.addActionListener(this.parent.sinario);
        jButton3.addActionListener(this.parent.sinario);
        jButton4.addActionListener(this.parent.sinario);
        jButton5.addActionListener(this.parent.sinario);
        add(this.p03jLabel1);
        add(jLabel2);
        add(this.p03jLabel3);
        add(jButton2);
        add(notIcon);
        add(jLabel4);
        add(this.p03jButton1);
        add(jButton3);
        add(jButton4);
        if (this.parent.conf.get("WS03020HelpFile").length() > 0) {
            add(jButton5);
        }
        add(bmp);
        add(lbmp);
        add(scroll);
    }

    private void panelIpAddress() {
        ButtonGroup bg = new ButtonGroup();
        MultiLineLabel jLabel1 = multiline(15, 10, l0w, 48, this.hugefont, this.parent.message.getMessage("WS04000010"));
        MultiLineLabel jLabel2 = multiline(15, 65, l0width, 37, this.largefont, this.parent.message.getMessage("WS04000020"));
        this.p05jRadioButton1 = radio(l3pos, dlg2BtnPos0, 475, 30, this.middlefont, this.parent.message.getMessage("WS04000030"));
        this.p05jRadioButton2 = radio(l3pos, 156, 475, 30, this.middlefont, this.parent.message.getMessage("WS04000050"));
        JLabel jLabel3 = label(110, 192, 150, 20, this.middlefont, 2, this.parent.message.getMessage("WS04000060"));
        this.IPText1 = iptext(265, 192, 180, 20, this.middlefont);
        JLabel jLabel4 = label(110, 222, 150, 20, this.middlefont, 2, this.parent.message.getMessage("WS04000070"));
        this.IPText2 = iptext(265, 222, 180, 20, this.middlefont);
        JLabel jLabel5 = label(110, 252, 150, 20, this.middlefont, 2, this.parent.message.getMessage("WS04000080"));
        this.IPText3 = iptext(265, 252, 180, 20, this.middlefont);
        this.p05jButton1 = button(b2xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010050"));
        JButton jButton2 = button(b1xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010040"));
        JButton jButton3 = button(b3xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010020"));
        JButton jButton5 = button(b0xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        JLabel bmp = bitmap(370, 0, ImgWidth, 59, this.icon);
        JLabel lbmp = bitmap(0, 0, 370, 59, this.white);
        JLabel bdr = bitmap(15, 110, BoarderWidth, 2, this.boarder);
        Document[] documentArr = new IPTextListener[4];
        for (int i = 0; i < 4; i++) {
            documentArr[i] = new IPTextListener(i);
        }
        this.IPText1.setDocument(documentArr);
        Document[] documentArr2 = new IPTextListener[4];
        for (int i2 = 0; i2 < 4; i2++) {
            documentArr2[i2] = new IPTextListener(i2 + 4);
        }
        this.IPText2.setDocument(documentArr2);
        this.p05jRadioButton1.setSelected(true);
        this.IPText1.setEnabled(false);
        this.IPText2.setEnabled(false);
        this.IPText3.setEnabled(false);
        this.p05jButton1.setActionCommand("NEXT");
        jButton2.setActionCommand("BACK");
        jButton3.setActionCommand("CANCEL");
        jButton5.setActionCommand("HELP");
        this.p05jRadioButton1.setActionCommand("DHCP");
        this.p05jRadioButton2.setActionCommand("STATIC");
        this.p05jButton1.addActionListener(this.parent.sinario);
        jButton2.addActionListener(this.parent.sinario);
        jButton3.addActionListener(this.parent.sinario);
        jButton5.addActionListener(this.parent.sinario);
        this.p05jRadioButton1.addActionListener(this.parent.sinario);
        this.p05jRadioButton2.addActionListener(this.parent.sinario);
        bg.add(this.p05jRadioButton1);
        bg.add(this.p05jRadioButton2);
        add(jButton2);
        add(this.p05jButton1);
        add(jButton3);
        if (this.parent.conf.get("WS04000HelpFile").length() > 0) {
            add(jButton5);
        }
        add(jLabel1);
        add(jLabel2);
        add(this.p05jRadioButton1);
        add(this.p05jRadioButton2);
        add(jLabel3);
        add(jLabel4);
        add(jLabel5);
        add(this.IPText1);
        add(this.IPText2);
        add(this.IPText3);
        add(bmp);
        add(lbmp);
        add(bdr);
    }

    private void panelNetworkName() {
        // Simplified Add Network page - just network name, no ad-hoc/channel options
        MultiLineLabel jLabel1 = multiline(15, 10, l0w, 48, this.hugefont, this.parent.message.getMessage("WS05020010"));
        MultiLineLabel jTextPane1 = multiline(15, 65, l0width, 37, this.largefont, this.parent.message.getMessage("WS05020020"));
        JLabel jLabel3 = label(l3pos, 140, 210, 20, this.middlefont, 2, this.parent.message.getMessage("WS05020030"));
        this.p06jTextField1 = limittext(l4pos, 140, l4width, 20, 32, this.middlefont);
        // Keep checkbox/combo for backend compatibility but don't add to UI
        String[] channels = {""};
        this.p06jCheckBox1 = check(l3pos, l4width, 20, 20, this.middlefont, "");
        this.p06jComboBox1 = combo(l4pos, 240, l4width, 24, this.middlefont, channels);
        this.p06jButton1 = button(b2xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010050"));
        JButton jButton2 = button(b1xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010040"));
        JButton jButton3 = button(b3xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010020"));
        JLabel bmp = bitmap(370, 0, ImgWidth, 59, this.icon);
        JLabel lbmp = bitmap(0, 0, 370, 59, this.white);
        this.p06jButton1.setActionCommand("NEXT");
        jButton2.setActionCommand("BACK");
        jButton3.setActionCommand("CANCEL");
        this.p06jCheckBox1.setActionCommand("ADHOC");
        this.p06jButton1.addActionListener(this.parent.sinario);
        jButton2.addActionListener(this.parent.sinario);
        jButton3.addActionListener(this.parent.sinario);
        this.p06jCheckBox1.addActionListener(this.parent.sinario);
        this.p06jComboBox1.setEnabled(false);
        NetNameTextListener netNameTextListener = new NetNameTextListener(this.p06jButton1);
        netNameTextListener.setLength(32);
        this.p06jTextField1.setDocument(netNameTextListener);
        if (!DemoMode.isSequenceSimulated()) {
            this.p06jButton1.setEnabled(false);
        }
        // Simplified UI - just title, subtitle, network name field, and buttons
        add(jLabel1);
        add(jTextPane1);
        add(jLabel3);
        add(this.p06jTextField1);
        add(jButton2);
        add(this.p06jButton1);
        add(jButton3);
        add(bmp);
        add(lbmp);
    }

    private void panelNetworkList() {
        // Column layout: Signal | SSID | Security (simplified - no channel)
        String[] title = {this.parent.message.getMessage("WS05040070"), this.parent.message.getMessage("WS05040040"), "Security"};
        this.netListModel = new NetworkListModel(title);
        this.netListIndList = new ArrayList<>();
        MultiLineLabel jLabel1 = multiline(15, 10, l0w, 48, this.hugefont, this.parent.message.getMessage("WS05040010"));
        MultiLineLabel jTextPane1 = multiline(15, 65, l0width, 37, this.largefont, this.parent.message.getMessage("WS05040020"));
        this.p07jTable1 = table(30, NetAttentionPage, tblwidth, LEAPPWErrorPage, this.smallfont, this.netListModel);
        JButton jButton4 = button(b0xpos, 220, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010070"));
        // Removed legacy access point / ad-hoc icons - not relevant for modern WiFi
        JButton jButton5 = button(b0xpos, 260, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010080"));
        this.p07jButton1 = button(b2xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010050"));
        JButton jButton2 = button(b1xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010040"));
        JButton jButton3 = button(b3xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010020"));
        JButton jButton6 = button(b0xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        JLabel bmp = bitmap(370, 0, ImgWidth, 59, this.icon);
        JLabel lbmp = bitmap(0, 0, 370, 59, this.white);
        JScrollPane scroll = new JScrollPane(this.p07jTable1);
        scroll.setLocation(30, NetAttentionPage);
        scroll.setSize(tblwidth, LEAPPWErrorPage);
        scroll.setOpaque(false);
        JTableHeader header = this.p07jTable1.getTableHeader();
        header.setFont(this.smallfont);
        this.p07jTable1.setRowHeight(24);
        this.p07jTable1.setColumnSelectionAllowed(false);
        this.p07jTable1.setSelectionMode(0);
        // Column widths: Signal (70) | SSID (380) | Security (90)
        this.p07jTable1.getColumnModel().getColumn(0).setPreferredWidth(70);
        this.p07jTable1.getColumnModel().getColumn(1).setPreferredWidth(380);
        this.p07jTable1.getColumnModel().getColumn(2).setPreferredWidth(90);
        this.p07jButton1.setActionCommand("NEXT");
        jButton2.setActionCommand("BACK");
        jButton3.setActionCommand("CANCEL");
        jButton4.setActionCommand("REFRESH");
        jButton5.setActionCommand("ADD");
        jButton6.setActionCommand("HELP");
        this.p07jButton1.addActionListener(this.parent.sinario);
        jButton2.addActionListener(this.parent.sinario);
        jButton3.addActionListener(this.parent.sinario);
        jButton4.addActionListener(this.parent.sinario);
        jButton5.addActionListener(this.parent.sinario);
        jButton6.addActionListener(this.parent.sinario);
        add(jLabel1);
        add(jTextPane1);
        add(jButton2);
        add(this.p07jButton1);
        add(jButton3);
        add(jButton4);
        add(jButton5);
        if (this.parent.conf.get("WS05040HelpFile").length() > 0) {
            add(jButton6);
        }
        add(bmp);
        add(lbmp);
        add(scroll);
    }

    private void panelAssociation() {
        String[] mode = new String[0];
        String[] eap = new String[0];
        MultiLineLabel jLabel1 = multiline(15, 10, l0w, 48, this.hugefont, this.parent.message.getMessage("WS06000010"));
        MultiLineLabel jTextPane1 = multiline(15, 65, l0width, 37, this.largefont, this.parent.message.getMessage("WS06000020"));

        // SSID display (always visible)
        JLabel jLabel6 = label(l3pos, NetAddPage, 215, 20, this.middlefont, 2, this.parent.message.getMessage("WS06000070"));
        this.p08jLabel7 = label(l4pos, NetAddPage, l4width, 20, this.middlefont, 2, "");

        // Auth/Encryption (hidden by default - shown when Advanced clicked)
        this.p08AuthLabel = label(l3pos, 160, 215, 20, this.middlefont, 2, this.parent.message.getMessage("WS06000030"));
        this.p08jComboBox1 = combo(l4pos, 157, l4width, 30, this.middlefont, mode);
        this.p08EncLabel = label(l3pos, 192, 215, 20, this.middlefont, 2, this.parent.message.getMessage("WS06000040"));
        this.p08jComboBox2 = combo(l4pos, 189, l4width, 30, this.middlefont, eap);

        // Password fields - positioned for simplified view (moved up)
        this.p08PassLabel = label(l3pos, 160, 215, 20, this.middlefont, 2, this.parent.message.getMessage("WS06000050"));
        this.p08jTextField1 = limitpass(l4pos, 157, l4width, 24, 63, this.middlefont);
        this.p08ConfirmLabel = label(l3pos, 192, 215, 20, this.middlefont, 2, this.parent.message.getMessage("WS06000060"));
        this.p08jTextField2 = limitpass(l4pos, 189, l4width, 24, 63, this.middlefont);

        // Removed Advanced button - auto-detection handles everything for modern WiFi
        this.p08jButton1 = button(b2xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010050"));
        JButton jButton2 = button(b1xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010040"));
        JButton jButton3 = button(b3xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010020"));
        JButton jButton4 = button(b0xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        JLabel bmp = bitmap(370, 0, ImgWidth, 59, this.icon);
        JLabel lbmp = bitmap(0, 0, 370, 59, this.white);
        JLabel bdr = bitmap(15, 135, BoarderWidth, 2, this.boarder);
        this.parent.curWLanMode = 0;
        this.p08jButton1.setActionCommand("NEXT");
        jButton2.setActionCommand("BACK");
        jButton3.setActionCommand("CANCEL");
        jButton4.setActionCommand("HELP");
        // Auth/Enc combos still exist for backend logic but are hidden from UI
        this.p08jComboBox1.setActionCommand("AUTH");
        this.p08jComboBox2.setActionCommand("SUB");
        this.p08jButton1.addActionListener(this.parent.sinario);
        jButton2.addActionListener(this.parent.sinario);
        jButton3.addActionListener(this.parent.sinario);
        jButton4.addActionListener(this.parent.sinario);
        this.p08jComboBox1.addActionListener(this.parent.sinario);
        this.p08jComboBox2.addActionListener(this.parent.sinario);
        this.p08jTextField1.setEnabled(false);
        this.p08jTextField2.setEnabled(false);
        this.p08listener1 = new KeyTextListener(this.parent, this.p08jTextField1, this.p08jTextField2, this.p08jButton1);
        this.p08listener1.setLength(63);
        this.p08jTextField1.setDocument(this.p08listener1);
        this.p08listener2 = new KeyTextListener(this.parent, this.p08jTextField1, this.p08jTextField2, this.p08jButton1);
        this.p08listener2.setLength(63);
        this.p08jTextField2.setDocument(this.p08listener2);

        // Add all components
        add(jLabel1);
        add(jTextPane1);
        add(jLabel6);
        add(this.p08jLabel7);
        add(jButton2);
        add(this.p08jButton1);
        add(jButton3);
        if (this.parent.conf.get("WS06000HelpFile").length() > 0) {
            add(jButton4);
        }
        // Only add password fields - auth/enc handled automatically behind the scenes
        add(this.p08PassLabel);
        add(this.p08jTextField1);
        add(this.p08ConfirmLabel);
        add(this.p08jTextField2);
        add(bmp);
        add(lbmp);
        add(bdr);
    }

    /**
     * Toggle between simplified and advanced views on Association page.
     * Simplified: Just password fields
     * Advanced: Auth method, encryption type, then password fields
     */
    public void toggleAdvancedAssociation() {
        this.p08AdvancedVisible = !this.p08AdvancedVisible;
        updateAssociationLayout();
    }

    private void updateAssociationLayout() {
        if (this.p08AdvancedVisible) {
            // Advanced view - show auth/enc, push password fields down
            this.p08AdvancedBtn.setText("Hide Advanced");
            this.p08AuthLabel.setVisible(true);
            this.p08jComboBox1.setVisible(true);
            this.p08EncLabel.setVisible(true);
            this.p08jComboBox2.setVisible(true);
            // Move password fields down
            this.p08PassLabel.setLocation(l3pos, 229);
            this.p08jTextField1.setLocation(l4pos, 227);
            this.p08ConfirmLabel.setLocation(l3pos, 264);
            this.p08jTextField2.setLocation(l4pos, 262);
            this.p08AdvancedBtn.setLocation(b0xpos, 300);
        } else {
            // Simplified view - hide auth/enc, password fields at top
            this.p08AdvancedBtn.setText("Show Advanced");
            this.p08AuthLabel.setVisible(false);
            this.p08jComboBox1.setVisible(false);
            this.p08EncLabel.setVisible(false);
            this.p08jComboBox2.setVisible(false);
            // Password fields at original auth/enc position
            this.p08PassLabel.setLocation(l3pos, 160);
            this.p08jTextField1.setLocation(l4pos, 157);
            this.p08ConfirmLabel.setLocation(l3pos, 192);
            this.p08jTextField2.setLocation(l4pos, 189);
            this.p08AdvancedBtn.setLocation(b0xpos, 230);
        }
        repaint();
    }

    /**
     * Show or hide the open network security warning on the confirmation page.
     */
    public void showOpenNetworkWarning(boolean show) {
        if (this.p09SecurityIcon != null) {
            this.p09SecurityIcon.setVisible(show);
        }
        if (this.p09SecurityWarning != null) {
            this.p09SecurityWarning.setVisible(show);
        }
    }

    private void panelAdhocAssociation() {
        String[] mode = new String[0];
        String[] eap = new String[0];
        String[] channels = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15"};
        MultiLineLabel jLabel1 = multiline(15, 10, l0w, 48, this.hugefont, this.parent.message.getMessage("WS16000010"));
        MultiLineLabel jTextPane1 = multiline(15, 65, l0width, 37, this.largefont, this.parent.message.getMessage("WS16000020"));
        JLabel jLabel6 = label(l3pos, NetAddPage, 215, 20, this.middlefont, 2, this.parent.message.getMessage("WS16000030"));
        this.p16jTextField3 = limittext(l4pos, NetFindPage, l4width, 24, 32, this.middlefont);
        JLabel jLabel7 = label(l3pos, 156, 215, 20, this.middlefont, 2, this.parent.message.getMessage("WS16000110"));
        this.p16jComboBox3 = combo(l4pos, 153, l4width, 24, this.middlefont, channels);
        JLabel jLabel3 = label(l3pos, 192, 215, 20, this.middlefont, 2, this.parent.message.getMessage("WS16000040"));
        this.p16jComboBox1 = combo(l4pos, 189, l4width, 30, this.middlefont, mode);
        JLabel jLabel2 = label(l3pos, 228, 215, 20, this.middlefont, 2, this.parent.message.getMessage("WS16000060"));
        this.p16jComboBox2 = combo(l4pos, 226, l4width, 30, this.middlefont, eap);
        JLabel jLabel5 = label(l3pos, 264, 215, 20, this.middlefont, 2, this.parent.message.getMessage("WS16000080"));
        this.p16jTextField1 = limitpass(l4pos, 262, l4width, 24, 26, this.middlefont);
        JLabel jLabel4 = label(l3pos, 300, 215, 20, this.middlefont, 2, this.parent.message.getMessage("WS16000100"));
        this.p16jTextField2 = limitpass(l4pos, 298, l4width, 24, 26, this.middlefont);
        this.p16jButton1 = button(b2xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010050"));
        JButton jButton2 = button(b1xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010040"));
        JButton jButton3 = button(b3xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010020"));
        JButton jButton4 = button(b0xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        JLabel bmp = bitmap(370, 0, ImgWidth, 59, this.icon);
        JLabel lbmp = bitmap(0, 0, 370, 59, this.white);
        JLabel bdr = bitmap(15, 135, BoarderWidth, 2, this.boarder);
        this.parent.curWLanMode = 0;
        this.p16jButton1.setActionCommand("NEXT");
        jButton2.setActionCommand("BACK");
        jButton3.setActionCommand("CANCEL");
        jButton4.setActionCommand("HELP");
        this.p16jComboBox1.setActionCommand("AUTH");
        this.p16jComboBox2.setActionCommand("SUB");
        this.p16jButton1.addActionListener(this.parent.sinario);
        jButton2.addActionListener(this.parent.sinario);
        jButton3.addActionListener(this.parent.sinario);
        jButton4.addActionListener(this.parent.sinario);
        this.p16jComboBox1.addActionListener(this.parent.sinario);
        this.p16jComboBox2.addActionListener(this.parent.sinario);
        this.p16jTextField1.setEnabled(false);
        this.p16jTextField2.setEnabled(false);
        this.p16listener1 = new KeyTextListener(this.parent, this.p16jTextField1, this.p16jTextField2, this.p16jButton1);
        this.p16listener1.setLength(26);
        this.p16jTextField1.setDocument(this.p16listener1);
        this.p16listener2 = new KeyTextListener(this.parent, this.p16jTextField1, this.p16jTextField2, this.p16jButton1);
        this.p16listener2.setLength(26);
        this.p16jTextField2.setDocument(this.p16listener2);
        NetNameTextListener netNameTextListener = new NetNameTextListener(this.p16jButton1);
        netNameTextListener.setLength(32);
        this.p16jTextField3.setDocument(netNameTextListener);
        if (!DemoMode.isSequenceSimulated()) {
            this.p16jButton1.setEnabled(false);
        }
        add(jLabel1);
        add(jButton2);
        add(this.p16jButton1);
        add(jButton3);
        if (this.parent.conf.get("WS16000HelpFile").length() > 0) {
            add(jButton4);
        }
        add(jTextPane1);
        add(jLabel7);
        add(this.p16jComboBox3);
        add(jLabel3);
        add(this.p16jTextField1);
        add(jLabel5);
        add(this.p16jComboBox1);
        add(this.p16jComboBox2);
        add(jLabel2);
        add(jLabel4);
        add(jLabel6);
        add(this.p16jTextField2);
        add(this.p16jTextField3);
        add(bmp);
        add(lbmp);
        add(bdr);
    }

    private void panelAssociationWEP() {
        String[] mode = new String[0];
        String[] eap = new String[0];
        ButtonGroup bg = new ButtonGroup();
        MultiLineLabel jLabel1 = multiline(15, 10, l0w, 48, this.hugefont, this.parent.message.getMessage("WS20000010"));
        MultiLineLabel jTextPane1 = multiline(15, 65, l0width, 37, this.largefont, this.parent.message.getMessage("WS20000020"));
        JLabel jLabel4 = label(l3pos, NetAddPage, 215, 20, this.middlefont, 2, this.parent.message.getMessage("WS20000030"));
        this.p20jLabel1 = label(l4pos, NetAddPage, l4width, 20, this.middlefont, 2, "");
        JLabel jLabel3 = label(l3pos, 145, 215, 20, this.middlefont, 2, this.parent.message.getMessage("WS20000040"));
        this.p20jComboBox1 = combo(l4pos, 140, l4width, 30, this.middlefont, mode);
        JLabel jLabel2 = label(l3pos, 172, 215, 20, this.middlefont, 2, this.parent.message.getMessage("WS20000050"));
        this.p20jComboBox2 = combo(l4pos, 167, l4width, 30, this.middlefont, eap);
        this.p20jRadioButton1 = radio(l3pos, 197, b1xpos, 30, this.middlefont, this.parent.message.getMessage("WS20000060"));
        this.p20jTextField1 = limitpass(l4pos, 198, l4width, 24, 26, this.middlefont);
        this.p20jRadioButton2 = radio(l3pos, 224, b1xpos, 30, this.middlefont, this.parent.message.getMessage("WS20000070"));
        this.p20jTextField2 = limitpass(l4pos, 225, l4width, 24, 26, this.middlefont);
        this.p20jRadioButton3 = radio(l3pos, 251, b1xpos, 30, this.middlefont, this.parent.message.getMessage("WS20000080"));
        this.p20jTextField3 = limitpass(l4pos, 252, l4width, 24, 26, this.middlefont);
        this.p20jRadioButton4 = radio(l3pos, 278, b1xpos, 30, this.middlefont, this.parent.message.getMessage("WS20000090"));
        this.p20jTextField4 = limitpass(l4pos, 279, l4width, 24, 26, this.middlefont);
        this.p20jLabel5 = label(l3pos, 307, 215, 20, this.middlefont, 2, this.parent.message.getMessage("WS20000100"));
        this.p20jTextField5 = limitpass(l4pos, 306, l4width, 24, 26, this.middlefont);
        this.p20jButton1 = button(b2xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010050"));
        JButton jButton2 = button(b1xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010040"));
        JButton jButton3 = button(b3xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010020"));
        JButton jButton4 = button(b0xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        JLabel bmp = bitmap(370, 0, ImgWidth, 59, this.icon);
        JLabel lbmp = bitmap(0, 0, 370, 59, this.white);
        JLabel bdr = bitmap(15, 135, BoarderWidth, 2, this.boarder);
        this.parent.curWLanMode = 0;
        this.p20jButton1.setActionCommand("NEXT");
        jButton2.setActionCommand("BACK");
        jButton3.setActionCommand("CANCEL");
        jButton4.setActionCommand("HELP");
        this.p20jComboBox1.setActionCommand("AUTH");
        this.p20jComboBox2.setActionCommand("SUB");
        this.p20jRadioButton1.setActionCommand("SELECT");
        this.p20jRadioButton2.setActionCommand("SELECT");
        this.p20jRadioButton3.setActionCommand("SELECT");
        this.p20jRadioButton4.setActionCommand("SELECT");
        this.p20jButton1.addActionListener(this.parent.sinario);
        jButton2.addActionListener(this.parent.sinario);
        jButton3.addActionListener(this.parent.sinario);
        jButton4.addActionListener(this.parent.sinario);
        this.p20jComboBox1.addActionListener(this.parent.sinario);
        this.p20jComboBox2.addActionListener(this.parent.sinario);
        this.p20jRadioButton1.addActionListener(this.parent.sinario);
        this.p20jRadioButton2.addActionListener(this.parent.sinario);
        this.p20jRadioButton3.addActionListener(this.parent.sinario);
        this.p20jRadioButton4.addActionListener(this.parent.sinario);
        this.p20jTextField1.setEnabled(false);
        this.p20jTextField2.setEnabled(false);
        this.p20jTextField3.setEnabled(false);
        this.p20jTextField4.setEnabled(false);
        this.p20jTextField5.setEnabled(false);
        this.p20jRadioButton1.setEnabled(false);
        this.p20jRadioButton2.setEnabled(false);
        this.p20jRadioButton3.setEnabled(false);
        this.p20jRadioButton4.setEnabled(false);
        this.p20listener1 = new KeyTextListener(this.parent, this.p20jTextField1, this.p20jTextField2, this.p20jTextField3, this.p20jTextField4, this.p20jRadioButton1, this.p20jRadioButton2, this.p20jRadioButton3, this.p20jRadioButton4, this.p20jButton1);
        this.p20listener1.setLength(26);
        this.p20jTextField1.setDocument(this.p20listener1);
        this.p20listener2 = new KeyTextListener(this.parent, this.p20jTextField1, this.p20jTextField2, this.p20jTextField3, this.p20jTextField4, this.p20jRadioButton1, this.p20jRadioButton2, this.p20jRadioButton3, this.p20jRadioButton4, this.p20jButton1);
        this.p20listener2.setLength(26);
        this.p20jTextField2.setDocument(this.p20listener2);
        this.p20listener3 = new KeyTextListener(this.parent, this.p20jTextField1, this.p20jTextField2, this.p20jTextField3, this.p20jTextField4, this.p20jRadioButton1, this.p20jRadioButton2, this.p20jRadioButton3, this.p20jRadioButton4, this.p20jButton1);
        this.p20listener3.setLength(26);
        this.p20jTextField3.setDocument(this.p20listener3);
        this.p20listener4 = new KeyTextListener(this.parent, this.p20jTextField1, this.p20jTextField2, this.p20jTextField3, this.p20jTextField4, this.p20jRadioButton1, this.p20jRadioButton2, this.p20jRadioButton3, this.p20jRadioButton4, this.p20jButton1);
        this.p20listener4.setLength(26);
        this.p20jTextField4.setDocument(this.p20listener4);
        this.p20listener5 = new KeyTextListener(this.parent, this.p20jTextField5, null, this.p20jButton1);
        this.p20listener5.setLength(64);
        this.p20jTextField5.setDocument(this.p20listener5);
        bg.add(this.p20jRadioButton1);
        bg.add(this.p20jRadioButton2);
        bg.add(this.p20jRadioButton3);
        bg.add(this.p20jRadioButton4);
        this.p20jRadioButton1.setSelected(true);
        add(jLabel1);
        add(jButton2);
        add(jLabel4);
        add(this.p20jLabel1);
        add(this.p20jButton1);
        add(jButton4);
        add(this.p20jLabel1);
        add(jButton3);
        if (this.parent.conf.get("WS20000HelpFile").length() > 0) {
            add(jButton4);
        }
        add(jTextPane1);
        add(jLabel3);
        add(this.p20jComboBox1);
        add(this.p20jComboBox2);
        add(jLabel2);
        add(this.p20jRadioButton1);
        add(this.p20jTextField1);
        add(this.p20jRadioButton2);
        add(this.p20jTextField2);
        add(this.p20jRadioButton3);
        add(this.p20jTextField3);
        add(this.p20jRadioButton4);
        add(this.p20jTextField4);
        add(this.p20jLabel5);
        add(this.p20jTextField5);
        add(bmp);
        add(lbmp);
        add(bdr);
    }

    private void panelEAPAuth() {
        String[] strArr = new String[0];
        MultiLineLabel jLabel1 = multiline(15, 10, l0w, 48, this.hugefont, this.parent.message.getMessage("WS21000010"));
        MultiLineLabel jTextPane1 = multiline(15, 65, l0width, 37, this.largefont, this.parent.message.getMessage("WS21000020"));
        JLabel jLabel6 = label(l3pos, NetAddPage, 220, 20, this.middlefont, 2, this.parent.message.getMessage("WS21000030"));
        this.p21jLabel1 = label(l4pos, NetAddPage, l4width, 20, this.middlefont, 2, "");
        JLabel jLabel3 = label(l3pos, 156, 220, 20, this.middlefont, 2, this.parent.message.getMessage("WS21000040"));
        JLabel jLabel2 = label(l3pos, 192, 220, 20, this.middlefont, 2, this.parent.message.getMessage("WS21000050"));
        this.p21jTextField1 = limittext(305, l3width, l4width, 24, 32, this.middlefont);
        JLabel jLabel5 = label(l3pos, 228, 220, 20, this.middlefont, 2, this.parent.message.getMessage("WS21000060"));
        this.p21jTextField2 = limitpass(305, 226, l4width, 24, 26, this.middlefont);
        JLabel jLabel4 = label(l3pos, 264, 220, 20, this.middlefont, 2, this.parent.message.getMessage("WS21000070"));
        this.p21jTextField3 = limitpass(305, 262, l4width, 24, 26, this.middlefont);
        this.p21jButton1 = button(b2xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010050"));
        JButton jButton2 = button(b1xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010040"));
        JButton jButton3 = button(b3xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010020"));
        JButton jButton4 = button(b0xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        JLabel bmp = bitmap(370, 0, ImgWidth, 59, this.icon);
        JLabel lbmp = bitmap(0, 0, 370, 59, this.white);
        JLabel bdr = bitmap(15, 135, BoarderWidth, 2, this.boarder);
        this.parent.curWLanMode = 0;
        this.p21jButton1.setActionCommand("NEXT");
        jButton2.setActionCommand("BACK");
        jButton3.setActionCommand("CANCEL");
        jButton4.setActionCommand("HELP");
        this.p21jButton1.addActionListener(this.parent.sinario);
        jButton2.addActionListener(this.parent.sinario);
        jButton3.addActionListener(this.parent.sinario);
        jButton4.addActionListener(this.parent.sinario);
        if (DemoMode.isConnectionSimulated()) {
            this.p21jButton1.setEnabled(true);
        } else {
            this.p21jButton1.setEnabled(false);
        }
        this.p21listener1 = new KeyTextListener(this.parent, this.p21jTextField1, this.p21jTextField2, this.p21jTextField3, this.p21jButton1);
        this.p21listener1.setLength(64);
        this.p21jTextField1.setDocument(this.p21listener1);
        this.p21listener2 = new KeyTextListener(this.parent, this.p21jTextField1, this.p21jTextField2, this.p21jTextField3, this.p21jButton1);
        this.p21listener2.setLength(32);
        this.p21jTextField2.setDocument(this.p21listener2);
        this.p21listener3 = new KeyTextListener(this.parent, this.p21jTextField1, this.p21jTextField2, this.p21jTextField3, this.p21jButton1);
        this.p21listener3.setLength(32);
        this.p21jTextField3.setDocument(this.p21listener3);
        add(jLabel1);
        add(jButton2);
        add(this.p21jButton1);
        add(jButton3);
        if (this.parent.conf.get("WS21000HelpFile").length() > 0) {
            add(jButton4);
        }
        add(jTextPane1);
        add(jLabel3);
        add(jLabel2);
        add(this.p21jTextField1);
        add(jLabel5);
        add(this.p21jTextField2);
        add(jLabel4);
        add(this.p21jTextField3);
        add(jLabel6);
        add(this.p21jLabel1);
        add(bmp);
        add(lbmp);
        add(bdr);
    }

    private void panelSubmitSetting() {
        // Header
        MultiLineLabel jLabel1 = multiline(15, 10, l0w, 48, this.hugefont, "Ready to Connect");
        MultiLineLabel jLabel2 = multiline(15, 60, l0width, 30, this.largefont,
            "Review your settings and click Next to connect.");

        // Border line (visual separator)
        JLabel bdr = bitmap(15, 100, BoarderWidth, 2, this.boarder);

        // Settings rows - tight spacing below border
        JLabel jLabel3 = label(45, 115, 80, 20, this.middlefont, 2, "Printer:");
        this.p09jLabel1 = label(130, 115, 420, 20, this.middlefont, 2, "");

        this.p09TjLabel6 = label(45, 140, 80, 20, this.middlefont, 2, "Network:");
        this.p09jLabel4 = label(130, 140, 320, 20, this.middlefont, 2, "");

        this.p09TjLabel7 = label(45, 165, 80, 20, this.middlefont, 2, "Security:");
        this.p09jLabel5 = label(130, 165, 320, 20, this.middlefont, 2, "");

        // Security warning for open networks (hidden by default, shown by setupSettingPage)
        this.p09SecurityIcon = bitmap(45, 195, 20, 20, this.notice);
        this.p09SecurityWarning = label(70, 195, 480, 20, this.smallfont, 2,
            "Warning: Open networks are not encrypted. Your data may be visible to others.");
        this.p09SecurityIcon.setVisible(false);
        this.p09SecurityWarning.setVisible(false);

        // Bottom instruction
        MultiLineLabel jTextPane2 = multiline(15, 235, l0width, 60, this.middlefont,
            "Your printer will restart and connect to WiFi. A configuration page will print - " +
            "look for \"Link OK\" to confirm success.");

        // Hidden fields (kept for compatibility)
        JLabel jLabel4 = label(0, 0, 0, 0, this.middlefont, 2, "");
        this.p09TjLabel4b = label(0, 0, 0, 0, this.middlefont, 2, "");
        this.p09TjLabel4c = label(0, 0, 0, 0, this.middlefont, 2, "");
        this.p09TjLabel5 = label(0, 0, 0, 0, this.middlefont, 2, "");
        this.p09TjLabel8 = label(0, 0, 0, 0, this.middlefont, 2, "");
        this.p09jLabel2 = label(0, 0, 0, 0, this.middlefont, 2, "");
        this.p09jLabel2b = label(0, 0, 0, 0, this.middlefont, 2, "");
        this.p09jLabel2c = label(0, 0, 0, 0, this.middlefont, 2, "");
        this.p09jLabel3 = label(0, 0, 0, 0, this.middlefont, 2, "");
        this.p09jLabel6 = label(0, 0, 0, 0, this.middlefont, 2, "");
        // p09SecurityIcon and p09SecurityWarning are defined above with proper positions
        this.p09jCheckBox1 = check(0, 0, 0, 0, this.middlefont, "");
        this.p09jCheckBox1.setSelected(true);

        // Buttons and header images
        JButton jButton1 = button(b2xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010050"));
        JButton jButton2 = button(b1xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010040"));
        JButton jButton3 = button(b3xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010020"));
        JButton jButton5 = button(b0xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        JButton jButton6 = button(0, 0, 0, 0, this.middlefont, "");
        JLabel bmp = bitmap(370, 0, ImgWidth, 59, this.icon);
        JLabel lbmp = bitmap(0, 0, 370, 59, this.white);

        jButton1.setActionCommand("NEXT");
        jButton2.setActionCommand("BACK");
        jButton3.setActionCommand("CANCEL");
        jButton5.setActionCommand("HELP");
        jButton6.setActionCommand("SETIP");
        jButton1.addActionListener(this.parent.sinario);
        jButton2.addActionListener(this.parent.sinario);
        jButton3.addActionListener(this.parent.sinario);
        jButton5.addActionListener(this.parent.sinario);
        jButton6.addActionListener(this.parent.sinario);

        // Add content first (like all other panels)
        add(jLabel1);
        add(jLabel2);
        add(jLabel3);
        add(this.p09jLabel1);
        add(this.p09TjLabel6);
        add(this.p09jLabel4);
        add(this.p09TjLabel7);
        add(this.p09jLabel5);
        add(jTextPane2);
        // Hidden fields
        add(jLabel4);
        add(this.p09TjLabel4b);
        add(this.p09TjLabel4c);
        add(this.p09TjLabel5);
        add(this.p09TjLabel8);
        add(this.p09jLabel2);
        add(this.p09jLabel2b);
        add(this.p09jLabel2c);
        add(this.p09jLabel3);
        add(this.p09jLabel6);
        add(this.p09SecurityIcon);
        add(this.p09SecurityWarning);
        add(this.p09jCheckBox1);
        // Buttons
        add(jButton1);
        add(jButton2);
        add(jButton3);
        if (this.parent.conf.get("WS07000HelpFile").length() > 0) {
            add(jButton5);
        }
        add(jButton6);
        // Background images last (standard pattern)
        add(bmp);
        add(lbmp);
        add(bdr);
    }

    private void panelConfigView() {
        MultiLineLabel jLabel1 = multiline(15, 10, l0w, 48, this.hugefont, this.parent.message.getMessage("WS40000010"));
        MultiLineLabel jLabel2 = multiline(15, 65, 350, 80, this.middlefont, this.parent.message.getMessage("WS40000020"));
        MultiLineLabel jLabel3 = multiline(15, 160, 350, 40, this.middlefont, this.parent.message.getMessage("WS40000030"));
        JLabel jImage1 = bitmap(350, 80, 200, 242, new ImageIcon(AppDir.path(ConfigViewImg)));
        this.p400jButton1 = button(b2xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010050"));
        JButton jButton2 = button(b1xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010040"));
        JButton jButton3 = button(b3xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010020"));
        JButton jButton4 = button(b0xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        JLabel bmp = bitmap(370, 0, ImgWidth, 59, this.icon);
        JLabel lbmp = bitmap(0, 0, 370, 59, this.white);
        ButtonGroup bg = new ButtonGroup();
        this.p05jRadioButton1 = radio(l3pos, 210, 320, 30, this.middlefont, this.parent.message.getMessage("WS40000040"));
        this.p05jRadioButton2 = radio(l3pos, 260, 320, 30, this.middlefont, this.parent.message.getMessage("WS40000050"));
        this.p400jButton1.setEnabled(false);
        this.p400jButton1.setActionCommand("NEXT");
        jButton2.setActionCommand("BACK");
        jButton3.setActionCommand("CANCEL");
        jButton4.setActionCommand("HELP");
        this.p05jRadioButton1.setActionCommand("LINKOK");
        this.p05jRadioButton2.setActionCommand("FAILTOASSOCIATE");
        this.p400jButton1.addActionListener(this.parent.sinario);
        jButton2.addActionListener(this.parent.sinario);
        jButton3.addActionListener(this.parent.sinario);
        jButton4.addActionListener(this.parent.sinario);
        this.p05jRadioButton1.addActionListener(this.parent.sinario);
        this.p05jRadioButton2.addActionListener(this.parent.sinario);
        bg.add(this.p05jRadioButton1);
        bg.add(this.p05jRadioButton2);
        add(jLabel1);
        add(jLabel2);
        add(jLabel3);
        add(jImage1);
        add(this.p400jButton1);
        add(this.p05jRadioButton1);
        add(this.p05jRadioButton2);
        if (this.parent.conf.get("WS40000HelpFile").length() > 0) {
            add(jButton4);
        }
        add(bmp);
        add(lbmp);
    }

    private void panelPleaseRetry() {
        // Improved failure page with helpful image and Start Over option
        MultiLineLabel jLabel1 = multiline(15, 10, l0w, 48, this.hugefont, "Connection Failed");
        MultiLineLabel jLabel2 = multiline(15, 55, 330, 60, this.middlefont,
            "Your printer could not connect to the WiFi network. This is usually due to an incorrect password.");
        MultiLineLabel jLabel3 = multiline(15, 115, 330, 40, this.middlefont,
            "Check the printed Network Configuration page for the exact error.");
        // Show the config page image so users know where to look
        JLabel jImage1 = bitmap(350, 55, 200, 200, new ImageIcon(AppDir.path(ConfigViewImg)));
        // Start Over button - primary action
        JButton jButton1 = button(b2xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010120"));
        // Exit button
        JButton jButton3 = button(b3xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010020"));
        JButton jButton4 = button(b0xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        JLabel bmp = bitmap(370, 0, ImgWidth, 59, this.icon);
        JLabel lbmp = bitmap(0, 0, 370, 59, this.white);
        jButton1.setActionCommand("STARTOVER");
        jButton3.setActionCommand("CANCEL");
        jButton4.setActionCommand("HELP");
        jButton1.addActionListener(this.parent.sinario);
        jButton3.addActionListener(this.parent.sinario);
        jButton4.addActionListener(this.parent.sinario);
        add(jLabel1);
        add(jLabel2);
        add(jLabel3);
        add(jImage1);
        add(jButton1);
        add(jButton3);
        if (this.parent.conf.get("WS41000HelpFile").length() > 0) {
            add(jButton4);
        }
        add(bmp);
        add(lbmp);
    }

    private void panelConnectEth() {
        MultiLineLabel jLabel1 = multiline(15, 10, l0w, 48, this.hugefont, this.parent.message.getMessage("WS25000030"));
        MultiLineLabel jLabel2 = multiline(15, 65, l1width, 37, this.middlefont, this.parent.message.getMessage("WS25000010"));
        JLabel jImage1 = bitmap(15, dlg2BtnPos0, l0width, 220, new ImageIcon(AppDir.path(ConnectImg)));
        JButton jButton1 = button(b2xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010050"));
        JButton jButton2 = button(b1xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010040"));
        JButton jButton3 = button(b3xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010020"));
        JButton jButton4 = button(b0xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        JLabel bmp = bitmap(370, 0, ImgWidth, 59, this.icon);
        JLabel lbmp = bitmap(0, 0, 370, 59, this.white);
        JLabel bdr = bitmap(15, 110, BoarderWidth, 2, this.boarder);
        jButton1.setActionCommand("NEXT");
        jButton2.setActionCommand("BACK");
        jButton3.setActionCommand("CANCEL");
        jButton4.setActionCommand("HELP");
        jButton1.addActionListener(this.parent.sinario);
        jButton2.addActionListener(this.parent.sinario);
        jButton3.addActionListener(this.parent.sinario);
        jButton4.addActionListener(this.parent.sinario);
        add(jLabel1);
        add(jLabel2);
        add(jImage1);
        add(jButton1);
        add(jButton2);
        add(jButton3);
        if (this.parent.conf.get("WS25000HelpFile").length() > 0) {
            add(jButton4);
        }
        add(bmp);
        add(lbmp);
        add(bdr);
    }

    private void panelDisconnEth() {
        MultiLineLabel jLabel1 = multiline(15, 10, l0w, 48, this.hugefont, this.parent.message.getMessage("WS26000020"));
        Component componentMultiline = multiline(15, 65, l0width, DevFindPage, this.middlefont, new StringBuilder().append(this.parent.message.getMessage("WS26000040")).append("\n").append(this.parent.message.getMessage("WS26000030")).toString());
        JLabel jImage1 = bitmap(15, dlg2BtnPos0, l0width, 220, new ImageIcon(AppDir.path(DisconImg)));
        JButton jButton1 = button(b2xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010110"));
        JButton jButton2 = button(b1xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010040"));
        JButton jButton3 = button(b3xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010020"));
        JButton jButton4 = button(b0xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        JLabel bmp = bitmap(370, 0, ImgWidth, 59, this.icon);
        JLabel lbmp = bitmap(0, 0, 370, 59, this.white);
        JLabel bdr = bitmap(15, 138, BoarderWidth, 2, this.boarder);
        if (this.parent.conf.isSetupOnly() || this.parent.conf.isNextMode()) {
            jButton1.setText(this.parent.message.getMessage("WS99010050"));
            componentMultiline = multiline(15, 65, l0width, DevFindPage, this.middlefont, new StringBuilder().append(this.parent.message.getMessage("WS26000010")).append("\n").append(this.parent.message.getMessage("WS26000030")).toString());
        }
        jButton1.setActionCommand("NEXT");
        jButton2.setActionCommand("BACK");
        jButton3.setActionCommand("CANCEL");
        jButton4.setActionCommand("HELP");
        jButton1.addActionListener(this.parent.sinario);
        jButton2.addActionListener(this.parent.sinario);
        jButton3.addActionListener(this.parent.sinario);
        jButton4.addActionListener(this.parent.sinario);
        add(jLabel1);
        add(componentMultiline);
        add(jImage1);
        add(jButton1);
        if (this.parent.conf.get("WS26000HelpFile").length() > 0) {
            add(jButton4);
        }
        add(bmp);
        add(lbmp);
        add(bdr);
    }

    private void panelComplete() {
        MultiLineLabel jLabel1 = multiline(15, 10, l0w, 48, this.hugefont, this.parent.message.getMessage("WS09000010"));
        MultiLineLabel jTextPane2 = multiline(30, 90, 475, dlgTitleLen, this.largefont, this.parent.message.getMessage("WS09000020"));
        MultiLineLabel jLabel3 = multiline(l3pos, 135, l1width, 35, this.middlefont, this.parent.message.getMessage("WS09000030"));
        JLabel jLabel4 = label(65, 160, l2width, 20, this.middlefont, 2, this.parent.message.getMessage("WS09000040"));
        JLabel jLabel5 = label(65, 180, 390, 20, this.middlefont, 2, this.parent.message.getMessage("WS09000050"));
        JLabel jLabel6 = label(65, b1xpos, 390, 20, this.middlefont, 2, this.parent.message.getMessage("WS09000060"));
        JLabel jLabel7 = label(65, 220, l2width, 20, this.middlefont, 2, this.parent.message.getMessage("WS09000070"));
        JLabel jLabel8 = label(65, 240, 390, 20, this.middlefont, 2, this.parent.message.getMessage("WS09000080"));
        JLabel jLabel9 = label(65, 260, 390, 20, this.middlefont, 2, this.parent.message.getMessage("WS09000090"));
        Component componentMultiline = multiline(l3pos, dlg2BtnPos1, l1width, 35, this.middlefont, this.parent.message.getMessage("WS09000120"));
        this.p09jCheckBox2 = check(30, 315, b0xpos, 35, this.middlefont, "");
        MultiLineLabel jTextPane3 = multiline(l3pos, 328, 520, 35, this.middlefont, this.parent.message.getMessage("WS09000110"));
        this.p09jButton1 = button(b2xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010110"));
        JButton jButton5 = button(b0xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        JLabel bmp = bitmap(370, 0, ImgWidth, 59, this.icon);
        JLabel lbmp = bitmap(0, 0, 370, 59, this.white);
        if (this.parent.conf.isSetupOnly() || this.parent.conf.isNextMode()) {
            this.p09jButton1.setText(this.parent.message.getMessage("WS99010050"));
            componentMultiline = multiline(l3pos, dlg2BtnPos1, l1width, 35, this.middlefont, this.parent.message.getMessage("WS09000100"));
        }
        this.p09jCheckBox2.setSelected(false);
        this.p09jButton1.setActionCommand("NEXT");
        jButton5.setActionCommand("HELP");
        this.p09jCheckBox2.setActionCommand("CONFIRMED");
        this.p09jButton1.addActionListener(this.parent.sinario);
        jButton5.addActionListener(this.parent.sinario);
        this.p09jCheckBox2.addActionListener(this.parent.sinario);
        this.p09jButton1.setEnabled(false);
        add(jLabel1);
        add(jTextPane2);
        add(jLabel3);
        add(jLabel4);
        add(jLabel5);
        add(jLabel6);
        add(jLabel7);
        add(jLabel8);
        add(jLabel9);
        add(componentMultiline);
        add(this.p09jCheckBox2);
        add(jTextPane3);
        add(this.p09jButton1);
        if (this.parent.conf.get("WS09000HelpFile").length() > 0) {
            add(jButton5);
        }
        add(bmp);
        add(lbmp);
    }

    private void panelChangeSetting1() {
        MultiLineLabel jLabel1 = multiline(15, 10, l0w, 48, this.hugefont, this.parent.message.getMessage("WS27000010"));
        MultiLineLabel jTextPane2 = multiline(30, 65, l1width, 35, this.largefont, this.parent.message.getMessage("WS27000020"));
        MultiLineLabel jLabel3 = multiline(30, DevFindPage, l1width, 35, this.middlefont, this.parent.message.getMessage("WS27000030"));
        JLabel jLabel4 = label(30, 135, dlgLabelLen, 20, this.middlefont, 2, this.parent.message.getMessage("WS27000040"));
        JLabel jLabel5 = label(45, 160, 390, 20, this.middlefont, 2, this.parent.message.getMessage("WS27000050"));
        JLabel jLabel6 = label(45, 180, 390, 20, this.middlefont, 2, this.parent.message.getMessage("WS27000060"));
        JLabel jLabel7 = label(45, b1xpos, 390, 20, this.middlefont, 2, this.parent.message.getMessage("WS27000070"));
        JLabel jLabel8 = label(45, 220, 390, 20, this.middlefont, 2, this.parent.message.getMessage("WS27000080"));
        JLabel jLabel9 = label(45, 240, 390, 20, this.middlefont, 2, this.parent.message.getMessage("WS27000090"));
        JLabel jLabel10 = label(45, 260, 390, 20, this.middlefont, 2, this.parent.message.getMessage("WS27000100"));
        MultiLineLabel jTextPane11 = multiline(30, l4pos, l1width, 30, this.largefont, this.parent.message.getMessage("WS27000110"));
        JLabel jLabel12 = label(30, 315, l1width, 20, this.middlefont, 2, this.parent.message.getMessage("WS27000120"));
        JButton jButton1 = button(b2xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010050"));
        JButton jButton2 = button(b1xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010040"));
        JButton jButton3 = button(b3xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010020"));
        JButton jButton5 = button(b0xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        JLabel bmp = bitmap(370, 0, ImgWidth, 59, this.icon);
        JLabel lbmp = bitmap(0, 0, 370, 59, this.white);
        JLabel img1 = bitmap(450, 160, RetypeErrorPassPage, 95, this.keymark);
        jButton1.setActionCommand("NEXT");
        jButton2.setActionCommand("BACK");
        jButton3.setActionCommand("CANCEL");
        jButton5.setActionCommand("HELP");
        jButton1.addActionListener(this.parent.sinario);
        jButton2.addActionListener(this.parent.sinario);
        jButton3.addActionListener(this.parent.sinario);
        jButton5.addActionListener(this.parent.sinario);
        add(jLabel1);
        add(jTextPane2);
        add(jLabel3);
        add(jLabel4);
        add(jLabel5);
        add(jLabel6);
        add(jLabel7);
        add(jLabel8);
        add(jLabel9);
        add(jLabel10);
        add(jTextPane11);
        add(jLabel12);
        add(jButton1);
        add(jButton2);
        add(jButton3);
        if (this.parent.conf.get("WS27000HelpFile").length() > 0) {
            add(jButton5);
        }
        add(bmp);
        add(lbmp);
        add(img1);
    }

    private void panelChangeSetting2() {
        MultiLineLabel jLabel1 = multiline(15, 10, l0w, 48, this.hugefont, this.parent.message.getMessage("WS28000010"));
        MultiLineLabel jTextPane2 = multiline(30, 65, l1width, 45, this.largefont, this.parent.message.getMessage("WS28000020"));
        JLabel jLabel4 = label(45, dlg2BtnPos0, b1xpos, 20, this.middlefont, 4, this.parent.message.getMessage("WS28000030"));
        JLabel jLabel5 = label(45, 140, b1xpos, 20, this.middlefont, 4, this.parent.message.getMessage("WS28000040"));
        JLabel jLabel6 = label(45, 160, b1xpos, 20, this.middlefont, 4, this.parent.message.getMessage("WS28000050"));
        JLabel jLabel7 = label(45, 180, b1xpos, 20, this.middlefont, 4, this.parent.message.getMessage("WS28000060"));
        JLabel jLabel8 = label(45, dlgBtnPos, b0ypos, 20, this.middlefont, 2, this.parent.message.getMessage("WS28000070"));
        this.p28jLabel4 = label(253, dlg2BtnPos0, 150, 20, this.middlefont, 2, this.parent.message.getMessage("WS28000100"));
        this.p28jLabel5 = label(253, 140, 20, 20, this.middlefont, 2, this.parent.message.getMessage("WS28000110"));
        this.p28jLabel6 = label(273, 140, 130, 20, this.middlefont, 2, this.parent.message.getMessage("WS28000140"));
        this.p28jLabel7 = label(253, 160, 150, 20, this.middlefont, 2, this.parent.message.getMessage("WS28000120"));
        this.p28jLabel8 = label(253, 180, 150, 20, this.middlefont, 2, this.parent.message.getMessage("WS28000130"));
        MultiLineLabel jTextPane11 = multiline(30, ImgWidth, 370, 80, this.largefont, this.parent.message.getMessage("WS28000080"));
        MultiLineLabel jTextPane12 = multiline(30, 280, 370, 30, this.largefont, this.parent.message.getMessage("WS28000090"));
        this.p28jCheckBox1 = check(30, 315, b0xpos, 35, this.middlefont, "");
        MultiLineLabel jTextPane3 = multiline(l3pos, 328, 520, 35, this.middlefont, this.parent.message.getMessage("WS28000150"));
        this.p28jButton1 = button(b2xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010050"));
        JButton jButton2 = button(b1xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010040"));
        JButton jButton3 = button(b3xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010020"));
        JButton jButton5 = button(b0xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        JLabel bmp = bitmap(370, 0, ImgWidth, 59, this.icon);
        JLabel lbmp = bitmap(0, 0, 370, 59, this.white);
        JLabel img1 = bitmap(410, 110, RetypeErrorPassPage, 95, this.keymark);
        JLabel img2 = bitmap(410, 220, 164, 56, this.notepc);
        this.p28jCheckBox1.setSelected(false);
        this.p28jButton1.setActionCommand("NEXT");
        jButton2.setActionCommand("BACK");
        jButton3.setActionCommand("CANCEL");
        jButton5.setActionCommand("HELP");
        this.p28jCheckBox1.setActionCommand("CONFIRMED");
        this.p28jButton1.addActionListener(this.parent.sinario);
        jButton2.addActionListener(this.parent.sinario);
        jButton3.addActionListener(this.parent.sinario);
        jButton5.addActionListener(this.parent.sinario);
        this.p28jCheckBox1.addActionListener(this.parent.sinario);
        this.p28jButton1.setEnabled(false);
        add(jLabel1);
        add(jTextPane2);
        add(jLabel4);
        add(jLabel5);
        add(jLabel6);
        add(jLabel7);
        add(jLabel8);
        add(this.p28jLabel4);
        add(this.p28jLabel5);
        add(this.p28jLabel6);
        add(this.p28jLabel7);
        add(this.p28jLabel8);
        add(jTextPane11);
        add(jTextPane12);
        add(this.p28jCheckBox1);
        add(jTextPane3);
        add(this.p28jButton1);
        add(jButton2);
        add(jButton3);
        if (this.parent.conf.get("WS28000HelpFile").length() > 0) {
            add(jButton5);
        }
        add(bmp);
        add(lbmp);
        add(img1);
        add(img2);
    }

    private void panelChangeSetting3() {
        MultiLineLabel jLabel1 = multiline(15, 10, l0w, 48, this.hugefont, this.parent.message.getMessage("WS29000010"));
        MultiLineLabel jTextPane2 = multiline(30, 65, l1width, 37, this.largefont, this.parent.message.getMessage("WS29000020"));
        MultiLineLabel jLabel3 = multiline(30, 93, 370, 37, this.middlefont, this.parent.message.getMessage("WS29000030"));
        JLabel jLabel4 = label(45, 130, b1xpos, 20, this.middlefont, 4, this.parent.message.getMessage("WS29000040"));
        JLabel jLabel5 = label(45, 150, b1xpos, 20, this.middlefont, 4, this.parent.message.getMessage("WS29000050"));
        JLabel jLabel6 = label(45, 170, b1xpos, 20, this.middlefont, 4, this.parent.message.getMessage("WS29000060"));
        JLabel jLabel7 = label(45, l3width, b1xpos, 20, this.middlefont, 4, this.parent.message.getMessage("WS29000070"));
        JLabel jLabel8 = label(45, 210, b1xpos, 20, this.middlefont, 4, this.parent.message.getMessage("WS29000080"));
        JLabel jLabel9 = label(45, ImgWidth, b1xpos, 20, this.middlefont, 4, this.parent.message.getMessage("WS29000090"));
        JLabel jLabel10 = label(255, 250, b2xpos, 20, this.middlefont, 2, this.parent.message.getMessage("WS29000100"));
        this.p29jLabel4 = label(253, 130, 150, 20, this.middlefont, 2, "mode string");
        this.p29jLabel5 = label(253, 150, 150, 20, this.middlefont, 2, "channel value");
        this.p29jLabel6 = label(253, 170, 150, 20, this.middlefont, 2, "SSID name string");
        this.p29jLabel7 = label(253, l3width, 150, 20, this.middlefont, 2, "auth. mode string");
        this.p29jLabel8 = label(253, 210, 150, 20, this.middlefont, 2, "enc. mode string");
        this.p29jLabel9 = label(253, ImgWidth, 150, 20, this.middlefont, 2, "WEP key string");
        Component componentMultiline = multiline(30, 270, l1width, dlg2BtnPos0, this.largefont, new StringBuilder().append(this.parent.message.getMessage("WS29000210")).append("\n").append(this.parent.message.getMessage("WS29000220")).toString());
        this.p29jCheckBox1 = check(30, b2xpos, b0xpos, 35, this.middlefont, "");
        MultiLineLabel jTextPane3 = multiline(l3pos, 343, 520, 35, this.middlefont, this.parent.message.getMessage("WS29000200"));
        this.p29jButton1 = button(b2xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010110"));
        JButton jButton2 = button(b1xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010040"));
        JButton jButton3 = button(b3xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010020"));
        JButton jButton5 = button(b0xpos, b0ypos, b0width, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        JLabel bmp = bitmap(370, 0, ImgWidth, 59, this.icon);
        JLabel lbmp = bitmap(0, 0, 370, 59, this.white);
        JLabel img1 = bitmap(410, DevFindPage, RetypeErrorPassPage, 95, this.keymark);
        if (this.parent.conf.isSetupOnly() || this.parent.conf.isNextMode()) {
            this.p29jButton1.setText(this.parent.message.getMessage("WS99010050"));
            componentMultiline = multiline(30, 270, l1width, 80, this.largefont, new StringBuilder().append(this.parent.message.getMessage("WS29000110")).append("\n").append(this.parent.message.getMessage("WS29000120")).toString());
        }
        this.p29jButton1.setActionCommand("NEXT");
        jButton2.setActionCommand("BACK");
        jButton3.setActionCommand("CANCEL");
        jButton5.setActionCommand("HELP");
        this.p29jCheckBox1.setActionCommand("CONFIRMED");
        this.p29jButton1.addActionListener(this.parent.sinario);
        jButton2.addActionListener(this.parent.sinario);
        jButton3.addActionListener(this.parent.sinario);
        jButton5.addActionListener(this.parent.sinario);
        this.p29jCheckBox1.addActionListener(this.parent.sinario);
        this.p29jButton1.setEnabled(false);
        add(jLabel1);
        add(jTextPane2);
        add(jLabel3);
        add(jLabel4);
        add(jLabel5);
        add(jLabel6);
        add(jLabel7);
        add(jLabel8);
        add(jLabel9);
        add(jLabel10);
        add(this.p29jLabel4);
        add(this.p29jLabel5);
        add(this.p29jLabel6);
        add(this.p29jLabel7);
        add(this.p29jLabel8);
        add(this.p29jLabel9);
        add(componentMultiline);
        add(this.p29jCheckBox1);
        add(jTextPane3);
        add(this.p29jButton1);
        if (this.parent.conf.get("WS29000HelpFile").length() > 0) {
            add(jButton5);
        }
        add(bmp);
        add(lbmp);
        add(img1);
    }

    private void panelDevFind() {
        JLabel jLabel1 = label(45, 60, l2width, 30, this.largefont, 0, this.parent.message.getMessage("WS03010010"));
        this.devbar = progress(65, 140, 400, 20);
        setLayout(null);
        add(jLabel1);
        add(this.devbar);
    }

    private void panelNetFind() {
        JLabel jLabel1 = label(45, 60, l2width, 30, this.largefont, 0, this.parent.message.getMessage("WS05030010"));
        this.netbar = progress(65, 140, 400, 20);
        setLayout(null);
        add(jLabel1);
        add(this.netbar);
    }

    private void panelSubmit() {
        JLabel jLabel1 = label(45, 60, l2width, 30, this.largefont, 0, this.parent.message.getMessage("WS08010010"));
        this.subbar = progress(65, 140, 400, 20);
        setLayout(null);
        add(jLabel1);
        add(this.subbar);
    }

    private void panelNetAdd() {
        String[] channels = {""};
        MultiLineLabel jTextPane1 = multiline(45, 20, 435, 60, this.largefont, this.parent.message.getMessage("WS05050010"));
        JLabel jLabel3 = label(45, 80, DevFindPage, 20, this.middlefont, 2, this.parent.message.getMessage("WS05050020"));
        this.p103jTextField1 = limittext(180, 80, 260, 20, 32, this.middlefont);
        this.p103jCheckBox1 = check(40, dlg2BtnPos0, 20, 20, this.middlefont, "");
        MultiLineLabel jTextPane2 = multiline(64, 124, 420, 60, this.middlefont, this.parent.message.getMessage("WS05050030"));
        JLabel jLabel2 = label(90, 140, l0w, 20, this.middlefont, 2, this.parent.message.getMessage("WS05050040"));
        JLabel jLabel5 = label(80, 160, DevFindPage, 20, this.middlefont, 2, this.parent.message.getMessage("WS05050050"));
        this.p103jComboBox1 = combo(180, 160, 67, 24, this.middlefont, channels);
        this.p103jButton1 = button(dlg2BtnPos0, ImgWidth, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010010"));
        JButton jButton3 = button(dlg2BtnPos1, ImgWidth, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010020"));
        JButton jButton5 = button(dlg2BtnPos0, b1xpos, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        setLayout(null);
        this.p103jButton1.setActionCommand("DLGOK");
        jButton3.setActionCommand("DLGCANCEL");
        jButton5.setActionCommand("DLGHELP");
        this.p103jCheckBox1.setActionCommand("DLGCHECK");
        this.p103jButton1.addActionListener(this.parent.sinario);
        jButton3.addActionListener(this.parent.sinario);
        jButton5.addActionListener(this.parent.sinario);
        this.p103jCheckBox1.addActionListener(this.parent.sinario);
        this.p103jComboBox1.setEnabled(false);
        NetNameDlgTextListener netNameDlgTextListener = new NetNameDlgTextListener();
        netNameDlgTextListener.setLength(32);
        this.p103jTextField1.setDocument(netNameDlgTextListener);
        this.p103jButton1.setEnabled(false);
        add(jLabel3);
        add(this.p103jTextField1);
        add(this.p103jCheckBox1);
        add(jTextPane2);
        add(jLabel2);
        add(jLabel5);
        add(this.p103jComboBox1);
        add(this.p103jButton1);
        add(jButton3);
        if (this.parent.conf.get("WS05050HelpFile").length() > 0) {
            add(jButton5);
        }
        add(jTextPane1);
    }

    private void panelInterrupt() {
        JLabel jLabel3 = label(65, 10, dlgTitleLen, 30, this.hugefont, 0, this.parent.message.getMessage("WS98070010"));
        MultiLineLabel jTextPane1 = multiline(dlgLabelPos, 60, dlgLabelLen, 60, this.largefont, new StringBuilder().append(this.parent.message.getMessage("WS98070020")).append("\n").append(this.parent.message.getMessage("WS98070050")).toString());
        MultiLineLabel jTextPane3 = multiline(dlgLabelPos, dlg2BtnPos0, dlgLabelLen, 80, this.largefont, new StringBuilder().append(this.parent.message.getMessage("WS98070030")).append("\n").append(this.parent.message.getMessage("WS98070040")).toString());
        JButton jButton1 = button(dlg2BtnPos0, ImgWidth, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010090"));
        JButton jButton3 = button(dlg2BtnPos1, ImgWidth, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010030"));
        JButton jButton5 = button(dlg2BtnPos0, b1xpos, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        setLayout(null);
        jButton1.setActionCommand("INTRRESUME");
        jButton3.setActionCommand("INTREXIT");
        jButton5.setActionCommand("INTRHELP");
        jButton1.addActionListener(this.parent.sinario);
        jButton3.addActionListener(this.parent.sinario);
        jButton5.addActionListener(this.parent.sinario);
        add(jLabel3);
        add(jTextPane1);
        add(jButton1);
        add(jButton3);
        if (this.parent.conf.get("WS98070HelpFile").length() > 0) {
            add(jButton5);
        }
        add(jTextPane3);
    }

    private void panelNetSecAtt() {
        JLabel jLabel1 = label(65, 34, dlgTitleLen, 30, this.hugefont, 0, this.parent.message.getMessage("WS05060010"));
        JLabel excicon = bitmap(130, 20, 54, 54, this.exclam);
        JLabel jLabel3 = label(dlgLabelPos, 90, 150, 20, this.largefont, 2, this.parent.message.getMessage("WS05060040"));
        this.p105jLabel3 = label(b1xpos, 90, 300, 20, this.largefont, 2, "");
        MultiLineLabel jTextPane1 = multiline(dlgLabelPos, dlg2BtnPos0, dlgLabelLen, 40, this.largefont, this.parent.message.getMessage("WS05060020"));
        MultiLineLabel jLabel2 = multiline(dlgLabelPos, 160, dlgLabelLen, 40, this.largefont, this.parent.message.getMessage("WS05060030"));
        JButton jButton1 = button(dlg2BtnPos0, ImgWidth, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010010"));
        JButton jButton3 = button(dlg2BtnPos1, ImgWidth, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010020"));
        JButton jButton5 = button(dlg2BtnPos0, b1xpos, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        setLayout(null);
        jButton1.setActionCommand("SECATTOK");
        jButton3.setActionCommand("SECATTCAN");
        jButton5.setActionCommand("SECATTHELP");
        jButton1.addActionListener(this.parent.sinario);
        jButton3.addActionListener(this.parent.sinario);
        jButton5.addActionListener(this.parent.sinario);
        add(excicon);
        add(jLabel1);
        add(jLabel3);
        add(this.p105jLabel3);
        add(jTextPane1);
        add(jLabel2);
        add(jButton1);
        add(jButton3);
        if (this.parent.conf.get("WS05060HelpFile").length() > 0) {
            add(jButton5);
        }
    }

    private void panelConfigError() {
        JLabel jLabel3 = label(65, 10, dlgTitleLen, 30, this.hugefont, 0, this.parent.message.getMessage("WS98010010"));
        MultiLineLabel jTextPane1 = multiline(dlgLabelPos, 60, dlgLabelLen, dlgLabelPos, this.largefont, this.parent.message.getMessage("WS98010020"));
        MultiLineLabel jTextPane2 = multiline(dlgLabelPos, 110, dlgLabelLen, 60, this.largefont, this.parent.message.getMessage("WS98010030"));
        JButton jButton1 = button(dlgBtnPos, ImgWidth, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010010"));
        JButton jButton5 = button(dlgLabelPos, ImgWidth, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        setLayout(null);
        jButton1.setActionCommand("ERROK");
        jButton5.setActionCommand("CONFIGERRHELP");
        jButton1.addActionListener(this.parent.sinario);
        jButton5.addActionListener(this.parent.sinario);
        add(jLabel3);
        add(jTextPane1);
        add(jTextPane2);
        add(jButton1);
        if (this.parent.conf.get("WS98010HelpFile").length() > 0) {
            add(jButton5);
        }
    }

    private void panelInvalLocal() {
        JLabel jLabel3 = label(65, 10, dlgTitleLen, 30, this.hugefont, 0, this.parent.message.getMessage("WS98020010"));
        MultiLineLabel jTextPane1 = multiline(dlgLabelPos, 60, dlgLabelLen, dlgLabelPos, this.largefont, this.parent.message.getMessage("WS98020020"));
        MultiLineLabel jTextPane2 = multiline(dlgLabelPos, 110, dlgLabelLen, 80, this.largefont, this.parent.message.getMessage("WS98020030"));
        JButton jButton1 = button(dlgBtnPos, ImgWidth, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010010"));
        JButton jButton5 = button(dlgLabelPos, ImgWidth, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        setLayout(null);
        jButton1.setActionCommand("ERROK");
        jButton5.setActionCommand("INVLOCALERRHELP");
        jButton1.addActionListener(this.parent.sinario);
        jButton5.addActionListener(this.parent.sinario);
        add(jLabel3);
        add(jTextPane1);
        add(jTextPane2);
        add(jButton1);
        if (this.parent.conf.get("WS98020HelpFile").length() > 0) {
            add(jButton5);
        }
    }

    private void panelCommError() {
        JLabel jLabel3 = label(65, 10, dlgTitleLen, 30, this.hugefont, 0, this.parent.message.getMessage("WS98030010"));
        MultiLineLabel jTextPane1 = multiline(dlgLabelPos, 60, dlgLabelLen, dlgLabelPos, this.largefont, this.parent.message.getMessage("WS98030020"));
        MultiLineLabel jTextPane2 = multiline(dlgLabelPos, 110, dlgLabelLen, 60, this.largefont, this.parent.message.getMessage("WS98030030"));
        JButton jButton1 = button(dlgBtnPos, ImgWidth, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010010"));
        JButton jButton5 = button(dlgLabelPos, ImgWidth, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        setLayout(null);
        jButton1.setActionCommand("ERROK");
        jButton5.setActionCommand("ERRHELP");
        jButton1.addActionListener(this.parent.sinario);
        jButton5.addActionListener(this.parent.sinario);
        add(jLabel3);
        add(jTextPane1);
        add(jTextPane2);
        add(jButton1);
        if (this.parent.conf.get("WS98030HelpFile").length() > 0) {
            add(jButton5);
        }
    }

    private void panelInvAddr() {
        JLabel jLabel3 = label(65, 10, dlgTitleLen, 30, this.hugefont, 0, this.parent.message.getMessage("WS98040010"));
        MultiLineLabel jTextPane1 = multiline(dlgLabelPos, 60, dlgLabelLen, dlgLabelPos, this.largefont, this.parent.message.getMessage("WS98040020"));
        MultiLineLabel jTextPane2 = multiline(dlgLabelPos, 110, dlgLabelLen, 70, this.largefont, this.parent.message.getMessage("WS98040030"));
        JButton jButton1 = button(dlgBtnPos, ImgWidth, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010010"));
        JButton jButton5 = button(dlgLabelPos, ImgWidth, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        setLayout(null);
        jButton1.setActionCommand("ADDRERROK");
        jButton5.setActionCommand("ADDRERRHELP");
        jButton1.addActionListener(this.parent.sinario);
        jButton5.addActionListener(this.parent.sinario);
        add(jLabel3);
        add(jTextPane1);
        add(jTextPane2);
        add(jButton1);
        if (this.parent.conf.get("WS98040HelpFile").length() > 0) {
            add(jButton5);
        }
    }

    private void panelKeyAscError() {
        JLabel jLabel1 = label(65, 10, dlgTitleLen, 30, this.hugefont, 0, this.parent.message.getMessage("WS98050010"));
        JLabel jLabel2 = label(65, 40, dlgTitleLen, 20, this.middlefont, 0, this.parent.message.getMessage("WS98050020"));
        MultiLineLabel jLabel5 = multiline(dlgLabelPos, 80, dlgLabelLen, dlgLabelPos, this.largefont, new StringBuilder().append(this.parent.message.getMessage("WS98050030")).append("\n").append(this.parent.message.getMessage("WS98050060")).toString());
        MultiLineLabel jLabel3 = multiline(dlgLabelPos, 130, dlgLabelLen, dlgLabelPos, this.largefont, new StringBuilder().append(this.parent.message.getMessage("WS98050040")).append("\n").append(this.parent.message.getMessage("WS98050050")).toString());
        JButton jButton1 = button(dlgBtnPos, ImgWidth, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010010"));
        JButton jButton5 = button(dlgLabelPos, ImgWidth, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        setLayout(null);
        jButton1.setActionCommand("ASCERROK");
        jButton5.setActionCommand("ASCERRHELP");
        jButton1.addActionListener(this.parent.sinario);
        jButton5.addActionListener(this.parent.sinario);
        add(jLabel1);
        add(jLabel2);
        add(jLabel3);
        add(jLabel5);
        add(jButton1);
        if (this.parent.conf.get("WS98050HelpFile").length() > 0) {
            add(jButton5);
        }
    }

    private void panelKeyHexError() {
        JLabel jLabel1 = label(65, 10, dlgTitleLen, 30, this.hugefont, 0, this.parent.message.getMessage("WS98060010"));
        JLabel jLabel2 = label(65, 40, dlgTitleLen, 20, this.middlefont, 0, this.parent.message.getMessage("WS98060020"));
        MultiLineLabel jLabel3 = multiline(dlgLabelPos, 80, dlgLabelLen, dlgLabelPos, this.largefont, new StringBuilder().append(this.parent.message.getMessage("WS98060030")).append("\n").append(this.parent.message.getMessage("WS98060040")).toString());
        MultiLineLabel jLabel5 = multiline(dlgLabelPos, 130, dlgLabelLen, dlgLabelPos, this.largefont, new StringBuilder().append(this.parent.message.getMessage("WS98060050")).append("\n").append(this.parent.message.getMessage("WS98060060")).toString());
        JButton jButton1 = button(dlgBtnPos, ImgWidth, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010010"));
        JButton jButton5 = button(dlgLabelPos, ImgWidth, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        setLayout(null);
        jButton1.setActionCommand("HEXERROK");
        jButton5.setActionCommand("HEXERRHELP");
        jButton1.addActionListener(this.parent.sinario);
        jButton5.addActionListener(this.parent.sinario);
        add(jLabel1);
        add(jLabel2);
        add(jLabel3);
        add(jLabel5);
        add(jButton1);
        if (this.parent.conf.get("WS98060HelpFile").length() > 0) {
            add(jButton5);
        }
    }

    private void panelRetypeError() {
        JLabel jLabel3 = label(65, 10, dlgTitleLen, 30, this.hugefont, 0, this.parent.message.getMessage("WS98080010"));
        MultiLineLabel jTextPane1 = multiline(dlgLabelPos, 60, dlgLabelLen, dlgLabelPos, this.largefont, this.parent.message.getMessage("WS98080020"));
        MultiLineLabel jTextPane2 = multiline(dlgLabelPos, 110, dlgLabelLen, 60, this.largefont, this.parent.message.getMessage("WS98080030"));
        JButton jButton1 = button(dlgBtnPos, ImgWidth, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010010"));
        JButton jButton5 = button(dlgLabelPos, ImgWidth, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        setLayout(null);
        jButton1.setActionCommand("ERROK");
        jButton5.setActionCommand("ERRHELP");
        jButton1.addActionListener(this.parent.sinario);
        jButton5.addActionListener(this.parent.sinario);
        add(jLabel3);
        add(jTextPane1);
        add(jTextPane2);
        add(jButton1);
        if (this.parent.conf.get("WS98080HelpFile").length() > 0) {
            add(jButton5);
        }
    }

    private void panelTKIPError() {
        JLabel jLabel3 = label(65, 10, dlgTitleLen, 30, this.hugefont, 0, this.parent.message.getMessage("WS98100010"));
        MultiLineLabel jTextPane1 = multiline(dlgLabelPos, 60, dlgLabelLen, dlgLabelPos, this.largefont, this.parent.message.getMessage("WS98100020"));
        MultiLineLabel jTextPane2 = multiline(dlgLabelPos, 110, dlgLabelLen, 60, this.largefont, this.parent.message.getMessage("WS98100030"));
        JButton jButton1 = button(dlgBtnPos, ImgWidth, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010010"));
        JButton jButton5 = button(dlgLabelPos, ImgWidth, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        setLayout(null);
        jButton1.setActionCommand("TKIPERROK");
        jButton5.setActionCommand("ERRHELP");
        jButton1.addActionListener(this.parent.sinario);
        jButton5.addActionListener(this.parent.sinario);
        add(jLabel3);
        add(jTextPane1);
        add(jTextPane2);
        add(jButton1);
        if (this.parent.conf.get("WS98100HelpFile").length() > 0) {
            add(jButton5);
        }
    }

    private void panelLEAPIDError() {
        JLabel jLabel3 = label(65, 10, dlgTitleLen, 30, this.hugefont, 0, this.parent.message.getMessage("WS98110010"));
        MultiLineLabel jTextPane1 = multiline(dlgLabelPos, 60, dlgLabelLen, dlgLabelPos, this.largefont, this.parent.message.getMessage("WS98110020"));
        JButton jButton1 = button(dlgBtnPos, ImgWidth, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010010"));
        JButton jButton5 = button(dlgLabelPos, ImgWidth, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        setLayout(null);
        jButton1.setActionCommand("LEAPIDERROK");
        jButton5.setActionCommand("ERRHELP");
        jButton1.addActionListener(this.parent.sinario);
        jButton5.addActionListener(this.parent.sinario);
        add(jLabel3);
        add(jTextPane1);
        add(jButton1);
        if (this.parent.conf.get("WS98110HelpFile").length() > 0) {
            add(jButton5);
        }
    }

    private void panelLEAPPWError() {
        JLabel jLabel3 = label(65, 10, dlgTitleLen, 30, this.hugefont, 0, this.parent.message.getMessage("WS98120010"));
        MultiLineLabel jTextPane1 = multiline(dlgLabelPos, 60, dlgLabelLen, dlgLabelPos, this.largefont, this.parent.message.getMessage("WS98120020"));
        JButton jButton1 = button(dlgBtnPos, ImgWidth, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010010"));
        JButton jButton5 = button(dlgLabelPos, ImgWidth, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        setLayout(null);
        jButton1.setActionCommand("LEAPPWERROK");
        jButton5.setActionCommand("ERRHELP");
        jButton1.addActionListener(this.parent.sinario);
        jButton5.addActionListener(this.parent.sinario);
        add(jLabel3);
        add(jTextPane1);
        add(jButton1);
        if (this.parent.conf.get("WS98120HelpFile").length() > 0) {
            add(jButton5);
        }
    }

    private void panelRetypeErrorPass() {
        JLabel jLabel3 = label(65, 10, dlgTitleLen, 30, this.hugefont, 0, this.parent.message.getMessage("WS98140010"));
        MultiLineLabel jTextPane1 = multiline(dlgLabelPos, 60, dlgLabelLen, dlgLabelPos, this.largefont, this.parent.message.getMessage("WS98140020"));
        MultiLineLabel jTextPane2 = multiline(dlgLabelPos, 110, dlgLabelLen, 60, this.largefont, this.parent.message.getMessage("WS98140030"));
        JButton jButton1 = button(dlgBtnPos, ImgWidth, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010010"));
        JButton jButton5 = button(dlgLabelPos, ImgWidth, 110, 30, this.middlefont, this.parent.message.getMessage("WS99010060"));
        setLayout(null);
        jButton1.setActionCommand("ERROK");
        jButton5.setActionCommand("ERRHELP");
        jButton1.addActionListener(this.parent.sinario);
        jButton5.addActionListener(this.parent.sinario);
        add(jLabel3);
        add(jTextPane1);
        add(jTextPane2);
        add(jButton1);
        if (this.parent.conf.get("WS98140HelpFile").length() > 0) {
            add(jButton5);
        }
    }

    private JLabel label(int x, int y, int w, int h, Font f, int align, String text) {
        JLabel l = new JLabel();
        l.setLocation(x, y);
        l.setSize(w, h);
        l.setFont(f);
        l.setHorizontalTextPosition(10);
        l.setHorizontalAlignment(align);
        l.setText(text);
        l.setVisible(true);
        return l;
    }

    private JTextPane textpane(int x, int y, int w, int h, Font f, String text) {
        JTextPane tp = new JTextPane();
        tp.setLocation(x, y);
        tp.setSize(w, h);
        tp.setFont(f);
        tp.setText(text);
        tp.setOpaque(false);
        tp.setEditable(false);
        tp.setVisible(true);
        return tp;
    }

    private MultiLineLabel multiline(int x, int y, int w, int h, Font f, String text) {
        MultiLineLabel tp = new MultiLineLabel(this.parent.conf.get("Language"));
        tp.setLocation(x, y);
        tp.setSize(w, h);
        tp.setFont(f);
        tp.setText(text);
        tp.setOpaque(false);
        tp.setVisible(true);
        return tp;
    }

    private JLabel bitmap(int x, int y, int w, int h, Icon image) {
        JLabel bmp = new JLabel(image, 0);
        bmp.setSize(w, h);
        bmp.setLocation(x, y);
        bmp.setVisible(true);
        return bmp;
    }

    private JButton button(int x, int y, int w, int h, Font f, String text) {
        JButton btn = new JButton();
        btn.setLocation(x, y);
        btn.setSize(w, h);
        btn.setFont(f);
        btn.setText(text);
        btn.setVisible(true);
        return btn;
    }

    private JRadioButton radio(int x, int y, int w, int h, Font f, String text) {
        JRadioButton rb = new JRadioButton();
        rb.setLocation(x, y);
        rb.setSize(w, h);
        rb.setFont(f);
        rb.setText(text);
        rb.setOpaque(false);
        rb.setVisible(true);
        return rb;
    }

    private JCheckBox check(int x, int y, int w, int h, Font f, String text) {
        JCheckBox cb = new JCheckBox();
        cb.setLocation(x, y);
        cb.setSize(w, h);
        cb.setFont(f);
        cb.setText(text);
        cb.setOpaque(false);
        cb.setVisible(true);
        return cb;
    }

    private JTextField text(int x, int y, int w, int h, Font f) {
        JTextField tf = new JTextField();
        tf.setLocation(x, y);
        tf.setSize(w, h);
        tf.setFont(f);
        tf.setVisible(true);
        return tf;
    }

    private LimitedText limittext(int x, int y, int w, int h, int len, Font f) {
        LimitedText tf = new LimitedText(4, len);
        tf.setLocation(x, y);
        tf.setSize(w, h);
        tf.setFont(f);
        tf.setVisible(true);
        return tf;
    }

    private LimitedPasswd limitpass(int x, int y, int w, int h, int len, Font f) {
        LimitedPasswd tf = new LimitedPasswd(5, len);
        tf.setLocation(x, y);
        tf.setSize(w, h);
        tf.setFont(f);
        tf.setVisible(true);
        return tf;
    }

    private IPText iptext(int x, int y, int w, int h, Font f) {
        IPText ip = new IPText();
        ip.setLocation(x, y);
        ip.setSize(w, h);
        ip.setTextFont(f);
        ip.setVisible(true);
        return ip;
    }

    private JTable table(int x, int y, int w, int h, Font f, DefaultTableModel model) {
        JTable tb = new JTable(model);
        tb.setLocation(x, y);
        tb.setSize(w, h);
        tb.setFont(f);
        tb.setVisible(true);
        return tb;
    }

    private JComboBox combo(int x, int y, int w, int h, Font f, String[] list) {
        JComboBox cb = new JComboBox(list);
        cb.setLocation(x, y);
        cb.setSize(w, h);
        cb.setFont(f);
        cb.setOpaque(false);
        cb.setVisible(true);
        return cb;
    }

    private JProgressBar progress(int x, int y, int w, int h) {
        JProgressBar pr = new JProgressBar();
        pr.setLocation(x, y);
        pr.setSize(w, h);
        pr.setVisible(true);
        return pr;
    }

    /* Inner class for text input validation with button enable/disable */
    private class NetNameTextListener extends PlainDocument {
        int limit = 256;
        JButton button;

        NetNameTextListener(JButton bt) {
            this.button = bt;
        }

        public void insertString(int offset, String str, AttributeSet attr) {
            if (getLength() >= this.limit) {
                return;
            }
            if (str.length() > 0) {
                char c = str.charAt(0);
                if (c == 165) {
                }
            }
            try {
                super.insertString(offset, str, attr);
            } catch (BadLocationException e) {
            }
            if (getLength() <= 0) {
                this.button.setEnabled(false);
            } else {
                this.button.setEnabled(true);
            }
        }

        public void remove(int offset, int len) {
            try {
                super.remove(offset, len);
            } catch (BadLocationException e) {
            }
            if (getLength() <= 0) {
                this.button.setEnabled(false);
            } else {
                this.button.setEnabled(true);
            }
        }

        public void setLength(int len) {
            this.limit = len;
        }
    }

    /* Inner class for network name text input validation */
    private class NetNameDlgTextListener extends PlainDocument {
        int limit = 256;

        NetNameDlgTextListener() {
        }

        public void insertString(int offset, String str, AttributeSet attr) {
            if (str.length() <= 1 && getLength() < this.limit) {
                if (str.length() > 0) {
                    char c = str.charAt(0);
                    if (c >= 128) {
                        return;
                    } else {
                        if (c == 165) {
                        }
                    }
                }
                try {
                    super.insertString(offset, str, attr);
                } catch (BadLocationException e) {
                }
                if (getLength() <= 0) {
                    Panel.this.p103jButton1.setEnabled(false);
                } else {
                    Panel.this.p103jButton1.setEnabled(true);
                }
            }
        }

        public void remove(int offset, int len) {
            try {
                super.remove(offset, len);
            } catch (BadLocationException e) {
            }
            if (getLength() <= 0) {
                Panel.this.p103jButton1.setEnabled(false);
            } else {
                Panel.this.p103jButton1.setEnabled(true);
            }
        }

        public void setLength(int len) {
            this.limit = len;
        }
    }

    /* Inner class for IP address text input validation */
    private class IPTextListener extends PlainDocument {
        int index;

        IPTextListener(int index) {
            this.index = index;
        }

        public void insertString(int offset, String str, AttributeSet attr) {
            try {
                super.insertString(offset, str, attr);
            } catch (BadLocationException e) {
            }
            if (!Panel.this.p05jRadioButton1.isSelected()) {
                Panel.IPAddrlen[this.index] = getLength();
                if (Panel.IPAddrlen[0] > 0 && Panel.IPAddrlen[1] > 0 && Panel.IPAddrlen[2] > 0 && Panel.IPAddrlen[3] > 0 && Panel.IPAddrlen[4] > 0 && Panel.IPAddrlen[5] > 0 && Panel.IPAddrlen[6] > 0 && Panel.IPAddrlen[7] > 0) {
                    Panel.this.p05jButton1.setEnabled(true);
                } else {
                    Panel.this.p05jButton1.setEnabled(false);
                }
            }
        }

        public void remove(int offset, int len) {
            try {
                super.remove(offset, len);
            } catch (BadLocationException e) {
            }
            if (!Panel.this.p05jRadioButton1.isSelected()) {
                Panel.IPAddrlen[this.index] = getLength();
                if (Panel.IPAddrlen[0] > 0 && Panel.IPAddrlen[1] > 0 && Panel.IPAddrlen[2] > 0 && Panel.IPAddrlen[3] > 0 && Panel.IPAddrlen[4] > 0 && Panel.IPAddrlen[5] > 0 && Panel.IPAddrlen[6] > 0 && Panel.IPAddrlen[7] > 0) {
                    Panel.this.p05jButton1.setEnabled(true);
                } else {
                    Panel.this.p05jButton1.setEnabled(false);
                }
            }
        }
    }
}
