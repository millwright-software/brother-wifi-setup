package defpackage;

import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import javax.swing.JDialog;
import javax.swing.JProgressBar;
import javax.swing.JTable;
import javax.swing.SwingWorker;

/* loaded from: SetupWizard.jar:Device.class */
public class Device extends AbstractCommunication {
    static final int DevStatusNoErr = 0;
    static final int DevStatusCommErr = 1;
    static final int DevStatusCancel = 2;
    static final int NifInvalLocalErr = 10;
    static final int NifAddrErr = 11;
    static int ResTimeout = 2000;
    static int SCTimeout = 80000;
    static int IPAddrTimeout = 1000;
    static int ResRetry = 3;
    static int[] BarStep = {0, 0, 0, 0};
    int status;
    SetupWiz app;
    JDialog parent;
    JProgressBar bar;
    DeviceListModel model;
    JTable table;
    SwingWorker<Void, Void> worker;
    ArrayList prnlist = new ArrayList();
    int dumcnt;

    Device(SetupWiz app, JDialog parent, JProgressBar bar) {
        this.app = app;
        this.parent = parent;
        this.bar = bar;
    }

    public void SetResTimeout(int timeout) {
        ResTimeout = timeout;
    }

    public void SetRetryCount(int count) {
        ResRetry = count;
    }

    public void SetSCTimeout(int timeout) {
        SCTimeout = timeout * 1000;
    }

    public int getStatus() {
        return this.status;
    }

    public void StartSearch(DeviceListModel list, JTable table) {
        this.bar.setMinimum(0);
        BarStep[0] = SCTimeout / 100;
        BarStep[1] = BarStep[0] + (IPAddrTimeout / 100);
        BarStep[2] = BarStep[1] + ((ResTimeout * ResRetry) / 100);
        BarStep[3] = BarStep[2] + ((ResTimeout * ResRetry) / 100);
        this.bar.setMaximum(BarStep[3]);
        this.bar.setValue(0);
        this.status = 0;
        this.model = list;
        this.table = table;

        ProgressBarAnimator animator = new ProgressBarAnimator();
        animator.startProgress(this.bar);

        this.worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                String myaddr;
                boolean niferr = false;
                if (!isCancelled()) {
                    while (prnlist.size() > 0) {
                        prnlist.remove(0);
                    }
                    if (!DemoMode.isConnectionSimulated()) {
                        bar.setValue(BarStep[0]);
                        try {
                            myaddr = app.conf.convertToString(InetAddress.getLocalHost());
                        } catch (UnknownHostException e) {
                            myaddr = "0.0.0.0";
                        }
                        app.conf.set("MyAddress", myaddr);
                        try {
                            app.nif = new NetIF();
                            app.nif.SetResTimeout(Integer.parseInt(app.conf.get("SNMPResponseTimeOut")));
                            app.nif.SetRetryCount(Integer.parseInt(app.conf.get("SNMPRetryCount")));
                            if (!app.conf.isValidMyAddress(app.conf.get("MyAddress"))) {
                                status = 10;
                                niferr = true;
                            } else if (app.nif.size() > 1) {
                                app.bindaddr = app.nif.getValidInterface(bar);
                                if (app.bindaddr == null) {
                                    status = 11;
                                    niferr = true;
                                }
                            }
                        } catch (UnknownHostException e) {
                            status = 10;
                            niferr = true;
                        }
                    }
                    bar.setValue(BarStep[1]);
                    if (!niferr) {
                        GetBroadcast();
                    }
                    bar.setValue(BarStep[3]);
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
                    if (SetupWizard.debugLevel > 0) {
                        System.err.println(e);
                    }
                }
                RefleshDevice();
                if (prnlist.size() > 0) {
                    app.currentDevice = (Printer) prnlist.get(0);
                }
                parent.hide();
            }
        };
        this.worker.execute();
    }

    public void StopSearch() {
        if (this.worker != null) {
            this.worker.cancel(true);
        }
    }

    public void RefleshDevice() {
        int i = 0;
        try {
            this.model.removeAll();
            i = 0;
            while (i < this.prnlist.size()) {
                Printer prn = (Printer) this.prnlist.get(i);
                this.model.addRow(getSetForTable(i, prn));
                i++;
            }
        } catch (Exception e) {
            if (SetupWizard.debugLevel > 0) {
                System.err.println(e);
            }
        } catch (OutOfMemoryError e2) {
            if (SetupWizard.debugLevel > 0) {
                System.err.println(e2);
            }
            new MessageDialog(new StringBuilder().append("Out of memory Device:RefleshDevice() at ").append(String.valueOf(i)).toString());
        }
        if (this.model.getRowCount() <= 0) {
            this.app.contents[1].p03jButton1.setEnabled(false);
        } else {
            this.table.setRowSelectionInterval(0, 0);
            this.app.contents[1].p03jButton1.setEnabled(true);
        }
    }

    String[] getSetForTable(int row, Printer dv) {
        String tempString;
        String[] str = new String[5];
        str[0] = MyUtility.getDecodedString((AsnOctets) dv.getValue("1.3.6.1.2.1.1.5.0"), this.app.conf.get("CharacterSet"));
        int index = 0 + 1;
        String tempString2 = dv.getValue("1.3.6.1.4.1.2435.2.4.3.1240.5.2.3.0").toString();
        String addrstr = new StringBuilder().append(tempString2).append("/").append(dv.getValue("1.3.6.1.4.1.2435.2.4.3.1240.5.2.4.0").toString()).toString();
        if (isSet(addrstr)) {
            str[index] = tempString2;
        } else {
            str[index] = this.app.message.getMessage("WS03020130");
        }
        int index2 = index + 1;
        str[index2] = dv.getValue("1.3.6.1.2.1.2.2.1.6.1").toString();
        if (str[index2].substring(0, 2).equals("0x")) {
            str[index2] = str[index2].substring(2, str[index2].length());
        }
        int index3 = index2 + 1;
        String tempString3 = MyUtility.getDecodedString((AsnOctets) dv.getValue("1.3.6.1.2.1.25.3.2.1.3.1"), this.app.conf.get("CharacterSet"));
        if (tempString3.equals("AsnNull")) {
            str[index3] = "";
        } else {
            str[index3] = tempString3;
        }
        int index4 = index3 + 1;
        String charset = this.app.conf.get("CharacterSet");
        if (charset == null || charset.equals("")) {
            tempString = MyUtility.getDecodedString((AsnOctets) dv.getValue("1.3.6.1.2.1.1.6.0"));
        } else {
            tempString = MyUtility.getDecodedString((AsnOctets) dv.getValue("1.3.6.1.2.1.1.6.0"), charset);
        }
        if (tempString.equals("AsnNull")) {
            str[index4] = "";
        } else {
            str[index4] = tempString;
        }
        int i = index4 + 1;
        return str;
    }

    private boolean isSet(String address) {
        String addr;
        String subnet;
        int ind = address.indexOf(47);
        if (ind > 0) {
            addr = address.substring(0, ind);
            subnet = address.substring(ind + 1);
        } else {
            addr = address;
            subnet = "";
        }
        if (addr.equals("192.0.0.192") && subnet.equals("0.0.0.0")) {
            return false;
        }
        Config config = this.app.conf;
        if (Config.isAPIPA(addr) && subnet.equals("255.255.0.0")) {
            Config config2 = this.app.conf;
            if (!Config.isAPIPA(this.app.conf.get("MyAddress"))) {
                return false;
            }
            return true;
        }
        return true;
    }

    public void GetBroadcast() {
        DatagramSocket socket = null;
        this.dumcnt = 0;

        // Demo mode: load mock printers without network
        if (DemoMode.isConnectionSimulated()) {
            try {
                varbind[] data = dummyRecv(null);
                while (data != null) {
                    Printer p = Printer.fromVarbinds(data);
                    if (p != null) this.prnlist.add(p);
                    data = dummyRecv(null);
                }
            } catch (Exception e) {
                if (SetupWizard.debugLevel > 0) System.err.println("Demo mode error: " + e);
            }
            return;
        }

        try {
            try {
                Printer reqDev = new Printer();
                reqDev.set();
                byte[] encodePacket = encGetPacket(reqDev.getVarbinds());
                DatagramSocket socket2 = new DatagramSocket();
                this.destination = "255.255.255.255";
                setTimeout(ResTimeout);
                if (false) {  // Demo mode handled above
                    this.prnlist.add(Printer.fromVarbinds(dummyRecv(socket2)));
                } else {
                    for (int j = 0; j < ResRetry; j++) {
                        long nowTime = System.currentTimeMillis();
                        long endTime = nowTime + ResTimeout;
                        send(socket2, this.destination, encodePacket);
                        while (nowTime < endTime) {
                            varbind[] response = receive(socket2);
                            if (response != null) {
                                Printer resDev = Printer.fromVarbinds(response);
                                if (SetupWizard.debugLevel > 1) {
                                    resDev.printVars();
                                }
                                AsnObject val = resDev.getValue("1.3.6.1.4.1.2435.2.4.3.1.99.1.0");
                                if (val != null) {
                                    int code = Integer.decode(val.toString()).intValue();
                                    if (code == 255) {
                                        String model = this.app.conf.get("model0");
                                        String Mac1 = resDev.getValue("1.3.6.1.2.1.2.2.1.6.1").toString();
                                        if (model.length() != 0) {
                                            String name = resDev.getValue("1.3.6.1.2.1.25.3.2.1.3.1").toString();
                                            int modelind = 0;
                                            while (true) {
                                                String m = this.app.conf.get(new StringBuilder().append("model").append(String.valueOf(modelind)).toString());
                                                if (m.length() == 0) {
                                                    break;
                                                }
                                                if (name.equals(m)) {
                                                    int ci = 0;
                                                    while (ci < this.prnlist.size()) {
                                                        Printer tmpDev = (Printer) this.prnlist.get(ci);
                                                        String Mac2 = tmpDev.getValue("1.3.6.1.2.1.2.2.1.6.1").toString();
                                                        if (Mac1.compareTo(Mac2) == 0) {
                                                            break;
                                                        } else {
                                                            ci++;
                                                        }
                                                    }
                                                    if (ci == this.prnlist.size()) {
                                                        this.prnlist.add(resDev);
                                                        break;
                                                    }
                                                }
                                                modelind++;
                                            }
                                        } else {
                                            int ci2 = 0;
                                            while (ci2 < this.prnlist.size()) {
                                                Printer tmpDev2 = (Printer) this.prnlist.get(ci2);
                                                String Mac22 = tmpDev2.getValue("1.3.6.1.2.1.2.2.1.6.1").toString();
                                                if (Mac1.compareTo(Mac22) == 0) {
                                                    break;
                                                } else {
                                                    ci2++;
                                                }
                                            }
                                            if (ci2 == this.prnlist.size()) {
                                                this.prnlist.add(resDev);
                                            }
                                        }
                                    }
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
            } catch (Exception e2) {
                this.status = 1;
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
        } catch (Throwable th) {
            socket.close();
            throw th;
        }
    }

    private varbind[] dummyRecv(DatagramSocket sock) throws NumberFormatException {
        int cnt = Integer.parseInt(this.app.conf.get("DummyDeviceCount"));
        if (this.dumcnt >= cnt) {
            return null;
        }
        this.dumcnt++;
        varbind[] ret = new varbind[11];
        String n = String.valueOf(this.dumcnt);
        int i = 0 + 1;
        ret[0] = new varbind("1.3.6.1.4.1.2435.2.4.3.1.99.1.0", new AsnInteger(Integer.decode(this.app.conf.get(new StringBuilder().append("Ini_brAdminCapability").append(n).toString())).intValue()));
        int i2 = i + 1;
        ret[i] = new varbind("1.3.6.1.2.1.1.5.0", new AsnOctets(this.app.conf.get(new StringBuilder().append("Ini_sysName").append(n).toString())));
        int i3 = i2 + 1;
        ret[i2] = new varbind("1.3.6.1.4.1.2435.2.4.3.1240.5.2.3.0", new AsnOctets(this.app.conf.get(new StringBuilder().append("Ini_brpsTCPIPAddress").append(n).toString())));
        int i4 = i3 + 1;
        ret[i3] = new varbind("1.3.6.1.4.1.2435.2.4.3.1240.5.2.4.0", new AsnOctets(this.app.conf.get(new StringBuilder().append("Ini_brpsTCPIPSubnetMask").append(n).toString())));
        int i5 = i4 + 1;
        ret[i4] = new varbind("1.3.6.1.2.1.2.2.1.6.1", new AsnOctets(this.app.conf.get(new StringBuilder().append("Ini_ifPhysAddress").append(n).toString())));
        int i6 = i5 + 1;
        ret[i5] = new varbind("1.3.6.1.2.1.25.3.2.1.3.1", new AsnOctets(this.app.conf.get(new StringBuilder().append("Ini_hrDeviceDescr").append(n).toString())));
        int i7 = i6 + 1;
        ret[i6] = new varbind("1.3.6.1.2.1.1.6.0", new AsnOctets(this.app.conf.get(new StringBuilder().append("Ini_sysLocation").append(n).toString())));
        int i8 = i7 + 1;
        ret[i7] = new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.1.1.0", new AsnInteger(Integer.decode(this.app.conf.get(new StringBuilder().append("Ini_brpsWLanAPSetupMode").append(n).toString())).intValue()));
        int i9 = i8 + 1;
        ret[i8] = new varbind("1.3.6.1.4.1.2435.2.4.3.100.1.11.1.0", new AsnInteger(Integer.decode(this.app.conf.get(new StringBuilder().append("Ini_brpsWLanNetSearchSupported").append(n).toString())).intValue()));
        int i10 = i9 + 1;
        ret[i9] = new varbind("1.3.6.1.4.1.2435.2.4.3.100.1.1.1.0", new AsnInteger(Integer.decode(this.app.conf.get(new StringBuilder().append("Ini_brpsWLanDot11Supported").append(n).toString())).intValue()));
        int i11 = i10 + 1;
        ret[i10] = new varbind("1.3.6.1.4.1.2435.2.4.3.100.1.1.2.0", new AsnOctets(this.app.conf.get(new StringBuilder().append("Ini_brpsWLanAvailableChannel").append(n).toString())));
        return ret;
    }
}
