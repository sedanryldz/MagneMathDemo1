package ui;

import model.PlanetConfig;
import util.SpaceArtRenderer;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class PlanetSelectPanel extends JPanel {
    public PlanetSelectPanel(MainFrame frame, List<PlanetConfig> planets) {
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        JLabel header = new JLabel("GALACTIC MISSION MAP", SwingConstants.CENTER);
        header.setFont(new Font("SansSerif", Font.BOLD, 34));
        header.setForeground(Color.CYAN);
        add(header, BorderLayout.NORTH);

        JPanel gridPanel = new JPanel(new GridLayout(2, 2, 25, 25));
        gridPanel.setOpaque(false);

        for (PlanetConfig p : planets) {
            JPanel card = new JPanel(new BorderLayout(10, 10));
            card.setBackground(new Color(20, 30, 58, 225));
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Color.CYAN, 2),
                    BorderFactory.createEmptyBorder(16, 18, 16, 18)
            ));

            JPanel topBox = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
            topBox.setOpaque(false);
            JPanel planetGraphic = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    SpaceArtRenderer.drawPlanetIcon(g2d, p.getName(), 24, 24, 18);
                }
            };
            planetGraphic.setPreferredSize(new Dimension(48, 48));
            planetGraphic.setOpaque(false);

            JLabel nameLbl = new JLabel(p.getName().toUpperCase());
            nameLbl.setFont(new Font("SansSerif", Font.BOLD, 26));
            nameLbl.setForeground(Color.ORANGE);

            topBox.add(planetGraphic);
            topBox.add(nameLbl);

            JLabel infoLbl = new JLabel("<html><center>" +
                    "Columns: " + p.getColumns() + "<br>" +
                    "Time Limit: " + p.getTimeLimitSeconds() + " Seconds<br>" +
                    "Operators: [ " + p.getAllowedOperators() + " ]<br>" +
                    "Number Range: " + p.getMinNumber() + " .. " + p.getMaxNumber() +
                    "</center></html>", SwingConstants.CENTER);
            infoLbl.setForeground(Color.WHITE);
            infoLbl.setFont(new Font("SansSerif", Font.PLAIN, 15));

            JButton launchBtn = new JButton("LAND ON THIS PLANET");
            launchBtn.setBackground(new Color(46, 204, 113));
            launchBtn.setForeground(Color.WHITE);
            launchBtn.setFont(new Font("SansSerif", Font.BOLD, 15));
            launchBtn.addActionListener(e -> frame.launchMission(p));

            card.add(topBox, BorderLayout.NORTH);
            card.add(infoLbl, BorderLayout.CENTER);
            card.add(launchBtn, BorderLayout.SOUTH);
            gridPanel.add(card);
        }

        add(gridPanel, BorderLayout.CENTER);

        JButton backBtn = new JButton("<- BACK TO MAIN MENU");
        backBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        backBtn.addActionListener(e -> frame.showScreen("MENU"));
        add(backBtn, BorderLayout.SOUTH);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        SpaceArtRenderer.drawSpaceBackground(g2d, getWidth(), getHeight(), 25);
    }
}