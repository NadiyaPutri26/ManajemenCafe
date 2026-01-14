/* FILE: cafe/management/system/model/DipesanDalam.java */
package cafe.management.system.model;

import java.io.Serializable;

public class DipesanDalam implements Serializable {

    // Primary Keys (Foreign Keys dari tabel lain)
    private String idPenjualan;
    private String idProduk;

    // Kolom Tambahan
    private int jumlah;
    private String catatan;
    private int hargaSatuanSaatIni; // Menyimpan harga saat transaksi terjadi (historical price)

    // Konstruktor Kosong
    public DipesanDalam() {
    }

    // Konstruktor Lengkap
    public DipesanDalam(String idPenjualan, String idProduk, int jumlah, String catatan, int hargaSatuanSaatIni) {
        this.idPenjualan = idPenjualan;
        this.idProduk = idProduk;
        this.jumlah = jumlah;
        this.catatan = catatan;
        this.hargaSatuanSaatIni = hargaSatuanSaatIni;
    }

    // --- GETTER & SETTER ---

    public String getIdPenjualan() {
        return idPenjualan;
    }

    public void setIdPenjualan(String idPenjualan) {
        this.idPenjualan = idPenjualan;
    }

    public String getIdProduk() {
        return idProduk;
    }

    public void setIdProduk(String idProduk) {
        this.idProduk = idProduk;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public int getHargaSatuanSaatIni() {
        return hargaSatuanSaatIni;
    }

    public void setHargaSatuanSaatIni(int hargaSatuanSaatIni) {
        this.hargaSatuanSaatIni = hargaSatuanSaatIni;
    }

    @Override
    public String toString() {
        return "DipesanDalam{" + "idPenjualan=" + idPenjualan + ", idProduk=" + idProduk + ", jumlah=" + jumlah + '}';
    }
}