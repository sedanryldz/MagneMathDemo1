



package ui;


import db.DatabaseManager;
import engine.GameEngine;
import model.PlanetConfig;
import model.ScoreEntry;
import util.GameConstants;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame{
    private final CardLayout cardLayout;
    private final JPanel mainContainer;
    private final DatabaseManager dbManager;

    private final GamePanel gamePanel;
    private final SummaryPanel summaryPanel;

    public MainFrame() {
        setTitle("MagneMath - AstroPop Arithmetic Arcade");
        setSize(GameConstants.WINDOW_WIDTH, GameConstants.WINDOW_HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        dbManager = new DatabaseManager();
        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);

        MainMenuPanel menuPanel = new MainMenuPanel(this);
        PlanetSelectPanel planetPanel = new PlanetSelectPanel(this, dbManager.getAllPlanets());
        gamePanel = new GamePanel(this);
        summaryPanel = new SummaryPanel(this);

        mainContainer.add(menuPanel, "MENU");
        mainContainer.add(planetPanel, "PLANETS");
        mainContainer.add(gamePanel, "GAME");
        mainContainer.add(summaryPanel, "SUMMARY");

        add(mainContainer);
        showScreen("MENU");
    }

    public void showScreen(String name) {
        cardLayout.show(mainContainer, name);
    }

    public void launchMission(PlanetConfig planet) {
        showScreen("GAME");
        gamePanel.startGame(planet);
    }

    public void showLeaderboard() {
        summaryPanel.updateSummary("LİDERLİK TABLOSU", null, null, dbManager.getTopScores(10));
        showScreen("SUMMARY");
    }

    public void onMissionEnded(boolean victory, GameEngine engine) {
        String title = victory ? "GÖREV TAMAMLANDI!" : "OYUN BİTTİ (GAME OVER)";
        String playerName = JOptionPane.showInputDialog(this, title + "\nSkorunuz: " + engine.getScore() + "\nAdınızı girin:", "Kaptan");
        if (playerName == null || playerName.trim().isEmpty()) {
            playerName = "Kaptan";
        }

        ScoreEntry entry = new ScoreEntry(
                playerName.trim(),
                engine.getCurrentPlanet().getName(),
                engine.getScore(),
                engine.getRemainingMoves()
        );
        dbManager.saveScore(entry);
        dbManager.updateOperationStats(engine.getSessionStats());

        summaryPanel.updateSummary(title, entry, engine.getSessionStats(), dbManager.getTopScores(10));
        showScreen("SUMMARY");
    }
}
