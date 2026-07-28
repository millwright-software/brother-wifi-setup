package defpackage;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

/* loaded from: SetupWizard.jar:AbstractCommunication.class */
abstract class AbstractCommunication {
    String destination = "255.255.255.255";
    byte type = -96;
    int req_id = 0;
    String community = SnmpContext.Default_Community;
    private int timeOut = 3;
    private int whatErr = -1;
    private int whereErr = -1;
    private InetAddress fromIP = null;

    AbstractCommunication() {
    }

    InetAddress getFromIP() {
        return this.fromIP;
    }

    int getWhatErr() {
        return this.whatErr;
    }

    void setTimeout(int i) {
        this.timeOut = i;
    }

    synchronized void send(DatagramSocket socket, String destination, byte[] encodedPacket) throws IOException {
        try {
            if (MyUtility.debug == 2) {
                System.out.println("Send Data(byte):");
                for (byte b : encodedPacket) {
                    System.out.print(new StringBuilder().append(SnmpUtilities.toHex(b)).append(" ").toString());
                }
                System.out.println("End Send Data(byte)");
            }
            InetAddress address = InetAddress.getByName(destination);
            DatagramPacket packet = new DatagramPacket(encodedPacket, encodedPacket.length, address, 161);
            socket.send(packet);
        } catch (Exception e) {
            if (SetupWizard.debugLevel > 0) {
                e.printStackTrace();
            }
        }
    }

    synchronized varbind[] receive(DatagramSocket socket) throws IOException {
        varbind[] respVarbinds = null;
        byte[] buff = new byte[1024];
        try {
            socket.setSoTimeout(this.timeOut);
            DatagramPacket packet = new DatagramPacket(buff, buff.length);
            socket.receive(packet);
            this.fromIP = packet.getAddress();
            byte[] resByte = packet.getData();
            ByteArrayInputStream bs = new ByteArrayInputStream(resByte);
            varbind[] dummy = decResPacket(bs);
            if (MyUtility.debug == 2) {
                System.out.println("Response Data(byte):");
                for (byte b : resByte) {
                    System.out.print(new StringBuilder().append(SnmpUtilities.toHex(b)).append(" ").toString());
                }
                System.out.println("End Response Data(byte)");
            }
            if (dummy != null) {
                if (MyUtility.debug == 1) {
                    System.out.println("Response Data:");
                    for (varbind varbindVar : dummy) {
                        System.out.println(varbindVar.toString());
                    }
                    System.out.println("End Response Data");
                }
                respVarbinds = dummy;
            }
            socket.setSoTimeout(0);
        } catch (Exception e) {
            if (MyUtility.debug == 1) {
                e.printStackTrace();
            }
        }
        return respVarbinds;
    }

    byte[] encGetPacket(varbind[] vbs) {
        this.type = (byte) -96;
        this.community = SnmpContext.Default_Community;
        BrMessage brMess = new BrMessage();
        brMess.setAllParam((byte) -96, this.req_id, this.community);
        brMess.addVarbind(vbs);
        byte[] encodePacket = brMess.makePacket();
        return encodePacket;
    }

    byte[] encSetPacket(varbind[] vbs) {
        this.type = (byte) -93;
        this.community = "internal";
        BrMessage brMess = new BrMessage();
        brMess.setAllParam((byte) -93, this.req_id, this.community);
        brMess.addVarbind(vbs);
        byte[] encodePacket = brMess.makePacket();
        return encodePacket;
    }

    varbind[] decResPacket(ByteArrayInputStream in) {
        varbind[] respVarbinds = null;
        try {
            AsnDecoder rpdu = new AsnDecoder();
            AsnPduSequence rpduSeq = rpdu.DecodeSNMP(in, this.community);
            this.whatErr = rpduSeq.getWhatError();
            this.whereErr = rpduSeq.getWhereError();
            if (this.whatErr == 0 && this.whereErr == 0) {
                AsnSequence varBind = rpduSeq.getVarBind();
                int size = varBind.getObjCount();
                respVarbinds = new varbind[size];
                for (int n = 0; n < size; n++) {
                    AsnSequence varSeq = (AsnSequence) varBind.getObj(n);
                    varbind vb = new varbind(varSeq);
                    respVarbinds[n] = vb;
                }
            } else if (SetupWizard.debugLevel > 0) {
                System.out.println(new StringBuilder().append("whatError  ").append(this.whatErr).toString());
                System.out.println(new StringBuilder().append("whereError ").append(this.whereErr).toString());
            }
        } catch (Exception e) {
            if (MyUtility.debug == 1) {
                e.printStackTrace();
            }
        }
        return respVarbinds;
    }
}
