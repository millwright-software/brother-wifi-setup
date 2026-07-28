package defpackage;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.util.StringTokenizer;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;

/* loaded from: SetupWizard.jar:MultiLineLabel.class */
public class MultiLineLabel extends JComponent {
    String lang;

    MultiLineLabel() {
        this.lang = "";
        setLayout(new BoxLayout(this, 1));
    }

    MultiLineLabel(String lang) {
        this.lang = lang;
        setLayout(new BoxLayout(this, 1));
    }

    public void setText(String text) {
        StringTokenizer st = new StringTokenizer(text, " \n", true);
        Font f = getFont();
        FontMetrics fm = getFontMetrics(f);
        Dimension size = getSize();
        if (getComponentCount() > 0) {
            removeAll();
        }
        String line0 = "";
        try {
            try {
            } catch (Exception e) {
                if (SetupWizard.debugLevel > 0) {
                    System.err.println(e);
                }
                if (line0.length() > 0) {
                    JLabel l = new JLabel(line0.trim());
                    l.setFont(f);
                    add(l);
                }
            }
            if (st.hasMoreTokens()) {
                line0 = st.nextToken();
                if (fm.stringWidth(line0) > size.width || this.lang.equals("jpn") || this.lang.equals("chi")) {
                    int chrest = text.length();
                    int ind = 0;
                    line0 = "";
                    do {
                        int fmwidth = fm.stringWidth(new StringBuilder().append(line0).append(text.charAt(ind)).toString());
                        if (fmwidth > size.width - 2 || text.charAt(ind) == '\n') {
                            JLabel l2 = new JLabel(line0);
                            l2.setFont(f);
                            add(l2);
                            line0 = "";
                        }
                        int i = ind;
                        ind++;
                        line0 = new StringBuilder().append(line0).append(text.charAt(i)).toString();
                        chrest--;
                    } while (chrest > 0);
                    if (ind < chrest) {
                        JLabel l3 = new JLabel(line0);
                        l3.setFont(f);
                        add(l3);
                        line0 = "";
                    }
                } else {
                    while (st.hasMoreTokens()) {
                        String nexttk = st.nextToken();
                        int fmwidth2 = fm.stringWidth(new StringBuilder().append(line0).append(nexttk).toString());
                        if (fmwidth2 > size.width - 2 || nexttk.equals("\n")) {
                            String line = line0.trim();
                            if (line.length() == 0) {
                                line = " ";
                            }
                            JLabel l4 = new JLabel(line);
                            l4.setFont(f);
                            add(l4);
                            if (nexttk.equals("\n")) {
                                if (st.hasMoreTokens()) {
                                    line0 = nexttk;
                                } else {
                                    line0 = nexttk;
                                    break;
                                }
                            } else if (st.hasMoreTokens()) {
                                line0 = nexttk;
                            } else {
                                line0 = nexttk;
                                break;
                            }
                            validate();
                        }
                        line0 = new StringBuilder().append(line0).append(nexttk).toString();
                        if (!st.hasMoreTokens()) {
                            break;
                        }
                    }
                }
            }
            if (line0.length() > 0) {
                JLabel l5 = new JLabel(line0.trim());
                l5.setFont(f);
                add(l5);
            }
            validate();
        } catch (Throwable th) {
            if (line0.length() > 0) {
                JLabel l6 = new JLabel(line0.trim());
                l6.setFont(f);
                add(l6);
            }
            throw th;
        }
    }
}
