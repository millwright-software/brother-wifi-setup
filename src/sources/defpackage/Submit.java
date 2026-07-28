package defpackage;

import java.net.DatagramSocket;
import java.util.ArrayList;
import javax.swing.JDialog;
import javax.swing.JProgressBar;
import javax.swing.SwingWorker;

/* loaded from: SetupWizard.jar:Submit.class */
public class Submit extends AbstractCommunication {
    static final int SubStatusNoErr = 0;
    static final int SubStatusConfigErr = 1;
    static final int SubStatusCommErr = 2;
    static final int SubStatusCancel = 3;
    static int ResTimeout = 2000;
    static int ResRetry = 3;
    static int[] BarStep = {0};
    Printer dev;
    SetupWiz app;
    JDialog parent;
    JProgressBar bar;
    SwingWorker<Integer, Void> worker;
    int status;

    Submit(JDialog par, JProgressBar b) {
        this.parent = par;
        this.bar = b;
    }

    public void SetResTimeout(int timeout) {
        ResTimeout = timeout;
    }

    public void SetResRetry(int n) {
        ResRetry = n;
    }

    public void StartSubmit(SetupWiz app, Printer d) {
        this.app = app;
        this.dev = d;
        this.status = 0;
        BarStep[0] = (ResTimeout * ResRetry) / 100;
        this.bar.setMinimum(0);
        this.bar.setMaximum(BarStep[0]);
        this.bar.setValue(0);

        ProgressBarAnimator animator = new ProgressBarAnimator();
        animator.startProgress(this.bar);

        this.worker = new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws Exception {
                if (!isCancelled()) {
                    SendConfig();
                    Thread.sleep(500L);
                    bar.setValue(BarStep[0]);
                }
                return status;
            }

            @Override
            protected void done() {
                animator.stopProgress();
                bar.setValue(0);
                try {
                    Thread.sleep(50L);
                } catch (Exception e) {
                }
                parent.hide();
            }
        };
        this.worker.execute();
    }

    public void StopSubmit() {
        this.status = 3;
        if (this.worker != null) {
            this.worker.cancel(true);
        }
    }

    public int getStatus() {
        return this.status;
    }

    public void SendConfig() {
        DatagramSocket socket = null;
        ArrayList vars = new ArrayList();
        try {
            vars.add(new varbind(MyOID.brMultiIFInterfaceEnable_Wired, new AsnInteger(0)));
            vars.add(new varbind(MyOID.brMultiIFInterfaceEnable_Wireless, new AsnInteger(1)));
            String mindex = this.dev.multiIFIndex < 0 ? ".0" : new StringBuilder().append(".").append(Integer.toString(this.dev.multiIFIndex + 1)).toString();
            vars.add(new varbind("1.3.6.1.4.1.2435.2.4.3.1.101.1.0", this.dev.getValue("1.3.6.1.2.1.2.2.1.6.1")));
            int dot11bit = ((AsnInteger) this.dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.1.1.1.0")).getValue();
            if ((dot11bit & 10) != 0) {
                vars.add(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.1.2.0", (AsnInteger) this.dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.1.2.0")));
            }
            vars.add(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.1.3.0", (AsnOctets) this.dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.1.3.0")));
            vars.add(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.1.4.0", (AsnInteger) this.dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.1.4.0")));
            if (((AsnInteger) this.dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.1.4.0")).getValue() >= 2) {
                vars.add(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.1.5.0", (AsnInteger) this.dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.1.5.0")));
            }
            vars.add(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.11.0", (AsnInteger) this.dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.11.11.0")));
            vars.add(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.1.0", (AsnInteger) this.dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.11.1.0")));
            int auth = Sequence.getAuthMode(this.app, this.dev);
            int enc = Sequence.getEncMode(this.app, this.dev);
            Sequence.getEapMode(this.app, this.dev);
            if ((auth == 2 && enc == 1) || enc == 2) {
                int wepind = ((AsnInteger) this.dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.11.101.11.1.1.0")).getValue();
                vars.add(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.101.1.0", new AsnInteger(wepind)));
                String wepindstr = String.valueOf(wepind);
                vars.add(new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.11.11.101.11.1.2.").append(wepindstr).toString(), (AsnInteger) this.dev.getValue(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.11.11.101.11.1.2.").append(wepindstr).toString())));
                vars.add(new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.11.11.101.11.1.3.").append(wepindstr).toString(), (AsnInteger) this.dev.getValue(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.11.11.101.11.1.3.").append(wepindstr).toString())));
                vars.add(new varbind(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.11.11.101.11.1.4.").append(wepindstr).toString(), (AsnOctets) this.dev.getValue(new StringBuilder().append("1.3.6.1.4.1.2435.2.4.3.100.11.11.101.11.1.4.").append(wepindstr).toString())));
            } else if ((enc == 3 || enc == 4) && auth != 8 && auth != 9 && auth != 10 && auth != 11) {
                vars.add(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.102.1.0", (AsnOctets) this.dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.11.102.1.0")));
            } else if (auth >= 7) {
                vars.add(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.13.0", (AsnOctets) this.dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.11.13.0")));
                vars.add(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.14.0", (AsnOctets) this.dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.11.14.0")));
            }
            vars.add(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.21.0", (AsnInteger) this.dev.getValue("1.3.6.1.4.1.2435.2.4.3.100.11.11.21.0")));
            if (this.dev.multiIFIndex < 0) {
                vars.add(new varbind("1.3.6.1.4.1.2435.2.4.3.1240.5.2.6.0", (AsnInteger) this.dev.getValue("1.3.6.1.4.1.2435.2.4.3.1240.5.2.6.0")));
                if (((AsnInteger) this.dev.getValue("1.3.6.1.4.1.2435.2.4.3.1240.5.2.6.0")).getValue() != 0) {
                    vars.add(new varbind("1.3.6.1.4.1.2435.2.4.3.1240.5.2.3.0", (AsnOctets) this.dev.getValue("1.3.6.1.4.1.2435.2.4.3.1240.5.2.3.0")));
                    vars.add(new varbind("1.3.6.1.4.1.2435.2.4.3.1240.5.2.4.0", (AsnOctets) this.dev.getValue("1.3.6.1.4.1.2435.2.4.3.1240.5.2.4.0")));
                    vars.add(new varbind("1.3.6.1.4.1.2435.2.4.3.1240.5.2.5.0", (AsnOctets) this.dev.getValue("1.3.6.1.4.1.2435.2.4.3.1240.5.2.5.0")));
                }
                vars.add(new varbind("1.3.6.1.4.1.2435.2.4.3.1240.5.2.12.0", this.dev.getValue("1.3.6.1.2.1.2.2.1.6.1")));
            } else {
                vars.add(new varbind(new StringBuilder().append(MyOID.brMultiIFTCPIPMethod).append(mindex).toString(), (AsnInteger) this.dev.getValue("1.3.6.1.4.1.2435.2.4.3.1240.5.2.6.0")));
                if (((AsnInteger) this.dev.getValue("1.3.6.1.4.1.2435.2.4.3.1240.5.2.6.0")).getValue() != 0) {
                    vars.add(new varbind(new StringBuilder().append(MyOID.brMultiIFTCPIPAddress).append(mindex).toString(), (AsnOctets) this.dev.getValue("1.3.6.1.4.1.2435.2.4.3.1240.5.2.3.0")));
                    vars.add(new varbind(new StringBuilder().append(MyOID.brMultiIFTCPIPSubnetMask).append(mindex).toString(), (AsnOctets) this.dev.getValue("1.3.6.1.4.1.2435.2.4.3.1240.5.2.4.0")));
                    vars.add(new varbind(new StringBuilder().append(MyOID.brMultiIFTCPIPGateway).append(mindex).toString(), (AsnOctets) this.dev.getValue("1.3.6.1.4.1.2435.2.4.3.1240.5.2.5.0")));
                }
                vars.add(new varbind("1.3.6.1.4.1.2435.2.4.3.1240.5.2.12.0", this.dev.getValue("1.3.6.1.2.1.2.2.1.6.1")));
            }
        } catch (Exception e) {
            this.status = 1;
        }
        varbind[] req = new varbind[vars.size()];
        for (int i = 0; i < vars.size(); i++) {
            req[i] = (varbind) vars.get(i);
        }
        if (SetupWizard.debugLevel > 0) {
            System.err.println("Submit settings");
            for (int i2 = 0; i2 < req.length; i2++) {
                String oid = req[i2].getOid().toString();
                AsnObject val = req[i2].getValue();
                String valstr = val == null ? "(null)" : val.toString();
                System.err.println(new StringBuilder().append(oid).append(" : ").append(valstr).toString());
            }
        }
        this.destination = "255.255.255.255";
        try {
            try {
                byte[] encodePacket = encSetPacket(req);
                DatagramSocket socket2 = new DatagramSocket();
                if (DemoMode.isConnectionSimulated()) {
                    dummyRecv(socket2);
                } else {
                    setTimeout(ResTimeout);
                    long nowTime = System.currentTimeMillis();
                    long endTime = nowTime + ResTimeout;
                    send(socket2, this.destination, encodePacket);
                    while (true) {
                        if (nowTime >= endTime || 0 == 1) {
                            break;
                        }
                        varbind[] response = receive(socket2);
                        if (response != null && getWhatErr() == 0) {
                            this.status = 0;
                            break;
                        }
                        nowTime = System.currentTimeMillis();
                    }
                }
                socket2.close();
            } catch (Exception e2) {
                if (0 == 0) {
                    this.status = 2;
                }
                if (MyUtility.debug == 1) {
                    e2.printStackTrace();
                }
                socket.close();
            }
            if (getWhatErr() > 0) {
            }
        } catch (Throwable th) {
            socket.close();
            throw th;
        }
    }

    private varbind[] dummyRecv(DatagramSocket s) {
        int i = 0 + 1;
        varbind[] ret = {new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.11.23.0", new AsnInteger(1))};
        return ret;
    }
}
