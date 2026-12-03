
package id.kickoff.config;
import java.sql.*;
public final class Koneksi {
    private static final String URL="jdbc:mysql://localhost:3306/booking_futsal_update?useSSL=false&serverTimezone=Asia/Jakarta";
    private static final String USER="root", PASSWORD="";
    private Koneksi(){}
    public static Connection getConnection() throws SQLException { return DriverManager.getConnection(URL,USER,PASSWORD); }
}
