package defpackage;

import java.awt.LayoutManager;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;

/* loaded from: SetupWizard.jar:MessageDialog.class */
public class MessageDialog extends JDialog implements ActionListener {
    MessageDialog(String message) {
        setModal(true);
        setResizable(false);
        setSize(400, 200);
        getContentPane().setLayout((LayoutManager) null);
        setLocationRelativeTo(null);
        JLabel lbl = new JLabel();
        lbl.setLocation(40, 50);
        lbl.setSize(320, 30);
        lbl.setHorizontalTextPosition(10);
        lbl.setHorizontalAlignment(0);
        lbl.setText(message);
        lbl.setVisible(true);
        JButton btn = new JButton();
        btn.setLocation(150, 120);
        btn.setSize(100, 30);
        btn.setText("OK");
        btn.setVisible(true);
        btn.addActionListener(this);
        getContentPane().add(lbl);
        getContentPane().add(btn);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        dispose();
    }
}
