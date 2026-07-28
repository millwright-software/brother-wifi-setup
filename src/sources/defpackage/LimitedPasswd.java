package defpackage;

import javax.swing.JPasswordField;

/* loaded from: SetupWizard.jar:LimitedPasswd.class */
public class LimitedPasswd extends JPasswordField {
    static final int AlphabetMode = 1;
    static final int NumericMode = 2;
    static final int AlphaNumericMode = 3;
    static final int AlphaNumUnderMode = 4;
    static final int AsciiMode = 5;
    int mode;
    int limitlen;
    int len = 0;

    public LimitedPasswd(int limitMode, int limitLen) {
        this.mode = limitMode;
        this.limitlen = limitLen;
        enableEvents(8L);
    }

    public void setLimitLength(int limitlen) {
        this.limitlen = limitlen;
        if (this.len > limitlen) {
            setText(getText().substring(0, limitlen));
            this.len = getText().length();
        }
    }
}
