package defpackage;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.LayoutManager;
import java.awt.event.KeyEvent;
import java.util.StringTokenizer;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.text.Document;

/* loaded from: SetupWizard.jar:IPText.class */
public class IPText extends JPanel {
    static int DefaultWidth = 40;
    static int DefaultHeight = 24;
    AddressField[] field;

    public IPText() {
        super.setLayout((LayoutManager) null);
        super.setSize(DefaultWidth * 4, DefaultHeight);
        this.field = new AddressField[4];
        for (int i = 0; i < 4; i++) {
            this.field[i] = new AddressField(this);
            this.field[i].setSize(DefaultWidth, DefaultHeight);
            this.field[i].setLocation(i * DefaultWidth, 0);
            this.field[i].setVisible(true);
            add(this.field[i]);
        }
    }

    public void setDocument(Document[] d) {
        for (int i = 0; i < 4; i++) {
            this.field[i].setDocument(d[i]);
        }
    }

    public void setSize(Dimension d) {
        int w = d.width / 4;
        for (int i = 0; i < 4; i++) {
            this.field[i].setSize(w, d.height);
            this.field[i].setLocation(i * w, 0);
        }
        super.setSize(d);
    }

    public void setSize(int width, int height) {
        int w = width / 4;
        for (int i = 0; i < 4; i++) {
            this.field[i].setSize(w, height);
            this.field[i].setLocation(i * w, 0);
        }
        super.setSize(width, height);
    }

    public void setEnabled(boolean enabled) {
        for (int i = 0; i < 4; i++) {
            this.field[i].setEnabled(enabled);
        }
    }

    public void setTextFont(Font f) {
        for (int i = 0; i < 4; i++) {
            this.field[i].setFont(f);
        }
    }

    public void clear() {
        for (int i = 0; i < 4; i++) {
            this.field[i].setText("");
        }
    }

    public void setText(String str) {
        StringTokenizer st = new StringTokenizer(str, ".");
        clear();
        for (int i = 0; i < 4; i++) {
            try {
                String term = st.nextToken();
                this.field[i].setText(term);
            } catch (Exception e) {
                return;
            }
        }
    }

    public int[] getLength() {
        int[] l = new int[4];
        for (int i = 0; i < 4; i++) {
            l[i] = this.field[i].getText().length();
        }
        return l;
    }

    public String getText() {
        String ret = "";
        String[] t = new String[4];
        for (int i = 0; i < 4; i++) {
            t[i] = this.field[i].getText();
            if (t[i].length() == 0) {
                t[i] = "0";
            }
            ret = new StringBuilder().append(ret).append(t[i]).toString();
            if (i < 3) {
                ret = new StringBuilder().append(ret).append(".").toString();
            }
        }
        return ret;
    }

    /* loaded from: SetupWizard.jar:IPText$AddressField.class */
    private class AddressField extends JTextField {
        int len = 0;
        private final IPText this$0;

        public AddressField(IPText iPText) {
            this.this$0 = iPText;
            enableEvents(8L);
        }

        protected void processKeyEvent(KeyEvent e) {
            boolean charkey = false;
            char c = e.getKeyChar();
            switch (c) {
                case SnmpConstants.SNMP_ERR_WRONGLENGTH /* 8 */:
                case 127:
                    if (this.len <= 0) {
                        return;
                    }
                    break;
                case SnmpConstants.SNMP_ERR_WRONGENCODING /* 9 */:
                    charkey = true;
                    break;
                case '%':
                case '\'':
                case 226:
                case 227:
                    break;
                case '.':
                    e.setKeyCode(9);
                    break;
                default:
                    if ("0123456789".indexOf(c) != -1) {
                        charkey = true;
                        break;
                    } else {
                        return;
                    }
            }
            super.processKeyEvent(e);
            this.len = getText().length();
            if (charkey && this.len >= 3) {
                if (Integer.parseInt(getText()) > 255) {
                    setText("255");
                }
                if (Integer.parseInt(getText()) == 0) {
                    setText("0");
                }
                transferFocus();
            }
        }
    }
}
