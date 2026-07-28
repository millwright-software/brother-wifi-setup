package defpackage;

import java.io.ByteArrayOutputStream;
import java.util.Enumeration;
import java.util.Vector;

/* loaded from: SetupWizard.jar:BrMessage.class */
public class BrMessage {
    private byte msg_type = -96;
    private int req_id = 0;
    private int errstat = 0;
    private int errind = 0;
    private String community = SnmpContext.Default_Community;
    private Vector reqVarbinds = new Vector();

    public void setTypeAndComm(byte type, String comm) {
        this.msg_type = type;
        this.community = comm;
    }

    public void setAllParam(byte type, int id, String comm) {
        this.msg_type = type;
        this.req_id = id;
        this.community = comm;
    }

    public void addVarbind(String OID) {
        varbind element = new varbind(OID);
        this.reqVarbinds.addElement(element);
    }

    public void addVarbind(varbind element) {
        this.reqVarbinds.addElement(element);
    }

    public void addVarbind(varbind[] elements) {
        for (varbind varbindVar : elements) {
            this.reqVarbinds.addElement(varbindVar);
        }
    }

    public byte[] makePacket() {
        ByteArrayOutputStream bout;
        byte[] encodedPacket = null;
        try {
            Enumeration vbs = this.reqVarbinds.elements();
            AsnSequence asnTopSeq = new AsnSequence();
            asnTopSeq.add(new AsnInteger(0));
            asnTopSeq.add(new AsnOctets(this.community));
            AsnEncoder enc = new AsnEncoder();
            AsnObject asnPduObject = enc.EncodePdu(this.msg_type, this.req_id, this.errstat, this.errind, vbs);
            asnTopSeq.add(asnPduObject);
            bout = new ByteArrayOutputStream();
            asnTopSeq.write(bout);
        } catch (Exception e) {
            e.printStackTrace();
            bout = null;
        }
        if (bout != null) {
            encodedPacket = bout.toByteArray();
        }
        return encodedPacket;
    }
}
