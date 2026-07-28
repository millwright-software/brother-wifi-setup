package defpackage;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

/* loaded from: SetupWizard.jar:Message.class */
public class Message {
    static final String MesOpenSystem = "WS99020100";
    static final String MesShardKey = "WS99020110";
    static final String MesWPAPSK = "WS99020120";
    static final String MesWPA8021x = "WS99020130";
    static final String MesWPA80211i = "WS99020140";
    static final String MesWPA2 = "WS99020150";
    static final String MesLEAP = "WS99020160";
    static final String MesEAPFastNone = "WS99020170";
    static final String MesEAPFastMSCHAPv2 = "WS99020180";
    static final String MesEAPFastGTC = "WS99020190";
    static final String MesEAPFastTLS = "WS99020500";
    static final String MesNone = "WS99020200";
    static final String MesWEP = "WS99020210";
    static final String MesTKIP = "WS99020220";
    static final String MesAES = "WS99020230";
    static final String MesCKIP = "WS99020240";
    static final String MesEAPMD5 = "WS99020300";
    static final String MesEAPTLS = "WS99020310";
    static final String MesEAPTTLS = "WS99020320";
    static final String MesEAPPEAP = "WS99020330";
    static final String MesEAPLEAP = "WS99020340";
    static final String MesEAPFAST = "WS99020350";
    List<String> keylist = new ArrayList<>();
    List<String> vallist = new ArrayList<>();

    Message(String name) throws IOException {
        String val;
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(AppDir.path(name)), MyUtility.CHARASET_UTF8));
            while (true) {
                String line = reader.readLine();
                if (line != null) {
                    if (line.length() > 0) {
                        StringTokenizer st = new StringTokenizer(line, ",", true);
                        try {
                            String key = st.nextToken();
                            try {
                                st.nextToken();
                                val = st.nextToken("");
                            } catch (Exception e) {
                                val = "";
                            }
                            this.keylist.add(key);
                            this.vallist.add(removeAmp(val));
                            if (SetupWizard.debugLevel > 3) {
                                System.err.println(new StringBuilder().append(key).append(" : ").append(val).toString());
                            }
                        } catch (Exception e2) {
                        }
                    }
                } else {
                    return;
                }
            }
        } catch (IOException e3) {
            new MessageDialog("Can not read Message file");
        } catch (Exception e4) {
        }
    }

    public String getMessage(String key) {
        int index = this.keylist.indexOf(key);
        return index >= 0 ? this.vallist.get(index) : key;
    }

    public String removeAmp(String src) {
        boolean z;
        String ret = "";
        boolean esc = false;
        for (int i = 0; i < src.length(); i++) {
            char c = src.charAt(i);
            if (c != '&' || esc) {
                ret = new StringBuilder().append(ret).append(c).toString();
                z = false;
            } else {
                z = true;
            }
            esc = z;
        }
        return ret;
    }
}
