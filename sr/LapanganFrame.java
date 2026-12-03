
package id.kickoff.view;

import id.kickoff.dao.LapanganDAO;
import id.kickoff.model.Lapangan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;

public class LapanganFrame extends JFrame {

    private final LapanganDAO dao = new LapanganDAO();

    private JTextField txtNama, txtJenis, txtHarga;
    private JComboBox<String> cmbStatus;
    private JTable tabel;
    private DefaultTableModel model;

    private int idDipilih = 0;

    public LapanganFrame() {
        setTitle("Kelola Lapangan - KICKOFF");
        setSize(850, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel utama = new JPanel(new BorderLayout(10, 10));
        utama.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel judul = new JLabel("Kelola Data Lapangan");
        judul.setFont(new Font("Arial", Font.BOLD, 23));
        utama.add(judul, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));

        txtNama = new JTextField();
        txtJenis = new JTextField();
        txtHarga = new JTextField();
        cmbStatus = new JComboBox<>(
            new String[]{"Aktif", "Tidak Aktif"}
        );

        form.add(new JLabel("Nama Lapangan"));
        form.add(txtNama);

        form.add(new JLabel("Jenis Lapangan"));
        form.add(txtJenis);

        form.add(new JLabel("Harga per Jam"));
        form.add(txtHarga);

        form.add(new JLabel("Status"));
        form.add(cmbStatus);

        JButton btnTambah = UI.button("Tambah");
        JButton btnUbah = UI.button("Ubah");
        JButton btnHapus = UI.button("Hapus");
        JButton btnRefresh = UI.button("Refresh");

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnRefresh);

        JPanel bagianAtas = new JPanel(new BorderLayout(10, 10));
        bagianAtas.add(form, BorderLayout.CENTER);
        bagianAtas.add(tombol, BorderLayout.SOUTH);

        model = new DefaultTableModel(
            new String[]{
                "ID", "Nama", "Jenis", "Harga/Jam", "Status"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabel = new JTable(model);
        tabel.setRowHeight(28);
        tabel.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scroll = new JScrollPane(tabel);

        JPanel tengah = new JPanel(new BorderLayout(10, 10));
        tengah.add(bagianAtas, BorderLayout.NORTH);
        tengah.add(scroll, BorderLayout.CENTER);

        utama.add(tengah, BorderLayout.CENTER);
        setContentPane(utama);

        btnTambah.addActionListener(e -> tambah());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnRefresh.addActionListener(e -> load());

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                pilihData();
            }
        });

        load();
    }

    private void load() {
        model.setRowCount(0);

        try {
            for (Lapangan l : dao.semua(false)) {
                model.addRow(new Object[]{
                    l.getId(),
                    l.getNama(),
                    l.getJenis(),
                    l.getHarga(),
                    l.getStatus() == 1 ? "Aktif" : "Tidak Aktif"
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this, "Gagal memuat data: " + e.getMessage()
            );
        }
    }

    private void pilihData() {
        int baris = tabel.getSelectedRow();

        if (baris == -1) {
            return;
        }

        idDipilih = Integer.parseInt(
            tabel.getValueAt(baris, 0).toString()
        );

        txtNama.setText(tabel.getValueAt(baris, 1).toString());
        txtJenis.setText(tabel.getValueAt(baris, 2).toString());
        txtHarga.setText(tabel.getValueAt(baris, 3).toString());

        cmbStatus.setSelectedItem(
            tabel.getValueAt(baris, 4).toString()
        );
    }

    private void tambah() {
        try {
            if (!validasi()) {
                return;
            }

            BigDecimal harga = new BigDecimal(
                txtHarga.getText().trim()
            );

            int status = cmbStatus.getSelectedItem()
                .equals("Aktif") ? 1 : 0;

            dao.simpan(
                null,
                txtNama.getText().trim(),
                txtJenis.getText().trim(),
                harga,
                status
            );

            JOptionPane.showMessageDialog(
                this, "Data lapangan berhasil ditambahkan!"
            );

            kosongkan();
            load();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this, "Gagal menambahkan data: " + e.getMessage()
            );
        }
    }

    private void ubah() {
        if (idDipilih == 0) {
            JOptionPane.showMessageDialog(
                this, "Pilih data lapangan terlebih dahulu!"
            );
            return;
        }

        try {
            if (!validasi()) {
                return;
            }

            BigDecimal harga = new BigDecimal(
                txtHarga.getText().trim()
            );

            int status = cmbStatus.getSelectedItem()
                .equals("Aktif") ? 1 : 0;

            dao.simpan(
                idDipilih,
                txtNama.getText().trim(),
                txtJenis.getText().trim(),
                harga,
                status
            );

            JOptionPane.showMessageDialog(
                this, "Data lapangan berhasil diubah!"
            );

            kosongkan();
            load();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this, "Gagal mengubah data: " + e.getMessage()
            );
        }
    }

    private void hapus() {
        if (idDipilih == 0) {
            JOptionPane.showMessageDialog(
                this, "Pilih data lapangan terlebih dahulu!"
            );
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin menghapus lapangan ini?",
            "Konfirmasi",
            JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                dao.hapus(idDipilih);

                JOptionPane.showMessageDialog(
                    this, "Data lapangan berhasil dihapus!"
                );

                kosongkan();
                load();

            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                    this, "Gagal menghapus data: " + e.getMessage()
                );
            }
        }
    }

    private boolean validasi() {
        if (txtNama.getText().trim().isEmpty()
                || txtJenis.getText().trim().isEmpty()
                || txtHarga.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                this, "Semua data harus diisi!"
            );
            return false;
        }

        try {
            BigDecimal harga = new BigDecimal(
                txtHarga.getText().trim()
            );

            if (harga.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(
                    this, "Harga harus lebih dari 0!"
                );
                return false;
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                this, "Harga harus berupa angka!"
            );
            return false;
        }

        return true;
    }

    private void kosongkan() {
        idDipilih = 0;
        txtNama.setText("");
        txtJenis.setText("");
        txtHarga.setText("");
        cmbStatus.setSelectedIndex(0);
        tabel.clearSelection();
    }
}
