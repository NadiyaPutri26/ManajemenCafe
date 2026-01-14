/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cafe.management.system.view;

import cafe.management.system.connection.ConnectionProvider;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ProductPanel extends JPanel {

    private JTable tableMenuReadOnly;

    public ProductPanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        JLabel lblTitle = new JLabel("Daftar Menu & Stok Lengkap");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(lblTitle, BorderLayout.NORTH);

        tableMenuReadOnly = new JTable();
        tableMenuReadOnly.setEnabled(false);
        add(new JScrollPane(tableMenuReadOnly), BorderLayout.CENTER);
    }

    public void refreshData() {
        String[] columns = {"ID", "Nama Menu", "Kategori", "Harga", "Stok", "Status"};
        DefaultTableModel model = new DefaultTableModel(null, columns);
        tableMenuReadOnly.setModel(model);
        try (Connection con = ConnectionProvider.getCon()) {
            ResultSet rs = con.createStatement().executeQuery("SELECT * FROM produk ORDER BY nama_produk");
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("id_produk"), rs.getString("nama_produk"), rs.getString("kategori"),
                    rs.getInt("harga_produk"), rs.getInt("stok"), rs.getString("status_aktif")
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}