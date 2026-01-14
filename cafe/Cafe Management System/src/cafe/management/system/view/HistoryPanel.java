/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cafe.management.system.view;

import cafe.management.system.connection.ConnectionProvider;
import cafe.management.system.model.UserSession;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;

public class HistoryPanel extends JPanel {

    private JTable tableHistory;
    private String kasirId;

    public HistoryPanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel lblTitle = new JLabel("Riwayat Transaksi Hari Ini");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JButton btnRefresh = new JButton("Refresh Data");
        btnRefresh.addActionListener(e -> refreshData());
        
        header.add(lblTitle);
        header.add(btnRefresh);
        add(header, BorderLayout.NORTH);

        tableHistory = new JTable();
        add(new JScrollPane(tableHistory), BorderLayout.CENTER);
    }

    public void refreshData() {
        // Cek ID saat refresh karena session bisa berubah
        kasirId = UserSession.getIdKasir();
        if(kasirId == null) kasirId = "ADM";

        DefaultTableModel model = new DefaultTableModel(new String[]{"ID Transaksi", "Waktu", "Total", "Metode Bayar"}, 0);
        tableHistory.setModel(model);
        
        try (Connection con = ConnectionProvider.getCon()) {
            String sql = "SELECT p.id_penjualan, p.tanggal_penjualan, p.total_harga, jp.nama_jenis FROM penjualan p " +
                         "JOIN pembayaran pay ON p.id_penjualan = pay.id_penjualan " +
                         "JOIN jenis_pembayaran jp ON pay.id_jenis = jp.id_jenis " +
                         "WHERE DATE(p.tanggal_penjualan) = CURRENT_DATE " +
                         (kasirId.startsWith("ADM") ? "" : "AND p.id_kasir = ? ") + 
                         "ORDER BY p.tanggal_penjualan DESC";
            
            PreparedStatement ps = con.prepareStatement(sql);
            if (!kasirId.startsWith("ADM")) ps.setString(1, kasirId);
            ResultSet rs = ps.executeQuery();
            
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
            while(rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("id_penjualan"),
                    timeFormat.format(rs.getTimestamp("tanggal_penjualan")),
                    "Rp " + rs.getLong("total_harga"),
                    rs.getString("nama_jenis")
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}