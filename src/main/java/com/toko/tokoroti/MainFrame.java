package com.toko.tokoroti;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class MainFrame extends JFrame {

    private static final int WIDTH  = 1100;
    private static final int HEIGHT = 680;

    private static final Color SIDEBAR_DARK  = new Color(91, 58, 26);
    private static final Color SIDEBAR_LIGHT = new Color(123, 84, 33);
    private static final Color ACCENT_GOLD   = new Color(211, 158, 52);
    private static final Color TEXT_CREAM    = new Color(247, 231, 206);
    private static final Color BG_MAIN       = new Color(255, 251, 245);

    private JPanel contentPanel;
    private ProduksiPanel   produksiPanel;
    private LaporanPanel    laporanPanel;
    private PengaturanPanel pengaturanPanel;
    private JButton btnProduksi, btnLaporan, btnPengaturan;

    public MainFrame() {
        setTitle("Sistem Informasi Toko Roti");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(WIDTH, HEIGHT);
        setLocationRelativeTo(null);
        setResizable(true);
        setMinimumSize(new Dimension(900, 600));
        initComponents();
        if (!DatabaseConnection.getInstance().testConnection()) {
            JOptionPane.showMessageDialog(this,
                "Gagal terhubung ke database!\nPastikan MySQL server running.",
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
        setVisible(true);
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG_MAIN);
        mainPanel.add(createSidebarPanel(), BorderLayout.WEST);

        CardLayout cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BG_MAIN);

        produksiPanel   = new ProduksiPanel();
        laporanPanel    = new LaporanPanel();
        pengaturanPanel = new PengaturanPanel();

        contentPanel.add(produksiPanel,   "PRODUKSI");
        contentPanel.add(laporanPanel,    "LAPORAN");
        contentPanel.add(pengaturanPanel, "PENGATURAN");

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        setContentPane(mainPanel);
    }

    private JPanel createSidebarPanel() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(220, HEIGHT));
        sidebar.setBackground(SIDEBAR_DARK);

        // Top - gambar roti + judul
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBackground(SIDEBAR_DARK);
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 15, 15, 15));

        // Gambar roti di atas "Toko Roti"
        BufferedImage img = ProduksiPanel.bgImage;
        if (img != null) {
            // Panel gambar dengan background bulat
            JPanel imgPanel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    // Lingkaran background emas
                    g2.setColor(ACCENT_GOLD);
                    g2.fillOval(0, 0, getWidth(), getHeight());
                    // Clip lingkaran untuk gambar
                    g2.setClip(new java.awt.geom.Ellipse2D.Float(0, 0, getWidth(), getHeight()));
                    // Gambar roti di dalam lingkaran
                    int iw = img.getWidth();
                    int ih = img.getHeight();
                    int size = Math.min(getWidth(), getHeight());
                    int drawW, drawH;
                    if (iw > ih) {
                        drawW = size;
                        drawH = (int)(ih * (size / (double)iw));
                    } else {
                        drawH = size;
                        drawW = (int)(iw * (size / (double)ih));
                    }
                    int x = (getWidth() - drawW) / 2;
                    int y = (getHeight() - drawH) / 2;
                    g2.drawImage(img, x, y, drawW, drawH, null);
                    g2.dispose();
                }
            };
            imgPanel.setOpaque(false);
            imgPanel.setPreferredSize(new Dimension(75, 75));
            imgPanel.setMaximumSize(new Dimension(75, 75));
            imgPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
            topPanel.add(imgPanel);
        } else {
            // Fallback jika gambar tidak ada - kotak TR
            JLabel logoLabel = new JLabel("TR", SwingConstants.CENTER);
            logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
            logoLabel.setForeground(SIDEBAR_DARK);
            logoLabel.setBackground(ACCENT_GOLD);
            logoLabel.setOpaque(true);
            logoLabel.setPreferredSize(new Dimension(60, 60));
            logoLabel.setMaximumSize(new Dimension(60, 60));
            logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            topPanel.add(logoLabel);
        }

        topPanel.add(Box.createVerticalStrut(10));

        JLabel subTitle = new JLabel("Sistem Informasi", SwingConstants.CENTER);
        subTitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subTitle.setForeground(new Color(200, 175, 140));
        subTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel appTitle = new JLabel("Toko Roti", SwingConstants.CENTER);
        appTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        appTitle.setForeground(TEXT_CREAM);
        appTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        topPanel.add(subTitle);
        topPanel.add(Box.createVerticalStrut(2));
        topPanel.add(appTitle);

        // Garis pemisah
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(255,255,255,30));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        topPanel.add(Box.createVerticalStrut(15));
        topPanel.add(sep);

        sidebar.add(topPanel, BorderLayout.NORTH);

        // Menu buttons
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(SIDEBAR_DARK);
        menuPanel.setBorder(BorderFactory.createEmptyBorder(15, 12, 10, 12));

        btnProduksi   = createSidebarButton("\u25A0  Produksi Roti", true);
        btnLaporan    = createSidebarButton("\u2261  Laporan", false);
        btnPengaturan = createSidebarButton("\u2699  Pengaturan", false);

        btnProduksi.addActionListener(e   -> showPanel("PRODUKSI"));
        btnLaporan.addActionListener(e    -> showPanel("LAPORAN"));
        btnPengaturan.addActionListener(e -> showPanel("PENGATURAN"));

        menuPanel.add(btnProduksi);
        menuPanel.add(Box.createVerticalStrut(8));
        menuPanel.add(btnLaporan);
        menuPanel.add(Box.createVerticalStrut(8));
        menuPanel.add(btnPengaturan);
        sidebar.add(menuPanel, BorderLayout.CENTER);

        // Bottom info card
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setBackground(SIDEBAR_DARK);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 12, 15, 12));

        JPanel infoCard = new JPanel();
        infoCard.setLayout(new BoxLayout(infoCard, BoxLayout.Y_AXIS));
        infoCard.setBackground(SIDEBAR_LIGHT);
        infoCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(160, 110, 50), 1),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JLabel cardTitle = new JLabel("Roti Enak Setiap Hari");
        cardTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        cardTitle.setForeground(TEXT_CREAM);
        cardTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel cardDesc = new JLabel("<html>Kelola produksi dengan<br>mudah dan efisien.</html>");
        cardDesc.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        cardDesc.setForeground(new Color(200, 175, 140));
        cardDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Gambar kecil di info card
        if (img != null) {
            JLabel cardImg = new JLabel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    int iw = img.getWidth();
                    int ih = img.getHeight();
                    int drawW = getWidth();
                    int drawH = (int)(ih * (drawW / (double)iw));
                    int y = (getHeight() - drawH) / 2;
                    g2.drawImage(img, 0, y, drawW, drawH, null);
                    g2.dispose();
                }
            };
            cardImg.setPreferredSize(new Dimension(170, 70));
            cardImg.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
            cardImg.setAlignmentX(Component.CENTER_ALIGNMENT);
            infoCard.add(cardTitle);
            infoCard.add(Box.createVerticalStrut(4));
            infoCard.add(cardDesc);
            infoCard.add(Box.createVerticalStrut(8));
            infoCard.add(cardImg);
        } else {
            JLabel cardIcon = new JLabel("[ Toko Roti ]", SwingConstants.CENTER);
            cardIcon.setFont(new Font("Segoe UI", Font.BOLD, 11));
            cardIcon.setForeground(ACCENT_GOLD);
            cardIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
            infoCard.add(cardTitle);
            infoCard.add(Box.createVerticalStrut(4));
            infoCard.add(cardDesc);
            infoCard.add(Box.createVerticalStrut(8));
            infoCard.add(cardIcon);
        }

        JLabel versionLabel = new JLabel("v1.0.0", SwingConstants.CENTER);
        versionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        versionLabel.setForeground(new Color(160, 130, 90));
        versionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        bottomPanel.add(infoCard);
        bottomPanel.add(Box.createVerticalStrut(8));
        bottomPanel.add(versionLabel);
        sidebar.add(bottomPanel, BorderLayout.SOUTH);

        return sidebar;
    }

    private JButton createSidebarButton(String text, boolean active) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        btn.setOpaque(true);
        if (active) {
            btn.setBackground(ACCENT_GOLD);
            btn.setForeground(Color.WHITE);
        } else {
            btn.setBackground(SIDEBAR_DARK);
            btn.setForeground(TEXT_CREAM);
        }
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (!btn.getBackground().equals(ACCENT_GOLD))
                    btn.setBackground(SIDEBAR_LIGHT);
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                if (!btn.getBackground().equals(ACCENT_GOLD))
                    btn.setBackground(SIDEBAR_DARK);
            }
        });
        return btn;
    }

    private void showPanel(String nama) {
        CardLayout cl = (CardLayout) contentPanel.getLayout();
        cl.show(contentPanel, nama);
        for (JButton btn : new JButton[]{btnProduksi, btnLaporan, btnPengaturan}) {
            btn.setBackground(SIDEBAR_DARK);
            btn.setForeground(TEXT_CREAM);
        }
        switch (nama) {
            case "PRODUKSI"   -> { btnProduksi.setBackground(ACCENT_GOLD);   btnProduksi.setForeground(Color.WHITE); }
            case "LAPORAN"    -> { btnLaporan.setBackground(ACCENT_GOLD);     btnLaporan.setForeground(Color.WHITE); }
            case "PENGATURAN" -> { btnPengaturan.setBackground(ACCENT_GOLD);  btnPengaturan.setForeground(Color.WHITE); }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame());
    }
}