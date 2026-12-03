
package id.kickoff.view;

import javax.swing.*;
import java.awt.*;

public final class UI {

    public static final Color DARK = new Color(20, 65, 48);
    public static final Color GREEN = new Color(30, 130, 75);
    public static final Color BG = new Color(244, 248, 245);

    private UI() {
    }

    public static void style(JFrame f, String title, int w, int h) {
        f.setTitle(title);
        f.setSize(w, h);
        f.setMinimumSize(new Dimension(850, 580));
        f.setLocationRelativeTo(null);
        f.getContentPane().setBackground(BG);
    }

    public static JButton button(String s) {
        JButton b = new JButton(s);

        b.setBackground(GREEN);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Arial", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return b;
    }

    public static void error(Component c, Exception e) {
        JOptionPane.showMessageDialog(
            c,
            e.getMessage(),
            "KICKOFF",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
