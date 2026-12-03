
package ui;

import javax.swing.*;
import java.awt.*;
public class MainMenuPanel extends JPanel{
    public MainMenuPanel(MainFrame frame) {
        setLayout(new GridBagLayout());
        setBackground(new Color(12, 16, 33));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(15, 0, 15, 0);

        JLabel title = new JLabel("MAGNEMATH");
        title.setFont(new Font("SansSerif", Font.BOLD, 54));
        title.setForeground(new Color(0, 229, 255));
        gbc.gridy = 0;
        add(title, gbc);

        JLabel subtitle = new JLabel("Galactic Arithmetic Arcade Puzzle");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 18));
        subtitle.setForeground(Color.LIGHT_GRAY);
        gbc.gridy = 1;
        add(subtitle, gbc);

        JButton playBtn = createStyledButton("GÖREVE BAŞLA (GEZEGEN SEÇ)", new Color(46, 204, 113));
        playBtn.addActionListener(e -> frame.showScreen("PLANETS"));
        gbc.gridy = 2;
        add(playBtn, gbc);

        JButton scoresBtn = createStyledButton("LİDERLİK TABLOSU", new Color(52, 152, 219));
        scoresBtn.addActionListener(e -> frame.showLeaderboard());
        gbc.gridy = 3;
        add(scoresBtn, gbc);

        JButton exitBtn = createStyledButton("ÇIKIŞ", new Color(231, 76, 60));
        exitBtn.addActionListener(e -> System.exit(0));
        gbc.gridy = 4;
        add(exitBtn, gbc);
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(320, 50));
        btn.setFont(new Font("SansSerif", Font.BOLD, 16));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }
}
