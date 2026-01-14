/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cafe.management.system.view;

import cafe.management.system.connection.ConnectionProvider;
import cafe.management.system.model.UserSession;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class HomePanel extends JPanel {

    private DashboardKasir parentFrame;
    private JLabel lblTotalTrx, lblTotalOmset, lblTotalItem;

    public HomePanel(DashboardKasir parent) {
        this.parentFrame = parent;
        initComponents();
    }

    private void initComponents() {
        setBackground(Color.WHITE);
        setLayout(null);

        String nama = UserSession.getNamaKasir() != null ? UserSession.getNamaKasir() : "Admin";
        JLabel lblWelcome = new JLabel("Selamat Bertugas, " + nama);
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblWelcome.setBounds(30, 30, 600, 30);
        add(lblWelcome);

        // Kartu Statistik
        lblTotalTrx = createStatCard("Total Transaksi", "0", 30, 80, new Color(255, 193, 7));
        lblTotalOmset = createStatCard("Pendapatan Hari Ini", "Rp 0", 260, 80, new Color(40, 167, 69));
        lblTotalItem = createStatCard("Item Terjual", "0", 490, 80, new Color(23, 162, 184));

        JButton btnQuickOrder = new JButton("Buat Pesanan Baru (+)");
        btnQuickOrder.setBounds(30, 220, 220, 50);
        btnQuickOrder.setBackground(new Color(0, 123, 255));
        btnQuickOrder.setForeground(Color.WHITE);
        btnQuickOrder.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnQuickOrder.addActionListener(e -> {
            if(parentFrame != null) parentFrame.showPanel("ORDER");
        });
        add(btnQuickOrder);
    }

    private JLabel createStatCard(String title, String value, int x, int y, Color color) {
        JPanel card = new JPanel();
        card.setBounds(x, y, 210, 100);
        card.setBackground(color);
        card.setLayout(new BorderLayout());
        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblTitle.setForeground(Color.WHITE);
        JLabel lblValue = new JLabel(value, SwingConstants.CENTER);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblValue.setForeground(Color.WHITE);
        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblValue, BorderLayout.CENTER);
        add(card);
        return lblValue;
    }

    public void refreshData() {
        String kasirId = UserSession.getIdKasir();
        if(kasirId == null) kasirId = "ADM"; 
        
        try (Connection con = ConnectionProvider.getCon()) {
            String sqlTrx = "SELECT COUNT(*) FROM penjualan WHERE DATE(tanggal_penjualan) = CURRENT_DATE AND id_kasir = ?";
            PreparedStatement psTrx = con.prepareStatement(sqlTrx);
            psTrx.setString(1, kasirId);
            ResultSet rsTrx = psTrx.executeQuery();
            if (rsTrx.next()) lblTotalTrx.setText(rsTrx.getString(1));

            String sqlOmset = "SELECT SUM(total_harga) FROM penjualan WHERE DATE(tanggal_penjualan) = CURRENT_DATE AND id_kasir = ?";
            PreparedStatement psOmset = con.prepareStatement(sqlOmset);
            psOmset.setString(1, kasirId);
            ResultSet rsOmset = psOmset.executeQuery();
            if (rsOmset.next()) {
                double omset = rsOmset.getDouble(1);
                lblTotalOmset.setText("Rp " + (long)omset);
            }

            String sqlItem = "SELECT SUM(d.jumlah) FROM dipesan_dalam d " +
                             "JOIN penjualan p ON d.id_penjualan = p.id_penjualan " +
                             "WHERE DATE(p.tanggal_penjualan) = CURRENT_DATE AND p.id_kasir = ?";
            PreparedStatement psItem = con.prepareStatement(sqlItem);
            psItem.setString(1, kasirId);
            ResultSet rsItem = psItem.executeQuery();
            if (rsItem.next()) lblTotalItem.setText(rsItem.getString(1) == null ? "0" : rsItem.getString(1));
        } catch (Exception e) { e.printStackTrace(); }
    }
}