package cafe.management.system.view;

import cafe.management.system.model.UserSession;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Home extends javax.swing.JFrame {
    
    // Variabel tombol baru
    private JButton btnMembership; 
    private JButton btnReports; // [BARU] Tombol Laporan

    public Home() {
        initComponents();
        setupUserRole();
        setLocationRelativeTo(null);
    }
    
    private void setupUserRole() {
        String role = UserSession.getIdKasir();
        String nama = UserSession.getNamaKasir();
        
        if (nama != null) setTitle("Menu Utama - " + nama);
        else setTitle("Menu Utama - Admin");
        
        lblWelcome.setText("Selamat Datang, " + (nama != null ? nama : "Admin"));

        // Pembatasan Akses
        if (role != null && !role.startsWith("ADM")) {
            // Kasir tidak bisa kelola produk, karyawan, dan laporan
            btnManageProduct.setEnabled(false);
            btnDataKaryawan.setEnabled(false);
            btnReports.setEnabled(false); // [BARU] Laporan hanya untuk Admin
            // btnMembership.setEnabled(false); 
        }
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {

        mainPanel = new javax.swing.JPanel();
        headerPanel = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblWelcome = new javax.swing.JLabel();
        btnExit = new javax.swing.JButton();
        btnLogout = new javax.swing.JButton();
        contentPanel = new javax.swing.JPanel();
        
        // --- BUTTONS ---
        btnPlaceOrder = createMenuButton("Buat Pesanan", "/images/place order.png");
        btnViewBill = createMenuButton("Lihat Riwayat", "/images/View Bills & Order Placed Details.png");
        btnManageProduct = createMenuButton("Kelola Produk", "/images/view edit delete product.png");
        btnDataKaryawan = createMenuButton("Data Karyawan", "/images/verify users.png");
        btnMembership = createMenuButton("Membership", "/images/new product.png"); 
        
        // [BARU] Inisialisasi Tombol Laporan
        btnReports = createMenuButton("Laporan", "/images/view edit delete product.png"); 
        
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setUndecorated(true);

        mainPanel.setBackground(new java.awt.Color(245, 245, 245));
        mainPanel.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 102, 102), 2));
        
        // --- HEADER ---
        headerPanel.setBackground(new java.awt.Color(0, 102, 102));
        
        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 24)); 
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText(" SiCafe System");

        lblWelcome.setFont(new java.awt.Font("Segoe UI", 1, 14)); 
        lblWelcome.setForeground(new java.awt.Color(255, 255, 255));
        lblWelcome.setHorizontalAlignment(SwingConstants.RIGHT);
        lblWelcome.setText("Selamat Datang");

        btnExit.setBackground(new java.awt.Color(204, 0, 0));
        btnExit.setFont(new java.awt.Font("Segoe UI", 1, 12)); 
        btnExit.setForeground(new java.awt.Color(255, 255, 255));
        btnExit.setText("X");
        btnExit.addActionListener(evt -> BtnExitActionPerformed(evt));

        btnLogout.setBackground(new java.awt.Color(255, 153, 0));
        btnLogout.setFont(new java.awt.Font("Segoe UI", 1, 12)); 
        btnLogout.setForeground(new java.awt.Color(255, 255, 255));
        btnLogout.setText("Logout");
        btnLogout.addActionListener(evt -> BtnLogOutActionPerformed(evt));

        // Layout Header
        javax.swing.GroupLayout headerLayout = new javax.swing.GroupLayout(headerPanel);
        headerPanel.setLayout(headerLayout);
        headerLayout.setHorizontalGroup(
            headerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblTitle)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 260, Short.MAX_VALUE)
                .addComponent(lblWelcome, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnLogout)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnExit, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
        );
        headerLayout.setVerticalGroup(
            headerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(headerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTitle)
                    .addComponent(btnExit, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblWelcome))
                .addContainerGap(15, Short.MAX_VALUE))
        );

        // --- CONTENT PANEL ---
        contentPanel.setBackground(new java.awt.Color(245, 245, 245));
        // Grid 2 Baris x 3 Kolom = 6 Slot Pas
        contentPanel.setLayout(new java.awt.GridLayout(2, 3, 20, 20)); 
        contentPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(40, 40, 40, 40));

        // Add Buttons to Grid
        contentPanel.add(btnPlaceOrder);
        contentPanel.add(btnViewBill);
        contentPanel.add(btnManageProduct);
        contentPanel.add(btnDataKaryawan);
        contentPanel.add(btnMembership); 
        contentPanel.add(btnReports); // [BARU] Menggantikan JLabel placeholder
        
        // Actions
        btnPlaceOrder.addActionListener(evt -> BtnOrderActionPerformed(evt));
        btnViewBill.addActionListener(evt -> BtnBillActionPerformed(evt));
        btnManageProduct.addActionListener(evt -> BtnProdukActionPerformed(evt));
        btnDataKaryawan.addActionListener(evt -> jButton1ActionPerformed(evt));
        
        btnMembership.addActionListener(evt -> {
            new ViewMembership().setVisible(true);
            this.dispose(); 
        });

        // [BARU] Action Laporan
        btnReports.addActionListener(evt -> {
            new ViewReport().setVisible(true);
            this.dispose();
        });

        // Main Layout
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(contentPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(headerPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(contentPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 500, Short.MAX_VALUE))
        );

        pack();
    }

    private JButton createMenuButton(String text, String iconPath) {
        JButton btn = new JButton(text);
        btn.setFont(new java.awt.Font("Segoe UI", 1, 16));
        btn.setBackground(Color.WHITE);
        btn.setForeground(new Color(0, 102, 102));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        
        try {
             // ImageIcon icon = new ImageIcon(getClass().getResource(iconPath));
             // btn.setIcon(icon);
            btn.setHorizontalTextPosition(SwingConstants.CENTER);
            btn.setVerticalTextPosition(SwingConstants.BOTTOM);
        } catch (Exception e) {
            System.err.println("Icon not found: " + iconPath);
        }
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(230, 240, 240));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(Color.WHITE);
            }
        });
        
        return btn;
    }

    private void BtnOrderActionPerformed(java.awt.event.ActionEvent evt) {                                         
         try {
            DashboardKasir p = new DashboardKasir("ORDER");
            p.setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal membuka Dashboard: " + e.getMessage());
        }
    }                                        

    private void BtnBillActionPerformed(java.awt.event.ActionEvent evt) {                                         
        try {
            DashboardKasir dashboard = new DashboardKasir("HISTORY");
            dashboard.setVisible(true);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal membuka Riwayat: " + e.getMessage());
            e.printStackTrace();
        }
    }   

    private void BtnProdukActionPerformed(java.awt.event.ActionEvent evt) {                                          
        ViewEditDeleteProduct w = new ViewEditDeleteProduct();
        w.setVisible(true);
    }  

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {                                         
        ViewDataUsers d = new ViewDataUsers();
        d.setVisible(true);
    } 

    private void BtnLogOutActionPerformed(java.awt.event.ActionEvent evt) {                                          
        int a = JOptionPane.showConfirmDialog(null, "Logout dari aplikasi?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (a == 0) {
            UserSession.clear(); 
            Login y = new Login();
            y.setVisible(true);
            this.dispose(); 
        }
    }                                         

    private void BtnExitActionPerformed(java.awt.event.ActionEvent evt) {                                        
        int a = JOptionPane.showConfirmDialog(null, "Tutup aplikasi?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (a == 0) {
            System.exit(0);
        }
    }                             

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(Home.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        java.awt.EventQueue.invokeLater(() -> new Home().setVisible(true));
    }

    // Variables declaration
    private javax.swing.JPanel mainPanel;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JPanel contentPanel;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JButton btnExit;
    private javax.swing.JButton btnLogout;
    
    // Menu Buttons
    private javax.swing.JButton btnPlaceOrder;
    private javax.swing.JButton btnViewBill;
    private javax.swing.JButton btnManageProduct;
    private javax.swing.JButton btnDataKaryawan;
    // End of variables declaration                    
}