package id.kickoff.model;

import java.math.BigDecimal;

public class Lapangan {

    private final int id;
    private final String nama, jenis;
    private final BigDecimal harga;
    private final int status;

    public Lapangan(int id, String nama, String jenis,
                    BigDecimal harga, int status) {
        this.id = id;
        this.nama = nama;
        this.jenis = jenis;
        this.harga = harga;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getJenis() {
        return jenis;
    }

    public BigDecimal getHarga() {
        return harga;
    }

    public int getStatus() {
        return status;
    }

    public String toString() {
        return nama + " | Rp" + harga.toPlainString() + "/jam";
    }
}