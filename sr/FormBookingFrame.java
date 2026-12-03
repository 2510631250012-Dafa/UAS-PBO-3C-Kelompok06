
package id.kickoff.view;

import id.kickoff.dao.*;
import id.kickoff.model.*;
import id.kickoff.service.PdfReceiptService;
import id.kickoff.util.FormatRupiah;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.math.BigDecimal;
import java.time.*;

public class FormBookingFrame extends JFrame {

    private final UserSession user;
    private final boolean admin;

    private final BookingDAO bookings = new BookingDAO();
    private final LapanganDAO lapangans = new LapanganDAO();
    private final PembayaranDAO payments = new PembayaranDAO();

    private final JComboBox<Lapangan> lapangan = new JComboBox<>();
    private final JTextField tanggal = new JTextField("2026-11-20", 9);
    private final JTextField mulai = new JTextField("15:00", 5);
    private final JTextField selesai = new JTextField("17:00", 5);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Pelanggan", "No HP", "Lapangan",
                "Tanggal", "Jam", "Total", "Dibayar", "Status"}, 0) {
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };

    private final JTable table = new JTable(model);

    public FormBookingFrame(UserSession u, boolean admin) {
        this.user = u;
        this.admin = admin;

        UI.style(this, "KICKOFF - Booking", 1120, 680);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(UI.BG);
        root.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel(
                admin ? "Manajemen Booking" : "Booking Lapangan & Riwayat Saya"
        );
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(UI.DARK);
        root.add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setOpaque(false);

        if (!admin) {
            JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
            form.setBackground(Color.WHITE);

            form.add(new JLabel("Lapangan"));
            form.add(lapangan);
            form.add(new JLabel("Tanggal yyyy-MM-dd"));
            form.add(tanggal);
            form.add(new JLabel("Mulai"));
            form.add(mulai);
            form.add(new JLabel("Selesai"));
            form.add(selesai);

            JButton save = UI.button("BUAT BOOKING");
            save.addActionListener(e -> buat());
            form.add(save);

            center.add(form, BorderLayout.NORTH);
        }

        table.setRowHeight(27);
        table.setAutoCreateRowSorter(true);
        formatKolomRupiah();

        center.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setBackground(UI.BG);

        if (admin) {
            JButton ok = UI.button("Konfirmasi");
            ok.addActionListener(e -> status("Terkonfirmasi"));

            JButton cancel = UI.button("Batalkan");
            cancel.addActionListener(e -> status("Dibatalkan"));

            JButton dp = UI.button("Catat DP / Pelunasan");
            dp.addActionListener(e -> bayar());

            JButton del = UI.button("Hapus");
            del.addActionListener(e -> hapus());

            actions.add(ok);
            actions.add(cancel);
            actions.add(dp);
            actions.add(del);
        } else {
            JButton pay = UI.button("Bayar DP / Pelunasan");
            pay.addActionListener(e -> bayar());
            actions.add(pay);

            JButton cancelBooking = UI.button("Batalkan Booking");
            cancelBooking.addActionListener(e -> batalkanPelanggan());
            actions.add(cancelBooking);
        }

        JButton pdf = UI.button("Cetak Struk PDF");
        pdf.addActionListener(e -> pdf());
        actions.add(pdf);

        JButton refresh = UI.button("Refresh");
        refresh.addActionListener(e -> load());
        actions.add(refresh);

        center.add(actions, BorderLayout.SOUTH);
        root.add(center, BorderLayout.CENTER);
        setContentPane(root);

        loadLapangan();
        load();
    }

    private void formatKolomRupiah() {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                if (value == null) {
                    setText("Rp0");
                } else {
                    setText(FormatRupiah.format(
                            new BigDecimal(value.toString())
                    ));
                }
            }
        };

        renderer.setHorizontalAlignment(SwingConstants.RIGHT);

        table.getColumnModel().getColumn(6).setCellRenderer(renderer);
        table.getColumnModel().getColumn(7).setCellRenderer(renderer);
    }

    private String formatRupiah(BigDecimal angka) {
        return FormatRupiah.format(angka);
    }

    private void loadLapangan() {
        try {
            for (Lapangan x : lapangans.semua(true)) {
                lapangan.addItem(x);
            }
        } catch (Exception e) {
            UI.error(this, e);
        }
    }

    private int selectedRow() {
        int r = table.getSelectedRow();

        if (r < 0) {
            throw new IllegalArgumentException("Pilih booking pada tabel.");
        }

        return table.convertRowIndexToModel(r);
    }

    private Integer selected() {
        return (Integer) model.getValueAt(selectedRow(), 0);
    }

    private void buat() {
        try {
            Lapangan l = (Lapangan) lapangan.getSelectedItem();

            if (l == null) {
                throw new IllegalArgumentException("Belum ada lapangan aktif.");
            }

            int id = bookings.buatBooking(
                    user.getId(),
                    l.getId(),
                    LocalDate.parse(tanggal.getText().trim()),
                    LocalTime.parse(mulai.getText().trim()),
                    LocalTime.parse(selesai.getText().trim())
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Booking dibuat dengan ID " + id
                    + ". Silakan lakukan pembayaran DP minimal 50%."
            );

            load();

        } catch (Exception e) {
            UI.error(this, e);
        }
    }

    private void load() {
        try {
            model.setRowCount(0);

            for (Object[] r : bookings.daftar(admin ? null : user.getId())) {
                model.addRow(r);
            }

        } catch (Exception e) {
            UI.error(this, e);
        }
    }

    private void status(String s) {
        try {
            int row = selectedRow();
            String statusSekarang = String.valueOf(model.getValueAt(row, 8));

            if ("Dibatalkan".equalsIgnoreCase(statusSekarang)) {
                throw new IllegalArgumentException("Booking sudah dibatalkan.");
            }

            bookings.status(selected(), s);
            JOptionPane.showMessageDialog(this, "Status booking berhasil diubah.");
            load();

        } catch (Exception e) {
            UI.error(this, e);
        }
    }

    private void bayar() {
        try {
            int row = selectedRow();
            int id = (Integer) model.getValueAt(row, 0);

            String statusBooking = String.valueOf(model.getValueAt(row, 8));

            if ("Dibatalkan".equalsIgnoreCase(statusBooking)) {
                throw new IllegalArgumentException(
                        "Booking yang sudah dibatalkan tidak dapat dibayar."
                );
            }

            BigDecimal total = new BigDecimal(
                    model.getValueAt(row, 6).toString()
            );

            BigDecimal dibayar = new BigDecimal(
                    model.getValueAt(row, 7).toString()
            );

            BigDecimal minimumDP = total.multiply(new BigDecimal("0.50"));
            BigDecimal sisa = payments.sisa(id);

            if (sisa.signum() <= 0) {
                throw new IllegalArgumentException("Booking sudah lunas.");
            }

            String nominal = JOptionPane.showInputDialog(
                    this,
                    "Total booking: " + formatRupiah(total)
                    + "\nDP wajib minimal 50%: " + formatRupiah(minimumDP)
                    + "\nSudah dibayar: " + formatRupiah(dibayar)
                    + "\nSisa tagihan: " + formatRupiah(sisa)
                    + "\n\nMasukkan nominal pembayaran:"
            );

            if (nominal == null) {
                return;
            }

            nominal = nominal.trim().replaceAll("[^0-9]", "");

            if (nominal.isEmpty()) {
                throw new IllegalArgumentException(
                        "Nominal pembayaran tidak boleh kosong."
                );
            }

            BigDecimal jumlah = new BigDecimal(nominal);

            if (jumlah.signum() <= 0) {
                throw new IllegalArgumentException(
                        "Nominal pembayaran harus lebih dari 0."
                );
            }

            if (jumlah.compareTo(sisa) > 0) {
                throw new IllegalArgumentException(
                        "Nominal melebihi sisa tagihan."
                );
            }

            if (dibayar.compareTo(minimumDP) < 0
                    && dibayar.add(jumlah).compareTo(minimumDP) < 0) {

                throw new IllegalArgumentException(
                        "DP wajib minimal 50% dari total booking."
                        + "\nMinimal DP: " + formatRupiah(minimumDP)
                        + "\nKekurangan DP: "
                        + formatRupiah(minimumDP.subtract(dibayar))
                );
            }

            String[] methods = {"Transfer", "Tunai", "QRIS"};

            String metode = (String) JOptionPane.showInputDialog(
                    this,
                    "Metode pembayaran",
                    "Pembayaran",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    methods,
                    methods[0]
            );

            if (metode == null) {
                return;
            }

            payments.catat(id, metode, jumlah);

            JOptionPane.showMessageDialog(
                    this, "Pembayaran berhasil dicatat."
            );

            load();

        } catch (NumberFormatException e) {
            UI.error(this, new IllegalArgumentException(
                    "Masukkan nominal berupa angka yang benar."
            ));
        } catch (Exception e) {
            UI.error(this, e);
        }
    }

    private void batalkanPelanggan() {
        try {
            int row = selectedRow();
            int id = (Integer) model.getValueAt(row, 0);

            String statusSekarang = String.valueOf(model.getValueAt(row, 8));

            if ("Dibatalkan".equalsIgnoreCase(statusSekarang)) {
                throw new IllegalArgumentException("Booking sudah dibatalkan.");
            }

            int konfirmasi = JOptionPane.showConfirmDialog(
                    this,
                    "Apakah kamu yakin ingin membatalkan booking ini?\n"
                    + "ID Booking: " + id
                    + "\n\nStatus booking akan berubah menjadi Dibatalkan."
                    + "\nPembatalan tidak otomatis mengembalikan dana.",
                    "Konfirmasi Pembatalan",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (konfirmasi == JOptionPane.YES_OPTION) {
                bookings.status(id, "Dibatalkan");

                JOptionPane.showMessageDialog(
                        this, "Booking berhasil dibatalkan."
                );

                load();
            }

        } catch (Exception e) {
            UI.error(this, e);
        }
    }

    private void hapus() {
        try {
            int id = selected();

            if (JOptionPane.showConfirmDialog(
                    this,
                    "Hapus booking dan seluruh catatan pembayarannya?",
                    "Konfirmasi",
                    JOptionPane.YES_NO_OPTION
            ) == JOptionPane.YES_OPTION) {

                bookings.hapus(id);
                load();
            }

        } catch (Exception e) {
            UI.error(this, e);
        }
    }

    private void pdf() {
        try {
            int id = selected();

            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(
                    new java.io.File("Struk_KICKOFF_" + id + ".pdf")
            );

            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                new PdfReceiptService().cetak(
                        id,
                        fc.getSelectedFile().getAbsolutePath()
                );

                JOptionPane.showMessageDialog(
                        this, "PDF berhasil disimpan."
                );
            }

        } catch (Exception e) {
            UI.error(this, e);
        }
    }
}
