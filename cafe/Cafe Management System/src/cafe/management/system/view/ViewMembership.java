/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cafe.management.system.view;

import cafe.management.system.connection.ConnectionProvider;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Vector;

/**
 * Form Khusus Manajemen Membership
 */
public class ViewMembership extends JFrame {

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;

    public ViewMembership() {
        initComponents();
        refreshData("");
    }

    private void initComponents() {
        setTitle("Manajemen Data Membership");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setUndecorated(true);
        setLayout(new BorderLayout());

        // --- 1. HEADER ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(0, 102, 102));
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel lblTitle = new JLabel("Kelola Membership");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);

        JButton btnClose = new JButton("X");
        btnClose.setBackground(new Color(204, 0, 0));
        btnClose.setForeground(Color.WHITE);
        btnClose.setFocusPainted(false);
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnClose.addActionListener(e -> {
            new Home().setVisible(true);
            dispose();
        });

        headerPanel.add(lblTitle, BorderLayout.WEST);
        headerPanel.add(btnClose, BorderLayout.EAST);

        // --- 2. CENTER (TABLE & SEARCH) ---
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBorder(new EmptyBorder(20, 20, 10, 20));
        centerPanel.setBackground(Color.WHITE);

        // Search Bar
        JPanel searchPanel = new JPanel(new BorderLayout(5, 0));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.add(new JLabel("Cari Member: "), BorderLayout.WEST);
        txtSearch = new JTextField();
        txtSearch.putClientProperty("JTextField.placeholderText", "Ketik Nama atau ID...");
        txtSearch.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                refreshData(txtSearch.getText());
            }
        });
        searchPanel.add(txtSearch, BorderLayout.CENTER);

        // Table
        String[] columns = {"ID Member", "ID Customer", "Nama Member", "Tgl Daftar", "Poin"};
        tableModel = new DefaultTableModel(null, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(230, 230, 230));
        table.setSelectionBackground(new Color(0, 123, 255));

        JScrollPane scrollPane = new JScrollPane(table);

        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        // --- 3. BOTTOM (ACTIONS) ---
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 15));
        actionPanel.setBackground(Color.WHITE);

        JButton btnAdd = createBtn("Tambah Member", new Color(40, 167, 69));
        JButton btnEdit = createBtn("Edit Nama", new Color(255, 193, 7));
        JButton btnDelete = createBtn("Hapus", new Color(220, 53, 69));
        JButton btnRefresh = createBtn("Refresh", new Color(23, 162, 184));

        btnAdd.addActionListener(e -> addMember());
        btnEdit.addActionListener(e -> editMember());
        btnDelete.addActionListener(e -> deleteMember());
        btnRefresh.addActionListener(e -> refreshData(""));

        actionPanel.add(btnRefresh);
        actionPanel.add(btnDelete);
        actionPanel.add(btnEdit);
        actionPanel.add(btnAdd);

        add(headerPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(actionPanel, BorderLayout.SOUTH);
    }

    private JButton createBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(bg.equals(new Color(255, 193, 7)) ? Color.BLACK : Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }

    private void refreshData(String keyword) {
        tableModel.setRowCount(0);
        String sql = "SELECT * FROM membership WHERE nama_member LIKE ? OR id_member LIKE ? ORDER BY tanggal_daftar DESC";

        try (Connection con = ConnectionProvider.getCon(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getString("id_member"),
                    rs.getString("id_customers"),
                    rs.getString("nama_member"),
                    rs.getDate("tanggal_daftar"),
                    rs.getInt("poin_member")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void addMember() {
        String nama = JOptionPane.showInputDialog(this, "Masukkan Nama Member Baru:");
        if (nama == null || nama.trim().isEmpty()) {
            return;
        }

        try (Connection con = ConnectionProvider.getCon()) {
            con.setAutoCommit(false); // Transaction

            long time = System.currentTimeMillis() % 100000;
            String idCust = "C-" + time;
            String idMem = "M-" + time;

            // 1. Insert ke Customers dulu (Parent Table)
            PreparedStatement psC = con.prepareStatement("INSERT INTO customers (id_customers, nama_customers) VALUES (?, ?)");
            psC.setString(1, idCust);
            psC.setString(2, nama);
            psC.executeUpdate();

            // 2. Insert ke Membership
            PreparedStatement psM = con.prepareStatement("INSERT INTO membership (id_member, id_customers, nama_member, tanggal_daftar, poin_member) VALUES (?, ?, ?, CURRENT_DATE, 0)");
            psM.setString(1, idMem);
            psM.setString(2, idCust);
            psM.setString(3, nama);
            psM.executeUpdate();

            con.commit();
            refreshData("");
            JOptionPane.showMessageDialog(this, "Member Berhasil Ditambahkan!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal: " + e.getMessage());
        }
    }

    private void editMember() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih member dulu!");
            return;
        }

        // 1. Ambil Objek terlebih dahulu (Jangan langsung .toString())
        Object idMemObj = table.getValueAt(row, 0);
        Object idCustObj = table.getValueAt(row, 1);
        Object oldNameObj = table.getValueAt(row, 2);

        // 2. Cek apakah ID valid (Tidak boleh null)
        if (idMemObj == null || idCustObj == null) {
            JOptionPane.showMessageDialog(this, "Data korup/tidak valid! ID Member atau Customer kosong.");
            return;
        }

        // 3. Konversi ke String dengan aman
        String idMem = idMemObj.toString();
        String idCust = idCustObj.toString();
        // Gunakan string kosong jika nama null, agar tidak error
        String oldName = (oldNameObj != null) ? oldNameObj.toString() : "";

        String newName = JOptionPane.showInputDialog(this, "Edit Nama Member:", oldName);
        if (newName == null || newName.trim().isEmpty()) {
            return;
        }

        try (Connection con = ConnectionProvider.getCon()) {
            con.setAutoCommit(false);

            // Update nama di kedua tabel agar sinkron
            PreparedStatement psM = con.prepareStatement("UPDATE membership SET nama_member=? WHERE id_member=?");
            psM.setString(1, newName);
            psM.setString(2, idMem);
            psM.executeUpdate();

            PreparedStatement psC = con.prepareStatement("UPDATE customers SET nama_customers=? WHERE id_customers=?");
            psC.setString(1, newName);
            psC.setString(2, idCust);
            psC.executeUpdate();

            con.commit();
            refreshData("");
            JOptionPane.showMessageDialog(this, "Nama berhasil diubah!"); // Tambahkan feedback sukses
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal Update: " + e.getMessage());
        }
    }

    private void deleteMember() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih member dulu!");
            return;
        }

        String idMem = table.getValueAt(row, 0).toString();
        String nama = table.getValueAt(row, 2).toString();

        if (JOptionPane.showConfirmDialog(this, "Yakin hapus member " + nama + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try (Connection con = ConnectionProvider.getCon()) {
                // Hapus membership (customer dibiarkan atau dihapus tergantung kebijakan, disini kita hapus membernya saja)
                PreparedStatement ps = con.prepareStatement("DELETE FROM membership WHERE id_member=?");
                ps.setString(1, idMem);
                ps.executeUpdate();

                refreshData("");
                JOptionPane.showMessageDialog(this, "Berhasil dihapus!");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Gagal Hapus (Mungkin data sedang dipakai transaksi): " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new ViewMembership().setVisible(true));
    }
}
