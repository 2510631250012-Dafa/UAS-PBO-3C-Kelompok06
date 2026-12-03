package id.kickoff.dao;
import id.kickoff.config.Koneksi; import id.kickoff.model.UserSession; import java.sql.*;
public class AuthDAO {
 public UserSession login(String email,String password)throws SQLException{
  String sql="SELECT p.id_pengguna,p.nama,p.email,p.password,CASE WHEN a.id_pengguna IS NOT NULL THEN 'ADMIN' ELSE 'PELANGGAN' END role "+
   "FROM pengguna p LEFT JOIN admin a ON a.id_pengguna=p.id_pengguna LEFT JOIN pelanggan pl ON pl.id_pengguna=p.id_pengguna "+
   "WHERE p.email=? AND (a.id_pengguna IS NOT NULL OR pl.id_pengguna IS NOT NULL)";
  try(Connection c=Koneksi.getConnection();PreparedStatement ps=c.prepareStatement(sql)){
   ps.setString(1,email);try(ResultSet r=ps.executeQuery()){if(!r.next())return null;
    // Akun bawaan SQL dump memakai password plaintext. Migrasi ke BCrypt disarankan sebelum penggunaan nyata.
    if(!password.equals(r.getString("password")))return null;
    return new UserSession(r.getInt("id_pengguna"),r.getString("nama"),r.getString("email"),r.getString("role"));
   }
  }
 }
 public void daftar(String nama,String email,String password,String hp,String alamat)throws SQLException{
  try(Connection c=Koneksi.getConnection()){
   c.setAutoCommit(false);
   try{
    int id;
    String q="INSERT INTO pengguna(nama,email,password,no_telepon) VALUES(?,?,?,?)";
    try(PreparedStatement p=c.prepareStatement(q,Statement.RETURN_GENERATED_KEYS)){
     p.setString(1,nama);p.setString(2,email);p.setString(3,password);p.setString(4,hp);p.executeUpdate();
     try(ResultSet k=p.getGeneratedKeys()){if(!k.next())throw new SQLException("ID pengguna tidak terbentuk");id=k.getInt(1);}
    }
    try(PreparedStatement p=c.prepareStatement("INSERT INTO pelanggan(id_pengguna,alamat,poin) VALUES(?,?,0)")){
     p.setInt(1,id);p.setString(2,alamat);p.executeUpdate();
    }
    c.commit();
   }catch(SQLException e){c.rollback();throw e;}finally{c.setAutoCommit(true);}
  }
 }
}
