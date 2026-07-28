package defpackage;

import java.net.DatagramSocket;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Enumeration;
import javax.swing.JProgressBar;
import javax.swing.JTable;

/* loaded from: SetupWizard.jar:NetIF.class */
public class NetIF extends AbstractCommunication {
    static int ResTimeout = 2000;
    static int ResRetry = 3;
    ArrayList list = new ArrayList();
    NetIFListModel model;
    JTable table;

    NetIF() throws UnknownHostException {
        try {
            // Use modern NetworkInterface API instead of deprecated getLocalHost()
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            ArrayList<AnInterface> ethernetIfaces = new ArrayList<AnInterface>();
            ArrayList<AnInterface> wifiIfaces = new ArrayList<AnInterface>();
            ArrayList<AnInterface> otherIfaces = new ArrayList<AnInterface>();

            while (interfaces != null && interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();

                // Skip interfaces that are down, loopback, or virtual
                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) {
                    continue;
                }

                // Skip common VPN and virtual interfaces
                String niName = ni.getName().toLowerCase();
                if (niName.startsWith("utun") || niName.startsWith("llw") ||
                    niName.startsWith("awdl") || niName.startsWith("bridge") ||
                    niName.startsWith("lo") || niName.startsWith("gif") ||
                    niName.startsWith("stf") || niName.startsWith("anpi")) {
                    continue;
                }

                // Get IPv4 addresses for this interface
                Enumeration<InetAddress> addresses = ni.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();

                    // Only use IPv4 addresses, skip loopback
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                        String displayName = ni.getDisplayName();
                        String name = ni.getName();
                        AnInterface nif = new AnInterface(this, displayName, name, addr);

                        // Categorize by interface type for smart selection
                        if (niName.startsWith("en0") || niName.contains("ethernet") ||
                            displayName.toLowerCase().contains("ethernet")) {
                            ethernetIfaces.add(nif);
                        } else if (niName.startsWith("en") || displayName.toLowerCase().contains("wi-fi") ||
                                   displayName.toLowerCase().contains("wireless")) {
                            wifiIfaces.add(nif);
                        } else {
                            otherIfaces.add(nif);
                        }
                    }
                }
            }

            // Add interfaces in priority order: Ethernet first (best for setup), then WiFi, then others
            this.list.addAll(ethernetIfaces);
            this.list.addAll(wifiIfaces);
            this.list.addAll(otherIfaces);

            // Fallback to old method if no interfaces found
            if (this.list.isEmpty()) {
                InetAddress in = InetAddress.getLocalHost();
                InetAddress[] all = InetAddress.getAllByName(in.getHostName());
                for (InetAddress inetAddress : all) {
                    if (inetAddress instanceof Inet4Address && !inetAddress.isLoopbackAddress()) {
                        AnInterface nif = new AnInterface(this, "", "", inetAddress);
                        this.list.add(nif);
                    }
                }
            }

            if (SetupWizard.debugLevel > 0) {
                System.err.println("Found " + this.list.size() + " network interface(s)");
                for (int i = 0; i < this.list.size(); i++) {
                    AnInterface ai = (AnInterface) this.list.get(i);
                    System.err.println("  " + i + ": " + ai.getName() + " (" + ai.getDisp() + ") - " + ai.getAddress());
                }
            }
        } catch (SocketException e) {
            if (SetupWizard.debugLevel > 0) {
                System.err.println("SocketException enumerating interfaces: " + e);
            }
            // Fallback to old method
            try {
                InetAddress in = InetAddress.getLocalHost();
                AnInterface nif = new AnInterface(this, "", "", in);
                this.list.add(nif);
            } catch (Exception e2) {
                if (SetupWizard.debugLevel > 0) {
                    System.err.println(e2);
                }
            }
        } catch (Exception e) {
            if (SetupWizard.debugLevel > 0) {
                System.err.println(e);
            }
        } catch (OutOfMemoryError e2) {
            if (SetupWizard.debugLevel > 0) {
                System.err.println(e2);
            }
            new MessageDialog("Out of memory NetIF:NetIF()");
        }
    }

    public void SetResTimeout(int timeout) {
        ResTimeout = timeout;
    }

    public void SetRetryCount(int count) {
        ResRetry = count;
    }

    InetAddress getValidInterface(JProgressBar bar) {
        boolean found = false;
        varbind[] varbindVarArr = new varbind[3];
        DatagramSocket socket = null;
        InetAddress addr = ((AnInterface) this.list.get(0)).getAddress();
        Printer reqDev = new Printer();
        reqDev.set(new varbind("1.3.6.1.4.1.2435.2.4.3.1.99.1.0"));
        reqDev.set(new varbind("1.3.6.1.4.1.2435.2.4.3.100.11.1.3.0"));
        reqDev.set(new varbind("1.3.6.1.4.1.2435.2.4.3.1.1.1.0"));
        byte[] encodePacket = encGetPacket(reqDev.getVarbinds());
        this.destination = "255.255.255.255";
        try {
            try {
                try {
                    DatagramSocket socket2 = new DatagramSocket();
                    if (DemoMode.isConnectionSimulated()) {
                        dummyRecv(socket2);
                    } else {
                        setTimeout(ResTimeout);
                        for (int j = 0; j < ResRetry && !found; j++) {
                            send(socket2, this.destination, encodePacket);
                            long nowTime = System.currentTimeMillis();
                            long endTime = nowTime + ResTimeout;
                            while (true) {
                                if (nowTime >= endTime || found) {
                                    break;
                                }
                                varbind[] response = receive(socket2);
                                if (response != null) {
                                    if (getWhatErr() <= 0) {
                                        Printer resDev = Printer.fromVarbinds(response);
                                        int code = Integer.decode(resDev.getValue("1.3.6.1.4.1.2435.2.4.3.1.99.1.0").toString()).intValue();
                                        if (code == 255) {
                                            found = true;
                                            break;
                                        }
                                    }
                                }
                                nowTime = System.currentTimeMillis();
                            }
                        }
                    }
                    if (socket2 != null) {
                        socket2.close();
                    }
                } catch (OutOfMemoryError e) {
                    if (SetupWizard.debugLevel > 0) {
                        System.err.println(e);
                    }
                    new MessageDialog("Out of memory NetIF:getValidInterface()");
                    if (0 != 0) {
                        socket.close();
                    }
                }
            } catch (Exception e2) {
                if (SetupWizard.debugLevel > 0) {
                    System.err.println(e2);
                }
                if (0 != 0) {
                    socket.close();
                }
            }
            if (found) {
                return addr;
            }
            return null;
        } catch (Throwable th) {
            if (0 != 0) {
                socket.close();
            }
            throw th;
        }
    }

    public void setTable(NetIFListModel model, JTable table) {
        this.model = model;
        this.table = table;
    }

    public void reflesh() {
        if (this.model == null || this.table == null) {
            return;
        }
        this.model.removeAll();
        for (int i = 0; i < this.list.size(); i++) {
            try {
                String[] data = {getName(i), getAddrString(i)};
                this.model.addRow(data);
            } catch (Exception e) {
            }
        }
        this.table.setRowSelectionInterval(0, 0);
    }

    public int size() {
        return this.list.size();
    }

    public String getDisplayName(int index) {
        return ((AnInterface) this.list.get(index)).getDisp();
    }

    public String getName(int index) {
        return ((AnInterface) this.list.get(index)).getName();
    }

    public InetAddress getAddress(int index) {
        return ((AnInterface) this.list.get(index)).getAddress();
    }

    public String getAddrString(int index) {
        return ((AnInterface) this.list.get(index)).getAddress().toString();
    }

    private varbind[] dummyRecv(DatagramSocket s) {
        varbind[] ret = new varbind[3];
        int i = 0 + 1;
        ret[0] = new varbind("1.3.6.1.4.1.2435.2.4.3.1.99.1.0", new AsnInteger(255));
        int i2 = i + 1;
        ret[i] = new varbind("1.3.6.1.2.1.1.5.0", new AsnOctets("BRN_567890"));
        int i3 = i2 + 1;
        ret[i2] = new varbind("1.3.6.1.4.1.2435.2.4.3.1.1.1.0", new AsnInteger(1));
        return ret;
    }

    /* loaded from: SetupWizard.jar:NetIF$AnInterface.class */
    private class AnInterface {
        String disp;
        String name;
        InetAddress addr;
        private final NetIF this$0;

        AnInterface(NetIF netIF, String disp, String name, InetAddress addr) {
            this.this$0 = netIF;
            this.disp = disp;
            this.name = name;
            this.addr = addr;
        }

        String getDisp() {
            return this.disp;
        }

        String getName() {
            return this.name;
        }

        InetAddress getAddress() {
            return this.addr;
        }
    }

    /* loaded from: SetupWizard.jar:NetIF$MySecurity.class */
    private class MySecurity extends SecurityManager {
        private final NetIF this$0;

        private MySecurity(NetIF netIF) {
            this.this$0 = netIF;
        }

        @Override // java.lang.SecurityManager
        public void checkListen(int port) {
        }

        @Override // java.lang.SecurityManager
        public void checkMulticast(InetAddress a) {
        }

        @Override // java.lang.SecurityManager
        public void checkConnect(String s, int i) {
        }
    }
}
