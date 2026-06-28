package com.toko.tokoroti;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ProduksiPanel extends JPanel {

    private ProduksiDAO dao;
    private DefaultTableModel tableModel;
    private JTable table;

    private JTextField txtKode, txtNama, txtJumlah, txtCari;
    private JSpinner spinnerTanggal;
    private JButton btnAdd, btnUpdate, btnDelete, btnReset, btnSearch;

    private static final Color BG_MAIN    = new Color(255, 251, 245);
    private static final Color GOLD       = new Color(211, 158, 52);
    private static final Color GOLD_HOVER = new Color(190, 138, 32);
    private static final Color BROWN_DARK = new Color(91, 58, 26);
    private static final Color BORDER_CLR = new Color(230, 215, 195);
    private static final Color RED_BTN    = new Color(220, 80, 60);
    private static final Color RED_HOVER  = new Color(195, 60, 40);
    private static final Color BLUE_BTN   = new Color(100, 150, 220);
    private static final Color BLUE_HOVER = new Color(80, 130, 200);
    private static final Color GRAY_BTN   = new Color(140, 140, 140);
    private static final Color GRAY_HOVER = new Color(110, 110, 110);

    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 26);
    private static final Font FONT_SUB   = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font FONT_FIELD = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BTN   = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font FONT_TABLE = new Font("Segoe UI", Font.PLAIN, 13);

    private int selectedId = -1;
    static BufferedImage bgImage; // static supaya load sekali saja

    // Load gambar sekali saat class pertama kali dipakai
    static {
        bgImage = loadImage();
    }

    private static BufferedImage loadImage() {
        // Coba berbagai path
        String[] paths = {
            "src/main/resources/images/roti.png",
            "images/roti.png",
            "roti.png",
            "../src/main/resources/images/roti.png"
        };
        for (String path : paths) {
            try {
                File f = new File(path);
                if (f.exists()) {
                    BufferedImage img = ImageIO.read(f);
                    System.out.println("OK - Gambar loaded dari: " + f.getAbsolutePath());
                    return img;
                }
            } catch (Exception e) { /* lanjut */ }
        }
        // Coba dari dalam JAR/classpath
        try {
            java.io.InputStream is = ProduksiPanel.class.getResourceAsStream("/images/roti.png");
            if (is == null) is = ProduksiPanel.class.getResourceAsStream("images/roti.png");
            if (is != null) {
                BufferedImage img = ImageIO.read(is);
                System.out.println("OK - Gambar loaded dari classpath");
                return img;
            }
        } catch (Exception e) { /* lanjut */ }
        System.out.println("INFO - Gambar tidak ditemukan, background polos");
        return null;
    }

    public ProduksiPanel() {
        this.dao = new ProduksiDAO();
        setLayout(new BorderLayout());
        setBackground(BG_MAIN);
        initComponents();
        loadTableData();
    }

    // Panel dengan watermark gambar roti
    private JPanel createBgPanel(LayoutManager layout) {
        return new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bgImage != null) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    int iw = bgImage.getWidth();
                    int ih = bgImage.getHeight();
                    // Gambar besar kanan bawah - opacity 8%
                    int imgW = 350;
                    int imgH = (int)(ih * (350.0 / iw));
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.08f));
                    g2.drawImage(bgImage, getWidth() - imgW - 5, getHeight() - imgH - 5, imgW, imgH, null);
                    // Gambar kecil kanan atas - opacity 5%
                    int imgW2 = 180;
                    int imgH2 = (int)(ih * (180.0 / iw));
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.05f));
                    g2.drawImage(bgImage, getWidth() - imgW2 - 10, 10, imgW2, imgH2, null);
                    g2.dispose();
                }
            }
        };
    }

    private void initComponents() {
        JPanel bgPanel = createBgPanel(new BorderLayout(0, 0));
        bgPanel.setBackground(BG_MAIN);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(22, 28, 10, 28));

        JPanel judulLeft = new JPanel();
        judulLeft.setLayout(new BoxLayout(judulLeft, BoxLayout.Y_AXIS));
        judulLeft.setOpaque(false);

        JLabel judulLabel = new JLabel("PRODUKSI ROTI");
        judulLabel.setFont(FONT_TITLE);
        judulLabel.setForeground(BROWN_DARK);

        JLabel subLabel = new JLabel("Kelola produksi roti dengan mudah dan efisien");
        subLabel.setFont(FONT_SUB);
        subLabel.setForeground(new Color(150, 120, 80));

        judulLeft.add(judulLabel);
        judulLeft.add(Box.createVerticalStrut(4));
        judulLeft.add(subLabel);

        JPanel rightInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightInfo.setOpaque(false);

        String tgl  = LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy"));
        String hari = LocalDate.now().getDayOfWeek().getDisplayName(
            java.time.format.TextStyle.FULL, new java.util.Locale("id"));

        rightInfo.add(createInfoCard("  " + tgl, hari));
        rightInfo.add(createInfoCard("  Admin", "Administrator"));

        headerPanel.add(judulLeft, BorderLayout.WEST);
        headerPanel.add(rightInfo, BorderLayout.EAST);

        JPanel formCard = createFormCard();

        JPanel topArea = new JPanel(new BorderLayout(0, 12));
        topArea.setOpaque(false);
        topArea.setBorder(BorderFactory.createEmptyBorder(0, 28, 0, 28));
        topArea.add(headerPanel, BorderLayout.NORTH);
        topArea.add(formCard, BorderLayout.CENTER);

        bgPanel.add(topArea, BorderLayout.NORTH);
        bgPanel.add(createTableArea(), BorderLayout.CENTER);
        add(bgPanel, BorderLayout.CENTER);
    }

    private JPanel createInfoCard(String line1, String line2) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1),
            BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));
        JLabel l1 = new JLabel(line1);
        l1.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l1.setForeground(BROWN_DARK);
        JLabel l2 = new JLabel(line2);
        l2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        l2.setForeground(new Color(150, 120, 80));
        card.add(l1);
        card.add(l2);
        return card;
    }

    private JPanel createFormCard() {
        // Form dengan background gambar samar
        JPanel card = new JPanel(new BorderLayout(0, 14)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bgImage != null) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    int iw = bgImage.getWidth();
                    int ih = bgImage.getHeight();
                    int imgW = 180;
                    int imgH = (int)(ih * (180.0 / iw));
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.06f));
                    g2.drawImage(bgImage, getWidth() - imgW - 10, getHeight()/2 - imgH/2, imgW, imgH, null);
                    g2.dispose();
                }
            }
        };
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1),
            BorderFactory.createEmptyBorder(18, 22, 18, 22)
        ));

        // Judul form dengan garis emas
        JPanel titleRow = new JPanel(new BorderLayout(10, 0));
        titleRow.setOpaque(false);
        JPanel goldBar = new JPanel();
        goldBar.setBackground(GOLD);
        goldBar.setPreferredSize(new Dimension(4, 18));
        JLabel formTitle = new JLabel("FORM INPUT PRODUKSI ROTI");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formTitle.setForeground(BROWN_DARK);
        titleRow.add(goldBar, BorderLayout.WEST);
        titleRow.add(formTitle, BorderLayout.CENTER);
        card.add(titleRow, BorderLayout.NORTH);

        JPanel fieldsPanel = new JPanel(new GridLayout(2, 2, 16, 12));
        fieldsPanel.setOpaque(false);

        txtKode   = createField("Masukkan kode produksi");
        txtNama   = createField("Masukkan nama roti");
        txtJumlah = createField("Masukkan jumlah produksi");

        spinnerTanggal = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor de = new JSpinner.DateEditor(spinnerTanggal, "dd/MM/yyyy");
        spinnerTanggal.setEditor(de);
        spinnerTanggal.setFont(FONT_FIELD);
        spinnerTanggal.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        fieldsPanel.add(wrapField("Kode", txtKode));
        fieldsPanel.add(wrapField("Nama", txtNama));
        fieldsPanel.add(wrapField("Jumlah", txtJumlah));
        fieldsPanel.add(wrapField("Tanggal", spinnerTanggal));
        card.add(fieldsPanel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnPanel.setOpaque(false);

        btnAdd    = createBtn("+ Tambah", GOLD,     GOLD_HOVER);
        btnUpdate = createBtn("/ Update", BLUE_BTN, BLUE_HOVER);
        btnDelete = createBtn("x Hapus",  RED_BTN,  RED_HOVER);
        btnReset  = createBtn("o Reset",  GRAY_BTN, GRAY_HOVER);

        btnAdd.addActionListener(e    -> addProduksi());
        btnUpdate.addActionListener(e -> updateProduksi());
        btnDelete.addActionListener(e -> deleteProduksi());
        btnReset.addActionListener(e  -> resetForm());

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnReset);
        card.add(btnPanel, BorderLayout.SOUTH);
        return card;
    }

    private JPanel wrapField(String label, JComponent field) {
        JPanel g = new JPanel(new BorderLayout(0, 5));
        g.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(BROWN_DARK);
        g.add(lbl, BorderLayout.NORTH);
        g.add(field, BorderLayout.CENTER);
        return g;
    }

    private JTextField createField(String ph) {
        JTextField f = new JTextField();
        f.setFont(FONT_FIELD);
        f.setForeground(Color.GRAY);
        f.setText(ph);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (f.getText().equals(ph)) { f.setText(""); f.setForeground(Color.BLACK); }
            }
            public void focusLost(FocusEvent e) {
                if (f.getText().isEmpty()) { f.setText(ph); f.setForeground(Color.GRAY); }
            }
        });
        return f;
    }

    private JButton createBtn(String text, Color bg, Color hover) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BTN);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(9, 22, 9, 22));
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(hover); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(bg); }
        });
        return btn;
    }

    private JPanel createTableArea() {
        JPanel area = new JPanel(new BorderLayout(0, 10));
        area.setOpaque(false);
        area.setBorder(BorderFactory.createEmptyBorder(10, 28, 20, 28));

        // Search box dengan background gambar
        JPanel searchRow = new JPanel(new BorderLayout(10, 0));
        searchRow.setOpaque(false);

        JPanel searchBox = new JPanel(new BorderLayout(8, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bgImage != null) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    int iw = bgImage.getWidth();
                    int ih = bgImage.getHeight();
                    int imgH = getHeight();
                    int imgW = (int)(iw * (imgH / (double)ih));
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.05f));
                    g2.drawImage(bgImage, getWidth() - imgW - 5, 0, imgW, imgH, null);
                    g2.dispose();
                }
            }
        };
        searchBox.setBackground(Color.WHITE);
        searchBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        JLabel ico = new JLabel("Cari:");
        ico.setFont(new Font("Segoe UI", Font.BOLD, 12));
        ico.setForeground(new Color(150, 120, 80));
        txtCari = new JTextField();
        txtCari.setFont(FONT_FIELD);
        txtCari.setBorder(null);
        txtCari.setBackground(new Color(0,0,0,0));
        txtCari.setOpaque(false);
        txtCari.setToolTipText("Cari kode atau nama roti...");
        searchBox.add(ico, BorderLayout.WEST);
        searchBox.add(txtCari, BorderLayout.CENTER);

        btnSearch = createBtn("Cari", GOLD, GOLD_HOVER);
        btnSearch.addActionListener(e -> searchProduksi());

        searchRow.add(searchBox, BorderLayout.CENTER);
        searchRow.add(btnSearch, BorderLayout.EAST);
        area.add(searchRow, BorderLayout.NORTH);

        // Tabel
        String[] cols = {"ID", "Kode", "Nama", "Jumlah", "Tanggal", "Aksi"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setFont(FONT_TABLE);
        table.setRowHeight(42);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(255, 235, 180));
        table.setSelectionForeground(BROWN_DARK);
        table.setBackground(Color.WHITE);

        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(245, 232, 210));
        header.setForeground(BROWN_DARK);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(0, 42));

        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(5).setPreferredWidth(80);
        table.getColumnModel().getColumn(5).setMaxWidth(100);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                if (!sel) c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(252, 247, 240));
                c.setForeground(sel ? BROWN_DARK : Color.DARK_GRAY);
                ((JLabel)c).setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
                return c;
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> selectTableRow());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_CLR, 1));
        scroll.getViewport().setBackground(Color.WHITE);
        area.add(scroll, BorderLayout.CENTER);
        return area;
    }

    private String getField(JTextField f, String ph) {
        String t = f.getText().trim();
        return t.equals(ph) ? "" : t;
    }

    private void addProduksi() {
        String kode = getField(txtKode,   "Masukkan kode produksi");
        String nama = getField(txtNama,   "Masukkan nama roti");
        String jml  = getField(txtJumlah, "Masukkan jumlah produksi");
        if (kode.isEmpty() || nama.isEmpty() || jml.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field harus diisi!", "Error", JOptionPane.ERROR_MESSAGE); return;
        }
        try {
            int jumlah = Integer.parseInt(jml);
            LocalDate tgl = new java.sql.Date(((java.util.Date)spinnerTanggal.getValue()).getTime()).toLocalDate();
            if (dao.isKodeExists(kode, -1)) { JOptionPane.showMessageDialog(this, "Kode sudah ada!", "Error", JOptionPane.ERROR_MESSAGE); return; }
            if (dao.create(new Produksi(kode, nama, jumlah, tgl))) {
                JOptionPane.showMessageDialog(this, "Data berhasil ditambahkan!", "Success", JOptionPane.INFORMATION_MESSAGE);
                resetForm(); loadTableData();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Jumlah harus berupa angka!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateProduksi() {
        if (selectedId == -1) { JOptionPane.showMessageDialog(this, "Pilih data terlebih dahulu!", "Warning", JOptionPane.WARNING_MESSAGE); return; }
        String kode = getField(txtKode,   "Masukkan kode produksi");
        String nama = getField(txtNama,   "Masukkan nama roti");
        String jml  = getField(txtJumlah, "Masukkan jumlah produksi");
        if (kode.isEmpty() || nama.isEmpty() || jml.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field harus diisi!", "Error", JOptionPane.ERROR_MESSAGE); return;
        }
        try {
            int jumlah = Integer.parseInt(jml);
            LocalDate tgl = new java.sql.Date(((java.util.Date)spinnerTanggal.getValue()).getTime()).toLocalDate();
            if (dao.isKodeExists(kode, selectedId)) { JOptionPane.showMessageDialog(this, "Kode sudah ada!", "Error", JOptionPane.ERROR_MESSAGE); return; }
            if (dao.update(new Produksi(selectedId, kode, nama, jumlah, tgl))) {
                JOptionPane.showMessageDialog(this, "Data berhasil diupdate!", "Success", JOptionPane.INFORMATION_MESSAGE);
                resetForm(); loadTableData();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Jumlah harus berupa angka!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteProduksi() {
        if (selectedId == -1) { JOptionPane.showMessageDialog(this, "Pilih data terlebih dahulu!", "Warning", JOptionPane.WARNING_MESSAGE); return; }
        if (JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus data ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            if (dao.delete(selectedId)) {
                JOptionPane.showMessageDialog(this, "Data berhasil dihapus!", "Success", JOptionPane.INFORMATION_MESSAGE);
                resetForm(); loadTableData();
            }
        }
    }

    private void searchProduksi() {
        String kw = txtCari.getText().trim();
        if (kw.isEmpty()) { loadTableData(); return; }
        tableModel.setRowCount(0);
        for (Produksi p : dao.search(kw))
            tableModel.addRow(new Object[]{p.getId(), p.getKode(), p.getNama(), p.getJumlah(), p.getTanggal(), "..."});
    }

    private void loadTableData() {
        tableModel.setRowCount(0);
        for (Produksi p : dao.readAll())
            tableModel.addRow(new Object[]{p.getId(), p.getKode(), p.getNama(), p.getJumlah(), p.getTanggal(), "..."});
    }

    private void selectTableRow() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            selectedId = (int) tableModel.getValueAt(row, 0);
            Produksi p = dao.readById(selectedId);
            if (p != null) {
                txtKode.setText(p.getKode());   txtKode.setForeground(Color.BLACK);
                txtNama.setText(p.getNama());   txtNama.setForeground(Color.BLACK);
                txtJumlah.setText(String.valueOf(p.getJumlah())); txtJumlah.setForeground(Color.BLACK);
                spinnerTanggal.setValue(java.sql.Date.valueOf(p.getTanggal()));
            }
        }
    }

    private void resetForm() {
        txtKode.setText("Masukkan kode produksi");     txtKode.setForeground(Color.GRAY);
        txtNama.setText("Masukkan nama roti");          txtNama.setForeground(Color.GRAY);
        txtJumlah.setText("Masukkan jumlah produksi"); txtJumlah.setForeground(Color.GRAY);
        spinnerTanggal.setValue(new java.util.Date());
        txtCari.setText(""); selectedId = -1; table.clearSelection();
    }
}