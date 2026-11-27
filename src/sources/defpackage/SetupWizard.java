package defpackage;

import java.io.File;
import java.io.IOException;
import javax.swing.UIManager;

/* loaded from: SetupWizard.jar:SetupWizard.class */
public class SetupWizard {
    static final String version_id = "@(#)$Id: SetupWizard,v 2.03 2005/09/08\nCopyright(C) 2004,2005 Brother Industries, Ltd.";
    static final String lockfilename = "/tmp/SetupWiz.lock";
    static final int StatusError = 0;
    static final int StatusNormal = 1;
    static final int StatusCancel = 2;
    static final int StatusBack = 3;
    static final int StatusManual = 4;
    static boolean dummyConnect = false;
    static boolean dummySequence = false;
    static int debugLevel = 0;
    static int exitstatus = 0;
    static int securityRoute = 0;
    /** Held for the life of the process; see main(). */
    static java.nio.channels.FileLock instanceLock;

    public static void main(String[] args) throws IOException {
        if (debugLevel > 0) {
            System.err.println(new StringBuilder().append("Java version :").append(System.getProperty("java.version")).toString());
            System.err.println(new StringBuilder().append("OS and version :").append(System.getProperty("os.name")).append(" ").append(System.getProperty("os.version")).toString());
        }
        try {
            // Single-instance guard. The original exited whenever the lock
            // file existed, so a file left behind by a force-quit or crash
            // made every later launch exit silently with no window. Hold an
            // OS-level lock instead: it is released when the process dies,
            // however it dies, so a leftover file never blocks a launch.
            File lockfile = new File(lockfilename);
            lockfile.deleteOnExit();
            java.nio.channels.FileChannel lockChannel =
                    new java.io.RandomAccessFile(lockfile, "rw").getChannel();
            instanceLock = lockChannel.tryLock();
            if (instanceLock == null) {
                System.exit(exitstatus);
            }
        } catch (IOException e) {
            if (debugLevel > 0) {
                System.err.println(e);
            }
        }
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e2) {
            if (debugLevel > 0) {
                System.err.println("UIManager.setLookAndFeel() error");
            }
        }
        try {
            new SetupWiz(args);
        } catch (InterruptedException e3) {
            Thread.currentThread().interrupt();
            if (debugLevel > 0) {
                System.err.println(e3);
            }
        }
    }
}
