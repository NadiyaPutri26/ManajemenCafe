package cafe.management.system.view;

import cafe.management.system.connection.ConnectionProvider;
import com.toedter.calendar.JDateChooser;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import net.sf.jasperreports.view.JasperViewer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.sql.Connection;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class ViewReport extends JFrame {

    private JDateChooser dateStart, dateEnd;
    private JButton btnSales, btnCategory, btnLowStock, btnBestSeller, btnPaymentMethod;
    private JButton btnFilterAll, btnFilterToday, btnFilterMonth, btnFilterYear;

    public ViewReport() {
        initComponents();
        setFilter("MONTH");
    }

    private void initComponents() {
        setTitle("Pusat Laporan & Analisis");
        setSize(950, 650); // Ukuran sedikit diperbesar agar muat tombol baru
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setUndecorated(true);
        setLayout(new BorderLayout());

        // --- 1. HEADER ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(0, 102, 102));
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel lblTitle = new JLabel("Laporan & Statistik");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);

        JButton btnClose = new JButton("X");
        btnClose.setBackground(new Color(204, 0, 0));
        btnClose.setForeground(Color.WHITE);
        btnClose.setFocusPainted(false);
        btnClose.addActionListener(e -> {
            new Home().setVisible(true);
            dispose();
        });

        headerPanel.add(lblTitle, BorderLayout.WEST);
        headerPanel.add(btnClose, BorderLayout.EAST);

        // --- 2. PANEL FILTER ---
        JPanel filterContainer = new JPanel(new BorderLayout());
        filterContainer.setBackground(Color.WHITE);
        filterContainer.setBorder(BorderFactory.createTitledBorder("Filter Periode"));

        JPanel quickFilterPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        quickFilterPanel.setBackground(Color.WHITE);

        btnFilterAll = createFilterButton("Semua Periode");
        btnFilterToday = createFilterButton("Hari Ini");
        btnFilterMonth = createFilterButton("Bulan Ini");
        btnFilterYear = createFilterButton("Tahun Ini");

        btnFilterAll.addActionListener(e -> setFilter("ALL"));
        btnFilterToday.addActionListener(e -> setFilter("TODAY"));
        btnFilterMonth.addActionListener(e -> setFilter("MONTH"));
        btnFilterYear.addActionListener(e -> setFilter("YEAR"));

        quickFilterPanel.add(btnFilterAll);
        quickFilterPanel.add(btnFilterToday);
        quickFilterPanel.add(btnFilterMonth);
        quickFilterPanel.add(btnFilterYear);

        JPanel dateChooserPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        dateChooserPanel.setBackground(Color.WHITE);

        dateStart = new JDateChooser();
        dateStart.setDateFormatString("yyyy-MM-dd");
        dateStart.setPreferredSize(new Dimension(140, 30));

        dateEnd = new JDateChooser();
        dateEnd.setDateFormatString("yyyy-MM-dd");
        dateEnd.setPreferredSize(new Dimension(140, 30));

        dateChooserPanel.add(new JLabel("Dari:"));
        dateChooserPanel.add(dateStart);
        dateChooserPanel.add(new JLabel("Sampai:"));
        dateChooserPanel.add(dateEnd);

        filterContainer.add(quickFilterPanel, BorderLayout.NORTH);
        filterContainer.add(dateChooserPanel, BorderLayout.CENTER);

        // --- 3. MENU BUTTONS (SEMUA AKTIF) ---
        // Grid 3x2 agar rapi
        JPanel menuPanel = new JPanel(new GridLayout(3, 2, 20, 20));
        menuPanel.setBorder(new EmptyBorder(20, 40, 40, 40));
        menuPanel.setBackground(Color.WHITE);

        // 1. Laporan Penjualan (Utama)
        btnSales = createReportButton("Laporan Penjualan", "Rekap transaksi & pendapatan");
        btnSales.addActionListener(e -> printReport("SalesReport.jrxml", true));

        // 2. Laporan Kategori
        btnCategory = createReportButton("Laporan Kategori", "Omset per Kategori Makanan/Minuman");
        btnCategory.addActionListener(e -> printReport("CategoryReport.jrxml", true));

        // 3. Stok Menipis
        btnLowStock = createReportButton("Stok Menipis", "Peringatan Stok < 10");
        btnLowStock.setBackground(new Color(255, 193, 7)); // Kuning
        btnLowStock.setForeground(Color.BLACK);
        btnLowStock.addActionListener(e -> printReport("LowStockReport.jrxml", false));

        // 4. Best Seller
        btnBestSeller = createReportButton("Best Seller", "Top 10 Produk Terlaris");
        btnBestSeller.setBackground(new Color(40, 167, 69)); // Hijau
        btnBestSeller.addActionListener(e -> printReport("BestSellerReport.jrxml", true));

        // 5. Metode Pembayaran (BARU)
        btnPaymentMethod = createReportButton("Metode Pembayaran", "Subtotal Cash, QRIS, dll");
        btnPaymentMethod.setBackground(new Color(111, 66, 193)); // Ungu
        btnPaymentMethod.addActionListener(e -> printReport("PaymentMethodReport.jrxml", true));

        menuPanel.add(btnSales);
        menuPanel.add(btnCategory);
        menuPanel.add(btnPaymentMethod); // Add tombol baru
        menuPanel.add(btnBestSeller);
        menuPanel.add(btnLowStock);

        add(headerPanel, BorderLayout.NORTH);
        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.add(filterContainer, BorderLayout.NORTH);
        centerWrapper.add(menuPanel, BorderLayout.CENTER);
        add(centerWrapper, BorderLayout.CENTER);
    }

    private JButton createReportButton(String title, String subtitle) {
        JButton btn = new JButton("<html><center><b style='font-size:14px'>" + title + "</b><br>" + subtitle + "</center></html>");
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setBackground(new Color(0, 123, 255));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }

    private JButton createFilterButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setBackground(new Color(240, 240, 240));
        btn.setForeground(Color.BLACK);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(120, 30));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(200, 200, 200));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(240, 240, 240));
            }
        });
        return btn;
    }

    private void setFilter(String mode) {
        Calendar cal = Calendar.getInstance();
        Date now = new Date();
        dateEnd.setDate(now);

        switch (mode) {
            case "TODAY": dateStart.setDate(now); break;
            case "MONTH": cal.set(Calendar.DAY_OF_MONTH, 1); dateStart.setDate(cal.getTime()); break;
            case "YEAR": cal.set(Calendar.DAY_OF_YEAR, 1); dateStart.setDate(cal.getTime()); break;
            case "ALL": cal.set(2000, Calendar.JANUARY, 1); dateStart.setDate(cal.getTime()); break;
        }
    }

    private void printReport(String reportFileName, boolean useDateFilter) {
        if (useDateFilter && (dateStart.getDate() == null || dateEnd.getDate() == null)) {
            JOptionPane.showMessageDialog(this, "Pilih periode tanggal terlebih dahulu!");
            return;
        }

        try {
            Connection con = ConnectionProvider.getCon();

            // PATH ABSOLUT YANG SUDAH KITA SETTING SEBELUMNYA
            String folderPath = "C:\\irfan\\BDL\\Cafe Management System2\\Cafe Management System\\Cafe Management System\\src\\cafe\\management\\system\\reports\\";
            String fullPath = folderPath + reportFileName;

            File file = new File(fullPath);

            if (!file.exists()) {
                JOptionPane.showMessageDialog(this, "File laporan tidak ditemukan di:\n" + file.getAbsolutePath());
                return;
            }

            JasperDesign jasperDesign = JRXmlLoader.load(file.getAbsolutePath());
            JasperReport jasperReport = JasperCompileManager.compileReport(jasperDesign);

            Map<String, Object> parameters = new HashMap<>();
            if (useDateFilter) {
                parameters.put("startDate", dateStart.getDate());
                parameters.put("endDate", dateEnd.getDate());
            }

            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, con);
            JasperViewer viewer = new JasperViewer(jasperPrint, false);
            viewer.setTitle("Laporan - " + reportFileName);
            viewer.setVisible(true);

        } catch (JRException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal Compile Laporan:\n" + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error Umum:\n" + e.getMessage());
        }
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new ViewReport().setVisible(true));
    }
}