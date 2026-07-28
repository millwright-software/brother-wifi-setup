package defpackage;

import java.io.IOException;
import java.io.InputStream;

/* loaded from: SetupWizard.jar:AsnPduSequence.class */
class AsnPduSequence extends AsnSequence {
    private static final String version_id = "@(#)$Id: AsnPduSequence.java,v 3.8 2002/10/10 15:13:57 birgit Exp $ Copyright Westhawk Ltd";

    AsnPduSequence(InputStream in, int len, int pos) throws IOException {
        super(in, len, pos);
    }

    int getReqId() {
        AsnInteger rid = (AsnInteger) getObj(0);
        return rid.getValue();
    }

    int getWhatError() {
        AsnInteger estat = (AsnInteger) getObj(1);
        return estat.getValue();
    }

    int getWhereError() {
        AsnInteger estat = (AsnInteger) getObj(2);
        return estat.getValue();
    }

    AsnSequence getVarBind() {
        return (AsnSequence) getObj(3);
    }

    @Override // defpackage.AsnSequence, defpackage.AsnObject
    AsnObject findPdu() {
        return this;
    }

    int getValue() {
        AsnSequence varBind = (AsnSequence) getObj(3);
        AsnSequence varPair = (AsnSequence) varBind.getObj(0);
        AsnInteger val = (AsnInteger) varPair.getObj(1);
        int value = val.getValue();
        return value;
    }

    boolean hadError() {
        return 0 != getWhatError();
    }
}
