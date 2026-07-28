package defpackage;

import javax.swing.JButton;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.PlainDocument;

/* loaded from: SetupWizard.jar:KeyTextListener.class */
public class KeyTextListener extends PlainDocument {
    int limit;
    SetupWiz app;
    JTextField text1;
    JTextField text2;
    JTextField text3;
    JTextField text4;
    JButton button1;
    JRadioButton rbutton1;
    JRadioButton rbutton2;
    JRadioButton rbutton3;
    JRadioButton rbutton4;

    KeyTextListener(SetupWiz parent, JTextField tx1, JTextField tx2, JButton bt1) {
        this.limit = 256;
        this.app = parent;
        this.text1 = tx1;
        this.text2 = tx2;
        this.text3 = null;
        this.text4 = null;
        this.button1 = bt1;
    }

    KeyTextListener(SetupWiz parent, JTextField tx1, JTextField tx2, JTextField tx3, JButton bt1) {
        this.limit = 256;
        this.app = parent;
        this.text1 = tx1;
        this.text2 = tx2;
        this.text3 = tx3;
        this.text4 = null;
        this.button1 = bt1;
    }

    KeyTextListener(SetupWiz parent, JTextField tx1, JTextField tx2, JTextField tx3, JTextField tx4, JRadioButton rb1, JRadioButton rb2, JRadioButton rb3, JRadioButton rb4, JButton bt1) {
        this.limit = 256;
        this.app = parent;
        this.text1 = tx1;
        this.text2 = tx2;
        this.text3 = tx3;
        this.text4 = tx4;
        this.rbutton1 = rb1;
        this.rbutton2 = rb2;
        this.rbutton3 = rb3;
        this.rbutton4 = rb4;
        this.button1 = bt1;
    }

    public void insertString(int offset, String str, AttributeSet attr) {
        if (getLength() >= this.limit) {
            return;
        }
        if (str.length() > 0) {
            char c = str.charAt(0);
            if (c == 165) {
            }
        }
        try {
            super.insertString(offset, str, attr);
        } catch (BadLocationException e) {
        }
        if (this.button1 != null) {
            if (this.text2 == null) {
                if (this.text1.getText().length() > 0) {
                    this.button1.setEnabled(true);
                    return;
                } else {
                    this.button1.setEnabled(false);
                    return;
                }
            }
            if (this.text3 == null && this.text4 == null) {
                if (this.text1.getText().length() > 0 && this.text2.getText().length() > 0) {
                    this.button1.setEnabled(true);
                    return;
                } else {
                    this.button1.setEnabled(false);
                    return;
                }
            }
            if (this.text4 == null) {
                if (this.text1.getText().length() > 0 && this.text2.getText().length() > 0 && this.text3.getText().length() > 0) {
                    this.button1.setEnabled(true);
                    return;
                } else {
                    this.button1.setEnabled(false);
                    return;
                }
            }
            if ((this.text1.getText().length() > 0 && this.rbutton1.isSelected()) || ((this.text2.getText().length() > 0 && this.rbutton2.isSelected()) || ((this.text3.getText().length() > 0 && this.rbutton3.isSelected()) || (this.text4.getText().length() > 0 && this.rbutton4.isSelected())))) {
                this.button1.setEnabled(true);
            } else {
                this.button1.setEnabled(false);
            }
        }
    }

    public void remove(int offset, int len) {
        try {
            super.remove(offset, len);
        } catch (BadLocationException e) {
        }
        if (this.button1 != null) {
            if (this.text2 == null) {
                if (this.text1.getText().length() > 0) {
                    this.button1.setEnabled(true);
                    return;
                } else {
                    this.button1.setEnabled(false);
                    return;
                }
            }
            if (this.text3 == null && this.text4 == null) {
                if (this.text1.getText().length() > 0 && this.text2.getText().length() > 0) {
                    this.button1.setEnabled(true);
                    return;
                } else {
                    this.button1.setEnabled(false);
                    return;
                }
            }
            if (this.text4 == null) {
                if (this.text1.getText().length() > 0 && this.text2.getText().length() > 0 && this.text3.getText().length() > 0) {
                    this.button1.setEnabled(true);
                    return;
                } else {
                    this.button1.setEnabled(false);
                    return;
                }
            }
            if ((this.text1.getText().length() > 0 && this.rbutton1.isSelected()) || ((this.text2.getText().length() > 0 && this.rbutton2.isSelected()) || ((this.text3.getText().length() > 0 && this.rbutton3.isSelected()) || (this.text4.getText().length() > 0 && this.rbutton4.isSelected())))) {
                this.button1.setEnabled(true);
            } else {
                this.button1.setEnabled(false);
            }
        }
    }

    public void setLength(int len) {
        this.limit = len;
        if (getLength() > this.limit) {
            try {
                remove(0, getLength());
            } catch (Exception e) {
            }
        }
    }
}
