package id.kickoff.dao;
import id.kickoff.config.Koneksi;import java.sql.*;import java.math.*;import java.time.LocalDate;
public class PembayaranDAO{
 public BigDecimal totalBooking(int id)throws SQLException{
  try(Connection c=Koneksi.getConnection();PreparedStatement p=c.prepareStatement("SELECT total_harga FROM pemesanan WHERE id_pemesanan=?")){
   p.setInt(1,id);try(ResultSet r=p.executeQuery()){if(!r.next())throw new SQLException("Booking tidak ditemukan");return r.getBigDecimal(1);}
  }
 }
 public BigDecimal totalTerbayar(int id)throws SQLException{
  try(Connection c=Koneksi.getConnection();PreparedStatement p=c.prepareStatement("SELECT COALESCE(SUM(jumlah_bayar),0) FROM pembayaran WHERE id_pemesanan=? AND status_pembayaran='Berhasil'")){
   p.setInt(1,id);try(ResultSet r=p.executeQuery()){r.next();return r.getBigDecimal(1);}
  }
 }
 public BigDecimal sisa(int id)throws SQLException{return totalBooking(id).subtract(totalTerbayar(id)).max(BigDecimal.ZERO);}
 public void catat(int id,String metode,BigDecimal nominal)throws SQLException{
  if(nominal==null||nominal.compareTo(BigDecimal.ZERO)<=0)throw new SQLException("Nominal pembayaran harus lebih dari nol.");
  try(Connection c=Koneksi.getConnection()){
   c.setAutoCommit(false);
   try{
    BigDecimal total;
    try(PreparedStatement p=c.prepareStatement("SELECT total_harga FROM pemesanan WHERE id_pemesanan=? FOR UPDATE")){
     p.setInt(1,id);try(ResultSet r=p.executeQuery()){if(!r.next())throw new SQLException("Booking tidak ditemukan.");total=r.getBigDecimal(1);}
    }
    BigDecimal paid;
    try(PreparedStatement p=c.prepareStatement("SELECT COALESCE(SUM(jumlah_bayar),0) FROM pembayaran WHERE id_pemesanan=? AND status_pembayaran='Berhasil'")){
     p.setInt(1,id);try(ResultSet r=p.executeQuery()){r.next();paid=r.getBigDecimal(1);}
    }
    BigDecimal remaining=total.subtract(paid);
    if(nominal.compareTo(remaining)>0)throw new SQLException("Nominal melebihi sisa tagihan Rp"+remaining);
    String jenis=nominal.compareTo(remaining)==0?"Lunas":"DP";
    try(PreparedStatement p=c.prepareStatement("INSERT INTO pembayaran(id_pemesanan,tanggal_bayar,metode_pembayaran,jenis_pembayaran,jumlah_bayar,status_pembayaran) VALUES(?,?,?,?,?,'Berhasil')")){
     p.setInt(1,id);p.setDate(2,Date.valueOf(LocalDate.now()));p.setString(3,metode);p.setString(4,jenis);p.setBigDecimal(5,nominal);p.executeUpdate();
    }
    if(nominal.compareTo(remaining)==0){
     try(PreparedStatement p=c.prepareStatement("UPDATE pemesanan SET status_booking='Terkonfirmasi' WHERE id_pemesanan=? AND status_booking='Menunggu'")){
      p.setInt(1,id);p.executeUpdate();
     }
    }
    c.commit();
   }catch(SQLException e){c.rollback();throw e;}finally{c.setAutoCommit(true);}
  }
 }
}
