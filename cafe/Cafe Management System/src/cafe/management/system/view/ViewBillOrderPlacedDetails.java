/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package cafe.management.system.view;

import cafe.management.system.connection.ConnectionProvider;
import cafe.management.system.model.UserSession;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.FileWriter;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 *
 * @author Huawei
 */
public class ViewBillOrderPlacedDetails extends javax.swing.JFrame {

    private SimpleDateFormat sdfDate = new SimpleDateFormat("yyyy-MM-dd");
    private SimpleDateFormat sdfTime = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");

    public ViewBillOrderPlacedDetails() {
        initComponents();
        
        // Judul Window
        String user = UserSession.getNamaKasir() != null ? UserSession.getNamaKasir() : "Admin";
        setTitle("Riwayat Transaksi - " + user);
        
        // Set Default Tanggal Hari Ini (Jika pakai JDateChooser)
        // DtcTanggal.setDate(new Date()); 
        
        // Jika pakai JTextField untuk tanggal (opsi tanpa library luar):
        TxtTanggal.setText(sdfDate.format(new Date()));

        // Load data awal
        loadTableData();
    }

    private void loadTableData() {
        DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID TRX", "Waktu", "Total", "Kasir", "Metode"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        TblData.setModel(model);
        
        // Ambil tanggal filter
        String tglFilter = TxtTanggal.getText().trim(); // Format yyyy-MM-dd
        
        // Validasi format tanggal sederhana
        if(!tglFilter.matches("\\d{4}-\\d{2}-\\d{2}")) {
            // Jika kosong atau salah format, load hari ini default
            tglFilter = sdfDate.format(new Date());
            TxtTanggal.setText(tglFilter);
        }

        try (Connection con = ConnectionProvider.getCon()) {
            // Join Penjualan, Pembayaran, Kasir, JenisPembayaran
            String sql = "SELECT p.id_penjualan, p.tanggal_penjualan, p.total_harga, k.nama_kasir, jp.nama_jenis " +
                         "FROM penjualan p " +
                         "LEFT JOIN kasir k ON p.id_kasir = k.id_kasir " +
                         "LEFT JOIN pembayaran pm ON p.id_penjualan = pm.id_penjualan " +
                         "LEFT JOIN jenis_pembayaran jp ON pm.id_jenis = jp.id_jenis " +
                         "WHERE DATE(p.tanggal_penjualan) = ? " +
                         "ORDER BY p.tanggal_penjualan DESC";
            
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setDate(1, java.sql.Date.valueOf(tglFilter));
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("id_penjualan"),
                    sdfTime.format(rs.getTimestamp("tanggal_penjualan")),
                    "Rp " + rs.getLong("total_harga"),
                    rs.getString("nama_kasir"),
                    rs.getString("nama_jenis")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + e.getMessage());
        }
    }
    
    private void showDetail(String idTrx) {
        StringBuilder sb = new StringBuilder();
        
        try (Connection con = ConnectionProvider.getCon()) {
            // 1. Ambil Info Header
            String sqlHead = "SELECT p.id_penjualan, p.tanggal_penjualan, p.total_harga, k.nama_kasir, c.nama_customers " +
                             "FROM penjualan p " +
                             "LEFT JOIN kasir k ON p.id_kasir = k.id_kasir " +
                             "LEFT JOIN customers c ON p.id_customers = c.id_customers " +
                             "WHERE p.id_penjualan = ?";
            PreparedStatement psHead = con.prepareStatement(sqlHead);
            psHead.setString(1, idTrx);
            ResultSet rsHead = psHead.executeQuery();
            
            if(rsHead.next()) {
                sb.append("========== DETAIL TRANSAKSI ==========\n");
                sb.append("ID TRX   : ").append(rsHead.getString("id_penjualan")).append("\n");
                sb.append("Waktu    : ").append(sdfTime.format(rsHead.getTimestamp("tanggal_penjualan"))).append("\n");
                sb.append("Kasir    : ").append(rsHead.getString("nama_kasir")).append("\n");
                String cust = rsHead.getString("nama_customers");
                sb.append("Customer : ").append(cust == null ? "-" : cust).append("\n");
                sb.append("--------------------------------------\n");
                sb.append(String.format("%-18s %-5s %-10s\n", "Item", "Qty", "Subtotal"));
                sb.append("--------------------------------------\n");
            }
            
            // 2. Ambil Detail Item
            String sqlDet = "SELECT pr.nama_produk, d.jumlah, d.harga_satuan_saat_ini " +
                            "FROM dipesan_dalam d " +
                            "JOIN produk pr ON d.id_produk = pr.id_produk " +
                            "WHERE d.id_penjualan = ?";
            PreparedStatement psDet = con.prepareStatement(sqlDet);
            psDet.setString(1, idTrx);
            ResultSet rsDet = psDet.executeQuery();
            
            long totalHitung = 0;
            while(rsDet.next()) {
                String nama = rsDet.getString("nama_produk");
                if(nama.length() > 18) nama = nama.substring(0, 15) + "..."; // Truncate nama panjang
                int qty = rsDet.getInt("jumlah");
                long harga = rsDet.getInt("harga_satuan_saat_ini");
                long sub = qty * harga;
                totalHitung += sub;
                
                sb.append(String.format("%-18s %-5d %-10d\n", nama, qty, sub));
            }
            
            sb.append("--------------------------------------\n");
            sb.append("TOTAL    : Rp ").append(totalHitung).append("\n");
            sb.append("======================================\n");
            
            TxtDetail.setText(sb.toString());
            TxtDetail.setCaretPosition(0); // Scroll ke atas
            
        } catch (Exception e) {
            e.printStackTrace();
            TxtDetail.setText("Gagal memuat detail.");
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">                          
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        
        // Ganti JDateChooser dengan JTextField agar tidak error library
        TxtTanggal = new javax.swing.JTextField();
        
        BtnFilter = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        TblData = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        TxtDetail = new javax.swing.JTextArea();
        jLabel3 = new javax.swing.JLabel();
        BtnPrint = new javax.swing.JButton();
        jLabelBG = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setUndecorated(true);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/View Bills & Order Placed Details.png"))); // NOI18N
        jLabel1.setText(" Riwayat Transaksi");
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 200, -1));

        jButton1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/close.png"))); // NOI18N
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(1210, 20, -1, -1));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 12)); 
        jLabel2.setText("Filter Tanggal (yyyy-mm-dd):");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 90, -1, -1));
        
        jPanel1.add(TxtTanggal, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 90, 150, -1));

        BtnFilter.setText("Cari");
        BtnFilter.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnFilterActionPerformed(evt);
            }
        });
        jPanel1.add(BtnFilter, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 90, 80, -1));

        TblData.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {}
        ));
        TblData.setRowHeight(25);
        TblData.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                TblDataMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(TblData);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 140, 750, 500));

        TxtDetail.setEditable(false);
        TxtDetail.setColumns(20);
        TxtDetail.setFont(new java.awt.Font("Monospaced", 0, 12)); // NOI18N
        TxtDetail.setRows(5);
        jScrollPane2.setViewportView(TxtDetail);

        jPanel1.add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 170, 380, 400));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setText("Detail Struk (Klik Tabel Kiri)");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 140, -1, -1));

        BtnPrint.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/generate bill & print.png"))); // NOI18N
        BtnPrint.setText("Simpan Struk (File)");
        BtnPrint.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnPrintActionPerformed(evt);
            }
        });
        jPanel1.add(BtnPrint, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 590, 380, 50));

        jLabelBG.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/full-page-background.PNG"))); // NOI18N
        jPanel1.add(jLabelBG, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1280, 700));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1280, 700));

        pack();
    }// </editor-fold>                        

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {                                         
        // Kembali ke Dashboard
        new DashboardKasir().setVisible(true); // Jika login sebagai Admin, bisa ubah ke Home()
        this.dispose();
    }                                        

    private void BtnFilterActionPerformed(java.awt.event.ActionEvent evt) {                                          
        loadTableData();
        TxtDetail.setText(""); // Bersihkan detail
    }                                         

    private void TblDataMouseClicked(java.awt.event.MouseEvent evt) {                                     
        int row = TblData.getSelectedRow();
        if(row != -1) {
            String id = TblData.getValueAt(row, 0).toString();
            showDetail(id);
        }
    }                                    

    private void BtnPrintActionPerformed(java.awt.event.ActionEvent evt) {                                         
        String txt = TxtDetail.getText();
        if(txt.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi dulu!");
            return;
        }
        
        // Simpan ke File TXT Sederhana
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Simpan Struk");
        if(fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File f = fc.getSelectedFile();
                // Tambah ekstensi .txt jika belum ada
                String path = f.getAbsolutePath();
                if(!path.endsWith(".txt")) path += ".txt";
                
                FileWriter fw = new FileWriter(path);
                fw.write(txt);
                fw.close();
                JOptionPane.showMessageDialog(this, "Struk berhasil disimpan di: " + path);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Gagal simpan: " + e.getMessage());
            }
        }
    }                                        

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) { ex.printStackTrace(); }

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ViewBillOrderPlacedDetails().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify                     
    private javax.swing.JButton BtnFilter;
    private javax.swing.JButton BtnPrint;
    // Menggunakan JTextField biasa agar kompatibel tanpa library JCalendar
    private javax.swing.JTextField TxtTanggal;
    private javax.swing.JTable TblData;
    private javax.swing.JTextArea TxtDetail;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabelBG;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    // End of variables declaration                   
}