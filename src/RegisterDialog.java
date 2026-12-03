
package id.kickoff.view;

import id.kickoff.dao.AuthDAO;
import javax.swing.*;
import java.awt.*;

public class RegisterDialog extends JDialog {

    JTextField nama = new JTextField(20);
    JTextField email = new JTextField(20);
    JTextField hp = new JTextField(20);
    JTextField alamat = new JTextField(20);
    JPasswordField pass = new JPasswordField(20);

    public RegisterDialog(JFrame parent) {
        super(parent, "Registrasi Pelanggan", true);

        setSize(390, 370);
        setLocationRelativeTo(parent);

        JPanel p = new JPanel(new GridLayout(0, 2, 8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        p.add(new JLabel("Nama"));
        p.add(nama);

        p.add(new JLabel("Email"));
        p.add(email);

        p.add(new JLabel("Password"));
        p.add(pass);

        p.add(new JLabel("No. HP"));
        p.add(hp);

        p.add(new JLabel("Alamat"));
        p.add(alamat);

        JButton batal = UI.button("BATAL");
        batal.addActionListener(e -> dispose());

        JButton save = UI.button("DAFTAR");
        save.addActionListener(e -> simpan());

        p.add(batal);
        p.add(save);

        setContentPane(p);
    }

    private void simpan() {
        try {
            if (nama.getText().isBlank()
                    || email.getText().isBlank()
                    || pass.getPassword().length == 0
                    || hp.getText().isBlank()
                    || alamat.getText().isBlank()) {

                throw new IllegalArgumentException(
                        "Semua kolom wajib diisi."
                );
            }

            new AuthDAO().daftar(
                    nama.getText().trim(),
                    email.getText().trim(),
                    new String(pass.getPassword()),
                    hp.getText().trim(),
                    alamat.getText().trim()
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Registrasi berhasil. Silakan login."
            );

            dispose();

        } catch (Exception e) {
            UI.error(this, e);
        }
    }
}