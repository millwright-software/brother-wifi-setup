package defpackage;

import java.io.File;

/**
 * Resolves runtime resource files (wdsw.ini, GIFs, help HTML) to absolute
 * paths. The original code loads them with bare relative paths, which the
 * OS resolves against the real process working directory — correct when a
 * launcher script cd's into resources/ first, but wrong for the jpackage
 * app, whose working directory is / no matter what -Duser.dir says.
 */
public class AppDir {
    private static final String BASE = computeBase();

    private static String computeBase() {
        // Launcher scripts cd into the resource dir, and the jpackage
        // launcher sets user.dir to $APPDIR, so this covers both.
        String cwd = System.getProperty("user.dir", ".");
        if (new File(cwd, SetupWiz.IniFileName).exists()) {
            return cwd;
        }
        // Fallback: the jar always sits next to the resources.
        try {
            File jar = new File(AppDir.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            File dir = jar.getParentFile();
            if (dir != null && new File(dir, SetupWiz.IniFileName).exists()) {
                return dir.getPath();
            }
        } catch (Exception e) {
        }
        return cwd;
    }

    public static String path(String name) {
        return new File(BASE, name).getPath();
    }
}
