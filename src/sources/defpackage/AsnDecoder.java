package defpackage;

import java.io.IOException;
import java.io.InputStream;

/* loaded from: SetupWizard.jar:AsnDecoder.class */
class AsnDecoder {
    private static final String version_id = "@(#)$Id: AsnDecoder.java,v 3.19 2002/10/10 15:13:57 birgit Exp $ Copyright Westhawk Ltd";

    AsnDecoder() {
    }

    AsnSequence getAsnSequence(InputStream in) throws IOException {
        AsnSequence dummy = new AsnSequence();
        AsnSequence asnTopSeq = (AsnSequence) dummy.AsnReadHeader(in);
        return asnTopSeq;
    }

    int getSNMPVersion(AsnSequence asnTopSeq) throws DecodingException {
        AsnObject obj = asnTopSeq.getObj(0);
        if (obj instanceof AsnInteger) {
            AsnInteger v = (AsnInteger) obj;
            int version = v.getValue();
            return version;
        }
        String msg = new StringBuilder().append("SNMP version should be of type AsnInteger instead of ").append(obj.getRespTypeString()).toString();
        throw new DecodingException(msg);
    }

    String getCommunity(AsnSequence asnTopSeq) throws DecodingException {
        AsnObject obj = asnTopSeq.getObj(1);
        if (obj instanceof AsnOctets) {
            AsnOctets estat = (AsnOctets) obj;
            String comm = estat.getValue();
            return comm;
        }
        String msg = new StringBuilder().append("community should be of type AsnOctets instead of ").append(obj.getRespTypeString()).toString();
        throw new DecodingException(msg);
    }

    AsnPduSequence DecodeSNMP(InputStream in, String community) throws IOException, DecodingException {
        AsnSequence asnTopSeq = getAsnSequence(in);
        int snmpVersion = getSNMPVersion(asnTopSeq);
        if (snmpVersion != 0) {
            String str = SnmpUtilities.getSnmpVersionString(snmpVersion);
            String msg = new StringBuilder().append("Wrong SNMP version: expected SNMPv1, received ").append(str).toString();
            throw new DecodingException(msg);
        }
        String comm = getCommunity(asnTopSeq);
        if (!comm.equals(community)) {
            String msg2 = new StringBuilder().append("Wrong community: expected ").append(community).append(", received ").append(comm).toString();
            throw new DecodingException(msg2);
        }
        AsnPduSequence Pdu = (AsnPduSequence) asnTopSeq.findPdu();
        return Pdu;
    }

    private boolean isUseAuthentication(byte msgFlags) {
        boolean isUseAuthentication = (1 & msgFlags) > 0;
        return isUseAuthentication;
    }

    private boolean isUsePrivacy(byte msgFlags) {
        boolean isUsePrivacy = (2 & msgFlags) > 0;
        return isUsePrivacy;
    }
}
