package defpackage;

/* loaded from: SetupWizard.jar:SnmpUtilities.class */
public class SnmpUtilities {
    private static final String version_id = "@(#)$Id: SnmpUtilities.java,v 1.17 2002/10/10 15:13:57 birgit Exp $ Copyright Westhawk Ltd";
    static final char[] HEX_DIGIT = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'};

    public static String getSnmpVersionString(int version) {
        String versionString;
        switch (version) {
            case 0:
                versionString = "SNMPv1";
                break;
            case 1:
                versionString = "SNMPv2c";
                break;
            case 2:
            default:
                versionString = new StringBuilder().append("Unsupported version no ").append(version).toString();
                break;
            case 3:
                versionString = "SNMPv3";
                break;
        }
        return versionString;
    }

    public static byte[] toBytes(String hexStr) {
        byte[] bytes = new byte[0];
        if (hexStr != null) {
            String hexStr2 = hexStr.toUpperCase();
            int len = hexStr2.length();
            bytes = new byte[len / 2];
            int sPos = 0;
            int bPos = 0;
            while (sPos < len) {
                char a = hexStr2.charAt(sPos);
                char b = hexStr2.charAt(sPos + 1);
                int v1 = Character.digit(a, 16);
                int v2 = Character.digit(b, 16);
                int v3 = (v1 * 16) + v2;
                bytes[bPos] = (byte) v3;
                sPos += 2;
                bPos++;
            }
        }
        return bytes;
    }

    public static void dumpBytes(String headerStr, byte[] bytes) {
        System.out.println();
        System.out.println(headerStr);
        System.out.println(new StringBuilder().append("bytes.length: ").append(bytes.length).toString());
        int len = bytes.length;
        for (int i = 0; i < len; i++) {
            System.out.print(new StringBuilder().append(toHex(bytes[i])).append(" ").toString());
            if (0 == (i + 1) % 8) {
                System.out.println();
            }
        }
        System.out.println();
        System.out.println();
    }

    public static String toHexString(byte[] bytes) {
        String str = "";
        if (bytes != null) {
            for (byte b : bytes) {
                str = new StringBuilder().append(str).append(toHex(b)).toString();
            }
        }
        return str;
    }

    public static String toHex(int val) {
        int val1 = (val >> 4) & 15;
        int val2 = val & 15;
        return new StringBuilder().append("").append(HEX_DIGIT[val1]).append(HEX_DIGIT[val2]).toString();
    }

    public static boolean areBytesEqual(byte[] array1, byte[] array2) {
        boolean same = true;
        int len1 = array1.length;
        if (len1 == array2.length) {
            for (int i = 0; i < len1 && same; i++) {
                same = array1[i] == array2[i];
            }
        } else {
            same = false;
        }
        return same;
    }
}
