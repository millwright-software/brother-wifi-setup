package defpackage;

import java.net.DatagramSocket;
import java.net.SocketException;
import java.util.List;
import javax.swing.ImageIcon;
import javax.swing.JDialog;
import javax.swing.JProgressBar;
import javax.swing.JTable;
import javax.swing.SwingWorker;

/* loaded from: SetupWizard.jar:Network.class */
public class Network extends AbstractCommunication {
    static final String APiconFile = "accesspoint.gif";
    static final String ADHOCiconFile = "adhoc.gif";
    static final int NetStatusNoErr = 0;
    static final int NetStatusCommErr = 1;
    static final int NetStatusCancel = 2;
    static final int DummyDeviceOld = 0;
    int status;
    SetupWiz app;
    JDialog parent;
    JProgressBar bar;
    NetworkListModel model;
    List<Integer> indlist;
    JTable table;
    SwingWorker<Void, Void> worker;
    Printer dev;
    boolean netAddMode = false;
    String netAddName = null;
    boolean netAddAdhoc = false;
    int netAddCh = -1;
    int numNet;
    int numNetWoSetup;
    static final String[] LevelIcon = {"wavepower01.gif", "wavepower02.gif", "wavepower03.gif", "wavepower04.gif"};
    // Cached icons for table cells
    private static ImageIcon[] cachedLevelIcons = null;
    private static ImageIcon cachedSecurityIcon = null;

    static ImageIcon getLevelIcon(int level) {
        if (cachedLevelIcons == null) {
            cachedLevelIcons = new ImageIcon[LevelIcon.length];
            for (int i = 0; i < LevelIcon.length; i++) {
                cachedLevelIcons[i] = new ImageIcon(AppDir.path(LevelIcon[i]));
            }
        }
        if (level >= 0 && level < cachedLevelIcons.length) {
            return cachedLevelIcons[level];
        }
        return cachedLevelIcons[0];
    }

    static ImageIcon getSecurityIcon() {
        if (cachedSecurityIcon == null) {
            cachedSecurityIcon = new ImageIcon(AppDir.path("lock_icon.png"));
        }
        return cachedSecurityIcon;
    }

    /**
     * Get security type text from auth and encrypt mode values.
     * Auth modes: 0=Unknown, 1=Open, 2=Shared, 3=WPA-PSK, 4=WPA-1x, 5=WPA-11i, 6=WPA2, 7+=Enterprise
     * Encrypt modes: 0=Unknown, 1=None, 2=WEP, 3=TKIP, 4=AES, 5=CKIP
     */
    static String getSecurityType(int authMode, int encryptMode) {
        // Open network (no security)
        if (authMode <= 1 && encryptMode <= 1) {
            return "Open";
        }
        // The scan says WEP. These printers' scans report a modern WPA2
        // network that way, so the label would contradict the router; the
        // password page treats it as WPA/WPA2-PSK (Sequence.setupAuthCombo).
        if (encryptMode == 2) {
            return "Secured";
        }
        // WPA2
        if (authMode == 6) {
            return "WPA2";
        }
        // WPA-PSK
        if (authMode == 3) {
            return "WPA";
        }
        // Enterprise (LEAP, EAP-FAST, etc.)
        if (authMode >= 7) {
            return "Enterprise";
        }
        // WPA variants
        if (authMode >= 4 && authMode <= 5) {
            return "WPA";
        }
        // Fallback for secured but unknown type
        if (encryptMode > 1) {
            return "Secured";
        }
        return "";
    }

    static int ResTimeout = 2000;
    static int ResRetry = 3;
    static int SearchWait = 5000;
    static int WaitCount = 1;
    static int DefLanCount = 1;
    static int[] BarStep = {0, 0, 0, 0, 0, 0, 0};

    Network(SetupWiz app, JDialog par, JProgressBar b) {
        this.app = app;
        this.parent = par;
        this.bar = b;
    }

    public void SetResTimeout(int timeout) {
        ResTimeout = timeout;
    }

    public void SetResRetry(int n) {
        ResRetry = n;
    }

    public void SetSearchWait(int timeout) {
        SearchWait = timeout;
    }

    public void SetWaitConnectMax(int count) {
        WaitCount = count;
    }

    public void SetDefLanCount(int count) {
        DefLanCount = count;
    }

    public int getStatus() {
        return this.status;
    }

    public void setOption(boolean mode, String name, boolean adhoc, int ch) {
        this.netAddMode = mode;
        this.netAddName = name;
        this.netAddAdhoc = adhoc;
        this.netAddCh = ch;
    }

    public void StartSearch(Printer d, NetworkListModel list, List<Integer> ind, JTable table) {
        this.dev = d;
        this.model = list;
        this.indlist = ind;
        this.table = table;
        this.status = 0;
        this.numNet = 0;
        this.numNetWoSetup = 0;
        this.bar.setMinimum(0);
        BarStep[0] = (ResTimeout * ResRetry) / 100;
        BarStep[1] = BarStep[0] + (((ResTimeout * ResRetry) * 2) / 100);
        BarStep[2] = BarStep[1] + (SearchWait / 100);
        BarStep[3] = BarStep[2] + ((ResTimeout * ResRetry) / 100);
        BarStep[4] = BarStep[3] + (ResTimeout / 100);
        BarStep[5] = BarStep[4] + (((WaitCount * ResTimeout) * ResRetry) / 100);
        BarStep[6] = BarStep[5] + (((ResTimeout * ResRetry) * DefLanCount) / 100);
        this.bar.setMaximum(BarStep[6]);
        this.bar.setValue(0);

        ProgressBarAnimator animator = new ProgressBarAnimator();
        animator.startProgress(this.bar);

        this.worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (!isCancelled()) {
                    GetNetwork();
                }
                return null;
            }

            @Override
            protected void done() {
                animator.stopProgress();
                bar.setValue(0);
                try {
                    Thread.sleep(50L);
                } catch (Exception e) {
                }
                RefleshNetwork();
                parent.hide();
            }
        };
        this.worker.execute();
    }

    public void StopSearch() {
        this.status = 2;
        if (this.worker != null) {
            this.worker.cancel(true);
        }
    }

    public void RefleshNetwork() {
        int count = 0;
        this.model.removeAll();
        if (SetupWizard.debugLevel > 1) {
            this.dev.printVars();
        }
        AsnObject obj = this.dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.1.11.10.0");
        if (obj != null) {
            count = Integer.decode(this.dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.1.11.10.0").toString()).intValue();
        }
        if (!this.indlist.isEmpty()) {
            this.indlist.clear();
        }
        // Collect entries with their signal levels for sorting
        java.util.ArrayList entryList = new java.util.ArrayList();
        for (int i = 0; i < count; i++) {
            try {
                Object[] entry = new Object[3];
                String indstr = new StringBuilder().append(".").append(String.valueOf(i + 1)).toString();
                String targName = MyUtility.getDecodedString((AsnOctets) this.dev.getValue(new StringBuilder().append(MyOID.brpsAvailableWLanName).append(indstr).toString()), this.app.conf.get("CharacterSet"));
                int k = 0;
                while (k < i) {
                    String kindstr = new StringBuilder().append(".").append(String.valueOf(k + 1)).toString();
                    if (targName.equals(MyUtility.getDecodedString((AsnOctets) this.dev.getValue(new StringBuilder().append(MyOID.brpsAvailableWLanName).append(kindstr).toString()), this.app.conf.get("CharacterSet")))) {
                        k = -1;
                        break;
                    }
                    k++;
                }
                if (k >= 0) {
                    String namestr = MyUtility.getDecodedString((AsnOctets) this.dev.getValue(new StringBuilder().append(MyOID.brpsAvailableWLanName).append(indstr).toString()), this.app.conf.get("CharacterSet"));
                    this.numNet++;
                    if (!namestr.equals("SETUP")) {
                        this.numNetWoSetup++;
                    }
                    // Column layout: Signal | SSID | Security
                    int level = Integer.decode(this.dev.getValue(new StringBuilder().append(MyOID.brpsAvailableWLanPowerLevel).append(indstr).toString()).toString()).intValue();
                    if (level > 3) {
                        level = 3;
                    }
                    entry[0] = getLevelIcon(level);
                    entry[1] = namestr;
                    // Determine security from auth/encrypt modes
                    int authmode = Integer.decode(this.dev.getValue(new StringBuilder().append(MyOID.brpsAvailableWLanAuthMode).append(indstr).toString()).toString()).intValue();
                    int encmode = Integer.decode(this.dev.getValue(new StringBuilder().append(MyOID.brpsAvailableWLanEncryptMode).append(indstr).toString()).toString()).intValue();
                    // Show security type (WPA2, WPA, WEP, Open, etc.)
                    entry[2] = getSecurityType(authmode, encmode);
                    // Store entry with level and original index for sorting
                    entryList.add(new Object[] { entry, new Integer(level), new Integer(i) });
                }
            } catch (Exception e) {
                if (SetupWizard.debugLevel > 0) {
                    System.err.println(e);
                }
            }
        }
        // Sort by signal level (descending - strongest first)
        java.util.Collections.sort(entryList, new java.util.Comparator() {
            public int compare(Object a, Object b) {
                int levelA = ((Integer)((Object[])a)[1]).intValue();
                int levelB = ((Integer)((Object[])b)[1]).intValue();
                return levelB - levelA;
            }
        });
        // Add sorted entries to model
        for (int j = 0; j < entryList.size(); j++) {
            Object[] item = (Object[]) entryList.get(j);
            Object[] entry = (Object[]) item[0];
            Integer origIndex = (Integer) item[2];
            this.indlist.add(origIndex);
            this.model.addRow(entry);
        }
        if (this.model.getRowCount() > 0) {
            boolean found = false;
            if (this.netAddMode) {
                int i2 = 0;
                while (i2 < this.model.getRowCount()) {
                    if (this.netAddName.equals(this.model.getValueAt(i2, 1))) {
                        this.table.setRowSelectionInterval(i2, i2);
                        found = true;
                        break;
                    }
                    i2++;
                }
                if (!found) {
                    this.table.setRowSelectionInterval(0, 0);
                }
            } else {
                this.table.setRowSelectionInterval(0, 0);
            }
            this.app.contents[4].p07jButton1.setEnabled(true);
            return;
        }
        this.app.contents[4].p07jButton1.setEnabled(false);
    }

    public void GetNetwork() throws InterruptedException {
        try {
            this.dev.multiIFIndex = GetMultiInterface(this.dev);
            if (GetSupportAuthMethod(this.dev) >= 0) {
                GetSupportAuthList(this.dev);
            }
            if (!SendFindCommand(this.dev)) {
                return;
            }
            this.bar.setValue(BarStep[1]);
            if (!DemoMode.isConnectionSimulated()) {
                Thread.sleep(SearchWait);
            }
            this.bar.setValue(BarStep[2]);
            if (!GetFindResult(this.dev)) {
                return;
            }
            this.bar.setValue(BarStep[6]);
        } catch (InterruptedException e) {
            if (SetupWizard.debugLevel > 0) {
                System.err.println(e);
            }
        } catch (Exception e2) {
            if (SetupWizard.debugLevel > 0) {
                System.err.println(e2);
            }
        }
    }

    private boolean GetFindResult(Printer devs) {
        varbind[] req = new varbind[2];
        DatagramSocket socket = null;
        int ind = 0 + 1;
        req[0] = new varbind("1.3.6.1.2.1.2.2.1.6.1", this.dev.getValue("1.3.6.1.2.1.2.2.1.6.1"));
        int i = ind + 1;
        req[ind] = new varbind("1.3.6.1.4.1.2435.2.4.3.100.1.11.10.0");
        this.destination = "255.255.255.255";
        boolean findok = false;
        try {
            try {
                byte[] encodePacket = encGetPacket(req);
                String myMac = this.dev.getValue("1.3.6.1.2.1.2.2.1.6.1").toString();
                socket = new DatagramSocket();
                varbind[] response = null;
                if (DemoMode.isConnectionSimulated()) {
                    response = dummyRecvForGet(socket);
                    String scnt = Printer.fromVarbinds(response).getValue("1.3.6.1.4.1.2435.2.4.3.100.1.11.10.0").toString();
                    Integer icnt = new Integer(scnt);
                    int lanCount = icnt.intValue();
                    GetFindNetEntry(devs, lanCount);
                    findok = true;
                } else {
                    setTimeout(ResTimeout);
                    for (int i2 = 0; i2 < ResRetry; i2++) {
                        send(socket, this.destination, encodePacket);
                        long nowTime = System.currentTimeMillis();
                        long endTime = nowTime + ResTimeout;
                        while (true) {
                            if (nowTime < endTime) {
                                response = receive(socket);
                                if (response != null) {
                                    Printer resDev = Printer.fromVarbinds(response);
                                    String targMac = resDev.getValue("1.3.6.1.2.1.2.2.1.6.1").toString();
                                    if (targMac.equals(myMac)) {
                                        String scnt2 = resDev.getValue("1.3.6.1.4.1.2435.2.4.3.100.1.11.10.0").toString();
                                        Integer icnt2 = new Integer(scnt2);
                                        int lanCount2 = icnt2.intValue();
                                        GetFindNetEntry(devs, lanCount2);
                                        findok = true;
                                        break;
                                    }
                                }
                                nowTime = System.currentTimeMillis();
                            }
                        }
                    }
                }
                if (response == null) {
                    if (!findok) {
                        this.status = 1;
                    }
                    devs.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.1.11.10.0", new AsnInteger(0)));
                }
                socket.close();
            } catch (Exception e) {
                if (MyUtility.debug == 1) {
                    e.printStackTrace();
                }
                socket.close();
            }
            if (getWhatErr() <= 0 || findok) {
                return true;
            }
            this.status = 1;
            return true;
        } catch (Throwable th) {
            socket.close();
            throw th;
        }
    }

    private boolean GetFindNetEntry(Printer devs, int lanCount) {
        varbind[] req = new varbind[8];
        DatagramSocket socket = null;
        if (this.netAddMode) {
        }
        boolean total_findok = false;
        for (int cnt = 0; cnt < lanCount; cnt++) {
            String index = Integer.toString(cnt + 1, 10);
            int ind = 0 + 1;
            req[0] = new varbind("1.3.6.1.2.1.2.2.1.6.1");
            int ind2 = ind + 1;
            req[ind] = new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.2.").append(index).toString());
            int ind3 = ind2 + 1;
            req[ind2] = new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.3.").append(index).toString());
            int ind4 = ind3 + 1;
            req[ind3] = new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.4.").append(index).toString());
            int ind5 = ind4 + 1;
            req[ind4] = new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.5.").append(index).toString());
            int ind6 = ind5 + 1;
            req[ind5] = new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.6.").append(index).toString());
            int ind7 = ind6 + 1;
            req[ind6] = new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.7.").append(index).toString());
            int i = ind7 + 1;
            req[ind7] = new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.8.").append(index).toString());
            this.destination = "255.255.255.255";
            boolean findok = false;
            try {
                try {
                    try {
                        byte[] encodePacket = encGetPacket(req);
                        socket = new DatagramSocket();
                        String myMac = this.dev.getValue("1.3.6.1.2.1.2.2.1.6.1").toString();
                        if (DemoMode.isConnectionSimulated()) {
                            devs.set(Printer.fromVarbinds(dummyRecvForGetEntry(socket)).getVarbinds());
                            total_findok = true;
                        } else {
                            setTimeout(ResTimeout);
                            for (int i2 = 0; i2 < ResRetry && !findok; i2++) {
                                long nowTime = System.currentTimeMillis();
                                long endTime = nowTime + ResTimeout;
                                send(socket, this.destination, encodePacket);
                                while (true) {
                                    if (nowTime >= endTime || findok) {
                                        break;
                                    }
                                    varbind[] response = receive(socket);
                                    if (response != null) {
                                        Printer resDev = Printer.fromVarbinds(response);
                                        String targMac = resDev.getValue("1.3.6.1.2.1.2.2.1.6.1").toString();
                                        if (targMac.equals(myMac)) {
                                            devs.set(resDev.getVarbinds());
                                            total_findok = true;
                                            findok = true;
                                            break;
                                        }
                                    }
                                    nowTime = System.currentTimeMillis();
                                }
                            }
                        }
                        if (!total_findok) {
                            this.status = 1;
                        }
                        socket.close();
                    } catch (OutOfMemoryError e) {
                        if (SetupWizard.debugLevel > 0) {
                            System.err.println(e);
                        }
                        new MessageDialog("Out of memory Network:GetFindNetEntry()");
                        socket.close();
                    }
                } catch (Exception e2) {
                    if (!total_findok) {
                        this.status = 1;
                    }
                    if (SetupWizard.debugLevel > 0) {
                        System.err.println(e2);
                    }
                    socket.close();
                }
            } catch (Throwable th) {
                socket.close();
                throw th;
            }
        }
        devs.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.1.11.10.0", new AsnInteger(lanCount)));
        this.bar.setValue(BarStep[5]);
        return true;
    }

    public int GetMultiIFSupported(Printer dev) {
        int stat = 0;
        varbind[] req = new varbind[2];
        DatagramSocket socket = null;
        int ind = 0 + 1;
        req[0] = new varbind("1.3.6.1.2.1.2.2.1.6.1", dev.getValue("1.3.6.1.2.1.2.2.1.6.1"));
        int i = ind + 1;
        req[ind] = new varbind("1.3.6.1.4.1.2435.2.4.4.1240.1.1.0");
        this.destination = "255.255.255.255";
        boolean findok = false;
        try {
            try {
                try {
                    byte[] encodePacket = encGetPacket(req);
                    DatagramSocket socket2 = new DatagramSocket();
                    String myMac = dev.getValue("1.3.6.1.2.1.2.2.1.6.1").toString();
                    setTimeout(ResTimeout);
                    if (DemoMode.isConnectionSimulated()) {
                        dev.set(Printer.fromVarbinds(dummyMultiIFSupported(socket2)).getVarbinds());
                    } else {
                        for (int i2 = 0; i2 < ResRetry && !findok; i2++) {
                            long nowTime = System.currentTimeMillis();
                            long endTime = nowTime + ResTimeout;
                            send(socket2, this.destination, encodePacket);
                            while (true) {
                                if (nowTime >= endTime || findok) {
                                    break;
                                }
                                varbind[] response = receive(socket2);
                                if (response != null) {
                                    Printer resDev = Printer.fromVarbinds(response);
                                    String targMac = resDev.getValue("1.3.6.1.2.1.2.2.1.6.1").toString();
                                    if (targMac.equals(myMac)) {
                                        dev.set(resDev.getVarbinds());
                                        stat = 1;
                                        findok = true;
                                        break;
                                    }
                                }
                                nowTime = System.currentTimeMillis();
                            }
                        }
                    }
                    socket2.close();
                } catch (SocketException e) {
                    stat = 1;
                    if (SetupWizard.debugLevel > 0) {
                        System.err.println(e);
                    }
                    socket.close();
                }
            } catch (Exception e2) {
                stat = 1;
                if (SetupWizard.debugLevel > 0) {
                    System.err.println(e2);
                }
                socket.close();
            } catch (OutOfMemoryError e3) {
                if (SetupWizard.debugLevel > 0) {
                    System.err.println(e3);
                }
                new MessageDialog("Out of memory Device:GetBroadcast()");
                socket.close();
            }
            return stat;
        } catch (Throwable th) {
            socket.close();
            throw th;
        }
    }

    public int GetMultiIFDesc(DatagramSocket socket, Printer dev, int count) throws NumberFormatException, java.io.IOException {
        varbind[] dreq = new varbind[count + 1];
        int ind = 0 + 1;
        dreq[0] = new varbind("1.3.6.1.2.1.2.2.1.6.1", dev.getValue("1.3.6.1.2.1.2.2.1.6.1"));
        for (int k = 0; k < count; k++) {
            String index = Integer.toString(k + 1);
            int i = ind;
            ind++;
            dreq[i] = new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.4.1240.1.5.1.2.").append(index).toString());
        }
        String MyMac = dev.getValue("1.3.6.1.2.1.2.2.1.6.1").toString();
        byte[] dPacket = encGetPacket(dreq);
        boolean findok = false;
        setTimeout(ResTimeout);
        if (DemoMode.isConnectionSimulated()) {
            Printer dresDev = Printer.fromVarbinds(dummyMultiIFinfo(socket, count));
            for (int k2 = 0; k2 < count; k2++) {
                String iindex = Integer.toString(k2 + 1);
                int type = Integer.parseInt(dresDev.getValue(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.4.1240.1.5.1.2.").append(iindex).toString()).toString());
                if (type == 2) {
                    return k2;
                }
            }
            return -1;
        }
        for (int l = 0; l < ResRetry && !findok; l++) {
            long nowTime = System.currentTimeMillis();
            long endTime = nowTime + ResTimeout;
            send(socket, this.destination, dPacket);
            while (nowTime < endTime && !findok) {
                varbind[] dres = receive(socket);
                if (dres != null) {
                    Printer dresDev2 = Printer.fromVarbinds(dres);
                    String targMac = dresDev2.getValue("1.3.6.1.2.1.2.2.1.6.1").toString();
                    if (targMac.equals(MyMac)) {
                        findok = true;
                        for (int k3 = 0; k3 < count; k3++) {
                            String iindex2 = Integer.toString(k3 + 1);
                            AsnObject mval = dresDev2.getValue(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.4.1240.1.5.1.2.").append(iindex2).toString());
                            if (mval != null) {
                                int type2 = Integer.parseInt(mval.toString());
                                if (type2 == 2) {
                                    return k3;
                                }
                            }
                        }
                    } else {
                        continue;
                    }
                }
                nowTime = System.currentTimeMillis();
            }
        }
        return -1;
    }

    public int GetMultiInterface(Printer dev) {
        int ifindex = -1;
        if (DemoMode.isConnectionSimulated() && !this.app.conf.get("DummyMultiIF").equalsIgnoreCase("YES")) {
            return -1;
        }
        varbind[] req = new varbind[4];
        DatagramSocket socket = null;
        int ind = 0 + 1;
        req[0] = new varbind("1.3.6.1.2.1.2.2.1.6.1", dev.getValue("1.3.6.1.2.1.2.2.1.6.1"));
        int ind2 = ind + 1;
        req[ind] = new varbind("1.3.6.1.4.1.2435.2.4.4.1240.1.1.0");
        int ind3 = ind2 + 1;
        req[ind2] = new varbind("1.3.6.1.4.1.2435.2.4.4.1240.1.4.0");
        int i = ind3 + 1;
        req[ind3] = new varbind("1.3.6.1.4.1.2435.2.4.3.100.1.11.3.0");
        this.destination = "255.255.255.255";
        boolean findok = false;
        try {
            try {
                byte[] encodePacket = encGetPacket(req);
                DatagramSocket socket2 = new DatagramSocket();
                String myMac = dev.getValue("1.3.6.1.2.1.2.2.1.6.1").toString();
                if (DemoMode.isConnectionSimulated()) {
                    int sec = Integer.parseInt(Printer.fromVarbinds(dummyMultiIFCount(socket2)).getValue("1.3.6.1.4.1.2435.2.4.3.100.1.11.3.0").toString());
                    SetSearchWait(sec * 1000);
                } else {
                    setTimeout(ResTimeout);
                    for (int i2 = 0; i2 < ResRetry && !findok; i2++) {
                        long nowTime = System.currentTimeMillis();
                        long endTime = nowTime + ResTimeout;
                        send(socket2, this.destination, encodePacket);
                        while (true) {
                            if (nowTime >= endTime || findok) {
                                break;
                            }
                            varbind[] response = receive(socket2);
                            if (response != null) {
                                Printer resDev = Printer.fromVarbinds(response);
                                String targMac = resDev.getValue("1.3.6.1.2.1.2.2.1.6.1").toString();
                                if (targMac.equals(myMac)) {
                                    findok = true;
                                    int sec2 = Integer.parseInt(resDev.getValue("1.3.6.1.4.1.2435.2.4.3.100.1.11.3.0").toString());
                                    SetSearchWait(sec2 * 1000);
                                    AsnObject val = resDev.getValue("1.3.6.1.4.1.2435.2.4.4.1240.1.1.0");
                                    if (val == null) {
                                        ifindex = -1;
                                        break;
                                    }
                                    int code = Integer.decode(val.toString()).intValue();
                                    if (code == 0) {
                                        ifindex = -1;
                                        break;
                                    }
                                    AsnObject dval = resDev.getValue("1.3.6.1.4.1.2435.2.4.4.1240.1.4.0");
                                    if (dval != null) {
                                        int cnt = Integer.parseInt(dval.toString());
                                        ifindex = GetMultiIFDesc(socket2, dev, cnt);
                                    }
                                }
                            }
                            nowTime = System.currentTimeMillis();
                        }
                    }
                }
                socket2.close();
            } catch (OutOfMemoryError e) {
                if (SetupWizard.debugLevel > 0) {
                    System.err.println(e);
                }
                new MessageDialog("Out of memory Device:GetBroadcast()");
                socket.close();
            } catch (SocketException e2) {
                this.status = 1;
                if (SetupWizard.debugLevel > 0) {
                    System.err.println(e2);
                }
                socket.close();
            } catch (Exception e3) {
                this.status = 1;
                if (SetupWizard.debugLevel > 0) {
                    System.err.println(e3);
                }
                socket.close();
            }
            return ifindex;
        } catch (Throwable th) {
            socket.close();
            throw th;
        }
    }

    public int GetSupportAuthMethod(Printer dev) {
        int stat = 0;
        varbind[] req = new varbind[4];
        DatagramSocket socket = null;
        int ind = 0 + 1;
        req[0] = new varbind("1.3.6.1.2.1.2.2.1.6.1", dev.getValue("1.3.6.1.2.1.2.2.1.6.1"));
        int ind2 = ind + 1;
        req[ind] = new varbind("1.3.6.1.4.1.2435.2.4.3.100.1.1.3.0");
        int ind3 = ind2 + 1;
        req[ind2] = new varbind("1.3.6.1.4.1.2435.2.4.3.100.1.1.5.0");
        int i = ind3 + 1;
        req[ind3] = new varbind("1.3.6.1.4.1.2435.2.4.3.100.1.1.7.0");
        this.destination = "255.255.255.255";
        boolean findok = false;
        try {
            try {
                byte[] encodePacket = encGetPacket(req);
                DatagramSocket socket2 = new DatagramSocket();
                String myMac = dev.getValue("1.3.6.1.2.1.2.2.1.6.1").toString();
                if (DemoMode.isConnectionSimulated()) {
                    dev.set(Printer.fromVarbinds(dummySupportAuthMethod(socket2)).getVarbinds());
                } else {
                    setTimeout(ResTimeout);
                    for (int i2 = 0; i2 < ResRetry && !findok; i2++) {
                        long nowTime = System.currentTimeMillis();
                        long endTime = nowTime + ResTimeout;
                        send(socket2, this.destination, encodePacket);
                        while (true) {
                            if (nowTime >= endTime || findok) {
                                break;
                            }
                            varbind[] response = receive(socket2);
                            if (response != null) {
                                Printer resDev = Printer.fromVarbinds(response);
                                String targMac = resDev.getValue("1.3.6.1.2.1.2.2.1.6.1").toString();
                                if (targMac.equals(myMac)) {
                                    dev.set(resDev.getVarbinds());
                                    stat = 1;
                                    findok = true;
                                    break;
                                }
                            }
                            nowTime = System.currentTimeMillis();
                        }
                    }
                }
                socket2.close();
            } catch (OutOfMemoryError e) {
                if (SetupWizard.debugLevel > 0) {
                    System.err.println(e);
                }
                new MessageDialog("Out of memory Device:GetBroadcast()");
                socket.close();
            } catch (SocketException e2) {
                stat = 1;
                if (SetupWizard.debugLevel > 0) {
                    System.err.println(e2);
                }
                socket.close();
            } catch (Exception e3) {
                stat = 1;
                if (SetupWizard.debugLevel > 0) {
                    System.err.println(e3);
                }
                socket.close();
            }
            return stat;
        } catch (Throwable th) {
            socket.close();
            throw th;
        }
    }

    public void GetSupportAuthList(Printer dev) throws NumberFormatException {
        int enccnt = Integer.parseInt(dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.1.1.3.0").toString());
        int authcnt = Integer.parseInt(dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.1.1.5.0").toString());
        int eapcnt = Integer.parseInt(dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.1.1.7.0").toString());
        varbind[] req = new varbind[enccnt + authcnt + eapcnt + 1];
        DatagramSocket socket = null;
        int ind = 0 + 1;
        req[0] = new varbind("1.3.6.1.2.1.2.2.1.6.1", dev.getValue("1.3.6.1.2.1.2.2.1.6.1"));
        for (int i = 0; i < enccnt; i++) {
            String indstr = Integer.toString(i + 1, 10);
            int i2 = ind;
            ind++;
            req[i2] = new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.1.4.1.4.").append(indstr).toString());
        }
        for (int i3 = 0; i3 < authcnt; i3++) {
            String indstr2 = Integer.toString(i3 + 1, 10);
            int i4 = ind;
            ind++;
            req[i4] = new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.1.6.1.4.").append(indstr2).toString());
        }
        for (int i5 = 0; i5 < eapcnt; i5++) {
            String indstr3 = Integer.toString(i5 + 1, 10);
            int i6 = ind;
            ind++;
            req[i6] = new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.1.8.1.4.").append(indstr3).toString());
        }
        this.destination = "255.255.255.255";
        boolean findok = false;
        try {
            try {
                try {
                    try {
                        byte[] encodePacket = encGetPacket(req);
                        DatagramSocket socket2 = new DatagramSocket();
                        String myMac = dev.getValue("1.3.6.1.2.1.2.2.1.6.1").toString();
                        if (DemoMode.isConnectionSimulated()) {
                            dev.set(Printer.fromVarbinds(dummySupportAuthList(socket2, authcnt, enccnt, eapcnt)).getVarbinds());
                        } else {
                            setTimeout(ResTimeout);
                            for (int i7 = 0; i7 < ResRetry && !findok; i7++) {
                                long nowTime = System.currentTimeMillis();
                                long endTime = nowTime + ResTimeout;
                                send(socket2, this.destination, encodePacket);
                                while (true) {
                                    if (nowTime >= endTime || findok) {
                                        break;
                                    }
                                    varbind[] response = receive(socket2);
                                    if (response != null) {
                                        Printer resDev = Printer.fromVarbinds(response);
                                        String targMac = resDev.getValue("1.3.6.1.2.1.2.2.1.6.1").toString();
                                        if (targMac.equals(myMac)) {
                                            dev.set(resDev.getVarbinds());
                                            findok = true;
                                            break;
                                        }
                                    }
                                    nowTime = System.currentTimeMillis();
                                }
                            }
                        }
                        socket2.close();
                    } catch (SocketException e) {
                        this.status = 1;
                        if (SetupWizard.debugLevel > 0) {
                            System.err.println(e);
                        }
                        socket.close();
                    }
                } catch (Exception e2) {
                    this.status = 1;
                    if (SetupWizard.debugLevel > 0) {
                        System.err.println(e2);
                    }
                    socket.close();
                }
            } catch (OutOfMemoryError e3) {
                if (SetupWizard.debugLevel > 0) {
                    System.err.println(e3);
                }
                new MessageDialog("Out of memory Device:GetBroadcast()");
                socket.close();
            }
        } catch (Throwable th) {
            socket.close();
            throw th;
        }
    }

    private void addOffset(Printer resdev, String index) throws NumberFormatException {
        int indval = Integer.parseInt(index);
        AsnObject obj = this.dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.1.11.10.0");
        if (obj != null) {
            int count = Integer.decode(this.dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.1.11.10.0").toString()).intValue();
            AsnObject lanname = resdev.getValue(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.2.").append(index).toString());
            resdev.removeVarbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.2.").append(index).toString());
            resdev.set(new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.2.").append(Integer.toString(indval + count)).toString(), lanname));
            AsnObject lanmmode = resdev.getValue(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.3.").append(index).toString());
            resdev.removeVarbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.3.").append(index).toString());
            resdev.set(new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.3.").append(Integer.toString(indval + count)).toString(), lanmmode));
            AsnObject commmode = resdev.getValue(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.4.").append(index).toString());
            resdev.removeVarbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.4.").append(index).toString());
            resdev.set(new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.4.").append(Integer.toString(indval + count)).toString(), commmode));
            AsnObject lanchannel = resdev.getValue(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.5.").append(index).toString());
            resdev.removeVarbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.5.").append(index).toString());
            resdev.set(new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.5.").append(Integer.toString(indval + count)).toString(), lanchannel));
            AsnObject powerlevel = resdev.getValue(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.6.").append(index).toString());
            resdev.removeVarbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.6.").append(index).toString());
            resdev.set(new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.6.").append(Integer.toString(indval + count)).toString(), powerlevel));
            AsnObject authmode = resdev.getValue(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.7.").append(index).toString());
            resdev.removeVarbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.7.").append(index).toString());
            resdev.set(new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.7.").append(Integer.toString(indval + count)).toString(), authmode));
            AsnObject encmode = resdev.getValue(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.8.").append(index).toString());
            resdev.removeVarbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.8.").append(index).toString());
            resdev.set(new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.11.11.1.8.").append(Integer.toString(indval + count)).toString(), encmode));
            if (SetupWizard.debugLevel > 2) {
                resdev.printVars();
            }
        }
    }

    private boolean SendFindCommand(Printer dev) {
        int comlen;
        varbind[] req = new varbind[2];
        DatagramSocket socket = null;
        byte[] cmd = new byte[39];
        if (this.netAddName == null) {
            int comlen2 = 0 + 1;
            cmd[0] = 49;
            comlen = comlen2 + 1;
            cmd[comlen2] = 58;
        } else {
            int comlen3 = 0 + 1;
            cmd[0] = 50;
            int comlen4 = comlen3 + 1;
            cmd[comlen3] = 58;
            byte[] namebyte = this.netAddName.getBytes();
            for (byte b : namebyte) {
                int i = comlen4;
                comlen4++;
                cmd[i] = b;
            }
            if (this.netAddAdhoc) {
                int i2 = comlen4;
                int comlen5 = comlen4 + 1;
                cmd[i2] = 59;
                comlen = comlen5 + 1;
                cmd[comlen5] = 2;
                if (this.netAddCh >= 0) {
                    int comlen6 = comlen + 1;
                    cmd[comlen] = 59;
                    comlen = comlen6 + 1;
                    cmd[comlen6] = (byte) this.netAddCh;
                }
            } else {
                int i3 = comlen4;
                int comlen7 = comlen4 + 1;
                cmd[i3] = 59;
                comlen = comlen7 + 1;
                cmd[comlen7] = 1;
            }
        }
        byte[] newcmd = new byte[comlen];
        for (int i4 = 0; i4 < comlen; i4++) {
            newcmd[i4] = cmd[i4];
        }
        int ind = 0 + 1;
        req[0] = new varbind("1.3.6.1.4.1.2435.2.4.3.1.101.1.0", dev.getValue("1.3.6.1.2.1.2.2.1.6.1"));
        int i5 = ind + 1;
        req[ind] = new varbind("1.3.6.1.4.1.2435.2.4.3.100.1.11.2.0", new AsnOctets(newcmd));
        this.destination = "255.255.255.255";
        boolean findok = false;
        try {
            try {
                byte[] encodePacket = encSetPacket(req);
                socket = new DatagramSocket();
                if (DemoMode.isConnectionSimulated()) {
                    dummyRecvForSet(socket);
                    findok = true;
                } else {
                    setTimeout(ResTimeout);
                    for (int i6 = 0; i6 < ResRetry && !findok; i6++) {
                        long nowTime = System.currentTimeMillis();
                        long endTime = nowTime + ResTimeout;
                        send(socket, this.destination, encodePacket);
                        while (true) {
                            if (nowTime >= endTime || findok) {
                                break;
                            }
                            varbind[] response = receive(socket);
                            if (response != null && getWhatErr() == 0) {
                                findok = true;
                                this.status = 0;
                                break;
                            }
                            nowTime = System.currentTimeMillis();
                        }
                    }
                }
                if (!findok) {
                    this.status = 1;
                }
                socket.close();
                return true;
            } catch (Exception e) {
                if (!findok) {
                    this.status = 1;
                }
                if (SetupWizard.debugLevel > 0) {
                    System.err.println(e);
                }
                socket.close();
                return true;
            }
        } catch (Throwable th) {
            socket.close();
            throw th;
        }
    }

    private varbind[] dummyRecvForSet(DatagramSocket s) {
        int i = 0 + 1;
        varbind[] ret = {new varbind("1.3.6.1.4.1.2435.2.4.3.1.99.1.0", new AsnInteger(255))};
        return ret;
    }

    private varbind[] dummyRecvForGet(DatagramSocket s) throws NumberFormatException {
        varbind[] ret = new varbind[2];
        int cnt = Integer.parseInt(this.app.conf.get("DummyNetworkCount"));
        String ind = String.valueOf(this.app.currentDevIndex + 1);
        String val = this.app.conf.get(new StringBuilder().append("Ini_ifPhysAddress").append(ind).toString());
        int i = 0 + 1;
        ret[0] = new varbind("1.3.6.1.2.1.2.2.1.6.1", new AsnOctets(val));
        int i2 = i + 1;
        ret[i] = new varbind("1.3.6.1.4.1.2435.2.4.3.100.1.11.10.0", new AsnInteger(cnt));
        return ret;
    }

    private varbind[] dummyRecvForGetEntry(DatagramSocket sock) throws NumberFormatException {
        int cnt = Integer.parseInt(this.app.conf.get("DummyNetworkCount"));
        varbind[] ret = new varbind[8 * cnt];
        int i = 0;
        for (int net = 0; net < cnt; net++) {
            String s = new StringBuilder().append(".").append(String.valueOf(net + 1)).toString();
            String n = String.valueOf(net + 1);
            String d = String.valueOf(this.app.currentDevIndex + 1);
            int i2 = i;
            int i3 = i + 1;
            ret[i2] = new varbind(new StringBuilder().append(MyOID.ifPhysAddress).append(s).toString(), new AsnOctets(this.app.conf.get(new StringBuilder().append("Ini_ifPhysAddress").append(d).toString())));
            int i4 = i3 + 1;
            ret[i3] = new varbind(new StringBuilder().append(MyOID.brpsAvailableWLanName).append(s).toString(), new AsnOctets(this.app.conf.get(new StringBuilder().append("Ini_brpsAvailableWLanName").append(n).toString())));
            int i5 = i4 + 1;
            ret[i4] = new varbind(new StringBuilder().append(MyOID.brpsAvailableWLanMode).append(s).toString(), new AsnInteger(Integer.parseInt(this.app.conf.get(new StringBuilder().append("Ini_brpsAvailableWLanMode").append(n).toString()))));
            int i6 = i5 + 1;
            ret[i5] = new varbind(new StringBuilder().append(MyOID.brpsAvailableWLanCommMode).append(s).toString(), new AsnInteger(Integer.parseInt(this.app.conf.get(new StringBuilder().append("Ini_brpsAvailableWLanCommMode").append(n).toString()))));
            int i7 = i6 + 1;
            ret[i6] = new varbind(new StringBuilder().append(MyOID.brpsAvailableWLanChannel).append(s).toString(), new AsnInteger(Integer.parseInt(this.app.conf.get(new StringBuilder().append("Ini_brpsAvailableWLanChannel").append(n).toString()))));
            int i8 = i7 + 1;
            ret[i7] = new varbind(new StringBuilder().append(MyOID.brpsAvailableWLanPowerLevel).append(s).toString(), new AsnInteger(Integer.parseInt(this.app.conf.get(new StringBuilder().append("Ini_brpsAvailableWLanPowerLevel").append(n).toString()))));
            int i9 = i8 + 1;
            ret[i8] = new varbind(new StringBuilder().append(MyOID.brpsAvailableWLanAuthMode).append(s).toString(), new AsnInteger(Integer.parseInt(this.app.conf.get(new StringBuilder().append("Ini_brpsAvailableWLanAuthMode").append(n).toString()))));
            i = i9 + 1;
            ret[i9] = new varbind(new StringBuilder().append(MyOID.brpsAvailableWLanEncryptMode).append(s).toString(), new AsnInteger(Integer.parseInt(this.app.conf.get(new StringBuilder().append("Ini_brpsAvailableWLanEncryptMode").append(n).toString()))));
        }
        return ret;
    }

    private varbind[] dummyMultiIFCount(DatagramSocket sock) {
        if (this.app.conf.get("DummyMultiIF").equalsIgnoreCase("YES")) {
            String ind = String.valueOf(this.app.currentDevIndex + 1);
            String val = this.app.conf.get(new StringBuilder().append("Ini_ifPhysAddress").append(ind).toString());
            varbind[] ret = {new varbind("1.3.6.1.2.1.2.2.1.6.1", new AsnOctets(val)), new varbind("1.3.6.1.4.1.2435.2.4.4.1240.1.1.0", new AsnInteger(1)), new varbind("1.3.6.1.4.1.2435.2.4.4.1240.1.4.0", new AsnInteger(Integer.parseInt(this.app.conf.get("MultiIFCount"))))};
            return ret;
        }
        return null;
    }

    private varbind[] dummyMultiIFSupported(DatagramSocket sock) {
        String ind = String.valueOf(this.app.currentDevIndex + 1);
        String val = this.app.conf.get(new StringBuilder().append("Ini_ifPhysAddress").append(ind).toString());
        varbind[] ret = {new varbind("1.3.6.1.2.1.2.2.1.6.1", new AsnOctets(val)), new varbind("1.3.6.1.4.1.2435.2.4.4.1240.1.1.0", new AsnInteger(1))};
        return ret;
    }

    private varbind[] dummyMultiIFinfo(DatagramSocket sock, int n) {
        int i;
        varbind[] ret = new varbind[1 + (3 * n)];
        String ind = String.valueOf(this.app.currentDevIndex + 1);
        String val = this.app.conf.get(new StringBuilder().append("Ini_ifPhysAddress").append(ind).toString());
        int i2 = 0 + 1;
        ret[0] = new varbind("1.3.6.1.2.1.2.2.1.6.1", new AsnOctets(val));
        for (int j = 0; j < n; j++) {
            String index = Integer.toString(j + 1);
            if (this.app.conf.get("MultiIFWLanIndex").equals(new StringBuilder().append(".").append(index).toString())) {
                int i3 = i2;
                i = i2 + 1;
                ret[i3] = new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.4.1240.1.5.1.2.").append(index).toString(), new AsnInteger(2));
            } else {
                int i4 = i2;
                i = i2 + 1;
                ret[i4] = new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.4.1240.1.5.1.2.").append(index).toString(), new AsnInteger(0));
            }
            int i5 = i;
            int i6 = i + 1;
            ret[i5] = new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.4.1240.5.2.1.1.1.").append(index).toString(), new AsnOctets(this.app.conf.get("Ini_brpsTCPIPAddress1")));
            i2 = i6 + 1;
            ret[i6] = new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.4.1240.5.2.1.1.2.").append(index).toString(), new AsnOctets(this.app.conf.get("Ini_brpsTCPIPSubnetMask1")));
        }
        return ret;
    }

    private varbind[] dummySupportAuthMethod(DatagramSocket sock) {
        varbind[] ret = new varbind[4];
        String ind = String.valueOf(this.app.currentDevIndex + 1);
        String val = this.app.conf.get(new StringBuilder().append("Ini_ifPhysAddress").append(ind).toString());
        int i = 0 + 1;
        ret[0] = new varbind("1.3.6.1.2.1.2.2.1.6.1", new AsnOctets(val));
        int i2 = i + 1;
        ret[i] = new varbind("1.3.6.1.4.1.2435.2.4.3.100.1.1.5.0", new AsnInteger(6));
        int i3 = i2 + 1;
        ret[i2] = new varbind("1.3.6.1.4.1.2435.2.4.3.100.1.1.3.0", new AsnInteger(4));
        int i4 = i3 + 1;
        ret[i3] = new varbind("1.3.6.1.4.1.2435.2.4.3.100.1.1.7.0", new AsnInteger(5));
        return ret;
    }

    private varbind[] dummySupportAuthList(DatagramSocket sock, int authcnt, int enccnt, int eapcnt) {
        varbind[] ret = new varbind[authcnt + enccnt + eapcnt + 1];
        String devind = String.valueOf(this.app.currentDevIndex + 1);
        String val = this.app.conf.get(new StringBuilder().append("Ini_ifPhysAddress").append(devind).toString());
        int i = 0 + 1;
        ret[0] = new varbind("1.3.6.1.2.1.2.2.1.6.1", new AsnOctets(val));
        for (int j = 0; j < authcnt; j++) {
            String ind = String.valueOf(j + 1);
            if ((j >= 0 && j <= 2) || j == 7) {
                int i2 = i;
                i++;
                ret[i2] = new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.1.6.1.4.").append(ind).toString(), new AsnInteger(1));
            } else {
                int i3 = i;
                i++;
                ret[i3] = new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.1.6.1.4.").append(ind).toString(), new AsnInteger(0));
            }
        }
        for (int j2 = 0; j2 < enccnt; j2++) {
            String ind2 = String.valueOf(j2 + 1);
            if (j2 >= 0 && j2 <= 4) {
                int i4 = i;
                i++;
                ret[i4] = new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.1.4.1.4.").append(ind2).toString(), new AsnInteger(1));
            } else {
                int i5 = i;
                i++;
                ret[i5] = new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.1.4.1.4.").append(ind2).toString(), new AsnInteger(0));
            }
        }
        // EAP methods loop (was missing, causing NPE)
        for (int j3 = 0; j3 < eapcnt; j3++) {
            String ind3 = String.valueOf(j3 + 1);
            int i6 = i;
            i++;
            ret[i6] = new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.1.1.8.1.4.").append(ind3).toString(), new AsnInteger(0));
        }
        return ret;
    }

    private varbind[] dummyNetSearchWait(DatagramSocket sock) {
        String ind = String.valueOf(this.app.currentDevIndex + 1);
        String val = this.app.conf.get(new StringBuilder().append("Ini_ifPhysAddress").append(ind).toString());
        varbind[] ret = {new varbind("1.3.6.1.2.1.2.2.1.6.1", new AsnOctets(val)), new varbind("1.3.6.1.4.1.2435.2.4.3.100.1.11.3.0", new AsnInteger(10))};
        return ret;
    }
}
