package defpackage;

import java.io.IOException;
import java.util.Enumeration;

/* loaded from: SetupWizard.jar:SnmpContextBasisFace.class */
public interface SnmpContextBasisFace {
    public static final String version_id = "@(#)$Id: SnmpContextBasisFace.java,v 3.3 2002/10/10 15:13:57 birgit Exp $ Copyright Westhawk Ltd";
    public static final int MAXPDU = 20;
    public static final int MSS = 1300;

    int getVersion();

    boolean addPdu(Pdu pdu) throws PduException, IOException;

    boolean removePdu(int i);

    byte[] encodePacket(byte b, int i, int i2, int i3, Enumeration enumeration) throws EncodingException, IOException;
}
