
package id.kickoff.view;

import id.kickoff.dao.AuthDAO;
import id.kickoff.model.UserSession;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    JTextField email = new JTextField(22);
    JPasswordField pass = new JPasswordField(22);

    public LoginFrame() {
        UI.style(this, "KICKOFF - Login", 440, 390);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(UI.DARK);

        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(
            BorderFactory.createEmptyBorder(28, 32, 28, 32)
        );
        card.setLayout(
            new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        JLabel logo = new JLabel("KICKOFF");
        logo.setFont(new Font("Arial", Font.BOLD, 28));
        logo.setForeground(UI.GREEN);
        logo.setAlignmentX(0.5f);

        JLabel sub = new JLabel("FUTSAL BOOKING SYSTEM");
        sub.setForeground(UI.DARK);
        sub.setAlignmentX(0.5f);

        card.add(logo);
        card.add(sub);
        card.add(Box.createVerticalStrut(22));

        JLabel labelEmail = new JLabel("Email");
        card.add(labelEmail);
        card.add(email);

        card.add(Box.createVerticalStrut(10));

        JLabel labelPassword = new JLabel("Password");
        card.add(labelPassword);
        card.add(pass);

        card.add(Box.createVerticalStrut(16));

        JButton masuk = UI.button("LOGIN");
        masuk.setAlignmentX(0.5f);
        masuk.setMaximumSize(new Dimension(250, 38));
        masuk.addActionListener(e -> login());
        card.add(masuk);

        card.add(Box.createVerticalStrut(10));

        JButton daftar = UI.button("DAFTAR SEBAGAI PELANGGAN");
        daftar.setAlignmentX(0.5f);
        daftar.setMaximumSize(new Dimension(250, 38));
        daftar.addActionListener(e -> {
            new RegisterDialog(this).setVisible(true);
        });
        card.add(daftar);

        root.add(card);
        setContentPane(root);
    }

    private void login() {
        try {
            UserSession u = new AuthDAO().login(
                email.getText().trim(),
                new String(pass.getPassword())
            );

            if (u == null) {
                JOptionPane.showMessageDialog(
                    this, "Email atau password salah."
                );
                return;
            }

            dispose();

            if (u.isAdmin()) {
                new DashboardAdmin(u).setVisible(true);
            } else {
                new DashboardPelanggan(u).setVisible(true);
            }

        } catch (Exception e) {
            UI.error(this, e);
        }
    }
}
