package defpackage;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;

/* loaded from: SetupWizard.jar:AsnOctets.class */
public class AsnOctets extends AsnObject {
    private static final String version_id = "@(#)$Id: AsnOctets.java,v 3.31 2002/10/29 14:44:40 birgit Exp $ Copyright Westhawk Ltd";
    public static String HEX_PREFIX = "0x";
    byte[] value;
    private int hash;

    public AsnOctets(char[] s) {
        this.hash = 0;
        this.value = new byte[s.length];
        this.type = (byte) 4;
        for (int idx = 0; idx < s.length; idx++) {
            this.value[idx] = (byte) s[idx];
        }
    }

    public AsnOctets(String s) {
        this(s.toCharArray());
    }

    public AsnOctets(byte[] s) throws IllegalArgumentException {
        this(s, (byte) 4);
    }

    public AsnOctets(InetAddress iad) throws IllegalArgumentException {
        this(iad.getAddress(), (byte) 64);
    }

    public AsnOctets(byte[] s, byte t) throws IllegalArgumentException {
        this.hash = 0;
        this.value = s;
        this.type = t;
        if (this.value == null) {
            throw new IllegalArgumentException("Value is null");
        }
    }

    public AsnOctets(InputStream in, int len) throws IOException {
        this.hash = 0;
        this.value = new byte[len];
        if (len != 0) {
            if (len == in.read(this.value, 0, len)) {
                new String(this.value);
                return;
            }
            throw new IOException("AsnOctets(): Not enough data");
        }
    }

    public static void setHexPrefix(String newPrefix) {
        HEX_PREFIX = newPrefix;
    }

    public String getValue() {
        return toString();
    }

    public byte[] getBytes() {
        return this.value;
    }

    @Override // defpackage.AsnObject
    public String toString() {
        String str;
        if (this.type == 64) {
            str = toIpAddress();
        } else if (this.type == 68) {
            str = new StringBuilder().append(HEX_PREFIX).append(toHex()).toString();
        } else {
            int length = this.value.length;
            boolean isPrintable = true;
            for (int i = 0; i < length && isPrintable; i++) {
                isPrintable = (this.value[i] >= 32 && this.value[i] <= 126) || Character.isWhitespace((char) this.value[i]) || this.value[i] == 0;
            }
            if (isPrintable) {
                str = new String(this.value);
            } else {
                str = new StringBuilder().append(HEX_PREFIX).append(toHex()).toString();
            }
        }
        return str;
    }

    @Override // defpackage.AsnObject
    int size() {
        return this.value.length;
    }

    @Override // defpackage.AsnObject
    void write(OutputStream out, int pos) throws IOException {
        AsnBuildHeader(out, this.type, this.value.length);
        if (debug > 10) {
            System.out.println(new StringBuilder().append("\tAsnOctets(): value = ").append(toString()).append(", pos = ").append(pos).toString());
        }
        for (int idx = 0; idx < this.value.length; idx++) {
            out.write(this.value[idx]);
        }
    }

    public String toIpAddress() {
        String str = "";
        int length = this.value.length;
        if (length > 0) {
            for (int i = 0; i < length - 1; i++) {
                long val = getPositiveValue(i);
                str = new StringBuilder().append(str).append(String.valueOf(val)).append(".").toString();
            }
            long val2 = getPositiveValue(length - 1);
            str = new StringBuilder().append(str).append(String.valueOf(val2)).toString();
        }
        return str;
    }

    private long getPositiveValue(int index) {
        long val = this.value[index];
        if (val < 0) {
            val += 256;
        }
        return val;
    }

    public String toHex() {
        StringBuilder buffer = new StringBuilder("");
        int length = this.value.length;
        if (length > 0) {
            for (int i = 0; i < length - 1; i++) {
                buffer.append(SnmpUtilities.toHex(this.value[i])).append(":");
            }
            buffer.append(SnmpUtilities.toHex(this.value[length - 1]));
        }
        return buffer.toString();
    }

    public String toDisplayString() {
        String str = "";
        int length = this.value.length;
        if (length > 0) {
            str = new String(this.value);
        }
        return str;
    }

    public long[] toSubOid(boolean length_implied) {
        long[] sub_oid;
        int index = 0;
        int length = this.value.length;
        if (length_implied) {
            sub_oid = new long[length];
        } else {
            sub_oid = new long[length + 1];
            sub_oid[0] = length;
            index = 0 + 1;
        }
        for (int i = 0; i < length; i++) {
            sub_oid[index] = getPositiveValue(i);
            index++;
        }
        return sub_oid;
    }

    public boolean equals(Object anObject) {
        int i;
        int i2;
        if (this == anObject) {
            return true;
        }
        if (anObject instanceof AsnOctets) {
            AsnOctets anotherOctet = (AsnOctets) anObject;
            int n = this.value.length;
            if (n == anotherOctet.value.length) {
                byte[] v1 = this.value;
                byte[] v2 = anotherOctet.value;
                int i3 = 0;
                int j = 0;
                do {
                    int i4 = n;
                    n = i4 - 1;
                    if (i4 == 0) {
                        return true;
                    }
                    i = i3;
                    i3++;
                    i2 = j;
                    j++;
                } while (v1[i] == v2[i2]);
                return false;
            }
            return false;
        }
        return false;
    }

    public int hashCode() {
        int h = this.hash;
        if (h == 0) {
            int off = 0;
            byte[] val = this.value;
            int len = this.value.length;
            for (int i = 0; i < len; i++) {
                int i2 = off;
                off++;
                h = (31 * h) + val[i2];
            }
            this.hash = h;
        }
        return h;
    }
}
