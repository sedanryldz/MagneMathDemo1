package ui;

import db.DatabaseManager;
import engine.GameEngine;
import model.PlanetConfig;
import model.ScoreEntry;
import util.GameConstants;
import util.SpaceArtRenderer;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {
    private final CardLayout cardLayout;
    private final JPanel mainContainer;
    private final DatabaseManager dbManager;

    private final GamePanel gamePanel;
    private final SummaryPanel summaryPanel;

    public MainFrame() {
        setTitle("MagneMath - AstroPop Arithmetic Arcade");
        setIconImage(SpaceArtRenderer.createAppIcon());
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
        List<ScoreEntry> allScores = dbManager.getAllScores();
        summaryPanel.updateSummary("GALACTIC LEADERBOARD", null, null, allScores, dbManager.isLastFetchOnline());
        showScreen("SUMMARY");
    }

    public void onMissionEnded(boolean victory, GameEngine engine) {
        String title = victory ? "MISSION COMPLETE!" : "GAME OVER";
        String suggestedName = dbManager.getNextCaptainName();
        String playerName = JOptionPane.showInputDialog(this, title + "\nYour Score: " + engine.getScore() + "\nEnter your name:", suggestedName);
        if (playerName == null || playerName.trim().isEmpty()) {
            playerName = suggestedName;
        }

        ScoreEntry entry = new ScoreEntry(
                playerName.trim(),
                engine.getCurrentPlanet().getName(),
                engine.getCorrectOperations(),
                engine.getWrongOperations(),
                engine.getScore()
        );
        dbManager.saveScore(entry);
        dbManager.updateOperationStats(engine.getSessionStats());

        List<ScoreEntry> allScores = dbManager.getAllScores();
        summaryPanel.updateSummary(title, entry, engine.getSessionStats(), allScores, dbManager.isLastFetchOnline());
        showScreen("SUMMARY");
    }
}