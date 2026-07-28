package defpackage;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.NoSuchElementException;
import java.util.StringTokenizer;

/* loaded from: SetupWizard.jar:AsnObjectId.class */
public class AsnObjectId extends AsnObject {
    private static final String version_id = "@(#)$Id: AsnObjectId.java,v 3.17 2002/10/22 16:52:35 birgit Exp $ Copyright Westhawk Ltd";
    private long[] value;

    AsnObjectId() {
        this.value = new long[]{1, 3, 6, 1, 4, 1, 674, 10889, 2, 1, 0};
    }

    AsnObjectId(InputStream in, int len) throws IOException {
        int i;
        this.value = new long[]{1, 3, 6, 1, 4, 1, 674, 10889, 2, 1, 0};
        byte[] data = new byte[len];
        if (len != in.read(data, 0, len)) {
            throw new IOException("AsnObjectId(): Not enough data");
        }
        int sids = 1;
        for (int off = 0; off < len; off++) {
            if (data[off] >= 0) {
                sids++;
            }
        }
        this.value = new long[sids];
        this.value[0] = data[0] / 40;
        this.value[1] = data[0] % 40;
        int off2 = 1;
        for (int idx = 2; idx < this.value.length; idx++) {
            long tval = 0;
            do {
                tval = (tval << 7) | (data[off2] & 127);
                i = off2;
                off2++;
            } while (data[i] < 0);
            this.value[idx] = tval;
        }
    }

    public AsnObjectId(String s) throws IllegalArgumentException {
        this.value = new long[]{1, 3, 6, 1, 4, 1, 674, 10889, 2, 1, 0};
        this.value = toArrayOfLongs(s);
    }

    private long[] toArrayOfLongs(String s) throws IllegalArgumentException {
        long[] jArr = new long[0];
        if (s != null && s.length() > 0) {
            StringTokenizer tok = new StringTokenizer(s, ".");
            int count = tok.countTokens();
            long[] oidArray = new long[count];
            int n = 0;
            while (tok.hasMoreTokens()) {
                try {
                    String num = tok.nextToken();
                    Long val = Long.valueOf(num);
                    oidArray[n] = val.longValue();
                    n++;
                } catch (NumberFormatException exc) {
                    throw new IllegalArgumentException(new StringBuilder().append("AsnObjectId(): Bad OID '").append(s).append("' ").append(exc.getMessage()).toString());
                } catch (NoSuchElementException e) {
                }
            }
            return oidArray;
        }
        throw new IllegalArgumentException(new StringBuilder().append("AsnObjectId(): Bad OID '").append(s).append("' ").toString());
    }

    public boolean startsWith(AsnObjectId prefix) {
        boolean sw = true;
        if (prefix.value.length < this.value.length) {
            for (int pos = 0; pos < prefix.value.length && sw; pos++) {
                sw = prefix.value[pos] == this.value[pos];
            }
        } else {
            sw = false;
        }
        return sw;
    }

    public void add(long sub_oid) {
        int size = this.value.length;
        long[] tmp_value = this.value;
        this.value = new long[size + 1];
        System.arraycopy(tmp_value, 0, this.value, 0, size);
        this.value[size] = sub_oid;
    }

    public void add(long[] sub_oid) {
        int size1 = this.value.length;
        int size2 = sub_oid.length;
        long[] tmp_value = this.value;
        this.value = new long[size1 + size2];
        System.arraycopy(tmp_value, 0, this.value, 0, size1);
        System.arraycopy(sub_oid, 0, this.value, size1, size2);
    }

    public void add(String s) throws IllegalArgumentException {
        long[] sub_oid = toArrayOfLongs(s);
        add(sub_oid);
    }

    @Override // defpackage.AsnObject
    int size() {
        int len;
        if (this.value.length > 1) {
            len = getSIDLen((this.value[0] * 40) + this.value[1]);
            for (int idx = 2; idx < this.value.length; idx++) {
                len += getSIDLen(this.value[idx]);
            }
        } else if (this.value.length == 1) {
            len = getSIDLen(this.value[0] * 40);
        } else {
            len = getSIDLen(0L);
        }
        return len;
    }

    @Override // defpackage.AsnObject
    void write(OutputStream out, int pos) throws IOException {
        AsnBuildHeader(out, (byte) 6, size());
        if (debug > 10) {
            System.out.println(new StringBuilder().append("\tAsnObjectId(): value = ").append(toString()).append(", pos = ").append(pos).toString());
        }
        if (this.value.length > 1) {
            EncodeSID(out, (this.value[0] * 40) + this.value[1]);
            for (int idx = 2; idx < this.value.length; idx++) {
                EncodeSID(out, this.value[idx]);
            }
            return;
        }
        if (this.value.length == 1) {
            EncodeSID(out, this.value[0] * 40);
        } else {
            EncodeSID(out, 0L);
        }
    }

    private int getSIDLen(long value) {
        int count = 1;
        while (true) {
            long j = value >> 7;
            value = j;
            if (j == 0) {
                return count;
            }
            count++;
        }
    }

    private void EncodeSID(OutputStream out, long value) throws IOException {
        byte mask = 15;
        int count = 28;
        while (count > 0 && ((value >> count) & mask) == 0) {
            mask = 127;
            count -= 7;
        }
        while (count >= 0) {
            out.write((byte) (((value >> count) & mask) | (count > 0 ? 128 : 0)));
            mask = 127;
            count -= 7;
        }
    }

    public String getValue() {
        return toString();
    }

    @Override // defpackage.AsnObject
    public String toString() {
        return toString(this.value);
    }

    public String toString(long[] v) {
        StringBuilder buffer = new StringBuilder("");
        for (int n = 0; n < v.length - 1 && n < 100; n++) {
            buffer.append(v[n]).append(".");
        }
        if (v.length - 1 > 100) {
            buffer.append("[.. cut ..].");
        }
        buffer.append(v[v.length - 1]);
        return buffer.toString();
    }

    public int getSize() {
        return this.value.length;
    }

    public synchronized long getElementAt(int index) throws ArrayIndexOutOfBoundsException {
        if (index >= this.value.length) {
            throw new ArrayIndexOutOfBoundsException(new StringBuilder().append(index).append(" >= ").append(this.value.length).toString());
        }
        try {
            return this.value[index];
        } catch (ArrayIndexOutOfBoundsException e) {
            throw new ArrayIndexOutOfBoundsException(new StringBuilder().append(index).append(" < 0").toString());
        }
    }

    public boolean equals(Object anObject) {
        int i;
        int i2;
        if (this == anObject) {
            return true;
        }
        if (anObject instanceof AsnObjectId) {
            AsnObjectId anotherOid = (AsnObjectId) anObject;
            int n = this.value.length;
            if (n == anotherOid.value.length) {
                long[] v1 = this.value;
                long[] v2 = anotherOid.value;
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
        int h = 0;
        if (0 == 0) {
            int off = 0;
            long[] val = this.value;
            int len = this.value.length;
            for (int i = 0; i < len; i++) {
                int i2 = off;
                off++;
                long l = val[i2];
                int hi = (int) (l ^ (l >>> 32));
                h = (31 * h) + hi;
            }
        }
        return h;
    }
}
