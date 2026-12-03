package id.kickoff.dao;
import id.kickoff.config.Koneksi;import id.kickoff.model.Lapangan;import java.sql.*;import java.math.BigDecimal;import java.util.*;
public class LapanganDAO{
 public List<Lapangan> semua(boolean hanyaAktif)throws SQLException{
  List<Lapangan> out=new ArrayList<>();String sql="SELECT * FROM lapangan "+(hanyaAktif?"WHERE status=1 ":"")+"ORDER BY id_lapangan";
  try(Connection c=Koneksi.getConnection();PreparedStatement p=c.prepareStatement(sql);ResultSet r=p.executeQuery()){
   while(r.next())out.add(new Lapangan(r.getInt("id_lapangan"),r.getString("nama_lapangan"),r.getString("jenis_lapangan"),r.getBigDecimal("harga_per_jam"),r.getInt("status")));
  }return out;
 }
 public void simpan(Integer id,String nama,String jenis,BigDecimal harga,int status)throws SQLException{
  String sql=id==null?"INSERT INTO lapangan(nama_lapangan,jenis_lapangan,harga_per_jam,status) VALUES(?,?,?,?)":
   "UPDATE lapangan SET nama_lapangan=?,jenis_lapangan=?,harga_per_jam=?,status=? WHERE id_lapangan=?";
  try(Connection c=Koneksi.getConnection();PreparedStatement p=c.prepareStatement(sql)){
   p.setString(1,nama);p.setString(2,jenis);p.setBigDecimal(3,harga);p.setInt(4,status);if(id!=null)p.setInt(5,id);p.executeUpdate();
  }
 }
 public void hapus(int id)throws SQLException{
  try(Connection c=Koneksi.getConnection();PreparedStatement p=c.prepareStatement("DELETE FROM lapangan WHERE id_lapangan=?")){
   p.setInt(1,id);p.executeUpdate();
  }
 }
}
