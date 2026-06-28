package com.toko.tokoroti;

import javax.swing.*;
import java.awt.*;

public class PengaturanPanel extends JPanel {

    private static final Color BG_MAIN    = new Color(255, 251, 245);
    private static final Color GOLD       = new Color(211, 158, 52);
    private static final Color GOLD_HOVER = new Color(190, 138, 32);
    private static final Color BROWN_DARK = new Color(91, 58, 26);
    private static final Color BORDER_CLR = new Color(230, 215, 195);
    private static final Color BLUE_BTN   = new Color(100, 150, 220);
    private static final Color BLUE_HOVER = new Color(80, 130, 200);

    private JTextField txtHost, txtPort, txtDatabase, txtUsername;
    private JPasswordField txtPassword;
    private JLabel lblStatus;

    public PengaturanPanel() {
        setLayout(new BorderLayout());
        setBackground(BG_MAIN);
        initComponents();
    }

    private void initComponents() {
        // Judul
        JPanel topArea = new JPanel(new BorderLayout(0, 5));
        topArea.setBackground(BG_MAIN);
        topArea.setBorder(BorderFactory.createEmptyBorder(20, 25, 10, 25));

        JLabel judulLabel = new JLabel("(#) PENGATURAN APLIKASI");
        judulLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        judulLabel.setForeground(BROWN_DARK);

        JLabel subLabel = new JLabel("Konfigurasi koneksi database dan informasi aplikasi");
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subLabel.setForeground(new Color(150, 120, 80));

        topArea.add(judulLabel, BorderLayout.NORTH);
        topArea.add(subLabel,   BorderLayout.CENTER);
        add(topArea, BorderLayout.NORTH);

        // Content 2 kolom
        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        contentPanel.setBackground(BG_MAIN);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(0, 25, 25, 25));

        // Kartu kiri - koneksi database
        JPanel dbCard = new JPanel(new BorderLayout(0, 15));
        dbCard.setBackground(Color.WHITE);
        dbCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel dbTitle = new JLabel("[+] Koneksi Database");
        dbTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        dbTitle.setForeground(BROWN_DARK);
        dbCard.add(dbTitle, BorderLayout.NORTH);

        String[] urlParts = parseUrl(DatabaseConnection.getInstance().getUrl());
        txtHost     = createField(urlParts[0]);
        txtPort     = createField(urlParts[1]);
        txtDatabase = createField(urlParts[2]);
        txtUsername = createField(DatabaseConnection.getInstance().getUsername());
        txtPassword = new JPasswordField();
        styleComp(txtPassword);

        JPanel fieldsPanel = new JPanel(new GridLayout(5, 1, 0, 12));
        fieldsPanel.setBackground(Color.WHITE);
        fieldsPanel.add(wrapField("Host",     txtHost));
        fieldsPanel.add(wrapField("Port",     txtPort));
        fieldsPanel.add(wrapField("Database", txtDatabase));
        fieldsPanel.add(wrapField("Username", txtUsername));
        fieldsPanel.add(wrapField("Password", txtPassword));
        dbCard.add(fieldsPanel, BorderLayout.CENTER);

        JPanel btnArea = new JPanel(new BorderLayout(0, 8));
        btnArea.setBackground(Color.WHITE);

        JPanel btns = new JPanel(new GridLayout(1, 2, 10, 0));
        btns.setBackground(Color.WHITE);
        JButton btnTest   = createBtn("[?] Test Koneksi", BLUE_BTN, BLUE_HOVER);
        JButton btnSimpan = createBtn("[S] Simpan",       GOLD,     GOLD_HOVER);
        btnTest.addActionListener(e   -> testKoneksi());
        btnSimpan.addActionListener(e -> simpanPengaturan());
        btns.add(btnTest);
        btns.add(btnSimpan);

        lblStatus = new JLabel(" ", SwingConstants.CENTER);
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 12));

        btnArea.add(btns,      BorderLayout.CENTER);
        btnArea.add(lblStatus, BorderLayout.SOUTH);
        dbCard.add(btnArea, BorderLayout.SOUTH);

        // Kartu kanan - info aplikasi
        JPanel infoCard = new JPanel(new BorderLayout(0, 15));
        infoCard.setBackground(Color.WHITE);
        infoCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel infoTitle = new JLabel("[i] Informasi Aplikasi");
        infoTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        infoTitle.setForeground(BROWN_DARK);
        infoCard.add(infoTitle, BorderLayout.NORTH);

        JPanel infoList = new JPanel();
        infoList.setLayout(new BoxLayout(infoList, BoxLayout.Y_AXIS));
        infoList.setBackground(Color.WHITE);

        boolean connected = DatabaseConnection.getInstance().testConnection();

        String[][] infos = {
            {"Aplikasi",   "Sistem Informasi Toko Roti"},
            {"Versi",      "1.0.0"},
            {"Framework",  "Java Swing"},
            {"Database",   "MySQL 8.4"},
            {"Driver",     "MySQL Connector/J 8.3.0"},
            {"Build Tool", "Apache Maven"},
            {"Java",       System.getProperty("java.version")},
            {"Status DB",  connected ? "[OK] Terhubung" : "[X] Tidak Terhubung"},
        };

        for (String[] info : infos) {
            boolean isStatus = info[0].equals("Status DB");
            infoList.add(createInfoRow(info[0], info[1], isStatus && connected));
            infoList.add(Box.createVerticalStrut(10));
        }

        infoCard.add(infoList, BorderLayout.CENTER);

        contentPanel.add(dbCard);
        contentPanel.add(infoCard);
        add(contentPanel, BorderLayout.CENTER);
    }

    private JPanel createInfoRow(String key, String val, boolean isOk) {
        JPanel row = new JPanel(new BorderLayout(15, 0));
        row.setBackground(Color.WHITE);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JLabel lblKey = new JLabel(key + ":");
        lblKey.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblKey.setForeground(new Color(130, 100, 60));
        lblKey.setPreferredSize(new Dimension(110, 24));

        JLabel lblVal = new JLabel(val);
        lblVal.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblVal.setForeground(isOk ? new Color(0, 140, 0) : Color.DARK_GRAY);

        row.add(lblKey, BorderLayout.WEST);
        row.add(lblVal, BorderLayout.CENTER);
        return row;
    }

    private JPanel wrapField(String label, JComponent field) {
        JPanel g = new JPanel(new BorderLayout(0, 4));
        g.setBackground(Color.WHITE);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(BROWN_DARK);
        g.add(lbl,   BorderLayout.NORTH);
        g.add(field, BorderLayout.CENTER);
        return g;
    }

    private JTextField createField(String val) {
        JTextField f = new JTextField(val);
        styleComp(f);
        return f;
    }

    private void styleComp(JComponent c) {
        c.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        c.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
    }

    private JButton createBtn(String text, Color bg, Color hover) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(hover); }
            public void mouseExited(java.awt.event.MouseEvent e)  { btn.setBackground(bg); }
        });
        return btn;
    }

    private void testKoneksi() {
        String url = "jdbc:mysql://" + txtHost.getText().trim() + ":" + txtPort.getText().trim() + "/" + txtDatabase.getText().trim();
        boolean ok = DatabaseConnection.getInstance().testConnectionWith(url, txtUsername.getText().trim(), new String(txtPassword.getPassword()));
        lblStatus.setText(ok ? "[OK] Koneksi berhasil!" : "[X] Koneksi gagal!");
        lblStatus.setForeground(ok ? new Color(0, 140, 0) : Color.RED);
    }

    private void simpanPengaturan() {
        String host = txtHost.getText().trim();
        String port = txtPort.getText().trim();
        String db   = txtDatabase.getText().trim();
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());
        if (host.isEmpty() || port.isEmpty() || db.isEmpty() || user.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field harus diisi!", "Error", JOptionPane.ERROR_MESSAGE); return;
        }
        DatabaseConnection.getInstance().updateConfig("jdbc:mysql://" + host + ":" + port + "/" + db, user, pass);
        JOptionPane.showMessageDialog(this, "Pengaturan berhasil disimpan!\nRestart untuk menerapkan perubahan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
    }

    private String[] parseUrl(String url) {
        try {
            String s  = url.replace("jdbc:mysql://", "");
            String[] hd = s.split("/");
            String[] hp = hd[0].split(":");
            return new String[]{ hp.length > 0 ? hp[0] : "localhost", hp.length > 1 ? hp[1] : "3307", hd.length > 1 ? hd[1] : "tokoroti" };
        } catch (Exception e) {
            return new String[]{"localhost", "3307", "tokoroti"};
        }
    }
}