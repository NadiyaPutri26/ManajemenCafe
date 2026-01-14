/* FILE: cafe/management/system/model/Produk.java */
package cafe.management.system.model;

import java.io.Serializable;
import java.util.Date;

public class Produk implements Serializable {

    private String idProduk;
    private String namaProduk;
    private int hargaProduk; // Menggunakan int primitif untuk efisiensi
    private Date tanggalMasukProduk;
    
    // --- KOLOM BARU SESUAI DB ---
    private int stok;
    private String kategori;
    private boolean statusAktif;
    
    // Variabel tambahan untuk Keranjang Belanja (Tidak ada di DB tabel produk, tapi berguna di aplikasi)
    private int jumlahBeli; 

    // Konstruktor Kosong
    public Produk() {
    }

    // Konstruktor Lengkap (Sesuai Tabel Database)
    public Produk(String idProduk, String namaProduk, int hargaProduk, Date tanggalMasukProduk, int stok, String kategori, boolean statusAktif) {
        this.idProduk = idProduk;
        this.namaProduk = namaProduk;
        this.hargaProduk = hargaProduk;
        this.tanggalMasukProduk = tanggalMasukProduk;
        this.stok = stok;
        this.kategori = kategori;
        this.statusAktif = statusAktif;
    }

    // Konstruktor Simpel untuk Keranjang Belanja (DashboardKasir / PlaceOrder)
    public Produk(String idProduk, String namaProduk, String kategori, int hargaProduk, int jumlahBeli) {
        this.idProduk = idProduk;
        this.namaProduk = namaProduk;
        this.kategori = kategori;
        this.hargaProduk = hargaProduk;
        this.jumlahBeli = jumlahBeli; // Menyimpan qty yang dibeli sementara
    }

    // --- GETTER & SETTER ---

    public String getIdProduk() {
        return idProduk;
    }

    public void setIdProduk(String idProduk) {
        this.idProduk = idProduk;
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public void setNamaProduk(String namaProduk) {
        this.namaProduk = namaProduk;
    }

    public int getHargaProduk() {
        return hargaProduk;
    }

    public void setHargaProduk(int hargaProduk) {
        this.hargaProduk = hargaProduk;
    }

    public Date getTanggalMasukProduk() {
        return tanggalMasukProduk;
    }

    public void setTanggalMasukProduk(Date tanggalMasukProduk) {
        this.tanggalMasukProduk = tanggalMasukProduk;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public boolean isStatusAktif() {
        return statusAktif;
    }

    public void setStatusAktif(boolean statusAktif) {
        this.statusAktif = statusAktif;
    }

    public int getJumlahBeli() {
        return jumlahBeli;
    }

    public void setJumlahBeli(int jumlahBeli) {
        this.jumlahBeli = jumlahBeli;
    }

    @Override
    public String toString() {
        return namaProduk; // Agar mudah ditampilkan di ComboBox atau List
    }
    
    // Override equals & hashCode penting untuk pencarian di List/Collection
    @Override
    public int hashCode() {
        return (idProduk != null ? idProduk.hashCode() : 0);
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Produk)) {
            return false;
        }
        Produk other = (Produk) object;
        return (this.idProduk != null || other.idProduk == null) && (this.idProduk == null || this.idProduk.equals(other.idProduk));
    }
}