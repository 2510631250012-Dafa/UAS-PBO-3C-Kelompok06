
package id.kickoff.view;

import id.kickoff.model.UserSession;
import javax.swing.*;
import java.awt.*;
import java.net.URI;

public class DashboardAdmin extends JFrame {

    private final String nomorWA = "6287883975899";

    public DashboardAdmin(UserSession u) {
        UI.style(this, "KICKOFF - Dashboard Admin", 950, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(18, 18));
        root.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        root.setBackground(UI.BG);

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);

        JLabel title = new JLabel("Dashboard Admin");
        title.setFont(new Font("Arial", Font.BOLD, 27));
        title.setForeground(UI.DARK);

        head.add(title, BorderLayout.NORTH);
        head.add(new JLabel("Selamat datang, " + u.getNama()), BorderLayout.SOUTH);
        root.add(head, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(2, 2, 18, 18));
        cards.setOpaque(false);

        cards.add(tile("Kelola Booking",
                "Lihat, konfirmasi, batalkan, catat pembayaran DP/pelunasan",
                () -> new FormBookingFrame(u, true).setVisible(true)));

        cards.add(tile("Kelola Lapangan",
                "Tambah, ubah harga, aktif/nonaktifkan lapangan",
                () -> new LapanganFrame().setVisible(true)));

        cards.add(tile("Data Pembayaran",
                "Pembayaran dicatat dari halaman booking",
                () -> new FormBookingFrame(u, true).setVisible(true)));

        cards.add(tile("Keluar",
                "Logout dari aplikasi",
                () -> {
                    dispose();
                    new LoginFrame().setVisible(true);
                }));

        root.add(cards, BorderLayout.CENTER);
        root.add(contactPanel(), BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel tile(String name, String desc, Runnable run) {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(Color.WHITE);

        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 230, 223)),
                BorderFactory.createEmptyBorder(22, 22, 22, 22)
        ));

        JLabel t = new JLabel(name);
        t.setFont(new Font("Arial", Font.BOLD, 18));
        t.setForeground(UI.DARK);

        JLabel keterangan = new JLabel("<html>" + desc + "</html>");

        p.add(t, BorderLayout.NORTH);
        p.add(keterangan, BorderLayout.CENTER);

        JButton b = UI.button("BUKA");
        b.addActionListener(e -> run.run());

        p.add(b, BorderLayout.SOUTH);

        return p;
    }

    private JPanel contactPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 230, 223)),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)
        ));

        JPanel info = new JPanel(new GridLayout(2, 1, 3, 3));
        info.setOpaque(false);

        JLabel title = new JLabel("Butuh Bantuan? Hubungi Contact Person");
        title.setFont(new Font("Arial", Font.BOLD, 15));
        title.setForeground(UI.DARK);

        JLabel nomor = new JLabel("WhatsApp: 087883975899");
        nomor.setFont(new Font("Arial", Font.PLAIN, 13));

        info.add(title);
        info.add(nomor);

        JButton wa = UI.button("HUBUNGI WHATSAPP");
        wa.addActionListener(e -> bukaWhatsApp());

        panel.add(info, BorderLayout.CENTER);
        panel.add(wa, BorderLayout.EAST);

        return panel;
    }

    private void bukaWhatsApp() {
        try {
            Desktop.getDesktop().browse(
                    new URI("https://wa.me/" + nomorWA)
            );
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Tidak dapat membuka WhatsApp. Silakan hubungi 087883975899."
            );
        }
    }
}
