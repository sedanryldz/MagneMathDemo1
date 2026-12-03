
package ui;

import model.PlanetConfig;
import javax.swing.*;
import java.awt.*;
import java.util.List;


public class PlanetSelectPanel extends JPanel{
    public PlanetSelectPanel(MainFrame frame, List<PlanetConfig> planets) {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(12, 16, 33));
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel header = new JLabel("GALAKTİK GÖREV HARİTASI", SwingConstants.CENTER);
        header.setFont(new Font("SansSerif", Font.BOLD, 32));
        header.setForeground(Color.CYAN);
        add(header, BorderLayout.NORTH);

        JPanel gridPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        gridPanel.setOpaque(false);

        for (PlanetConfig p : planets) {
            JPanel card = new JPanel(new BorderLayout(10, 10));
            card.setBackground(new Color(24, 34, 62));
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Color.CYAN, 2),
                    BorderFactory.createEmptyBorder(15, 15, 15, 15)
            ));

            JLabel nameLbl = new JLabel(p.getName().toUpperCase(), SwingConstants.CENTER);
            nameLbl.setFont(new Font("SansSerif", Font.BOLD, 24));
            nameLbl.setForeground(Color.ORANGE);

            JLabel infoLbl = new JLabel("<html><center>" +
                    "Blok Sayısı: " + p.getTotalBlocks() + " | Sütun: " + p.getColumns() + "<br>" +
                    "Hamle Limiti: " + p.getMoveLimit() + "<br>" +
                    "Operatörler: [ " + p.getAllowedOperators() + " ]<br>" +
                    "Sayı Aralığı: " + p.getMinNumber() + " .. " + p.getMaxNumber() +
                    "</center></html>", SwingConstants.CENTER);
            infoLbl.setForeground(Color.WHITE);
            infoLbl.setFont(new Font("SansSerif", Font.PLAIN, 14));

            JButton launchBtn = new JButton("BU GEZEGENE İNİŞ YAP");
            launchBtn.setBackground(new Color(46, 204, 113));
            launchBtn.setForeground(Color.WHITE);
            launchBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
            launchBtn.addActionListener(e -> frame.launchMission(p));

            card.add(nameLbl, BorderLayout.NORTH);
            card.add(infoLbl, BorderLayout.CENTER);
            card.add(launchBtn, BorderLayout.SOUTH);
            gridPanel.add(card);
        }

        add(gridPanel, BorderLayout.CENTER);

        JButton backBtn = new JButton("<- ANA MENÜYE DÖN");
        backBtn.addActionListener(e -> frame.showScreen("MENU"));
        add(backBtn, BorderLayout.SOUTH);
    }
}
