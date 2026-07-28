package defpackage;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Enumeration;

/* loaded from: SetupWizard.jar:AsnEncoder.class */
class AsnEncoder {
    private static final String version_id = "@(#)$Id: AsnEncoder.java,v 3.22 2002/10/10 15:13:57 birgit Exp $ Copyright Westhawk Ltd";
    static byte[] dummyFingerPrint = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};

    AsnEncoder() {
    }

    ByteArrayOutputStream EncodeSNMP(SnmpContext context, byte msg_type, int pduId, int errstat, int errind, Enumeration ve) throws IOException {
        AsnSequence asnTopSeq = new AsnSequence();
        asnTopSeq.add(new AsnInteger(0));
        asnTopSeq.add(new AsnOctets(context.getCommunity()));
        AsnObject asnPduObject = EncodePdu(msg_type, pduId, errstat, errind, ve);
        asnTopSeq.add(asnPduObject);
        if (AsnObject.debug > 10) {
            System.out.println("\nAsnEncoder.EncodeSNMP(): ");
        }
        ByteArrayOutputStream bout = new ByteArrayOutputStream();
        asnTopSeq.write(bout);
        return bout;
    }

    AsnObject EncodePdu(byte msg_type, int pduId, int errstat, int errind, Enumeration ve) throws IOException {
        AsnObject asnPduObject = new AsnSequence(msg_type);
        asnPduObject.add(new AsnInteger(pduId));
        asnPduObject.add(new AsnInteger(errstat));
        asnPduObject.add(new AsnInteger(errind));
        AsnObject asnVBLObject = asnPduObject.add(new AsnSequence());
        while (ve.hasMoreElements()) {
            AsnObject asnVBObject = asnVBLObject.add(new AsnSequence());
            varbind vb = (varbind) ve.nextElement();
            asnVBObject.add(vb.getOid());
            asnVBObject.add(vb.getValue());
        }
        return asnPduObject;
    }
}
