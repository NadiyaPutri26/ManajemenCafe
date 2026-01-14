/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cafe.management.system.model;

/**
 *
 * @author LENOVO
 */

public class UserSession {
    private static String idKasir;
    private static String namaKasir;
    private static String username;

    public static void setSession(String id, String nama, String user) {
        idKasir = id;
        namaKasir = nama;
        username = user;
    }

    public static String getIdKasir() { return idKasir; }
    public static String getNamaKasir() { return namaKasir; }
    public static void clear() { idKasir = null; namaKasir = null; username = null; }
}
