package com.iduka.util;
import java.io.File;
import java.nio.file.*;

public class UploadConfig {

    /**
     * Returns the upload base directory.
     * On Railway: uses /tmp/iduka_uploads (writable)
     * Locally:    uses ~/iduka_uploads
     */
    public static String getUploadBase() {
        // Railway / cloud: use UPLOAD_PATH env var if set
        String envPath = System.getenv("UPLOAD_PATH");
        if (envPath != null && !envPath.isEmpty()) return envPath;

        // Railway containers have /tmp as writable storage
        // (Note: /tmp is ephemeral on Railway - files lost on restart)
        // For persistent storage, set UPLOAD_PATH to a volume mount
        if (isRailway()) return "/tmp/iduka_uploads";

        // Local development: use home directory
        return System.getProperty("user.home") + File.separator + "iduka_uploads";
    }

    private static boolean isRailway() {
        return System.getenv("RAILWAY_ENVIRONMENT") != null
            || System.getenv("RAILWAY_PROJECT_ID") != null;
    }

    public static void ensureDir(String subDir) {
        try {
            Files.createDirectories(Paths.get(getUploadBase(), subDir));
        } catch (Exception e) {
            System.err.println("Could not create upload dir: " + e.getMessage());
        }
    }
}
