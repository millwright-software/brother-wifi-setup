package defpackage;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/* loaded from: SetupWizard.jar:AsnUnsInteger.class */
public class AsnUnsInteger extends AsnObject {
    private static final String version_id = "@(#)$Id: AsnUnsInteger.java,v 3.14 2002/10/10 15:13:57 birgit Exp $ Copyright Westhawk Ltd";
    protected long value;

    public AsnUnsInteger(long v) {
        this(v, (byte) 67);
    }

    public AsnUnsInteger(long v, byte t) {
        this.value = v;
        this.type = t;
    }

    public AsnUnsInteger(InputStream in, int len) throws IOException {
        byte[] data = new byte[len];
        if (len != in.read(data, 0, len)) {
            throw new IOException("AsnUnsInteger(): Not enough data");
        }
        long val = bytesToLong(data);
        this.value = val;
    }

    public long getValue() {
        return this.value;
    }

    @Override // defpackage.AsnObject
    public String toString() {
        return String.valueOf(this.value);
    }

    @Override // defpackage.AsnObject
    int size() {
        int empty = 0;
        int sign = 0;
        if (this.value < 0) {
            empty = 255;
            sign = 128;
        }
        int count = 24;
        while (count > 0 && ((this.value >> count) & 255) == empty) {
            count -= 8;
        }
        if (((this.value >> count) & 128) != sign) {
            count += 8;
        }
        return (count >> 3) + 1;
    }

    @Override // defpackage.AsnObject
    void write(OutputStream out, int pos) throws IOException {
        int empty = 0;
        int sign = 0;
        if (this.value < 0) {
            empty = 255;
            sign = 128;
        }
        int count = 24;
        while (count > 0 && ((this.value >> count) & 255) == empty) {
            count -= 8;
        }
        if (((this.value >> count) & 128) != sign) {
            count += 8;
        }
        AsnBuildHeader(out, this.type, (count >> 3) + 1);
        if (debug > 10) {
            System.out.println(new StringBuilder().append("\tAsnUnsInteger(): value = ").append(this.value).append(", pos = ").append(pos).toString());
        }
        while (count >= 0) {
            out.write((byte) ((this.value >> count) & 255));
            count -= 8;
        }
    }

    protected long bytesToLong(byte[] data) throws IOException {
        DataInputStream dis = new DataInputStream(new ByteArrayInputStream(data));
        long val = 0;
        int size = data.length;
        for (int n = 0; n < size; n++) {
            val = (val << 8) + dis.readUnsignedByte();
        }
        return val;
    }

    public boolean equals(Object obj) {
        return (obj instanceof AsnUnsInteger) && this.value == ((AsnUnsInteger) obj).value;
    }

    public int hashCode() {
        return (int) (this.value ^ (this.value >>> 32));
    }
}
