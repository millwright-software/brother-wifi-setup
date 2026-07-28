package defpackage;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/* loaded from: SetupWizard.jar:AsnNull.class */
public class AsnNull extends AsnObject {
    private static final String version_id = "@(#)$Id: AsnNull.java,v 3.6 2002/10/10 15:13:57 birgit Exp $ Copyright Westhawk Ltd";

    public AsnNull() {
    }

    public AsnNull(InputStream in, int len) {
        this();
    }

    @Override // defpackage.AsnObject
    public String toString() {
        return "AsnNull";
    }

    @Override // defpackage.AsnObject
    void write(OutputStream out, int pos) throws IOException {
        AsnBuildHeader(out, (byte) 5, 0);
    }

    public boolean equals(Object anObject) {
        if (this == anObject) {
            return true;
        }
        if (anObject instanceof AsnNull) {
            return true;
        }
        return false;
    }

    public int hashCode() {
        return 5;
    }
}
