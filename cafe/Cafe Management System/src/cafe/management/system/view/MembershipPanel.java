/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cafe.management.system.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
// Ganti import ini sesuai lokasi class koneksi database Anda
import cafe.management.system.connection.ConnectionProvider; 

/**
 * Panel untuk Manajemen Membership
 */
public class MembershipPanel extends JPanel {

    private JTextField txtNama;
    private JTextField txtNoHp; // Opsional, bisa masuk ke tabel customers
    private JTable tableMember;
    private DefaultTableModel tableModel;

    public MembershipPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- 1. FORM INPUT (BAGIAN ATAS) ---
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Tambah Member Baru"));

        txtNama = new JTextField();
        txtNoHp = new JTextField(); // Opsional
        JButton btnSimpan = new JButton("Simpan Member");
        JButton btnClear = new JButton("Clear");

        // Styling Button
        btnSimpan.setBackground(new Color(40, 167, 69)); // Hijau
        btnSimpan.setForeground(Color.WHITE);

        formPanel.add(new JLabel("Nama Pelanggan:"));
        formPanel.add(txtNama);
        formPanel.add(btnClear);
        formPanel.add(btnSimpan);

        add(formPanel, BorderLayout.NORTH);

        // --- 2. TABEL DAFTAR MEMBER (BAGIAN TENGAH) ---
        String[] columns = {"ID Member", "ID Customer", "Nama Member", "Poin", "Tanggal Daftar"};
        tableModel = new DefaultTableModel(columns, 0);
        tableMember = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tableMember);
        
        add(scrollPane, BorderLayout.CENTER);

        // --- 3. EVENT LISTENER ---
        btnSimpan.addActionListener(e -> simpanMember());
        btnClear.addActionListener(e -> clearForm());

        // Load data awal
        refreshData();
    }

    private void simpanMember() {
        String nama = txtNama.getText().trim();
        String noHp = txtNoHp.getText().trim();

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama harus diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Connection con = ConnectionProvider.getCon();
            
            // 1. Generate ID Unik (Sederhana: Timestamp atau Random)
            // Format: CUST-Detik, MEM-Detik (Sebaiknya gunakan sequence di database production)
            long timeId = System.currentTimeMillis() % 100000; 
            String idCust = "C-" + timeId;
            String idMem = "M-" + timeId;

            // 2. Insert ke tabel CUSTOMERS dulu
            String sqlCust = "INSERT INTO customers (id_customers, nama_customers) VALUES (?, ?)";
            PreparedStatement pstCust = con.prepareStatement(sqlCust);
            pstCust.setString(1, idCust);
            pstCust.setString(2, nama);
            pstCust.executeUpdate();

            // 3. Insert ke tabel MEMBERSHIP
            String sqlMem = "INSERT INTO membership (id_member, id_customers, nama_member, tanggal_daftar, poin_member) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pstMem = con.prepareStatement(sqlMem);
            pstMem.setString(1, idMem);
            pstMem.setString(2, idCust);
            pstMem.setString(3, nama);
            pstMem.setDate(4, Date.valueOf(LocalDate.now())); // Tanggal hari ini
            pstMem.setInt(5, 0); // Poin awal 0
            pstMem.executeUpdate();

            // 4. Update relasi balik di customers (jika struktur DB Anda circular/saling kunci)
            // String sqlUpdateCust = "UPDATE customers SET id_member = ? WHERE id_customers = ?";
            // ... eksekusi update ...

            JOptionPane.showMessageDialog(this, "Member Berhasil Ditambahkan!\nID Member: " + idMem);
            clearForm();
            refreshData();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void refreshData() {
        // Hapus data lama di tabel GUI
        tableModel.setRowCount(0);
        
        try {
            Connection con = ConnectionProvider.getCon();
            Statement st = con.createStatement();
            // Ambil data dari tabel membership
            ResultSet rs = st.executeQuery("SELECT * FROM membership ORDER BY tanggal_daftar DESC");

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getString("id_member"),
                    rs.getString("id_customers"),
                    rs.getString("nama_member"),
                    rs.getInt("poin_member"),
                    rs.getDate("tanggal_daftar")
                });
            }
        } catch (Exception e) {
            e.printStackTrace(); // Log error
        }
    }

    private void clearForm() {
        txtNama.setText("");
        txtNoHp.setText("");
    }
}