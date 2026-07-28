package defpackage;

import java.util.HashMap;
import java.util.Map;

/* loaded from: SetupWizard.jar:Printer.class */
public class Printer {
    Map<String, varbind> paramVarbinds = new HashMap<>();
    boolean isSecuredWirelessNetwork = false;
    int multiIFIndex = -1;
    String[] WEPKey = new String[4];
    String NetKey;
    String EapID;
    String EapPW;

    /**
     * Factory method to create a Printer from SNMP varbinds.
     * @param vbs Array of varbinds from SNMP response
     * @return Printer instance, or null if response contains AsnNull
     */
    public static Printer fromVarbinds(varbind[] vbs) {
        if (vbs == null || vbs.length == 0) {
            return null;
        }
        String s = vbs[0].getValue().toString();
        if (s.equals("AsnNull")) {
            return null;
        }
        Printer dev = new Printer();
        dev.set(vbs);
        return dev;
    }

    void set(varbind vb) {
        try {
            this.paramVarbinds.put(vb.getOid().toString(), vb);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void set(varbind[] vbs) {
        for (varbind varbindVar : vbs) {
            set(varbindVar);
        }
    }

    void set() {
        addVarbind("1.3.6.1.4.1.2435.2.4.3.1.99.1.0");
        addVarbind("1.3.6.1.2.1.1.5.0");
        addVarbind("1.3.6.1.4.1.2435.2.4.3.1240.5.2.3.0");
        addVarbind("1.3.6.1.4.1.2435.2.4.3.1240.5.2.4.0");
        addVarbind("1.3.6.1.2.1.2.2.1.6.1");
        addVarbind("1.3.6.1.2.1.25.3.2.1.3.1");
        addVarbind("1.3.6.1.2.1.1.6.0");
        addVarbind("1.3.6.1.4.1.2435.2.4.3.100.11.1.1.0");
        addVarbind("1.3.6.1.4.1.2435.2.4.3.100.1.11.1.0");
        addVarbind("1.3.6.1.4.1.2435.2.4.3.100.1.1.1.0");
        addVarbind("1.3.6.1.4.1.2435.2.4.3.100.1.1.2.0");
    }

    void addVarbind(String Oid) {
        varbind element = new varbind(Oid);
        try {
            this.paramVarbinds.put(Oid, element);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void removeVarbind(String Oid) {
        if (this.paramVarbinds.containsKey(Oid)) {
            this.paramVarbinds.remove(Oid);
        }
    }

    AsnObject getValue(String Oid) {
        varbind element = (varbind) this.paramVarbinds.get(Oid);
        if (element != null) {
            return element.getValue();
        }
        return null;
    }

    varbind getVarbind(String Oid) {
        return this.paramVarbinds.get(Oid);
    }

    varbind[] getVarbinds() {
        return this.paramVarbinds.values().toArray(new varbind[0]);
    }

    void setVarbind(String Oid, AsnObject val) {
        varbind element = new varbind(Oid, val);
        this.paramVarbinds.remove(Oid);
        try {
            this.paramVarbinds.put(Oid, element);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    int getSize() {
        return this.paramVarbinds.size();
    }

    public void printVars() {
        for (varbind v : this.paramVarbinds.values()) {
            System.err.println(v.toString());
        }
    }
}
