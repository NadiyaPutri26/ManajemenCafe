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
import java.awt.event.*;
import java.sql.*;
import java.util.Date;
import java.util.Vector;

public class OrderPanel extends JPanel {

    private JFrame parentFrame;
    private boolean isOrderModeOnly;
    private String kasirId;

    // Components
    private JTable tableMenuSelection;
    private DefaultTableModel cartModel;
    private JLabel lblGrandTotal, lblDiscount, lblMemberInfo;
    private JTextField txtBayar, txtKembalian, txtMemberID;
    private JComboBox<String> cmbMetode;
    private JComboBox<String> cmbWaiters;
    private JCheckBox chkUsePoints;

    // Logic Vars
    private String currentMemberId = null;
    private int currentMemberPoints = 0;
    private int pointsUsed = 0;
    private long discountAmount = 0;
    private final int BELANJA_PER_POIN = 10000;
    private final int NILAI_TUKAR_POIN = 500;

    public OrderPanel(JFrame parent, boolean isOrderModeOnly) {
        this.parentFrame = parent;
        this.isOrderModeOnly = isOrderModeOnly;
        this.kasirId = UserSession.getIdKasir() != null ? UserSession.getIdKasir() : "ADM";
        initComponents();
    }

    public void resetForm() {
        if(cartModel != null) cartModel.setRowCount(0);
        if(lblGrandTotal != null) {
            lblGrandTotal.setText("Total: Rp 0");
            lblGrandTotal.putClientProperty("rawTotal", 0.0);
        }
        if(txtBayar != null) txtBayar.setText("0");
        if(txtKembalian != null) txtKembalian.setText("0");
        if(txtMemberID != null) txtMemberID.setText("");
        if(lblMemberInfo != null) {
            lblMemberInfo.setText("Member: - (0 Poin)");
            lblMemberInfo.setForeground(Color.BLACK);
        }
        if(chkUsePoints != null) {
            chkUsePoints.setSelected(false);
            chkUsePoints.setEnabled(false);
        }
        if(lblDiscount != null) lblDiscount.setText("Diskon: Rp 0");
        
        currentMemberId = null;
        currentMemberPoints = 0;
        pointsUsed = 0;
        discountAmount = 0;
        
        refreshMenuTable();
        loadJenisPembayaran();
        loadWaiters();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        if (isOrderModeOnly) {
             JPanel headerP = new JPanel(new FlowLayout(FlowLayout.LEFT));
             headerP.setBackground(new Color(240, 240, 240));
             JButton btnClose = new JButton("<< Kembali ke Menu Admin");
             btnClose.setBackground(new Color(220, 53, 69));
             btnClose.setForeground(Color.WHITE);
             btnClose.addActionListener(e -> parentFrame.dispose());
             headerP.add(btnClose);
             add(headerP, BorderLayout.NORTH);
        }

        // --- KIRI: MENU ---
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBorder(BorderFactory.createTitledBorder("Pilih Menu"));
        JTextField txtSearch = new JTextField();
        txtSearch.setToolTipText("Cari menu...");
        leftPanel.add(txtSearch, BorderLayout.NORTH);
        tableMenuSelection = new JTable();
        leftPanel.add(new JScrollPane(tableMenuSelection), BorderLayout.CENTER);
        JButton btnAddToCart = new JButton("Tambahkan ke Keranjang >>");
        btnAddToCart.setBackground(new Color(0, 123, 255));
        btnAddToCart.setForeground(Color.WHITE);
        btnAddToCart.addActionListener(e -> addToCart());
        leftPanel.add(btnAddToCart, BorderLayout.SOUTH);

        // --- KANAN: KERANJANG ---
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(BorderFactory.createTitledBorder("Keranjang Pesanan"));
        rightPanel.setPreferredSize(new Dimension(500, 0));

        String[] cartCols = {"ID", "Nama", "Harga", "Qty", "Total", "Catatan"};
        cartModel = new DefaultTableModel(null, cartCols) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable tableCart = new JTable(cartModel);
        rightPanel.add(new JScrollPane(tableCart), BorderLayout.CENTER);

        // --- FORM PEMBAYARAN ---
        JPanel billPanel = new JPanel(new GridLayout(11, 2, 5, 5)); 
        
        txtMemberID = new JTextField();
        txtMemberID.setEditable(false); // ID Member read-only, harus lewat tombol cari
        
        // [MODIFIKASI] Tombol Cek Member jadi Tombol Cari (List)
        JButton btnCheckMember = new JButton("🔍 Cari Member (List)");
        btnCheckMember.addActionListener(e -> showMemberLookupDialog());
        
        JButton btnNewMember = new JButton("+ Daftar Baru");
        btnNewMember.setBackground(new Color(255, 193, 7)); 
        btnNewMember.addActionListener(e -> registerNewMember());

        lblMemberInfo = new JLabel("Member: - (0 Poin)");
        chkUsePoints = new JCheckBox("Tukar Poin (Diskon)");
        chkUsePoints.setEnabled(false);
        chkUsePoints.addActionListener(e -> calculateFinalTotal());

        lblGrandTotal = new JLabel("Subtotal: Rp 0");
        lblGrandTotal.setFont(new Font("Arial", Font.BOLD, 14));
        lblGrandTotal.putClientProperty("rawTotal", 0.0);
        
        lblDiscount = new JLabel("Diskon: Rp 0");
        lblDiscount.setForeground(new Color(192, 57, 43));
        lblDiscount.setFont(new Font("Arial", Font.BOLD, 14));

        cmbMetode = new JComboBox<>();
        cmbWaiters = new JComboBox<>();
        
        txtBayar = new JTextField("0");
        txtKembalian = new JTextField("0");
        txtKembalian.setEditable(false);
        txtBayar.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { hitungKembalian(); }
        });

        // 1. Input Member
        billPanel.add(new JLabel("ID Member:")); 
        JPanel pnlMember = new JPanel(new BorderLayout(5,0));
        pnlMember.add(txtMemberID, BorderLayout.CENTER);
        pnlMember.add(btnCheckMember, BorderLayout.EAST);
        billPanel.add(pnlMember);
        
        // 2. Daftar Baru
        billPanel.add(new JLabel("Belum Punya Member?"));
        billPanel.add(btnNewMember);
        
        // 3. Info Member
        billPanel.add(new JLabel("Info Member:")); billPanel.add(lblMemberInfo);
        
        // 4. Poin
        billPanel.add(new JLabel("Opsi Poin:")); billPanel.add(chkUsePoints);

        // 5. Waiters
        billPanel.add(new JLabel("Dilayani Oleh:")); billPanel.add(cmbWaiters);
        
        // Spacer
        billPanel.add(new JLabel("-------------")); billPanel.add(new JLabel("-------------"));
        
        // 6. Subtotal
        billPanel.add(new JLabel("Subtotal:")); billPanel.add(lblGrandTotal);
        
        // 7. Diskon
        billPanel.add(new JLabel("Potongan:")); billPanel.add(lblDiscount);
        
        // 8. Metode Bayar
        billPanel.add(new JLabel("Metode Bayar:")); billPanel.add(cmbMetode);
        
        // 9. Uang Masuk
        billPanel.add(new JLabel("Uang Diterima:")); billPanel.add(txtBayar);
        
        // 10. Kembalian
        billPanel.add(new JLabel("Kembalian:")); billPanel.add(txtKembalian);

        JButton btnProsesBayar = new JButton("BAYAR & CETAK");
        btnProsesBayar.setBackground(new Color(40, 167, 69));
        btnProsesBayar.setForeground(Color.WHITE);
        btnProsesBayar.setFont(new Font("Arial", Font.BOLD, 14));
        btnProsesBayar.addActionListener(e -> prosesTransaksi());
        
        JButton btnHapusItem = new JButton("Hapus Item");
        btnHapusItem.setBackground(new Color(220, 53, 69));
        btnHapusItem.setForeground(Color.WHITE);
        btnHapusItem.addActionListener(e -> {
            int row = tableCart.getSelectedRow();
            if(row != -1) {
                cartModel.removeRow(row);
                calculateFinalTotal();
            }
        });

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 5, 0));
        buttonPanel.add(btnHapusItem);
        buttonPanel.add(btnProsesBayar);

        JPanel bottomRight = new JPanel(new BorderLayout());
        bottomRight.add(billPanel, BorderLayout.CENTER);
        bottomRight.add(buttonPanel, BorderLayout.SOUTH);
        rightPanel.add(bottomRight, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(600);
        add(splitPane, BorderLayout.CENTER);
    }
    
    // --- [BARU] FITUR PENCARIAN MEMBER (DIALOG) ---
    private void showMemberLookupDialog() {
        JDialog dialog = new JDialog(parentFrame, "Pilih Member", true);
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        // Header Pencarian
        JPanel searchPanel = new JPanel(new BorderLayout());
        searchPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JTextField txtSearchMember = new JTextField();
        txtSearchMember.putClientProperty("JTextField.placeholderText", "Ketik Nama atau ID...");
        searchPanel.add(new JLabel("Cari: "), BorderLayout.WEST);
        searchPanel.add(txtSearchMember, BorderLayout.CENTER);
        
        // Tabel Member
        String[] columns = {"ID Member", "Nama Member", "Poin", "ID Cust"};
        DefaultTableModel model = new DefaultTableModel(null, columns) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable tableMember = new JTable(model);
        tableMember.setRowHeight(25);
        
        // Load Data Awal
        loadMemberData(model, "");

        // Event Pencarian Realtime
        txtSearchMember.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                loadMemberData(model, txtSearchMember.getText());
            }
        });

        // Event Double Click untuk memilih
        tableMember.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = tableMember.getSelectedRow();
                    if (row != -1) {
                        String idMem = tableMember.getValueAt(row, 0).toString();
                        txtMemberID.setText(idMem);
                        checkMember(); // Panggil fungsi cek member yang sudah ada
                        dialog.dispose();
                    }
                }
            }
        });

        dialog.add(searchPanel, BorderLayout.NORTH);
        dialog.add(new JScrollPane(tableMember), BorderLayout.CENTER);
        dialog.add(new JLabel("  *Klik 2x pada baris untuk memilih member"), BorderLayout.SOUTH);
        
        dialog.setVisible(true);
    }

    private void loadMemberData(DefaultTableModel model, String keyword) {
        model.setRowCount(0);
        try (Connection con = ConnectionProvider.getCon()) {
            String sql = "SELECT id_member, nama_member, poin_member, id_customers FROM membership WHERE nama_member LIKE ? OR id_member LIKE ? ORDER BY nama_member ASC";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while(rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("id_member"),
                    rs.getString("nama_member"),
                    rs.getInt("poin_member"),
                    rs.getString("id_customers")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- LOAD DATA HELPERS ---

    private void loadWaiters() {
        try (Connection con = ConnectionProvider.getCon()) {
            cmbWaiters.removeAllItems();
            ResultSet rs = con.createStatement().executeQuery("SELECT id_waiters, nama_waiters FROM waiters ORDER BY nama_waiters ASC");
            while (rs.next()) {
                cmbWaiters.addItem(rs.getString("id_waiters") + " - " + rs.getString("nama_waiters"));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void refreshMenuTable() {
        String[] columns = {"ID", "Nama Menu", "Kategori", "Harga", "Stok"};
        DefaultTableModel model = new DefaultTableModel(null, columns) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tableMenuSelection.setModel(model);
        try (Connection con = ConnectionProvider.getCon()) {
            ResultSet rs = con.createStatement().executeQuery("SELECT id_produk, nama_produk, kategori, harga_produk, stok FROM produk WHERE status_aktif = true ORDER BY nama_produk");
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("id_produk"), rs.getString("nama_produk"),
                    rs.getString("kategori"), rs.getInt("harga_produk"), rs.getInt("stok")
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void loadJenisPembayaran() {
        try (Connection con = ConnectionProvider.getCon()) {
            cmbMetode.removeAllItems();
            ResultSet rs = con.createStatement().executeQuery("SELECT id_jenis, nama_jenis FROM jenis_pembayaran");
            while (rs.next()) cmbMetode.addItem(rs.getString("id_jenis") + " - " + rs.getString("nama_jenis"));
        } catch (Exception e) { e.printStackTrace(); }
    }
    
    // --- MEMBER LOGIC ---

    private void registerNewMember() {
        String nama = JOptionPane.showInputDialog(this, "Masukkan Nama Member Baru:");
        if (nama == null || nama.trim().isEmpty()) return;
        
        try (Connection con = ConnectionProvider.getCon()) {
            con.setAutoCommit(false);
            
            // GUNAKAN LOGIC ID YANG AMAN AGAR TIDAK ERROR (MAX 20 KARAKTER)
            long time = System.currentTimeMillis() % 1000000;
            String idM = "M-" + time;
            String idC = "C-" + time;
            java.sql.Date now = new java.sql.Date(new java.util.Date().getTime());
            
            // 1. Insert Customers (Parent)
            PreparedStatement psC = con.prepareStatement("INSERT INTO customers (id_customers, nama_customers) VALUES (?, ?)");
            psC.setString(1, idC);
            psC.setString(2, nama);
            psC.executeUpdate();
            
            // 2. Insert Membership (Child)
            PreparedStatement psM = con.prepareStatement("INSERT INTO membership (id_member, id_customers, nama_member, tanggal_daftar, poin_member) VALUES (?, ?, ?, ?, 0)");
            psM.setString(1, idM);
            psM.setString(2, idC);
            psM.setString(3, nama);
            psM.setDate(4, now);
            psM.executeUpdate();
            
            con.commit();
            
            JOptionPane.showMessageDialog(this, "Member Berhasil Didaftarkan!\nID Member: " + idM);
            txtMemberID.setText(idM);
            checkMember(); // Auto load
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal daftar: " + e.getMessage());
        }
    }

    private void checkMember() {
        String id = txtMemberID.getText().trim();
        if(id.isEmpty()) return;

        try (Connection con = ConnectionProvider.getCon()) {
            String sql = "SELECT m.nama_member, m.poin_member, m.id_member FROM customers c " +
                         "RIGHT JOIN membership m ON c.id_member = m.id_member " +
                         "WHERE c.id_customers = ? OR m.id_member = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, id);
            ps.setString(2, id);
            ResultSet rs = ps.executeQuery();
            
            if(rs.next()) {
                currentMemberId = rs.getString("id_member"); 
                currentMemberPoints = rs.getInt("poin_member");
                String nama = rs.getString("nama_member");
                
                lblMemberInfo.setText(nama + " (" + currentMemberPoints + " Poin)");
                lblMemberInfo.setForeground(new Color(39, 174, 96));
                
                if (currentMemberPoints > 0) {
                    chkUsePoints.setEnabled(true);
                    chkUsePoints.setText("Tukar " + currentMemberPoints + " Poin (Hemat Rp " + (currentMemberPoints * NILAI_TUKAR_POIN) + ")");
                } else {
                    chkUsePoints.setEnabled(false);
                    chkUsePoints.setText("Poin 0");
                }
            } else {
                lblMemberInfo.setText("Member Tidak Ditemukan");
                lblMemberInfo.setForeground(Color.RED);
                currentMemberId = null;
                currentMemberPoints = 0;
                chkUsePoints.setEnabled(false);
            }
            calculateFinalTotal();
        } catch(Exception e) { e.printStackTrace(); }
    }

    // --- CART LOGIC ---

    private void addToCart() {
        int row = tableMenuSelection.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Pilih menu terlebih dahulu!"); return; }
        String id = tableMenuSelection.getValueAt(row, 0).toString();
        String nama = tableMenuSelection.getValueAt(row, 1).toString();
        double harga = Double.parseDouble(tableMenuSelection.getValueAt(row, 3).toString());
        int stok = Integer.parseInt(tableMenuSelection.getValueAt(row, 4).toString());

        String qtyStr = JOptionPane.showInputDialog("Masukkan Jumlah (Sisa Stok: " + stok + "):");
        if (qtyStr == null) return;
        try {
            int qty = Integer.parseInt(qtyStr);
            if (qty <= 0) return;
            if (qty > stok) { JOptionPane.showMessageDialog(this, "Stok tidak mencukupi!"); return; }
            String catatan = JOptionPane.showInputDialog("Catatan (opsional):");
            double total = harga * qty;
            cartModel.addRow(new Object[]{id, nama, harga, qty, total, (catatan == null ? "" : catatan)});
            calculateFinalTotal();
        } catch (NumberFormatException e) { JOptionPane.showMessageDialog(this, "Masukkan angka valid!"); }
    }

    private void calculateFinalTotal() {
        double subTotal = 0;
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            subTotal += Double.parseDouble(cartModel.getValueAt(i, 4).toString());
        }
        lblGrandTotal.setText("Subtotal: Rp " + (long)subTotal);
        lblGrandTotal.putClientProperty("rawTotal", subTotal);

        discountAmount = 0;
        pointsUsed = 0;
        if (currentMemberId != null && chkUsePoints.isSelected()) {
            long maxDiscount = currentMemberPoints * NILAI_TUKAR_POIN;
            if (maxDiscount >= subTotal) {
                discountAmount = (long) subTotal;
                pointsUsed = (int) Math.ceil(subTotal / NILAI_TUKAR_POIN);
            } else {
                discountAmount = maxDiscount;
                pointsUsed = currentMemberPoints;
            }
        }
        lblDiscount.setText("Diskon: -Rp " + discountAmount + " (" + pointsUsed + " Poin)");
        hitungKembalian();
    }

    private void hitungKembalian() {
        try {
            double subTotal = (double) lblGrandTotal.getClientProperty("rawTotal");
            double finalTotal = subTotal - discountAmount;
            double bayar = Double.parseDouble(txtBayar.getText());
            double kembalian = bayar - finalTotal;
            txtKembalian.setText(String.valueOf((long)kembalian));
        } catch (Exception e) { txtKembalian.setText("0"); }
    }

    // --- TRANSACTION LOGIC ---

    private void prosesTransaksi() {
        if (cartModel.getRowCount() == 0) { JOptionPane.showMessageDialog(this, "Keranjang kosong!"); return; }

        double subTotal = (double) lblGrandTotal.getClientProperty("rawTotal");
        double finalTotal = subTotal - discountAmount;
        double uangDiterima = 0;
        try { uangDiterima = Double.parseDouble(txtBayar.getText()); } catch (Exception e) { return; }
        if (uangDiterima < finalTotal) { JOptionPane.showMessageDialog(this, "Uang pembayaran kurang!"); return; }
        
        if (cmbWaiters.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Mohon pilih waiters yang melayani!");
            return;
        }
        String idWaiters = cmbWaiters.getSelectedItem().toString().split(" - ")[0];

        String selectedMetode = (String) cmbMetode.getSelectedItem();
        String idJenisBayar = selectedMetode.split(" - ")[0];

        Connection con = null;
        try {
            con = ConnectionProvider.getCon();
            con.setAutoCommit(false);
            String idPenjualan = "TRX-" + System.currentTimeMillis();
            java.sql.Timestamp now = new java.sql.Timestamp(new Date().getTime());

            // 1. Insert Penjualan
            String sqlJual = "INSERT INTO penjualan (id_penjualan, tanggal_penjualan, total_harga, id_kasir, id_customers, id_waiters) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement psJual = con.prepareStatement(sqlJual);
            psJual.setString(1, idPenjualan); psJual.setTimestamp(2, now);
            psJual.setInt(3, (int) finalTotal);
            if (kasirId.startsWith("ADM")) psJual.setNull(4, java.sql.Types.VARCHAR); else psJual.setString(4, kasirId);
            
            String idCust = null;
            if (currentMemberId != null) {
                 // Ambil ID Cust dari ID Member yang terdeteksi
                 PreparedStatement psC = con.prepareStatement("SELECT id_customers FROM membership WHERE id_member = ?");
                 psC.setString(1, currentMemberId);
                 ResultSet rsC = psC.executeQuery();
                 if(rsC.next()) idCust = rsC.getString("id_customers");
            }
            psJual.setString(5, idCust);
            psJual.setString(6, idWaiters); 
            
            psJual.executeUpdate();

            // 2. Insert Detail & Stok
            PreparedStatement psDetail = con.prepareStatement("INSERT INTO dipesan_dalam (id_penjualan, id_produk, jumlah, harga_satuan_saat_ini, catatan) VALUES (?, ?, ?, ?, ?)");
            PreparedStatement psStok = con.prepareStatement("UPDATE produk SET stok = stok - ? WHERE id_produk = ?");

            for (int i = 0; i < cartModel.getRowCount(); i++) {
                String idProd = cartModel.getValueAt(i, 0).toString();
                int qty = Integer.parseInt(cartModel.getValueAt(i, 3).toString());
                double hrg = Double.parseDouble(cartModel.getValueAt(i, 2).toString());
                String cat = (String) cartModel.getValueAt(i, 5);

                psDetail.setString(1, idPenjualan); psDetail.setString(2, idProd);
                psDetail.setInt(3, qty); psDetail.setInt(4, (int) hrg); psDetail.setString(5, cat);
                psDetail.addBatch();
                psStok.setInt(1, qty); psStok.setString(2, idProd);
                psStok.addBatch();
            }
            psDetail.executeBatch(); psStok.executeBatch();

            // 3. Update Poin
            if (currentMemberId != null) {
                if (pointsUsed > 0) {
                    PreparedStatement psDed = con.prepareStatement("UPDATE membership SET poin_member = poin_member - ? WHERE id_member = ?");
                    psDed.setInt(1, pointsUsed);
                    psDed.setString(2, currentMemberId);
                    psDed.executeUpdate();
                }
                int newPoints = (int) (finalTotal / BELANJA_PER_POIN);
                if (newPoints > 0) {
                      PreparedStatement psAdd = con.prepareStatement("UPDATE membership SET poin_member = poin_member + ? WHERE id_member = ?");
                      psAdd.setInt(1, newPoints);
                      psAdd.setString(2, currentMemberId);
                      psAdd.executeUpdate();
                }
            }

            // 4. Pembayaran
            PreparedStatement psPay = con.prepareStatement("INSERT INTO pembayaran VALUES (?, ?, ?, ?, ?, ?, ?)");
            psPay.setString(1, "PAY-" + System.currentTimeMillis());
            psPay.setString(2, idPenjualan); psPay.setString(3, idJenisBayar);
            if (kasirId.startsWith("ADM")) psPay.setNull(4, java.sql.Types.VARCHAR); else psPay.setString(4, kasirId);
            psPay.setTimestamp(5, now); psPay.setLong(6, (long) finalTotal); psPay.setString(7, "Lunas");
            psPay.executeUpdate();

            con.commit();
            JOptionPane.showMessageDialog(this, "Transaksi Berhasil!\nKembalian: Rp " + (long)(uangDiterima - finalTotal));
            resetForm();

        } catch (Exception e) {
            try { if (con != null) con.rollback(); } catch (Exception ex) {}
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal: " + e.getMessage());
        } finally {
            try { if (con != null) { con.setAutoCommit(true); con.close(); } } catch (Exception e) {}
        }
    }
}