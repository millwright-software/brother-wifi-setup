package defpackage;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/* loaded from: SetupWizard.jar:AsnInteger.class */
public class AsnInteger extends AsnObject {
    private static final String version_id = "@(#)$Id: AsnInteger.java,v 3.10 2002/10/10 15:13:57 birgit Exp $ Copyright Westhawk Ltd";
    protected int value;

    public AsnInteger(int v) {
        this.value = v;
    }

    public AsnInteger(InputStream in, int len) throws IOException {
        byte[] data = new byte[len];
        if (len != in.read(data, 0, len)) {
            throw new IOException("AsnInteger(): Not enough data");
        }
        int val = bytesToInteger(data);
        this.value = val;
    }

    public int getValue() {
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
        AsnBuildHeader(out, (byte) 2, (count >> 3) + 1);
        if (debug > 10) {
            System.out.println(new StringBuilder().append("\tAsnInteger(): value = ").append(this.value).append(", pos = ").append(pos).toString());
        }
        while (count >= 0) {
            out.write((byte) ((this.value >> count) & 255));
            count -= 8;
        }
    }

    protected int bytesToInteger(byte[] data) throws IOException {
        DataInputStream dis = new DataInputStream(new ByteArrayInputStream(data));
        int size = data.length;
        int val = dis.readByte();
        for (int n = 1; n < size; n++) {
            val = (val << 8) + dis.readUnsignedByte();
        }
        return val;
    }

    public boolean equals(Object obj) {
        return (obj instanceof AsnInteger) && this.value == ((AsnInteger) obj).value;
    }

    public int hashCode() {
        return this.value;
    }
}
