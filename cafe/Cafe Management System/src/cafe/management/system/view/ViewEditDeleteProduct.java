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
import java.util.Date;

public class ViewEditDeleteProduct extends javax.swing.JFrame {

    // Komponen GUI
    private JTextField txtId, txtNama, txtHarga, txtStok, txtSearch;
    private JComboBox<String> cmbKategori;
    private JTable table;
    private DefaultTableModel tableModel;
    // Tambahkan btnRestock
    private JButton btnSave, btnUpdate, btnDelete, btnClear, btnRestock;

    // State
    private String selectedId = "";

    public ViewEditDeleteProduct() {
        initComponents();
        initComboBox();
        loadTable("");
    }

    private void initComponents() {
        setTitle("Manajemen Produk & Stok - SiCafe");
        setSize(1100, 700); // Sedikit diperbesar
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setUndecorated(true);
        setLayout(new BorderLayout());

        // --- 1. HEADER PANEL ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(0, 102, 102));
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel lblTitle = new JLabel("Manajemen Produk & Stok");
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

        // --- 2. INPUT PANEL (KIRI) ---
        JPanel inputPanel = new JPanel(new GridLayout(11, 1, 5, 5)); // Tambah baris
        inputPanel.setBorder(BorderFactory.createTitledBorder("Detail Produk"));
        inputPanel.setPreferredSize(new Dimension(300, 0));
        inputPanel.setBackground(Color.WHITE);

        txtId = new JTextField();
        txtNama = new JTextField();
        cmbKategori = new JComboBox<>();
        txtHarga = new JTextField();
        txtStok = new JTextField();

        // Stok di form edit dibuat disable agar user menggunakan fitur Restock 
        // (atau bisa di-enable jika ingin koreksi manual stok opname)
        txtStok.setToolTipText("Gunakan tombol 'Restock' untuk menambah barang masuk");

        KeyAdapter numberOnly = new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                if (!Character.isDigit(e.getKeyChar())) {
                    e.consume();
                }
            }
        };
        txtHarga.addKeyListener(numberOnly);
        txtStok.addKeyListener(numberOnly);

        inputPanel.add(new JLabel("ID Produk (Unik):"));
        inputPanel.add(txtId);
        inputPanel.add(new JLabel("Nama Produk:"));
        inputPanel.add(txtNama);
        inputPanel.add(new JLabel("Kategori:"));
        inputPanel.add(cmbKategori);
        inputPanel.add(new JLabel("Harga (Rp):"));
        inputPanel.add(txtHarga);
        inputPanel.add(new JLabel("Sisa Stok (Edit Manual):"));
        inputPanel.add(txtStok);

        // --- 3. CENTER PANEL (TABLE) ---
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        centerPanel.setBackground(Color.WHITE);

        JPanel searchPanel = new JPanel(new BorderLayout(5, 0));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.add(new JLabel("Cari Produk: "), BorderLayout.WEST);
        txtSearch = new JTextField();
        txtSearch.putClientProperty("JTextField.placeholderText", "Ketik Nama atau Kategori...");
        txtSearch.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                loadTable(txtSearch.getText());
            }
        });
        searchPanel.add(txtSearch, BorderLayout.CENTER);

        String[] columns = {"ID", "Nama Produk", "Kategori", "Harga", "Stok"};
        tableModel = new DefaultTableModel(null, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        styleTable(table);
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                tableMouseClicked();
            }
        });

        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        // --- 4. BUTTON PANEL (BAWAH KIRI) ---
        // Kita ubah Grid agar muat tombol baru
        JPanel buttonPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        buttonPanel.setPreferredSize(new Dimension(300, 120));

        btnSave = createBtn("Simpan Baru", new Color(40, 167, 69)); // Hijau
        btnUpdate = createBtn("Update Info", new Color(255, 193, 7)); // Kuning

        // Tombol Restock (Fitur Baru)
        btnRestock = createBtn("+ Restock", new Color(0, 123, 255)); // Biru
        btnRestock.setToolTipText("Klik untuk menambah stok barang masuk");

        btnDelete = createBtn("Hapus", new Color(220, 53, 69)); // Merah
        btnClear = createBtn("Clear", new Color(23, 162, 184)); // Cyan

        // Default State
        btnUpdate.setEnabled(false);
        btnDelete.setEnabled(false);
        btnRestock.setEnabled(false);

        // Actions
        btnSave.addActionListener(e -> saveData());
        btnUpdate.addActionListener(e -> updateData());
        btnDelete.addActionListener(e -> deleteData());
        btnClear.addActionListener(e -> clearForm());
        btnRestock.addActionListener(e -> restockData()); // Action Baru

        // Layout Tombol
        buttonPanel.add(btnSave);
        buttonPanel.add(btnClear);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        // Baris khusus Restock (Span 2 kolom biar besar/jelas, atau disandingkan)
        // Disini kita taruh tombol Restock full width di baris bawah
        JPanel restockPanel = new JPanel(new GridLayout(1, 1));
        restockPanel.add(btnRestock);

        JPanel leftBottomContainer = new JPanel(new BorderLayout(5, 5));
        leftBottomContainer.add(buttonPanel, BorderLayout.CENTER);
        leftBottomContainer.add(restockPanel, BorderLayout.SOUTH);

        JPanel leftContainer = new JPanel(new BorderLayout());
        leftContainer.setBorder(new EmptyBorder(10, 20, 10, 10));
        leftContainer.add(inputPanel, BorderLayout.CENTER);
        leftContainer.add(leftBottomContainer, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);
        add(leftContainer, BorderLayout.WEST);
        add(centerPanel, BorderLayout.CENTER);
    }

    // --- HELPER METHODS ---
    private void initComboBox() {
        cmbKategori.removeAllItems();
        cmbKategori.addItem("Coffee");
        cmbKategori.addItem("Non-Coffee");
        cmbKategori.addItem("Snack");
        cmbKategori.addItem("Food");
        cmbKategori.addItem("Dessert");
    }

    private void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(230, 230, 230));
        table.setSelectionBackground(new Color(0, 123, 255));
        table.setSelectionForeground(Color.WHITE);
    }

    private JButton createBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(bg.equals(new Color(255, 193, 7)) ? Color.BLACK : Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }

    // --- LOGIC METHODS ---
    private void loadTable(String keyword) {
        tableModel.setRowCount(0);
        try (Connection con = ConnectionProvider.getCon()) {
            String sql = "SELECT * FROM produk WHERE (nama_produk LIKE ? OR kategori LIKE ?) ORDER BY nama_produk";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                boolean status = rs.getBoolean("status_aktif");
                tableModel.addRow(new Object[]{
                    rs.getString("id_produk"),
                    rs.getString("nama_produk"),
                    rs.getString("kategori"),
                    rs.getInt("harga_produk"),
                    rs.getInt("stok")
                    
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load data: " + e.getMessage());
        }
    }

    private void tableMouseClicked() {
        int row = table.getSelectedRow();
        if (row != -1) {
            selectedId = table.getValueAt(row, 0).toString();
            txtId.setText(selectedId);
            txtNama.setText(table.getValueAt(row, 1).toString());
            cmbKategori.setSelectedItem(table.getValueAt(row, 2).toString());
            txtHarga.setText(table.getValueAt(row, 3).toString());
            txtStok.setText(table.getValueAt(row, 4).toString());

            txtId.setEditable(false);
            btnSave.setEnabled(false);

            // Enable tombol edit/hapus/restock
            btnUpdate.setEnabled(true);
            btnDelete.setEnabled(true);
            btnRestock.setEnabled(true);
        }
    }

    // --- FITUR BARU: RESTOCK ---
    private void restockData() {
        // Validasi
        if (selectedId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih produk dari tabel terlebih dahulu!");
            return;
        }

        String namaProduk = txtNama.getText();
        String currentStok = txtStok.getText();

        // Input Dialog
        String input = JOptionPane.showInputDialog(this,
                "Nama Produk: " + namaProduk + "\n"
                + "Stok Saat Ini: " + currentStok + "\n\n"
                + "Masukkan jumlah stok yang DITAMBAHKAN:",
                "Form Restock", JOptionPane.QUESTION_MESSAGE);

        if (input != null && !input.trim().isEmpty()) {
            try {
                int addAmount = Integer.parseInt(input);
                if (addAmount <= 0) {
                    JOptionPane.showMessageDialog(this, "Jumlah harus lebih dari 0!");
                    return;
                }

                // Proses Update Database
                try (Connection con = ConnectionProvider.getCon()) {
                    // Query menambah stok (current + new)
                    PreparedStatement ps = con.prepareStatement(
                            "UPDATE produk SET stok = stok + ? WHERE id_produk = ?"
                    );
                    ps.setInt(1, addAmount);
                    ps.setString(2, selectedId);
                    ps.executeUpdate();

                    JOptionPane.showMessageDialog(this, "Berhasil menambahkan " + addAmount + " stok!");
                    loadTable("");
                    clearForm();
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Masukkan angka yang valid!");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error Database: " + e.getMessage());
            }
        }
    }

    private void saveData() {
        String id = txtId.getText().trim();
        String nama = txtNama.getText().trim();
        String harga = txtHarga.getText().trim();
        String stok = txtStok.getText().trim();
        String kategori = cmbKategori.getSelectedItem().toString();

        if (id.isEmpty() || nama.isEmpty() || harga.isEmpty() || stok.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Isi semua data!");
            return;
        }

        try (Connection con = ConnectionProvider.getCon()) {
            PreparedStatement psCek = con.prepareStatement("SELECT id_produk FROM produk WHERE id_produk=?");
            psCek.setString(1, id);
            if (psCek.executeQuery().next()) {
                JOptionPane.showMessageDialog(this, "ID Produk sudah ada!");
                return;
            }

            PreparedStatement ps = con.prepareStatement("INSERT INTO produk (id_produk, nama_produk, kategori, harga_produk, stok, tanggal_masuk_produk, status_aktif) VALUES (?, ?, ?, ?, ?, ?, ?)");
            ps.setString(1, id);
            ps.setString(2, nama);
            ps.setString(3, kategori);
            ps.setInt(4, Integer.parseInt(harga));
            ps.setInt(5, Integer.parseInt(stok));
            ps.setTimestamp(6, new java.sql.Timestamp(new Date().getTime()));
            ps.setBoolean(7, true);

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Produk Berhasil Disimpan!");
            loadTable("");
            clearForm();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void updateData() {
        String nama = txtNama.getText().trim();
        String harga = txtHarga.getText().trim();
        String stok = txtStok.getText().trim();
        String kategori = cmbKategori.getSelectedItem().toString();

        try (Connection con = ConnectionProvider.getCon()) {
            PreparedStatement ps = con.prepareStatement(
                    "UPDATE produk SET nama_produk=?, kategori=?, harga_produk=?, stok=? WHERE id_produk=?"
            );
            ps.setString(1, nama);
            ps.setString(2, kategori);
            ps.setInt(3, Integer.parseInt(harga));
            ps.setInt(4, Integer.parseInt(stok));
            ps.setString(5, selectedId);

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Info Produk Diupdate! (Gunakan Restock untuk tambah stok)");
            loadTable("");
            clearForm();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void deleteData() {
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus produk " + selectedId + "?\n(Jika pernah terjual, produk akan dinonaktifkan)", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection con = ConnectionProvider.getCon()) {
                PreparedStatement ps = con.prepareStatement("DELETE FROM produk WHERE id_produk=?");
                ps.setString(1, selectedId);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Produk Dihapus Permanen!");
            } catch (Exception e) {
                int soft = JOptionPane.showConfirmDialog(this,
                        "Gagal hapus permanen (Ada riwayat transaksi).\nNon-aktifkan produk?",
                        "Solusi", JOptionPane.YES_NO_OPTION);

                if (soft == JOptionPane.YES_OPTION) {
                    try (Connection con2 = ConnectionProvider.getCon()) {
                        PreparedStatement ps2 = con2.prepareStatement("UPDATE produk SET status_aktif=false WHERE id_produk=?");
                        ps2.setString(1, selectedId);
                        ps2.executeUpdate();
                        JOptionPane.showMessageDialog(this, "Produk Dinonaktifkan!");
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            }
            loadTable("");
            clearForm();
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtNama.setText("");
        txtHarga.setText("");
        txtStok.setText("");
        cmbKategori.setSelectedIndex(0);
        selectedId = "";

        txtId.setEditable(true);
        btnSave.setEnabled(true);
        btnUpdate.setEnabled(false);
        btnDelete.setEnabled(false);
        btnRestock.setEnabled(false); // Matikan tombol restock saat clear
        table.clearSelection();
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new ViewEditDeleteProduct().setVisible(true));
    }
}
