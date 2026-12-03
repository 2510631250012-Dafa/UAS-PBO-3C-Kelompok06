
package id.kickoff.view;

import id.kickoff.model.UserSession;
import javax.swing.*;
import java.awt.*;
import java.net.URI;

public class DashboardPelanggan extends JFrame {

    private final String nomorWA = "6287883975899";

    public DashboardPelanggan(UserSession u) {
        UI.style(this, "KICKOFF - Dashboard Pelanggan", 900, 620);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel p = new JPanel(new BorderLayout(15, 15));
        p.setBackground(UI.BG);
        p.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel h = new JLabel("<html><h1 style='color:#144130'>Halo, "
                + u.getNama()
                + "!</h1><p>Booking lapangan futsal dengan mudah.</p></html>");
        p.add(h, BorderLayout.NORTH);

        JButton go = UI.button("BOOKING & RIWAYAT SAYA");
        go.addActionListener(e ->
                new FormBookingFrame(u, false).setVisible(true));
        p.add(go, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(12, 0));
        bottom.setOpaque(false);

        bottom.add(contactPanel(), BorderLayout.CENTER);

        JButton logout = UI.button("Logout");
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        bottom.add(logout, BorderLayout.EAST);

        p.add(bottom, BorderLayout.SOUTH);

        setContentPane(p);
    }

    private JPanel contactPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 230, 223)),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));

        JPanel info = new JPanel(new GridLayout(2, 1, 3, 3));
        info.setOpaque(false);

        JLabel title = new JLabel("Butuh Bantuan? Hubungi Kami");
        title.setFont(new Font("Arial", Font.BOLD, 14));
        title.setForeground(UI.DARK);

        JLabel nomor = new JLabel("WhatsApp: 087883975899");
        nomor.setFont(new Font("Arial", Font.PLAIN, 12));

        info.add(title);
        info.add(nomor);

        JButton wa = UI.button("WHATSAPP");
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
