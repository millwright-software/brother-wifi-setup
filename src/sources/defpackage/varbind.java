package defpackage;

/* loaded from: SetupWizard.jar:varbind.class */
public class varbind {
    private static final String version_id = "@(#)$Id: varbind.java,v 3.7 2002/10/22 16:54:22 birgit Exp $ Copyright Westhawk Ltd";
    private AsnObjectId name;
    private AsnObject value;

    public varbind(varbind var) {
        this.name = var.name;
        this.value = var.value;
    }

    public varbind(String Oid) {
        this(new AsnObjectId(Oid), new AsnNull());
    }

    public varbind(AsnObjectId Oid) {
        this(Oid, new AsnNull());
    }

    public varbind(String Oid, AsnObject val) {
        this(new AsnObjectId(Oid), val);
    }

    public varbind(AsnObjectId Oid, AsnObject val) {
        this.name = Oid;
        this.value = val;
    }

    varbind(AsnSequence vb) {
        this.name = (AsnObjectId) vb.getObj(0);
        this.value = vb.getObj(1);
    }

    public AsnObjectId getOid() {
        return this.name;
    }

    public AsnObject getValue() {
        return this.value;
    }

    Object setValue(AsnSequence vb) {
        this.name = (AsnObjectId) vb.getObj(0);
        this.value = vb.getObj(1);
        return this.value;
    }

    public String toString() {
        return new StringBuilder().append(this.name.toString()).append(": ").append(this.value.toString()).toString();
    }
}
