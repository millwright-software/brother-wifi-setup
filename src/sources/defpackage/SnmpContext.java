package defpackage;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Enumeration;

/* loaded from: SetupWizard.jar:SnmpContext.class */
public class SnmpContext extends AbstractSnmpContext implements SnmpContextFace, Cloneable {
    private static final String version_id = "@(#)$Id: SnmpContext.java,v 3.18 2002/10/23 11:48:01 birgit Exp $ Copyright Westhawk Ltd";
    public static final String Default_Community = "public";
    String community = Default_Community;

    public SnmpContext() throws IOException {
        super();
    }

    @Override // defpackage.AbstractSnmpContext, defpackage.SnmpContextBasisFace
    public int getVersion() {
        return 0;
    }

    @Override // defpackage.SnmpContextFace
    public String getCommunity() {
        return this.community;
    }

    @Override // defpackage.SnmpContextFace
    public void setCommunity(String newCommunity) {
        this.community = newCommunity;
    }

    @Override // defpackage.AbstractSnmpContext, defpackage.SnmpContextBasisFace
    public byte[] encodePacket(byte msg_type, int rId, int errstat, int errind, Enumeration ve) throws EncodingException, IOException {
        AsnEncoder enc = new AsnEncoder();
        ByteArrayOutputStream bay = enc.EncodeSNMP(this, msg_type, rId, errstat, errind, ve);
        int sz = bay.size();
        if (sz > this.maxRecvSize) {
            throw new EncodingException(new StringBuilder().append("Packet size (").append(sz).append(") is > maximum size (").append(this.maxRecvSize).append(")").toString());
        }
        byte[] packet = bay.toByteArray();
        return packet;
    }

    @Override // defpackage.AbstractSnmpContext
    protected void ProcessIncomingMessage(AsnDecoder rpdu, ByteArrayInputStream in) throws IOException, DecodingException {
        AsnPduSequence pduSeq = rpdu.DecodeSNMP(in, getCommunity());
        if (pduSeq != null) {
            Integer rid = new Integer(pduSeq.getReqId());
            Pdu answ = getPdu(rid);
            if (answ != null) {
                answ.fillin(pduSeq);
                return;
            } else {
                if (AsnObject.debug > 3) {
                    System.out.println(new StringBuilder().append("ProcessIncomingMessage(): No Pdu with reqid ").append(rid.intValue()).toString());
                    return;
                }
                return;
            }
        }
        if (AsnObject.debug > 3) {
            System.out.println("ProcessIncomingMessage(): Error - missing seq input");
        }
    }

    public Object clone() throws CloneNotSupportedException {
        try {
            SnmpContext clContext = new SnmpContext();
            clContext.setCommunity(new String(this.community));
            return clContext;
        } catch (IOException exc) {
            throw new CloneNotSupportedException(new StringBuilder().append("IOException ").append(exc.getMessage()).toString());
        }
    }

    public String toString() {
        StringBuilder buffer = new StringBuilder("SnmpContext[");
        buffer.append(", community=").append(this.community);
        buffer.append("]");
        return buffer.toString();
    }
}
