package ui;

import model.OperationStats;
import model.ScoreEntry;
import util.SpaceArtRenderer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class SummaryPanel extends JPanel {
    private final JLabel resultTitle;
    private final JLabel statsLabel;
    private final JLabel countLabel;
    private final JTextField searchField;
    private final DefaultTableModel tableModel;

    private List<ScoreEntry> allScores = new ArrayList<>();
    private boolean onlineSynced = false;

    public SummaryPanel(MainFrame frame) {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(22, 40, 22, 40));

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setOpaque(false);

        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        headerPanel.setOpaque(false);
        JPanel trophyIcon = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                SpaceArtRenderer.drawTrophyIcon(g2d, 20, 20);
            }
        };
        trophyIcon.setPreferredSize(new Dimension(40, 40));
        trophyIcon.setOpaque(false);

        resultTitle = new JLabel("MISSION SUMMARY & LEADERBOARD");
        resultTitle.setFont(new Font("SansSerif", Font.BOLD, 30));
        resultTitle.setForeground(new Color(0, 229, 255));

        headerPanel.add(trophyIcon);
        headerPanel.add(resultTitle);
        topPanel.add(headerPanel);
        topPanel.add(Box.createVerticalStrut(10));

        JPanel statsCard = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 8));
        statsCard.setBackground(new Color(18, 28, 56, 225));
        statsCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 229, 255, 100), 1),
                new EmptyBorder(4, 18, 4, 18)
        ));
        statsCard.setMaximumSize(new Dimension(820, 42));

        statsLabel = new JLabel("Top Galactic High Scores", SwingConstants.CENTER);
        statsLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        statsLabel.setForeground(new Color(225, 235, 250));
        statsCard.add(statsLabel);

        topPanel.add(statsCard);
        topPanel.add(Box.createVerticalStrut(10));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        searchPanel.setOpaque(false);

        JLabel searchLbl = new JLabel("Search Captain:");
        searchLbl.setFont(new Font("SansSerif", Font.BOLD, 14));
        searchLbl.setForeground(new Color(160, 195, 235));

        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(520, 34));
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        searchField.setBackground(new Color(11, 17, 36));
        searchField.setForeground(Color.WHITE);
        searchField.setCaretColor(new Color(0, 229, 255));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 229, 255, 160), 1),
                new EmptyBorder(4, 12, 4, 12)
        ));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { applyFilter(); }
            @Override
            public void removeUpdate(DocumentEvent e) { applyFilter(); }
            @Override
            public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });

        searchPanel.add(searchLbl);
        searchPanel.add(searchField);
        topPanel.add(searchPanel);

        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"#", "Player", "Planet", "Correct", "Wrong", "Score"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        styleLeaderboardTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(660, 368));
        scrollPane.getViewport().setBackground(new Color(15, 23, 46));
        scrollPane.setBackground(new Color(15, 23, 46));
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 229, 255, 150), 2),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setOpaque(false);
        centerWrapper.add(scrollPane);
        add(centerWrapper, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setOpaque(false);

        countLabel = new JLabel("Total Players on Leaderboard: 0", SwingConstants.CENTER);
        countLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        countLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        countLabel.setForeground(new Color(160, 185, 220));
        bottomPanel.add(countLabel);
        bottomPanel.add(Box.createVerticalStrut(10));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        btnRow.setOpaque(false);

        JButton refreshBtn = new JButton("REFRESH SCORES");
        refreshBtn.setPreferredSize(new Dimension(200, 44));
        refreshBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        refreshBtn.setBackground(new Color(46, 204, 113));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1));
        refreshBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        refreshBtn.addActionListener(e -> frame.showLeaderboard());

        JButton menuBtn = new JButton("BACK TO MAIN MENU");
        menuBtn.setPreferredSize(new Dimension(240, 44));
        menuBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        menuBtn.setBackground(new Color(41, 128, 185));
        menuBtn.setForeground(Color.WHITE);
        menuBtn.setFocusPainted(false);
        menuBtn.setBorder(BorderFactory.createLineBorder(new Color(0, 229, 255), 1));
        menuBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        menuBtn.addActionListener(e -> frame.showScreen("MENU"));

        btnRow.add(refreshBtn);
        btnRow.add(menuBtn);
        bottomPanel.add(btnRow);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void styleLeaderboardTable(JTable table) {
        table.setRowHeight(33);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.setBackground(new Color(15, 23, 46));
        table.setForeground(Color.WHITE);
        table.setGridColor(new Color(36, 52, 88));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(38, 76, 130));
        table.setSelectionForeground(Color.WHITE);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(660, 36));
        header.setReorderingAllowed(false);
        header.setResizingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                lbl.setBackground(new Color(24, 38, 74));
                lbl.setForeground(new Color(0, 229, 255));
                lbl.setFont(new Font("SansSerif", Font.BOLD, 14));
                lbl.setHorizontalAlignment(column == 1 ? SwingConstants.LEFT : SwingConstants.CENTER);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(0, 229, 255, 140)),
                        new EmptyBorder(0, column == 1 ? 12 : 6, 0, 6)
                ));
                return lbl;
            }
        });

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);

                if (!isSelected) {
                    lbl.setBackground(row % 2 == 0 ? new Color(17, 26, 52) : new Color(23, 35, 68));
                }

                lbl.setHorizontalAlignment(column == 1 ? SwingConstants.LEFT : SwingConstants.CENTER);
                lbl.setBorder(new EmptyBorder(0, column == 1 ? 12 : 6, 0, 6));

                String rankText = String.valueOf(t.getValueAt(row, 0));
                boolean isFirst = "#1".equals(rankText);

                switch (column) {
                    case 0:
                        lbl.setFont(new Font("Monospaced", Font.BOLD, 13));
                        lbl.setForeground(isFirst ? new Color(241, 196, 15) : new Color(135, 155, 190));
                        break;
                    case 1:
                        lbl.setFont(new Font("SansSerif", isFirst ? Font.BOLD : Font.PLAIN, 15));
                        lbl.setForeground(isFirst ? new Color(255, 235, 150) : new Color(235, 242, 255));
                        break;
                    case 2:
                        lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
                        lbl.setForeground(new Color(130, 204, 221));
                        break;
                    case 3:
                        lbl.setFont(new Font("SansSerif", Font.BOLD, 14));
                        lbl.setForeground(new Color(46, 204, 113));
                        break;
                    case 4:
                        lbl.setFont(new Font("SansSerif", Font.BOLD, 14));
                        lbl.setForeground(new Color(231, 76, 60));
                        break;
                    case 5:
                        lbl.setFont(new Font("Monospaced", Font.BOLD, 15));
                        lbl.setForeground(new Color(241, 196, 15));
                        break;
                }
                return lbl;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }

        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        TableColumnModel colModel = table.getColumnModel();
        int[] widths = {50, 230, 105, 85, 85, 105};
        for (int i = 0; i < widths.length; i++) {
            colModel.getColumn(i).setPreferredWidth(widths[i]);
            colModel.getColumn(i).setMinWidth(widths[i]);
            colModel.getColumn(i).setMaxWidth(widths[i]);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        SpaceArtRenderer.drawSpaceBackground(g2d, getWidth(), getHeight(), 40);
    }

    public void updateSummary(String headerText, ScoreEntry lastGame, OperationStats stats, List<ScoreEntry> scores, boolean isOnline) {
        resultTitle.setText(headerText);
        this.allScores = scores != null ? scores : new ArrayList<>();
        this.onlineSynced = isOnline;
        searchField.setText("");

        if (lastGame != null && stats != null) {
            statsLabel.setText(String.format(
                    "Planet: %s  |  Correct: %d  |  Wrong: %d  |  Score: %d     •     (+): %d   (-): %d   (×): %d   (÷): %d",
                    lastGame.getPlanetName(), lastGame.getCorrectCount(), lastGame.getWrongCount(), lastGame.getScore(),
                    stats.getAddCount(), stats.getSubCount(), stats.getMulCount(), stats.getDivCount()
            ));
        } else {
            statsLabel.setText(isOnline ? "Top Galactic High Scores (Synced via Firebase)" : "Top Galactic High Scores (Offline Local Backup)");
        }

        applyFilter();
    }

    private void applyFilter() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        tableModel.setRowCount(0);

        int shown = 0;
        for (int i = 0; i < allScores.size(); i++) {
            ScoreEntry s = allScores.get(i);
            if (!query.isEmpty() && !s.getPlayerName().toLowerCase().contains(query)) {
                continue;
            }
            shown++;
            tableModel.addRow(new Object[]{
                    "#" + (i + 1),
                    s.getPlayerName(),
                    s.getPlanetName(),
                    s.getCorrectCount(),
                    s.getWrongCount(),
                    s.getScore()
            });
        }

        String statusTag = onlineSynced ? "Firebase Online" : "Offline Local";
        if (query.isEmpty()) {
            countLabel.setText("Total Players on Leaderboard: " + allScores.size() + "  •  " + statusTag);
        } else {
            countLabel.setText("Showing " + shown + " of " + allScores.size() + " players  •  " + statusTag);
        }
    }
}