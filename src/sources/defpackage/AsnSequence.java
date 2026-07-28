package defpackage;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Enumeration;
import java.util.Vector;

/* loaded from: SetupWizard.jar:AsnSequence.class */
class AsnSequence extends AsnObject {
    private static final String version_id = "@(#)$Id: AsnSequence.java,v 3.12 2002/10/10 15:13:57 birgit Exp $ Copyright Westhawk Ltd";
    private Vector children;

    AsnSequence() {
        this((byte) 48);
    }

    AsnSequence(byte oddtype) {
        this.type = oddtype;
        this.children = new Vector(1, 1);
    }

    AsnSequence(InputStream in, int len, int pos) throws IOException {
        this();
        if (debug > 10) {
            System.out.println(new StringBuilder().append("AsnSequence(): Length = ").append(len).append(", Pos = ").append(pos).toString());
        }
        while (true) {
            AsnObject a = AsnReadHeader(in, pos);
            if (a != null) {
                pos += a.headerLength + a.contentsLength;
                add(a);
            } else {
                return;
            }
        }
    }

    @Override // defpackage.AsnObject
    public String toString() {
        return "";
    }

    @Override // defpackage.AsnObject
    AsnObject add(AsnObject child) {
        if (child.isCorrect) {
            this.children.addElement(child);
        }
        return child;
    }

    AsnObject replaceChild(AsnObject oldChild, AsnObject newChild) {
        AsnObject ret = oldChild;
        int at = this.children.indexOf(oldChild);
        if (at > 0) {
            this.children.setElementAt(newChild, at);
            ret = newChild;
        }
        return ret;
    }

    @Override // defpackage.AsnObject
    int size() {
        Enumeration childList = this.children.elements();
        int lengthBytes = 0;
        while (true) {
            int sz = lengthBytes;
            if (childList.hasMoreElements()) {
                int cnt = ((AsnObject) childList.nextElement()).size();
                lengthBytes = sz + cnt + 1 + getLengthBytes(cnt);
            } else {
                return sz;
            }
        }
    }

    void write(OutputStream out) throws IOException {
        write(out, 0);
    }

    @Override // defpackage.AsnObject
    void write(OutputStream out, int pos) throws IOException {
        int length = size();
        this.startPos = pos;
        AsnBuildHeader(out, this.type, length);
        if (debug > 10) {
            System.out.println(new StringBuilder().append("\tAsnSequence.write(): begin, startPos = ").append(this.startPos).toString());
        }
        int pos2 = pos + this.headerLength;
        Enumeration childList = this.children.elements();
        while (childList.hasMoreElements()) {
            AsnObject child = (AsnObject) childList.nextElement();
            child.write(out, pos2);
            child.startPos = pos2;
            pos2 += child.headerLength + child.contentsLength;
        }
        if (debug > 10) {
            System.out.println("\tAsnSequence.write(): end");
        }
    }

    @Override // defpackage.AsnObject
    AsnObject findPdu() {
        AsnObject res = null;
        Enumeration childList = this.children.elements();
        while (childList.hasMoreElements()) {
            AsnObject child = (AsnObject) childList.nextElement();
            res = child.findPdu();
            if (res != null) {
                break;
            }
        }
        if (!this.isCorrect && res != null) {
            res.isCorrect = false;
        }
        return res;
    }

    AsnObject getObj(int offset) {
        AsnObject res = new AsnNull();
        try {
            res = (AsnObject) this.children.elementAt(offset);
        } catch (ArrayIndexOutOfBoundsException e) {
        }
        return res;
    }

    int getObjCount() {
        return this.children.size();
    }
}
