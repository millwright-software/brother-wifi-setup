package defpackage;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/* loaded from: SetupWizard.jar:AsnObject.class */
public abstract class AsnObject implements SnmpConstants {
    private static final String version_id = "@(#)$Id: AsnObject.java,v 3.24 2002/10/10 15:13:57 birgit Exp $ Copyright Westhawk Ltd";
    public static int debug = 0;
    protected byte type;
    protected int startPos = 0;
    protected int headerLength = 0;
    protected int contentsLength = 0;
    protected boolean isCorrect = true;

    abstract void write(OutputStream outputStream, int i) throws IOException;

    public abstract String toString();

    public static void setDebug(int newDebug) {
        debug = newDebug;
    }

    AsnObject AsnReadHeader(InputStream in) throws IOException {
        return AsnReadHeader(in, 0);
    }

    AsnObject AsnReadHeader(InputStream in, int pos) throws IOException {
        AsnObject ret = null;
        int had = in.available();
        this.type = (byte) in.read();
        if (this.type != -1) {
            int len = getLengthPacket(in);
            int off = in.available();
            int headLength = had - off;
            int got = 0;
            byte[] body = new byte[len];
            if (len > 0) {
                got = in.read(body, 0, len);
            }
            if (got > -1) {
                ByteArrayInputStream buf = new ByteArrayInputStream(body);
                ret = AsnMakeMe(buf, this.type, len, pos, headLength);
                if (got != len) {
                    ret.isCorrect = false;
                    if (debug > 10) {
                        System.out.println(new StringBuilder().append("\nAsnObject.AsnReadHeader(): incorrect packet. Length = ").append(len).append(", Got = ").append(got).toString());
                    }
                }
            } else if (debug > 10) {
                System.out.println(new StringBuilder().append("\nAsnObject.AsnReadHeader(): Length = ").append(len).append(", Got = ").append(got).append(". Not processing any further.").toString());
            }
        }
        return ret;
    }

    AsnObject AsnMakeMe(InputStream in, byte t, int len, int pos, int headLength) throws IOException {
        AsnObject me = this;
        this.type = t;
        switch (this.type) {
            case -128:
            case SnmpConstants.SNMP_VAR_NOSUCHINSTANCE /* -127 */:
            case SnmpConstants.SNMP_VAR_ENDOFMIBVIEW /* -126 */:
            case SnmpConstants.TRP_REQ_MSG /* -92 */:
            case SnmpConstants.COUNTER64 /* 70 */:
                break;
            case SnmpConstants.GET_RSP_MSG /* -94 */:
            case SnmpConstants.TRPV2_REQ_MSG /* -89 */:
            case SnmpConstants.GET_RPRT_MSG /* -88 */:
                me = new AsnPduSequence(in, len, pos + headLength);
                break;
            case 2:
                me = new AsnInteger(in, len);
                break;
            case 4:
            case 64:
            case SnmpConstants.OPAQUE /* 68 */:
                me = new AsnOctets(in, len);
                break;
            case 5:
                me = new AsnNull(in, len);
                break;
            case 6:
                me = new AsnObjectId(in, len);
                break;
            case SnmpConstants.CONS_SEQ /* 48 */:
                me = new AsnSequence(in, len, pos + headLength);
                break;
            case SnmpConstants.COUNTER /* 65 */:
            case SnmpConstants.GAUGE /* 66 */:
            case SnmpConstants.TIMETICKS /* 67 */:
                me = new AsnUnsInteger(in, len);
                break;
            case SnmpConstants.NSAP_ADDRESS /* 69 */:
                me = new AsnOctets(in, len);
                break;
            case SnmpConstants.UINTEGER32 /* 71 */:
                me = new AsnUnsInteger(in, len);
                break;
            default:
                if (debug > 0) {
                    System.out.println(new StringBuilder().append("AsnObject.AsnMakeMe(): Bad Type 0x").append(SnmpUtilities.toHex(this.type)).toString());
                }
                me = new AsnNull(in, len);
                me.isCorrect = false;
                break;
        }
        me.type = this.type;
        me.startPos = pos;
        me.headerLength = headLength;
        me.contentsLength = len;
        if (debug > 10) {
            System.out.println(new StringBuilder().append("AsnObject.AsnMakeMe(): headerLength = ").append(me.headerLength).append(", contentsLength = ").append(me.contentsLength).toString());
            System.out.println(new StringBuilder().append("\ttype = 0x").append(SnmpUtilities.toHex(this.type)).append(", ").append(me.getClass().getName()).append(": value = ").append(me.toString()).append(", startPos = ").append(me.startPos).append(", correct = ").append(me.isCorrect).toString());
        }
        return me;
    }

    AsnObject add(AsnObject child) {
        return child;
    }

    AsnObject findPdu() {
        return null;
    }

    AsnObject findTrapPduv1() {
        return null;
    }

    void AsnBuildHeader(OutputStream out, byte t, int length) throws IOException {
        this.type = t;
        out.write(this.type);
        int count = getLengthBytes(length);
        this.headerLength = count + 1;
        this.contentsLength = length;
        if (debug > 10) {
            System.out.println(new StringBuilder().append("AsnBuildHeader(): type = 0x").append(SnmpUtilities.toHex(this.type)).append(", headerLength = ").append(this.headerLength).append(", contentsLength = ").append(this.contentsLength).toString());
        }
        if (count > 1) {
            count--;
            byte tmp = (byte) (128 | ((byte) count));
            out.write(tmp);
        }
        while (count != 0) {
            count--;
            out.write((byte) ((length >> (count << 3)) & 255));
        }
    }

    int size() {
        return 0;
    }

    int getLengthBytes(int length) {
        if (length < 128) {
            return 1;
        }
        int mask = -16777216;
        int count = 4;
        while ((length & mask) == 0) {
            mask >>= 8;
            count--;
        }
        return count + 1;
    }

    int getLengthPacket(InputStream in) throws IOException {
        int length = 0;
        byte len = (byte) in.read();
        if ((128 & len) != 0) {
            int count = 127 & len;
            if (count < 4) {
                byte[] data = new byte[count];
                int n = in.read(data, 0, count);
                if (n != count) {
                    throw new IOException("AsnObject.getLengthPacket(): Not enough data");
                }
                DataInputStream dis = new DataInputStream(new ByteArrayInputStream(data));
                for (int n2 = 0; n2 < count; n2++) {
                    length = (length << 8) + dis.readUnsignedByte();
                }
            }
        } else {
            length = 127 & len;
        }
        return length;
    }

    int getContentsPos() {
        return this.startPos + this.headerLength;
    }

    int getContentsLength() {
        return this.contentsLength;
    }

    public byte getRespType() {
        return this.type;
    }

    public String getRespTypeString() {
        String str;
        switch (this.type) {
            case SnmpConstants.ASN_PRIVATE /* -64 */:
                str = "ASN_PRIVATE";
                break;
            case 0:
                str = "ASN_UNIVERSAL";
                break;
            case 1:
                str = "ASN_BOOLEAN";
                break;
            case 2:
                str = "ASN_INTEGER";
                break;
            case 3:
                str = "ASN_BIT_STR";
                break;
            case 4:
                str = "ASN_OCTET_STR";
                break;
            case 5:
                str = "ASN_NULL";
                break;
            case 6:
                str = "ASN_OBJECT_ID";
                break;
            case 16:
                str = "ASN_SEQUENCE";
                break;
            case 17:
                str = "ASN_SET";
                break;
            case SnmpConstants.ASN_EXTENSION_ID /* 31 */:
                str = "ASN_EXTENSION_ID";
                break;
            case SnmpConstants.ASN_CONSTRUCTOR /* 32 */:
                str = "ASN_CONSTRUCTOR";
                break;
            case 64:
                str = "IPADDRESS";
                break;
            case SnmpConstants.COUNTER /* 65 */:
                str = "COUNTER";
                break;
            case SnmpConstants.GAUGE /* 66 */:
                str = "GAUGE";
                break;
            case SnmpConstants.TIMETICKS /* 67 */:
                str = "TIMETICKS";
                break;
            case SnmpConstants.OPAQUE /* 68 */:
                str = "OPAQUE";
                break;
            case SnmpConstants.NSAP_ADDRESS /* 69 */:
                str = "NSAP_ADDRESS";
                break;
            case SnmpConstants.COUNTER64 /* 70 */:
                str = "COUNTER64";
                break;
            case SnmpConstants.UINTEGER32 /* 71 */:
                str = "UINTEGER32";
                break;
            default:
                str = new StringBuilder().append("0x").append(SnmpUtilities.toHex(this.type)).toString();
                break;
        }
        return str;
    }
}
