package defpackage;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Enumeration;

/* loaded from: SetupWizard.jar:AbstractSnmpContext.class */
public abstract class AbstractSnmpContext implements SnmpContextBasisFace {
    private static final String version_id = "@(#)$Id: AbstractSnmpContext.java,v 3.22 2002/11/18 14:08:20 birgit Exp $ Copyright Westhawk Ltd";
    private String basename;
    private Pdu[] pdus = new Pdu[20];
    protected int maxRecvSize = SnmpContextBasisFace.MSS;

    protected abstract void ProcessIncomingMessage(AsnDecoder asnDecoder, ByteArrayInputStream byteArrayInputStream) throws DecodingException, IOException;

    @Override // defpackage.SnmpContextBasisFace
    public abstract byte[] encodePacket(byte b, int i, int i2, int i3, Enumeration enumeration) throws EncodingException, IOException;

    @Override // defpackage.SnmpContextBasisFace
    public abstract int getVersion();

    public int getMaxRecvSize() {
        return this.maxRecvSize;
    }

    public void setMaxRecvSize(int no) {
        this.maxRecvSize = no;
    }

    Pdu getPdu(Integer ReqId) {
        return getPdu(ReqId.intValue());
    }

    Pdu getPdu(int rid) {
        Pdu ret = null;
        int i = 0;
        while (true) {
            if (i < 20) {
                if (this.pdus[i] == null || this.pdus[i].getReqId() != rid) {
                    i++;
                } else {
                    ret = this.pdus[i];
                    break;
                }
            } else {
                break;
            }
        }
        return ret;
    }

    @Override // defpackage.SnmpContextBasisFace
    public synchronized boolean removePdu(int rid) {
        boolean ret = false;
        int i = 0;
        while (true) {
            if (i < 20) {
                if (this.pdus[i] == null || this.pdus[i].getReqId() != rid) {
                    i++;
                } else {
                    this.pdus[i] = null;
                    ret = true;
                    break;
                }
            } else {
                break;
            }
        }
        return ret;
    }

    @Override // defpackage.SnmpContextBasisFace
    public boolean addPdu(Pdu p) throws PduException, IOException {
        boolean done = false;
        int i = 0;
        while (true) {
            if (i >= 20) {
                break;
            }
            if (this.pdus[i] != null) {
                i++;
            } else {
                this.pdus[i] = p;
                done = true;
                break;
            }
        }
        return done;
    }

    protected AbstractSnmpContext() throws IOException {
    }

    public void decStart(ByteArrayInputStream in) {
        try {
            AsnDecoder rpdu = new AsnDecoder();
            ProcessIncomingMessage(rpdu, in);
        } catch (DecodingException exc) {
            System.out.println(new StringBuilder().append("AbstractSnmpContext.run(): DecodingException: ").append(exc.getMessage()).toString());
        } catch (Exception exc2) {
            exc2.printStackTrace();
        }
        for (int i = 0; i < 20; i++) {
            if (this.pdus[i] != null) {
                this.pdus[i] = null;
            }
        }
    }
}
