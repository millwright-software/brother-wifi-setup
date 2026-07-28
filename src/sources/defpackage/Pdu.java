package defpackage;

import java.util.Observable;
import java.util.Vector;

/* loaded from: SetupWizard.jar:Pdu.class */
public abstract class Pdu extends Observable {
    private static final String version_id = "@(#)$Id: Pdu.java,v 3.25 2002/10/23 09:48:01 birgit Exp $ Copyright Westhawk Ltd";
    protected Vector reqVarbinds;
    private static final String TIMED_OUT = "Timed out";
    private static final String[] errorStrings = {"No error", "Value too big error", "No such name error", "Bad value error", "Read only error", "General error", "No access error", "Wrong type error", "Wrong length error", "Wrong encoding error", "Wrong value error", "No creation error", "Inconsistent value error", "Resource unavailable error", "Commit failed error", "Undo failed error", "Authorization error", "Not writable error", "Inconsistent name error"};
    private static int next_id = 1;
    protected SnmpContextBasisFace context;
    protected byte msg_type;
    private int retries;
    protected boolean answered;
    private boolean isTimedOut;
    protected Vector respVarbinds = null;
    private int[] retry_intervals = {500, 1000, 2000, 5000, 5000};
    protected byte[] encodedPacket = null;
    protected boolean added = false;
    private boolean got = false;
    private PduException respException = null;
    private int req_id = next_id;
    protected int errstat = 0;
    protected int errind = 0;

    protected abstract void new_value(int i, varbind varbindVar);

    public Pdu(SnmpContextBasisFace con) {
        this.reqVarbinds = null;
        this.context = con;
        next_id++;
        this.reqVarbinds = new Vector(1, 1);
        setMsgType((byte) -96);
        this.isTimedOut = false;
        this.answered = true;
    }

    public SnmpContextBasisFace getContext() {
        return this.context;
    }

    public void addOid(String oid) {
        varbind vb = new varbind(oid);
        addOid(vb);
    }

    public void addOid(AsnObjectId oid) {
        varbind vb = new varbind(oid);
        addOid(vb);
    }

    public void addOid(String oid, AsnObject val) {
        varbind vb = new varbind(oid, val);
        addOid(vb);
    }

    public void addOid(AsnObjectId oid, AsnObject val) {
        varbind vb = new varbind(oid, val);
        addOid(vb);
    }

    public void addOid(varbind var) {
        this.reqVarbinds.addElement(var);
    }

    public varbind[] getRequestVarbinds() {
        int sz = this.reqVarbinds.size();
        varbind[] arr = new varbind[sz];
        this.reqVarbinds.copyInto(arr);
        return arr;
    }

    public varbind[] getResponseVarbinds() throws PduException {
        if (this.respException != null) {
            throw this.respException;
        }
        varbind[] arr = null;
        if (this.respVarbinds != null) {
            int sz = this.respVarbinds.size();
            arr = new varbind[sz];
            this.respVarbinds.copyInto(arr);
        }
        return arr;
    }

    private void dump(Vector v, varbind[] array) {
        int sz = v.size();
        System.out.println("Vector: ");
        for (int i = 0; i < sz; i++) {
            System.out.println(new StringBuilder().append("\t").append(v.elementAt(i)).toString());
        }
        System.out.println("Array: ");
        for (varbind varbindVar : array) {
            System.out.println(new StringBuilder().append("\t").append(varbindVar).toString());
        }
        System.out.println("--");
    }

    void setResponseException(PduException exc) {
        if (AsnObject.debug > 6) {
            System.out.println(new StringBuilder().append("Pdu.setResponseException(): ").append(exc.getMessage()).toString());
        }
        this.respException = exc;
    }

    public int getReqId() {
        return this.req_id;
    }

    public int getErrorIndex() {
        return this.errind;
    }

    public int getErrorStatus() {
        return this.errstat;
    }

    public String getErrorStatusString() {
        String errString = "";
        if (this.errstat >= 0) {
            if (this.errstat < errorStrings.length) {
                errString = errorStrings[this.errstat];
                if (this.errstat == 5) {
                    errString = TIMED_OUT;
                }
            } else if (this.respException != null) {
                errString = this.respException.getMessage();
            } else {
                errString = "Decoding Exception";
            }
        }
        return errString;
    }

    public String toString() {
        return toString(false);
    }

    protected String toString(boolean withRespVars) {
        StringBuilder buffer = new StringBuilder(getClass().getName());
        buffer.append("[");
        buffer.append("context=").append(this.context);
        buffer.append(", reqId=").append(this.req_id);
        buffer.append(", msgType=0x").append(SnmpUtilities.toHex(this.msg_type));
        buffer.append(", reqVarbinds=");
        if (this.reqVarbinds != null) {
            int sz = this.reqVarbinds.size();
            buffer.append("[");
            for (int i = 0; i < sz; i++) {
                varbind var = (varbind) this.reqVarbinds.elementAt(i);
                buffer.append(var.toString()).append(", ");
            }
            buffer.append("]");
        } else {
            buffer.append("null");
        }
        if (withRespVars) {
            buffer.append(", respVarbinds=");
            if (this.respVarbinds != null) {
                int sz2 = this.respVarbinds.size();
                buffer.append("[");
                for (int i2 = 0; i2 < sz2; i2++) {
                    varbind var2 = (varbind) this.respVarbinds.elementAt(i2);
                    buffer.append(var2.toString()).append(", ");
                }
            } else {
                buffer.append("null");
            }
        }
        buffer.append("]");
        return buffer.toString();
    }

    public byte getMsgType() {
        return this.msg_type;
    }

    protected void setMsgType(byte type) {
        this.msg_type = type;
    }

    protected void setErrorStatus(int err) {
        this.errstat = err;
        if (AsnObject.debug > 6) {
            System.out.println(new StringBuilder().append("Pdu.setErrorStatus(): ").append(this.errstat).toString());
        }
    }

    protected void setErrorStatus(int err, PduException exc) {
        this.errstat = err;
        setResponseException(exc);
    }

    protected void setErrorIndex(int ind) {
        this.errind = ind;
    }

    void fillin(AsnPduSequence seq) {
        if (this.answered) {
            if (AsnObject.debug > 6) {
                System.out.println(new StringBuilder().append("Pdu.fillin(): Got a second answer to request ").append(this.req_id).toString());
                return;
            }
            return;
        }
        if (seq != null) {
            if (seq.isCorrect) {
                int n = -1;
                try {
                    this.req_id = seq.getReqId();
                    setErrorStatus(seq.getWhatError());
                    setErrorIndex(seq.getWhereError());
                    AsnSequence varBind = seq.getVarBind();
                    int size = varBind.getObjCount();
                    this.respVarbinds = new Vector(size, 1);
                    n = 0;
                    while (n < size) {
                        AsnSequence varSeq = (AsnSequence) varBind.getObj(n);
                        varbind vb = new varbind(varSeq);
                        this.respVarbinds.addElement(vb);
                        new_value(n, vb);
                        n++;
                    }
                } catch (Exception e) {
                    DecodingException exc = new DecodingException(new StringBuilder().append("Incorrect varbind list, element ").append(n).toString());
                    setErrorStatus(20, exc);
                }
            } else {
                DecodingException exc2 = new DecodingException("Incorrect packet. No of bytes received less than packet length.");
                setErrorStatus(21, exc2);
            }
        }
        setChanged();
        clearChanged();
    }
}
