package com.iduka.util;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    static {
        try { Class.forName("com.mysql.cj.jdbc.Driver"); }
        catch (ClassNotFoundException e) { throw new RuntimeException("MySQL Driver not found", e); }
    }

    public static Connection getConnection() throws SQLException {
        // ── Aiven / Railway environment variables ──────────────────────────
        // Set these in Railway dashboard under Variables:
        //   DB_HOST     = mysql-1539e0a7-furahajackson188-0cc8.a.aivencloud.com
        //   DB_PORT     = 15401
        //   DB_NAME     = defaultdb
        //   DB_USER     = avnadmin
        //   DB_PASSWORD = (your Aiven password)
        // ──────────────────────────────────────────────────────────────────
        String host = getEnv("DB_HOST",     "localhost");
        String port = getEnv("DB_PORT",     "3306");
        String db   = getEnv("DB_NAME",     "iduka_db");
        String user = getEnv("DB_USER",     "root");
        String pass = getEnv("DB_PASSWORD", "");

        // Aiven requires SSL=true, local dev uses SSL=false
        boolean isAiven = host.contains("aivencloud.com");
        String ssl = isAiven
            ? "useSSL=true&requireSSL=true&verifyServerCertificate=false"
            : "useSSL=false";

        String url = "jdbc:mysql://" + host + ":" + port + "/" + db
                   + "?" + ssl
                   + "&serverTimezone=UTC"
                   + "&allowPublicKeyRetrieval=true"
                   + "&createDatabaseIfNotExist=true"
                   + "&characterEncoding=UTF-8";

        return DriverManager.getConnection(url, user, pass);
    }

    private static String getEnv(String key, String defaultVal) {
        String v = System.getenv(key);
        return (v != null && !v.isEmpty()) ? v : defaultVal;
    }
}
