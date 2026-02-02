package util;

import database.JDBConnection;

public class DatabaseStatus {
    public static boolean online() {
        try {
            JDBConnection.getConnection().close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

}
