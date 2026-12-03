
package ui;

import model.OperationStats;
import model.ScoreEntry;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SummaryPanel extends JPanel{
    private final JLabel resultTitle;
    private final JLabel statsLabel;
    private final DefaultTableModel tableModel;

    public SummaryPanel(MainFrame frame) {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(12, 16, 33));
        setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        resultTitle = new JLabel("GÖREV ÖZETİ & LİDERLİK TABLOSU", SwingConstants.CENTER);
        resultTitle.setFont(new Font("SansSerif", Font.BOLD, 30));
        resultTitle.setForeground(Color.CYAN);
        add(resultTitle, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));
        centerPanel.setOpaque(false);

        statsLabel = new JLabel("", SwingConstants.CENTER);
        statsLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        statsLabel.setForeground(Color.WHITE);
        centerPanel.add(statsLabel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"Oyuncu", "Gezegen", "Skor", "Kalan Hamle"}, 0);
        JTable table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(new Font("SansSerif", Font.PLAIN, 15));
        centerPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        JButton menuBtn = new JButton("ANA MENÜYE DÖN");
        menuBtn.setPreferredSize(new Dimension(250, 45));
        menuBtn.addActionListener(e -> frame.showScreen("MENU"));
        add(menuBtn, BorderLayout.SOUTH);
    }

    public void updateSummary(String headerText, ScoreEntry lastGame, OperationStats stats, List<ScoreEntry> topScores) {
        resultTitle.setText(headerText);
        if (lastGame != null && stats != null) {
            statsLabel.setText(String.format(
                    "Gezegen: %s | Skor: %d   ---   Kullanılan İşlemler ->  (+): %d   (-): %d   (*): %d   (/): %d",
                    lastGame.getPlanetName(), lastGame.getScore(),
                    stats.getAddCount(), stats.getSubCount(), stats.getMulCount(), stats.getDivCount()
            ));
        } else {
            statsLabel.setText("En Yüksek Galaktik Skorlar");
        }

        tableModel.setRowCount(0);
        for (ScoreEntry s : topScores) {
            tableModel.addRow(new Object[]{s.getPlayerName(), s.getPlanetName(), s.getScore(), s.getRemainingMoves()});
        }
    }
}
