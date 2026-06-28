package com.toko.tokoroti;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class LaporanPanel extends JPanel {

    private ProduksiDAO dao;
    private DefaultTableModel tableModel;
    private JTable table;
    private JLabel lblTotalProduk, lblTotalJumlah, lblRataRata;
    private JSpinner spinnerDari, spinnerSampai;

    private static final Color BG_MAIN    = new Color(255, 251, 245);
    private static final Color GOLD       = new Color(211, 158, 52);
    private static final Color GOLD_HOVER = new Color(190, 138, 32);
    private static final Color BROWN_DARK = new Color(91, 58, 26);
    private static final Color BORDER_CLR = new Color(230, 215, 195);
    private static final Color CARD_BLUE  = new Color(100, 149, 237);
    private static final Color CARD_GREEN = new Color(60, 179, 113);

    public LaporanPanel() {
        this.dao = new ProduksiDAO();
        setLayout(new BorderLayout());
        setBackground(BG_MAIN);
        initComponents();
        loadLaporan();
    }

    private void initComponents() {
        JPanel topArea = new JPanel(new BorderLayout(0, 15));
        topArea.setBackground(BG_MAIN);
        topArea.setBorder(BorderFactory.createEmptyBorder(20, 25, 10, 25));

        // Judul
        JPanel judulPanel = new JPanel();
        judulPanel.setLayout(new BoxLayout(judulPanel, BoxLayout.Y_AXIS));
        judulPanel.setBackground(BG_MAIN);

        JLabel judulLabel = new JLabel("(=) LAPORAN PRODUKSI ROTI");
        judulLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        judulLabel.setForeground(BROWN_DARK);

        JLabel subLabel = new JLabel("Ringkasan dan statistik data produksi");
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subLabel.setForeground(new Color(150, 120, 80));

        judulPanel.add(judulLabel);
        judulPanel.add(Box.createVerticalStrut(4));
        judulPanel.add(subLabel);
        topArea.add(judulPanel, BorderLayout.NORTH);

        // Summary cards
        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        cardsPanel.setBackground(BG_MAIN);

        lblTotalProduk = new JLabel("0", SwingConstants.CENTER);
        lblTotalJumlah = new JLabel("0", SwingConstants.CENTER);
        lblRataRata    = new JLabel("0", SwingConstants.CENTER);

        cardsPanel.add(createCard("Total Jenis Produk", lblTotalProduk, CARD_BLUE));
        cardsPanel.add(createCard("Total Jumlah Produksi", lblTotalJumlah, CARD_GREEN));
        cardsPanel.add(createCard("Rata-rata Jumlah", lblRataRata, GOLD));
        topArea.add(cardsPanel, BorderLayout.CENTER);

        // Filter
        JPanel filterCard = new JPanel(new BorderLayout(15, 0));
        filterCard.setBackground(Color.WHITE);
        filterCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1),
            BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));

        JLabel filterTitle = new JLabel("Filter Tanggal");
        filterTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        filterTitle.setForeground(BROWN_DARK);

        JPanel filterFields = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterFields.setBackground(Color.WHITE);

        spinnerDari   = buatSpinner();
        spinnerSampai = buatSpinner();

        JLabel lblDari   = new JLabel("Dari:");
        JLabel lblSampai = new JLabel("Sampai:");
        lblDari.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSampai.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        filterFields.add(lblDari);
        filterFields.add(spinnerDari);
        filterFields.add(Box.createHorizontalStrut(10));
        filterFields.add(lblSampai);
        filterFields.add(spinnerSampai);

        JPanel filterBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterBtns.setBackground(Color.WHITE);
        JButton btnFilter = createBtn("[?] Filter", GOLD, GOLD_HOVER);
        JButton btnReset  = createBtn("[o] Reset",  new Color(140,140,140), new Color(110,110,110));
        btnFilter.addActionListener(e -> filterLaporan());
        btnReset.addActionListener(e  -> loadLaporan());
        filterBtns.add(btnFilter);
        filterBtns.add(btnReset);

        filterCard.add(filterTitle,  BorderLayout.NORTH);
        filterCard.add(filterFields, BorderLayout.CENTER);
        filterCard.add(filterBtns,   BorderLayout.EAST);
        topArea.add(filterCard, BorderLayout.SOUTH);
        add(topArea, BorderLayout.NORTH);

        // Tabel
        String[] cols = {"ID", "Kode", "Nama Produk", "Jumlah", "Tanggal"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(38);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(255, 235, 180));
        table.setBackground(Color.WHITE);

        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(245, 232, 210));
        header.setForeground(BROWN_DARK);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(0, 38));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                if (!sel) c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(252, 247, 240));
                ((JLabel)c).setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(0, 25, 20, 25),
            BorderFactory.createLineBorder(BORDER_CLR, 1)
        ));
        scroll.getViewport().setBackground(Color.WHITE);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel createCard(String judul, JLabel nilaiLabel, Color warna) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, warna),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_CLR, 1),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
            )
        ));
        JLabel judulLabel = new JLabel(judul);
        judulLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        judulLabel.setForeground(new Color(130, 100, 60));

        nilaiLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        nilaiLabel.setForeground(warna);

        card.add(judulLabel,  BorderLayout.NORTH);
        card.add(nilaiLabel,  BorderLayout.CENTER);
        return card;
    }

    private JSpinner buatSpinner() {
        JSpinner sp = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor ed = new JSpinner.DateEditor(sp, "yyyy-MM-dd");
        sp.setEditor(ed);
        sp.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sp.setPreferredSize(new Dimension(130, 32));
        return sp;
    }

    private JButton createBtn(String text, Color bg, Color hover) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(hover); }
            public void mouseExited(java.awt.event.MouseEvent e)  { btn.setBackground(bg); }
        });
        return btn;
    }

    private void loadLaporan() { tampilkanData(dao.readAll()); }

    private void filterLaporan() {
        LocalDate dari   = new java.sql.Date(((java.util.Date)spinnerDari.getValue()).getTime()).toLocalDate();
        LocalDate sampai = new java.sql.Date(((java.util.Date)spinnerSampai.getValue()).getTime()).toLocalDate();
        if (dari.isAfter(sampai)) {
            JOptionPane.showMessageDialog(this, "Tanggal 'Dari' tidak boleh setelah 'Sampai'!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        List<Produksi> list = dao.readAll();
        list.removeIf(p -> p.getTanggal().isBefore(dari) || p.getTanggal().isAfter(sampai));
        tampilkanData(list);
    }

    private void tampilkanData(List<Produksi> list) {
        tableModel.setRowCount(0);
        int total = 0;
        for (Produksi p : list) {
            tableModel.addRow(new Object[]{p.getId(), p.getKode(), p.getNama(), p.getJumlah(), p.getTanggal()});
            total += p.getJumlah();
        }
        lblTotalProduk.setText(String.valueOf(list.size()));
        lblTotalJumlah.setText(String.valueOf(total));
        lblRataRata.setText(list.isEmpty() ? "0" : String.valueOf(total / list.size()));
    }
}