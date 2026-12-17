package ui;

import util.SpaceArtRenderer;

import javax.swing.*;
import java.awt.*;

public class MainMenuPanel extends JPanel {
    public MainMenuPanel(MainFrame frame) {
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(14, 0, 14, 0);

        JLabel iconLbl = new JLabel(new ImageIcon(SpaceArtRenderer.createAppIcon()));
        gbc.gridy = 0;
        add(iconLbl, gbc);

        JLabel title = new JLabel("MAGNEMATH");
        title.setFont(new Font("SansSerif", Font.BOLD, 56));
        title.setForeground(new Color(0, 229, 255));
        gbc.gridy = 1;
        add(title, gbc);

        JLabel subtitle = new JLabel("Galactic Arithmetic Space Puzzle");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 20));
        subtitle.setForeground(new Color(200, 215, 240));
        gbc.gridy = 2;
        add(subtitle, gbc);

        JButton playBtn = createStyledButton("START MISSION (SELECT PLANET)", new Color(46, 204, 113));
        playBtn.addActionListener(e -> frame.showScreen("PLANETS"));
        gbc.gridy = 3;
        add(playBtn, gbc);

        JButton scoresBtn = createStyledButton("LEADERBOARD", new Color(52, 152, 219));
        scoresBtn.addActionListener(e -> frame.showLeaderboard());
        gbc.gridy = 4;
        add(scoresBtn, gbc);

        JButton exitBtn = createStyledButton("EXIT", new Color(231, 76, 60));
        exitBtn.addActionListener(e -> System.exit(0));
        gbc.gridy = 5;
        add(exitBtn, gbc);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        SpaceArtRenderer.drawSpaceBackground(g2d, getWidth(), getHeight(), 10);
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(350, 52));
        btn.setFont(new Font("SansSerif", Font.BOLD, 16));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }
}