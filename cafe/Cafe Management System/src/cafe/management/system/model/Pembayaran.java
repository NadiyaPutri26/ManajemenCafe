/* FILE: cafe/management/system/model/Pembayaran.java */
package cafe.management.system.model;

import java.io.Serializable;
import java.util.Date;

public class Pembayaran implements Serializable {

    private String idPembayaran;
    private Date tanggalBayar;
    private long totalBayar; // Menggunakan long (cukup untuk nominal uang)
    private String statusBayar;
    
    // Foreign Keys (Menyimpan ID saja, bukan objek penuh)
    private String idJenis;      // FK ke jenis_pembayaran
    private String idKasir;      // FK ke kasir
    private String idPenjualan;  // FK ke penjualan

    // Konstruktor Kosong
    public Pembayaran() {
    }

    // Konstruktor Lengkap
    public Pembayaran(String idPembayaran, Date tanggalBayar, long totalBayar, String statusBayar, String idJenis, String idKasir, String idPenjualan) {
        this.idPembayaran = idPembayaran;
        this.tanggalBayar = tanggalBayar;
        this.totalBayar = totalBayar;
        this.statusBayar = statusBayar;
        this.idJenis = idJenis;
        this.idKasir = idKasir;
        this.idPenjualan = idPenjualan;
    }

    // --- GETTER & SETTER ---

    public String getIdPembayaran() {
        return idPembayaran;
    }

    public void setIdPembayaran(String idPembayaran) {
        this.idPembayaran = idPembayaran;
    }

    public Date getTanggalBayar() {
        return tanggalBayar;
    }

    public void setTanggalBayar(Date tanggalBayar) {
        this.tanggalBayar = tanggalBayar;
    }

    public long getTotalBayar() {
        return totalBayar;
    }

    public void setTotalBayar(long totalBayar) {
        this.totalBayar = totalBayar;
    }

    public String getStatusBayar() {
        return statusBayar;
    }

    public void setStatusBayar(String statusBayar) {
        this.statusBayar = statusBayar;
    }

    public String getIdJenis() {
        return idJenis;
    }

    public void setIdJenis(String idJenis) {
        this.idJenis = idJenis;
    }

    public String getIdKasir() {
        return idKasir;
    }

    public void setIdKasir(String idKasir) {
        this.idKasir = idKasir;
    }

    public String getIdPenjualan() {
        return idPenjualan;
    }

    public void setIdPenjualan(String idPenjualan) {
        this.idPenjualan = idPenjualan;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idPembayaran != null ? idPembayaran.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Pembayaran)) {
            return false;
        }
        Pembayaran other = (Pembayaran) object;
        return (this.idPembayaran != null || other.idPembayaran == null) && (this.idPembayaran == null || this.idPembayaran.equals(other.idPembayaran));
    }

    @Override
    public String toString() {
        return "Pembayaran{" + "idPembayaran=" + idPembayaran + ", total=" + totalBayar + ", status=" + statusBayar + '}';
    }
}