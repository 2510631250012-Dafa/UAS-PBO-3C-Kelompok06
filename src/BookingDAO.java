package id.kickoff.dao;
import id.kickoff.config.Koneksi;import id.kickoff.model.Lapangan;
import java.sql.*;import java.math.*;import java.time.*;import java.util.*;
public class BookingDAO{
 public int buatBooking(int idPengguna,int idLapangan,LocalDate t,LocalTime mulai,LocalTime selesai)throws SQLException{
  if(!selesai.isAfter(mulai))throw new SQLException("Jam selesai harus setelah jam mulai.");
  try(Connection c=Koneksi.getConnection()){
   c.setAutoCommit(false);
   try{
    // Kunci baris lapangan selama pemeriksaan agar dua transaksi tidak mudah lolos bersamaan.
    BigDecimal harga;
    try(PreparedStatement p=c.prepareStatement("SELECT harga_per_jam FROM lapangan WHERE id_lapangan=? AND status=1 FOR UPDATE")){
     p.setInt(1,idLapangan);try(ResultSet r=p.executeQuery()){if(!r.next())throw new SQLException("Lapangan tidak aktif/tidak ditemukan.");harga=r.getBigDecimal(1);}
    }
    String overlap="SELECT COUNT(*) FROM pemesanan WHERE id_lapangan=? AND tanggal_booking=? AND status_booking NOT IN ('Dibatalkan','Ditolak') AND jam_mulai < ? AND jam_selesai > ?";
    try(PreparedStatement p=c.prepareStatement(overlap)){
     p.setInt(1,idLapangan);p.setDate(2,java.sql.Date.valueOf(t));p.setTime(3,Time.valueOf(selesai));p.setTime(4,Time.valueOf(mulai));
     try(ResultSet r=p.executeQuery()){r.next();if(r.getInt(1)>0)throw new SQLException("Jadwal bentrok. Pilih jam lain.");}
    }
    long menit=Duration.between(mulai,selesai).toMinutes();
    BigDecimal total=harga.multiply(BigDecimal.valueOf(menit)).divide(BigDecimal.valueOf(60),2,RoundingMode.HALF_UP);
    String ins="INSERT INTO pemesanan(id_pengguna,id_lapangan,tanggal_booking,jam_mulai,jam_selesai,total_harga,status_booking) VALUES(?,?,?,?,?,?,'Menunggu')";
    int id;
    try(PreparedStatement p=c.prepareStatement(ins,Statement.RETURN_GENERATED_KEYS)){
     p.setInt(1,idPengguna);p.setInt(2,idLapangan);p.setDate(3,java.sql.Date.valueOf(t));p.setTime(4,Time.valueOf(mulai));p.setTime(5,Time.valueOf(selesai));p.setBigDecimal(6,total);p.executeUpdate();
     try(ResultSet k=p.getGeneratedKeys()){if(!k.next())throw new SQLException("ID booking gagal dibuat");id=k.getInt(1);}
    }
    c.commit();return id;
   }catch(SQLException e){c.rollback();throw e;}finally{c.setAutoCommit(true);}
  }
 }
 public List<Object[]> daftar(Integer idPelanggan)throws SQLException{
  List<Object[]> rows=new ArrayList<>();
  String sql="SELECT pm.id_pemesanan,pg.nama,pg.no_telepon,l.nama_lapangan,pm.tanggal_booking,pm.jam_mulai,pm.jam_selesai,pm.total_harga,pm.status_booking,"+
   "COALESCE((SELECT SUM(pb.jumlah_bayar) FROM pembayaran pb WHERE pb.id_pemesanan=pm.id_pemesanan AND pb.status_pembayaran='Berhasil'),0) dibayar "+
   "FROM pemesanan pm JOIN pengguna pg ON pg.id_pengguna=pm.id_pengguna JOIN lapangan l ON l.id_lapangan=pm.id_lapangan "+
   (idPelanggan==null?"":"WHERE pm.id_pengguna=? ")+"ORDER BY pm.id_pemesanan DESC";
  try(Connection c=Koneksi.getConnection();PreparedStatement p=c.prepareStatement(sql)){
   if(idPelanggan!=null)p.setInt(1,idPelanggan);try(ResultSet r=p.executeQuery()){while(r.next())rows.add(new Object[]{
    r.getInt("id_pemesanan"),r.getString("nama"),r.getString("no_telepon"),r.getString("nama_lapangan"),r.getDate("tanggal_booking"),
    r.getTime("jam_mulai")+" - "+r.getTime("jam_selesai"),r.getBigDecimal("total_harga"),r.getBigDecimal("dibayar"),r.getString("status_booking")});}
  }return rows;
 }
 public void status(int id,String status)throws SQLException{
  try(Connection c=Koneksi.getConnection();PreparedStatement p=c.prepareStatement("UPDATE pemesanan SET status_booking=? WHERE id_pemesanan=?")){
   p.setString(1,status);p.setInt(2,id);p.executeUpdate();
  }
 }
 public void hapus(int id)throws SQLException{
  try(Connection c=Koneksi.getConnection()){c.setAutoCommit(false);try{
   try(PreparedStatement p=c.prepareStatement("DELETE FROM pembayaran WHERE id_pemesanan=?")){p.setInt(1,id);p.executeUpdate();}
   try(PreparedStatement p=c.prepareStatement("DELETE FROM pemesanan WHERE id_pemesanan=?")){p.setInt(1,id);p.executeUpdate();}
   c.commit();
  }catch(SQLException e){c.rollback();throw e;}}
 }
}
