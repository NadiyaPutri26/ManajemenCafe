/* FILE: cafe/management/system/model/Kasir.java */
package cafe.management.system.model;

import java.io.Serializable;
import java.sql.Time; // Menggunakan Time untuk shift jika tipe DB-nya TIME

public class Kasir implements Serializable {

    private String idKasir;
    private String namaKasir;
    private String shiftKasir; // Bisa String ("Pagi"/"Siang") atau Time sql
    private Integer gajiKasir;
    private String username; // Foreign Key ke Akun (cukup simpan string username-nya)

    // Konstruktor Kosong
    public Kasir() {
    }

    // Konstruktor Lengkap
    public Kasir(String idKasir, String namaKasir, String shiftKasir, Integer gajiKasir, String username) {
        this.idKasir = idKasir;
        this.namaKasir = namaKasir;
        this.shiftKasir = shiftKasir;
        this.gajiKasir = gajiKasir;
        this.username = username;
    }

    // --- GETTER & SETTER ---

    public String getIdKasir() {
        return idKasir;
    }

    public void setIdKasir(String idKasir) {
        this.idKasir = idKasir;
    }

    public String getNamaKasir() {
        return namaKasir;
    }

    public void setNamaKasir(String namaKasir) {
        this.namaKasir = namaKasir;
    }

    public String getShiftKasir() {
        return shiftKasir;
    }

    public void setShiftKasir(String shiftKasir) {
        this.shiftKasir = shiftKasir;
    }

    public Integer getGajiKasir() {
        return gajiKasir;
    }

    public void setGajiKasir(Integer gajiKasir) {
        this.gajiKasir = gajiKasir;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public String toString() {
        return namaKasir; // Agar saat ditampilkan di ComboBox langsung muncul nama
    }
}