import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class Main extends JFrame {

    JTextField tfNama, tfTelepon, tfEmail, tfCari;
    JTable table;
    DefaultTableModel model;
    ContactManager manager;

    Color primary = new Color(33, 150, 243);
    Color danger = new Color(244, 67, 54);
    Color success = new Color(76, 175, 80);
    Color bg = new Color(245, 247, 250);

    Font titleFont = new Font("Segoe UI", Font.BOLD, 22);
    Font labelFont = new Font("Segoe UI", Font.PLAIN, 13);
    Font buttonFont = new Font("Segoe UI", Font.BOLD, 12);

    public Main() {
        manager = new ContactManager();

        setTitle("Aplikasi Manajemen Kontak Pribadi");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(bg);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        add(mainPanel);

        // ===== HEADER =====
        JLabel title = new JLabel("📇 Manajemen Kontak Pribadi", JLabel.CENTER);
        title.setFont(titleFont);
        title.setForeground(primary);
        mainPanel.add(title, BorderLayout.NORTH);

        // ===== FORM PANEL =====
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 12, 12));
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Kontak"));
        formPanel.setBackground(Color.WHITE);

        tfNama = new JTextField();
        tfTelepon = new JTextField();
        tfEmail = new JTextField();

        formPanel.add(label("Nama"));
        formPanel.add(tfNama);
        formPanel.add(label("Nomor Telepon"));
        formPanel.add(tfTelepon);
        formPanel.add(label("Email"));
        formPanel.add(tfEmail);

        JButton btnTambah = tombol("Tambah", success);
        JButton btnUpdate = tombol("Update", primary);

        formPanel.add(btnTambah);
        formPanel.add(btnUpdate);

        // ===== TABLE =====
        model = new DefaultTableModel(new String[]{"Nama", "Telepon", "Email"}, 0);
        table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(buttonFont);
        table.getTableHeader().setBackground(primary);
        table.getTableHeader().setForeground(Color.WHITE);

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Daftar Kontak"));

        // ===== CENTER =====
        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));
        centerPanel.setBackground(bg);
        centerPanel.add(formPanel, BorderLayout.NORTH);
        centerPanel.add(tableScroll, BorderLayout.CENTER);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // ===== BOTTOM =====
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        bottomPanel.setBorder(BorderFactory.createTitledBorder("Aksi"));
        bottomPanel.setBackground(Color.WHITE);

        tfCari = new JTextField(15);
        JButton btnCari = tombol("Cari", primary);
        JButton btnSemua = tombol("Semua Data", primary);
        JButton btnHapus = tombol("Hapus", danger);
        JButton btnExport = tombol("Export CSV", success);
        JButton btnImport = tombol("Import CSV", success);

        bottomPanel.add(new JLabel("Cari Nama:"));
        bottomPanel.add(tfCari);
        bottomPanel.add(btnCari);
        bottomPanel.add(btnSemua);
        bottomPanel.add(btnHapus);
        bottomPanel.add(btnExport);
        bottomPanel.add(btnImport);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        // ===== EVENT =====
        btnTambah.addActionListener(e -> tambah());
        btnUpdate.addActionListener(e -> update());
        btnHapus.addActionListener(e -> hapus());
        btnCari.addActionListener(e -> cari());
        btnSemua.addActionListener(e -> tampilkanSemua());
        btnExport.addActionListener(e -> exportCSV());
        btnImport.addActionListener(e -> importCSV());

        setVisible(true);
    }

    JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(labelFont);
        return l;
    }

    JButton tombol(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(buttonFont);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        return b;
    }

    boolean validInput() {
        if (!tfEmail.getText().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            JOptionPane.showMessageDialog(this, "Email tidak valid");
            return false;
        }
        if (!tfTelepon.getText().matches("\\d+")) {
            JOptionPane.showMessageDialog(this, "Nomor telepon harus angka");
            return false;
        }
        return true;
    }

    void tambah() {
        if (!validInput()) return;
        Contact c = new Contact(tfNama.getText(), tfTelepon.getText(), tfEmail.getText());
        manager.add(c);
        tampilkanSemua();
        clear();
    }

    void update() {
        int row = table.getSelectedRow();
        if (row >= 0 && validInput()) {
            manager.update(row, new Contact(tfNama.getText(), tfTelepon.getText(), tfEmail.getText()));
            tampilkanSemua();
        }
    }

    void hapus() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            manager.delete(row);
            tampilkanSemua();
        }
    }

    void cari() {
        model.setRowCount(0);
        for (Contact c : manager.search(tfCari.getText())) {
            model.addRow(new Object[]{c.getNama(), c.getTelepon(), c.getEmail()});
        }
    }

    void tampilkanSemua() {
        model.setRowCount(0);
        for (Contact c : manager.getAll()) {
            model.addRow(new Object[]{c.getNama(), c.getTelepon(), c.getEmail()});
        }
        tfCari.setText("");
    }

    void exportCSV() {
        try {
            manager.exportCSV("kontak.csv");
            JOptionPane.showMessageDialog(this, "Export berhasil");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Export gagal");
        }
    }

    void importCSV() {
        try {
            manager.importCSV("kontak.csv");
            tampilkanSemua();
            JOptionPane.showMessageDialog(this, "Import berhasil");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Import gagal");
        }
    }

    void clear() {
        tfNama.setText("");
        tfTelepon.setText("");
        tfEmail.setText("");
    }

    public static void main(String[] args) {
        new Main();
    }
}
