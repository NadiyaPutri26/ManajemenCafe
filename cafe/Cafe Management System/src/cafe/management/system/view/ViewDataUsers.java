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

public class ViewDataUsers extends JFrame {

    // Komponen GUI
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private JLabel lblTitle;
    private JButton btnWaiters, btnKasir;

    // State
    private String activeMode = "WAITERS"; // Modes: WAITERS, KASIR

    // --- DAFTAR JAM SHIFT (Sesuaikan jam di sini) ---
    // Pastikan formatnya HH:mm:ss
    private final String[] SHIFT_OPTIONS = {"07:00:00", "15:00:00", "23:00:00"};

    public ViewDataUsers() {
        initComponents();
        switchToWaiters(); // Load default
    }

    private void initComponents() {
        setTitle("Manajemen Data Karyawan");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setUndecorated(true);
        setLayout(new BorderLayout());

        // --- 1. HEADER PANEL ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(0, 102, 102)); // Teal Dark
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        lblTitle = new JLabel("Manajemen Data Waiters");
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

        // --- 2. TOP MENU (TABS) ---
        JPanel menuPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        menuPanel.setBackground(new Color(240, 240, 240));

        btnWaiters = createTabButton("Data Waiters");
        btnKasir = createTabButton("Data Kasir");

        btnWaiters.addActionListener(e -> switchToWaiters());
        btnKasir.addActionListener(e -> switchToKasir());

        menuPanel.add(btnWaiters);
        menuPanel.add(btnKasir);

        // --- 3. CENTER (TABLE & SEARCH) ---
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBorder(new EmptyBorder(10, 20, 10, 20));
        centerPanel.setBackground(Color.WHITE);

        // Search Bar
        JPanel searchPanel = new JPanel(new BorderLayout(5, 0));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.add(new JLabel("Cari Nama/ID: "), BorderLayout.WEST);
        txtSearch = new JTextField();
        txtSearch.putClientProperty("JTextField.placeholderText", "Ketik untuk mencari...");
        txtSearch.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                refreshData(txtSearch.getText());
            }
        });
        searchPanel.add(txtSearch, BorderLayout.CENTER);

        // Table
        tableModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        styleTable(table);
        JScrollPane scrollPane = new JScrollPane(table);

        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        // --- 4. BOTTOM (ACTIONS) ---
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 15));
        actionPanel.setBackground(Color.WHITE);

        JButton btnAdd = createActionButton("Tambah Karyawan", new Color(40, 167, 69));
        JButton btnEdit = createActionButton("Edit Data", new Color(255, 193, 7));
        JButton btnDelete = createActionButton("Hapus", new Color(220, 53, 69));
        JButton btnRefresh = createActionButton("Refresh", new Color(23, 162, 184));

        btnAdd.addActionListener(e -> addData());
        btnEdit.addActionListener(e -> editData());
        btnDelete.addActionListener(e -> deleteData());
        btnRefresh.addActionListener(e -> refreshData(""));

        actionPanel.add(btnRefresh);
        actionPanel.add(btnDelete);
        actionPanel.add(btnEdit);
        actionPanel.add(btnAdd);

        // Add to Frame
        add(headerPanel, BorderLayout.NORTH);

        JPanel contentContainer = new JPanel(new BorderLayout());
        contentContainer.add(menuPanel, BorderLayout.NORTH);
        contentContainer.add(centerPanel, BorderLayout.CENTER);
        contentContainer.add(actionPanel, BorderLayout.SOUTH);

        add(contentContainer, BorderLayout.CENTER);
    }

    // --- HELPER STYLING ---
    private JButton createTabButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setPreferredSize(new Dimension(150, 40));
        btn.setFocusPainted(false);
        return btn;
    }

    private JButton createActionButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(bg == Color.yellow ? Color.BLACK : Color.WHITE);
        if (bg.equals(new Color(255, 193, 7))) {
            btn.setForeground(Color.BLACK);
        }
        btn.setFocusPainted(false);
        return btn;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(230, 230, 230));
        table.setSelectionBackground(new Color(0, 123, 255));
        table.setSelectionForeground(Color.WHITE);
        table.setShowGrid(true);
        table.setGridColor(new Color(240, 240, 240));
    }

    private void updateTabStyles() {
        Color activeColor = new Color(0, 123, 255);
        Color inactiveColor = Color.LIGHT_GRAY;

        btnWaiters.setBackground(activeMode.equals("WAITERS") ? activeColor : inactiveColor);
        btnWaiters.setForeground(activeMode.equals("WAITERS") ? Color.WHITE : Color.BLACK);

        btnKasir.setBackground(activeMode.equals("KASIR") ? activeColor : inactiveColor);
        btnKasir.setForeground(activeMode.equals("KASIR") ? Color.WHITE : Color.BLACK);
    }

    // --- SWITCHING MODES ---
    private void switchToWaiters() {
        activeMode = "WAITERS";
        lblTitle.setText("Manajemen Data Waiters");
        updateTabStyles();
        refreshData("");
    }

    private void switchToKasir() {
        activeMode = "KASIR";
        lblTitle.setText("Manajemen Data Kasir");
        updateTabStyles();
        refreshData("");
    }

    // --- LOAD DATA ---
    private void refreshData(String keyword) {
        tableModel.setRowCount(0); // Clear data
        String query = "";
        String[] columns;

        if (activeMode.equals("WAITERS")) {
            columns = new String[]{"ID Waiters", "Nama", "Shift (Jam)", "Gaji"};
            query = "SELECT * FROM waiters WHERE nama_waiters LIKE ? OR id_waiters LIKE ? ORDER BY nama_waiters";
        } else { // KASIR
            columns = new String[]{"ID Kasir", "Nama", "Shift (Jam)", "Gaji", "Username"};
            query = "SELECT * FROM kasir WHERE nama_kasir LIKE ? OR id_kasir LIKE ? ORDER BY nama_kasir";
        }

        tableModel.setColumnIdentifiers(columns);

        try (Connection con = ConnectionProvider.getCon(); PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                if (activeMode.equals("WAITERS")) {
                    row.add(rs.getString("id_waiters"));
                    row.add(rs.getString("nama_waiters"));
                    // Ambil shift sebagai string agar formatnya sesuai database (07:00:00)
                    row.add(rs.getString("shift_waiters")); 
                    row.add(rs.getInt("gaji_waiters"));
                } else { // KASIR
                    row.add(rs.getString("id_kasir"));
                    row.add(rs.getString("nama_kasir"));
                    // Ambil shift sebagai string
                    row.add(rs.getString("shift_kasir"));
                    row.add(rs.getInt("gaji_kasir"));
                    row.add(rs.getString("username"));
                }
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error Load Data: " + e.getMessage());
        }
    }

    // --- CRUD OPERATIONS ---
    private void addData() {
        if (activeMode.equals("WAITERS")) {
            addWaiters();
        } else {
            addKasir();
        }
    }

    private void addWaiters() {
        JTextField fNama = new JTextField();
        // Menggunakan Dropdown SHIFT_OPTIONS
        JComboBox<String> fShift = new JComboBox<>(SHIFT_OPTIONS);
        JTextField fGaji = new JTextField();

        Object[] message = {"Nama:", fNama, "Shift (Jam):", fShift, "Gaji:", fGaji};
        if (JOptionPane.showConfirmDialog(this, message, "Tambah Waiters", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try (Connection con = ConnectionProvider.getCon()) {
                String id = "W-" + System.currentTimeMillis() % 10000;
                // Perhatikan ?::time agar string otomatis diconvert ke time oleh PostgreSQL
                PreparedStatement ps = con.prepareStatement("INSERT INTO waiters VALUES(?, ?, ?::time, ?)");
                ps.setString(1, id);
                ps.setString(2, fNama.getText());
                ps.setString(3, fShift.getSelectedItem().toString());
                ps.setInt(4, Integer.parseInt(fGaji.getText()));
                ps.executeUpdate();
                refreshData("");
                JOptionPane.showMessageDialog(this, "Waiters Berhasil Ditambahkan!");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Gagal: " + e.getMessage());
            }
        }
    }

    private void addKasir() {
        JTextField fNama = new JTextField();
        JTextField fUser = new JTextField();
        // Menggunakan Dropdown SHIFT_OPTIONS
        JComboBox<String> fShift = new JComboBox<>(SHIFT_OPTIONS);
        JPasswordField fPass = new JPasswordField();
        JTextField fGaji = new JTextField();

        Object[] message = {"Nama Lengkap:", fNama, "Username Login:", fUser, "Password:", fPass, "Shift (Jam):", fShift, "Gaji:", fGaji};
        if (JOptionPane.showConfirmDialog(this, message, "Tambah Kasir & Akun", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try (Connection con = ConnectionProvider.getCon()) {
                con.setAutoCommit(false);
                // 1. Insert Akun
                PreparedStatement ps1 = con.prepareStatement("INSERT INTO akun (username, password, name, role) VALUES(?,?,?,'KASIR')");
                ps1.setString(1, fUser.getText());
                ps1.setString(2, new String(fPass.getPassword()));
                ps1.setString(3, fNama.getText());
                ps1.executeUpdate();

                // 2. Insert Kasir
                String id = "K-" + System.currentTimeMillis() % 10000;
                // ?::time untuk konversi String ke Time
                PreparedStatement ps2 = con.prepareStatement("INSERT INTO kasir (id_kasir, nama_kasir, shift_kasir, gaji_kasir, username) VALUES(?,?,?::time,?,?)");
                ps2.setString(1, id);
                ps2.setString(2, fNama.getText());
                ps2.setString(3, fShift.getSelectedItem().toString());
                ps2.setInt(4, Integer.parseInt(fGaji.getText()));
                ps2.setString(5, fUser.getText());
                ps2.executeUpdate();

                con.commit();
                refreshData("");
                JOptionPane.showMessageDialog(this, "Kasir Berhasil Ditambahkan!");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Gagal: " + e.getMessage());
            }
        }
    }

    private void editData() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris yang ingin diedit!");
            return;
        }

        String id = table.getValueAt(row, 0).toString();
        String namaCurrent = table.getValueAt(row, 1).toString();
        String shiftCurrent = table.getValueAt(row, 2).toString(); // Format 07:00:00
        String gajiCurrent = table.getValueAt(row, 3).toString();

        if (activeMode.equals("WAITERS")) {
            JTextField fNama = new JTextField(namaCurrent);
            JComboBox<String> fShift = new JComboBox<>(SHIFT_OPTIONS);
            fShift.setSelectedItem(shiftCurrent); // Set shift terpilih
            JTextField fGaji = new JTextField(gajiCurrent);

            Object[] msg = {"Nama:", fNama, "Shift (Jam):", fShift, "Gaji:", fGaji};
            if (JOptionPane.showConfirmDialog(this, msg, "Edit Waiters", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try (Connection con = ConnectionProvider.getCon()) {
                    PreparedStatement ps = con.prepareStatement("UPDATE waiters SET nama_waiters=?, shift_waiters=?::time, gaji_waiters=? WHERE id_waiters=?");
                    ps.setString(1, fNama.getText());
                    ps.setString(2, fShift.getSelectedItem().toString());
                    ps.setInt(3, Integer.parseInt(fGaji.getText()));
                    ps.setString(4, id);
                    ps.executeUpdate();
                    refreshData("");
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, "Gagal Update: " + e.getMessage());
                }
            }
        } else {
            String username = table.getValueAt(row, 4).toString();

            JTextField fNama = new JTextField(namaCurrent);
            JComboBox<String> fShift = new JComboBox<>(SHIFT_OPTIONS);
            fShift.setSelectedItem(shiftCurrent); // Set shift terpilih
            JTextField fGaji = new JTextField(gajiCurrent);

            Object[] msg = {"Nama:", fNama, "Shift (Jam):", fShift, "Gaji:", fGaji};

            if (JOptionPane.showConfirmDialog(this, msg, "Edit Kasir", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try (Connection con = ConnectionProvider.getCon()) {
                    con.setAutoCommit(false);

                    String sqlKasir = "UPDATE kasir SET nama_kasir=?, shift_kasir=?::time, gaji_kasir=? WHERE id_kasir=?";
                    PreparedStatement ps = con.prepareStatement(sqlKasir);
                    ps.setString(1, fNama.getText());
                    ps.setString(2, fShift.getSelectedItem().toString());
                    ps.setInt(3, Integer.parseInt(fGaji.getText()));
                    ps.setString(4, id);
                    ps.executeUpdate();

                    String sqlAkun = "UPDATE akun SET name=? WHERE username=?";
                    PreparedStatement ps2 = con.prepareStatement(sqlAkun);
                    ps2.setString(1, fNama.getText());
                    ps2.setString(2, username);
                    ps2.executeUpdate();

                    con.commit();
                    refreshData("");
                    JOptionPane.showMessageDialog(this, "Data Kasir Berhasil Diupdate!");

                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, "Gagal Update: " + e.getMessage());
                }
            }
        }
    }

    private void deleteData() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris yang ingin dihapus!");
            return;
        }

        String id = table.getValueAt(row, 0).toString();
        String nama = table.getValueAt(row, 1).toString();

        if (JOptionPane.showConfirmDialog(this, "Yakin hapus " + nama + "?\n(Riwayat transaksi akan tetap ada, namun nama karyawan akan hilang)", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try (Connection con = ConnectionProvider.getCon()) {
                // Matikan Auto Commit untuk keamanan transaksi (Atomic)
                con.setAutoCommit(false);
                
                try {
                    if (activeMode.equals("WAITERS")) {
                        // LANGKAH 1: Putuskan hubungan Waiters dari tabel Penjualan (Set NULL)
                        PreparedStatement psNull = con.prepareStatement("UPDATE penjualan SET id_waiters = NULL WHERE id_waiters = ?");
                        psNull.setString(1, id);
                        psNull.executeUpdate();

                        // LANGKAH 2: Hapus Waiters
                        PreparedStatement psDel = con.prepareStatement("DELETE FROM waiters WHERE id_waiters = ?");
                        psDel.setString(1, id);
                        psDel.executeUpdate();

                    } else { // KASIR
                        // LANGKAH 1: Putuskan hubungan Kasir dari tabel Penjualan & Pembayaran (Set NULL)
                        PreparedStatement psNull1 = con.prepareStatement("UPDATE penjualan SET id_kasir = NULL WHERE id_kasir = ?");
                        psNull1.setString(1, id);
                        psNull1.executeUpdate();
                        
                        PreparedStatement psNull2 = con.prepareStatement("UPDATE pembayaran SET id_kasir = NULL WHERE id_kasir = ?");
                        psNull2.setString(1, id);
                        psNull2.executeUpdate();

                        // Ambil username sebelum hapus kasir
                        String username = table.getValueAt(row, 4).toString();

                        // LANGKAH 2: Hapus Kasir
                        PreparedStatement psDelKasir = con.prepareStatement("DELETE FROM kasir WHERE id_kasir = ?");
                        psDelKasir.setString(1, id);
                        psDelKasir.executeUpdate();

                        // LANGKAH 3: Hapus Akun Login
                        PreparedStatement psDelAkun = con.prepareStatement("DELETE FROM akun WHERE username = ?");
                        psDelAkun.setString(1, username);
                        psDelAkun.executeUpdate();
                    }

                    // Jika semua sukses, simpan perubahan
                    con.commit();
                    refreshData("");
                    JOptionPane.showMessageDialog(this, "Data Karyawan Berhasil Dihapus!");
                    
                } catch (Exception e) {
                    // Jika ada error di tengah jalan, batalkan semua perubahan
                    con.rollback();
                    throw e; // Lempar error ke catch luar
                } finally {
                    con.setAutoCommit(true); // Kembalikan ke mode normal
                }

            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Gagal Hapus Data: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new ViewDataUsers().setVisible(true));
    }
}