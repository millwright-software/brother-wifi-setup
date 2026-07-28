package defpackage;

import java.io.UnsupportedEncodingException;
import java.net.InetAddress;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

/* loaded from: SetupWizard.jar:MyUtility.class */
public class MyUtility {
    static int debug = 0;
    static ResourceBundle myResources = null;
    public static final String CHARASET_ASCII = "ASCII";
    public static final String CHARASET_SJIS = "SJIS";
    public static final String CHARASET_LATIN1 = "ISO8859_1";
    public static final String CHARASET_LATIN2 = "ISO8859_2";
    public static final String CHARASET_CYRILLIC = "ISO8859_5";
    public static final String CHARASET_LATIN5 = "ISO8859_9";
    public static final String CHARASET_GB2312 = "EUC_CN";
    public static final String CHARASET_BIG5 = "Big5";
    public static final String CHARASET_UTF8 = "UTF-8";

    public static void printDebug(String s) {
        if (debug > 0) {
            System.out.println(s);
        }
    }

    public static void isNodeOK(String s) throws MyException {
        boolean ret = true;
        byte[] b = s.getBytes();
        int size = b.length;
        if (0 <= size && size < 32) {
            for (byte b2 : b) {
                if (b2 == 46) {
                    ret = false;
                }
            }
        } else {
            ret = false;
        }
        if (!ret) {
            throw new MyException("Illegal address!");
        }
    }

    public static boolean isConfiguredIP(String address) {
        if (!isIPAddress(address) || isDefaultIP(address) || isAPIPA(address)) {
            return false;
        }
        return true;
    }

    public static boolean canControl(String address) {
        boolean ret;
        if (!isDefaultIP(address) && isAPIPA(address)) {
            String myAddress = null;
            try {
                myAddress = InetAddress.getLocalHost().getHostAddress();
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (isAPIPA(myAddress)) {
                ret = false;
            } else {
                ret = true;
            }
        } else {
            ret = true;
        }
        return ret;
    }

    public static int ipCompare(String ip1, String ip2) {
        int x;
        int ret = 0;
        if (isIPAddress(ip1) && isIPAddress(ip2)) {
            String[] ipStr1 = addressSplitter(ip1);
            String[] ipStr2 = addressSplitter(ip2);
            int i = 0;
            while (true) {
                if (i >= 4) {
                    break;
                }
                if (Integer.parseInt(ipStr1[i]) > Integer.parseInt(ipStr2[i])) {
                    ret = 1;
                    break;
                }
                if (Integer.parseInt(ipStr1[i]) < Integer.parseInt(ipStr2[i])) {
                    ret = -1;
                    break;
                }
                if (Integer.parseInt(ipStr1[i]) == Integer.parseInt(ipStr2[i])) {
                    ret = 0;
                }
                i++;
            }
        } else if (isIPAddress(ip1)) {
            ret = 1;
        } else if (isIPAddress(ip2) || (x = ip1.compareTo(ip2)) < 0) {
            ret = -1;
        } else if (x > 0) {
            ret = 1;
        } else {
            ret = 0;
        }
        return ret;
    }

    public static boolean isDefaultIP(String address) {
        if (address.equals("192.0.0.192")) {
            return true;
        }
        return false;
    }

    public static boolean isAPIPA(String address) {
        boolean ret;
        if (!isDotIP(address)) {
            ret = false;
        } else {
            String[] addressArray = addressSplitter(address);
            int[] intArray = new int[4];
            for (int i = 0; i < 4; i++) {
                intArray[i] = 0;
                intArray[i] = Integer.decode(addressArray[i]).intValue();
            }
            if (intArray[0] == 169 && intArray[1] == 254 && 0 <= intArray[2] && intArray[2] <= 255 && 0 <= intArray[3] && intArray[3] <= 255) {
                ret = true;
            } else {
                ret = false;
            }
        }
        return ret;
    }

    public static String[] addressSplitter(String s) {
        String[] ret = new String[4];
        byte[] b = s.getBytes();
        int p = 0;
        for (int i = 0; i < 4; i++) {
            int k = 0;
            while (b[p + k] != 46) {
                k++;
                if (p + k == b.length) {
                    break;
                }
            }
            byte[] b2 = new byte[k];
            for (int j = 0; j < k; j++) {
                int i2 = p;
                p++;
                b2[j] = b[i2];
            }
            ret[i] = new String(b2);
            p++;
        }
        return ret;
    }

    public static boolean isIPAddress(String address) {
        boolean ret = true;
        if (isDotIP(address)) {
            String[] addressArray = addressSplitter(address);
            for (int i = 0; i < 4; i++) {
                int temp = Integer.decode(addressArray[i]).intValue();
                if (0 > temp || temp > 255) {
                    ret = false;
                }
            }
        } else {
            ret = false;
        }
        return ret;
    }

    public static boolean isIP(String address) throws MyException {
        boolean ret = isIPAddress(address);
        if (!ret) {
            throw new MyException("Illegal address!");
        }
        return ret;
    }

    static boolean isDotIP(String address) {
        boolean ret;
        byte[] b = address.getBytes();
        int piliod = 0;
        for (int i = 0; i < b.length; i++) {
            if (b[i] != 46) {
                if (47 >= b[i] || b[i] >= 58) {
                    break;
                }
            } else {
                piliod++;
            }
        }
        if (piliod == 3) {
            ret = true;
        } else {
            ret = false;
        }
        return ret;
    }

    /* loaded from: SetupWizard.jar:MyUtility$MyException.class */
    static class MyException extends Exception {
        public MyException(String message) {
            super(message);
        }
    }

    public static String getString(String key) {
        String value = null;
        try {
            value = getResourceBundle().getString(key);
        } catch (MissingResourceException e) {
            System.out.println(new StringBuilder().append("java.util.MissingResourceException: Couldn't find value for: ").append(key).toString());
        }
        if (value == null) {
            value = new StringBuilder().append("Could not find resource: ").append(key).append("  ").toString();
        }
        return value;
    }

    public static ResourceBundle getResourceBundle() {
        if (myResources == null) {
            myResources = ResourceBundle.getBundle("MyResources");
        }
        return myResources;
    }

    public static char getMnemonic(String key) {
        return getString(key).charAt(0);
    }

    public static byte[] getEncodedBytes(String s) throws UnsupportedEncodingException {
        Locale currentLocale = Locale.getDefault();
        String charaset = getCharaSet(currentLocale);
        byte[] bt = getEncodedBytes(s, charaset);
        return bt;
    }

    public static byte[] getEncodedBytes(String s, String charaset) throws UnsupportedEncodingException {
        byte[] bt;
        if (charaset == null || charaset.equals("")) {
            bt = s.getBytes();
        } else {
            try {
                bt = s.getBytes(charaset);
            } catch (Exception e) {
                bt = s.getBytes();
            }
        }
        return bt;
    }

    public static String getDecodedString(AsnOctets obj) {
        Locale currentLocale = Locale.getDefault();
        String charaset = getCharaSet(currentLocale);
        String st = getDecodedString(obj, charaset);
        return st;
    }

    public static String getDecodedString(AsnOctets obj, String charaset) {
        String st;
        if (charaset == null || charaset.equals("")) {
            st = obj.getValue();
        } else {
            try {
                byte[] bt = obj.getBytes();
                st = new String(bt, charaset);
            } catch (Exception e) {
                st = obj.getValue();
            }
        }
        return st;
    }

    private static String getCharaSet(Locale locale) {
        String charaset = null;
        String lang = locale.getLanguage();
        if (lang.equals("en")) {
            if (locale.getCountry().equals("NO")) {
                charaset = CHARASET_LATIN1;
            } else {
                charaset = CHARASET_ASCII;
            }
        } else if (lang.equals("fr") || lang.equals("de") || lang.equals("it") || lang.equals("es") || lang.equals("pt") || lang.equals("nl") || lang.equals("no") || lang.equals("sv") || lang.equals("da") || lang.equals("fi")) {
            charaset = CHARASET_LATIN1;
        } else if (lang.equals("zh")) {
            if (locale.getCountry().equals("CN")) {
                charaset = CHARASET_GB2312;
            } else {
                charaset = CHARASET_BIG5;
            }
        } else if (lang.equals("ja")) {
            charaset = CHARASET_SJIS;
        } else if (lang.equals("ru") || lang.equals("bg")) {
            charaset = CHARASET_CYRILLIC;
        }
        return charaset;
    }

    public static String getLanguageCode() {
        Locale locale = getResourceBundle().getLocale();
        return locale.getLanguage();
    }
}
