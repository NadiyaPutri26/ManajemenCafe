/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cafe.management.system.connection;

/**
 *
 * @author LENOVO
 */
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import java.sql.Connection;
import java.sql.DriverManager;
import javax.swing.JOptionPane;

public class ConnectionProvider {
    public static Connection getCon() {
        try {
            Class.forName("org.postgresql.Driver");
            // GANTI 'password' DENGAN PASSWORD POSTGRESQL ANDA
            return DriverManager.getConnection("jdbc:postgresql://localhost:5432/ManajemenCafe", "postgres", "Kalibutuh181");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Koneksi Gagal: " + e.getMessage());
            return null;
        }
    }
}
