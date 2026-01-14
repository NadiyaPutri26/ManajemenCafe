package cafe.management.system.view;

import cafe.management.system.model.UserSession;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class DashboardKasir extends JFrame {

    private String namaKasir;
    // Ganti boolean dengan String agar bisa 3 mode: "FULL", "ORDER", "HISTORY"
    private String viewMode = "FULL"; 

    // Komponen GUI Utama
    private JPanel mainPanel;
    private CardLayout cardLayout;
    
    // Panel-panel Fitur
    private HomePanel homePanel;
    private OrderPanel orderPanel;
    private HistoryPanel historyPanel;
    private ProductPanel menuListPanel;
    private MembershipPanel membershipPanel;

    // Constructor Default (Full Mode)
    public DashboardKasir() {
        this("FULL"); 
    }

    // Constructor dengan Mode
    public DashboardKasir(String mode) {
        this.viewMode = mode;

        // Cek Session
        if (UserSession.getIdKasir() == null) {
             this.namaKasir = "Admin";
        } else {
            this.namaKasir = UserSession.getNamaKasir();
        }

        if (namaKasir == null) namaKasir = "User";

        setTitle("Dashboard Transaksi - " + namaKasir);
        setSize(1280, 720);
        
        // Jika bukan FULL mode, tutup window saja saat X diklik (jangan exit app)
        setDefaultCloseOperation(viewMode.equals("FULL") ? JFrame.EXIT_ON_CLOSE : JFrame.DISPOSE_ON_CLOSE);
        
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- 1. SIDEBAR NAVIGATION (Hanya tampil jika mode FULL) ---
        if (viewMode.equals("FULL")) {
            JPanel sidebar = new JPanel();
            sidebar.setBackground(new Color(51, 51, 51));
            sidebar.setPreferredSize(new Dimension(220, 700));
            sidebar.setLayout(new GridLayout(8, 1, 10, 10)); 

            JLabel lblBrand = new JLabel("SiCafe System", SwingConstants.CENTER);
            lblBrand.setForeground(Color.WHITE);
            lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 20));
            sidebar.add(lblBrand);

            JButton btnHome = createNavButton("Home / Ringkasan");
            JButton btnOrder = createNavButton("Buat Pesanan");
            JButton btnHistory = createNavButton("Riwayat Transaksi");
            JButton btnMenu = createNavButton("Daftar Menu");
            JButton btnMember = createNavButton("Membership"); 
            JButton btnLogout = createNavButton("Logout");
            
            btnLogout.setBackground(new Color(220, 53, 69)); 

            sidebar.add(btnHome);
            sidebar.add(btnOrder);
            sidebar.add(btnHistory);
            sidebar.add(btnMenu);
            sidebar.add(btnMember);
            sidebar.add(new JLabel()); // Spacer
            sidebar.add(btnLogout);
            
            add(sidebar, BorderLayout.WEST);
            
            // Event Listeners Navigasi
            btnHome.addActionListener(e -> { 
                homePanel.refreshData(); 
                cardLayout.show(mainPanel, "HOME"); 
            });
            
            btnOrder.addActionListener(e -> { 
                orderPanel.resetForm(); 
                cardLayout.show(mainPanel, "ORDER"); 
            });
            
            btnHistory.addActionListener(e -> { 
                historyPanel.refreshData();
                cardLayout.show(mainPanel, "HISTORY"); 
            });
            
            btnMenu.addActionListener(e -> { 
                menuListPanel.refreshData();
                cardLayout.show(mainPanel, "MENU"); 
            });

            btnMember.addActionListener(e -> {
                membershipPanel.refreshData();
                cardLayout.show(mainPanel, "MEMBER");
            });
            
            btnLogout.addActionListener(e -> {
                if (JOptionPane.showConfirmDialog(null, "Yakin ingin logout?", "Logout", JOptionPane.YES_NO_OPTION) == 0) {
                    UserSession.clear();
                    setVisible(false);
                    new Login().setVisible(true);
                }
            });
        } 
        // --- JIKA MODE HISTORY ONLY (Tambahkan Tombol Kembali di Atas) ---
        else if (viewMode.equals("HISTORY")) {
            JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            headerPanel.setBackground(new Color(240, 240, 240));
            
            JButton btnBack = new JButton("<< Kembali ke Menu Utama");
            btnBack.setBackground(new Color(220, 53, 69));
            btnBack.setForeground(Color.WHITE);
            btnBack.setFocusPainted(false);
            btnBack.addActionListener(e -> this.dispose()); // Tutup window dashboard
            
            headerPanel.add(btnBack);
            add(headerPanel, BorderLayout.NORTH);
        }

        // --- 2. MAIN CONTENT (CARD LAYOUT) ---
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Inisialisasi Panel-Panel
        homePanel = new HomePanel(this); 
        // Logic boolean untuk OrderPanel tetap dipertahankan (true jika ORDER, false jika FULL/HISTORY)
        boolean isOrderMode = viewMode.equals("ORDER");
        orderPanel = new OrderPanel(this, isOrderMode);
        
        historyPanel = new HistoryPanel();
        menuListPanel = new ProductPanel();
        membershipPanel = new MembershipPanel(); 

        mainPanel.add(homePanel, "HOME");
        mainPanel.add(orderPanel, "ORDER");
        mainPanel.add(historyPanel, "HISTORY");
        mainPanel.add(menuListPanel, "MENU");
        mainPanel.add(membershipPanel, "MEMBER"); 

        add(mainPanel, BorderLayout.CENTER);

        // --- LOGIKA TAMPILAN AWAL ---
        switch (viewMode) {
            case "ORDER":
                orderPanel.resetForm();
                cardLayout.show(mainPanel, "ORDER");
                break;
            case "HISTORY":
                historyPanel.refreshData();
                cardLayout.show(mainPanel, "HISTORY");
                break;
            default: // FULL
                homePanel.refreshData();
                cardLayout.show(mainPanel, "HOME");
                break;
        }
    }
    
    public void showPanel(String name) {
        if(name.equals("ORDER")) orderPanel.resetForm();
        if(name.equals("HISTORY")) historyPanel.refreshData();
        cardLayout.show(mainPanel, name);
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(70, 70, 70));
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        return btn;
    }
}