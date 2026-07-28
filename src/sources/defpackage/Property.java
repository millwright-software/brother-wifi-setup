package defpackage;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Properties;
import java.util.StringTokenizer;

/* loaded from: SetupWizard.jar:Property.class */
public class Property {
    HashMap list = new HashMap();

    Property(String name) throws IOException {
        try {
            BufferedReader reader = new BufferedReader(new FileReader(AppDir.path(name)));
            String section = "";
            while (true) {
                String line = reader.readLine();
                if (line != null) {
                    if (line.length() > 0 && line.charAt(0) != '#') {
                        if (line.trim().charAt(0) == '[') {
                            String t = line.trim();
                            String t2 = t.substring(1, t.lastIndexOf("]"));
                            if (t2.length() > 0) {
                                Properties newsection = new Properties();
                                this.list.put(t2, newsection);
                                section = t2;
                            }
                        } else {
                            try {
                                StringTokenizer st = new StringTokenizer(line.trim(), "=");
                                String key = st.nextToken();
                                String val = st.nextToken();
                                if (key.length() > 0) {
                                    Properties s = (Properties) this.list.get(section);
                                    s.setProperty(key, val);
                                }
                            } catch (Exception e) {
                            }
                        }
                    }
                } else {
                    return;
                }
            }
        } catch (Exception e2) {
            new MessageDialog("Can not read INI file");
        }
    }

    public String get(String sect, String key) {
        Properties p = (Properties) this.list.get(sect);
        if (p != null && p.getProperty(key) != null) {
            return p.getProperty(key);
        }
        return new String("");
    }
}
