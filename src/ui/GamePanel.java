
package ui;

import engine.GameEngine;
import model.MathBlock;
import model.PlanetConfig;
import util.GameConstants;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.util.List;

public class GamePanel extends JPanel implements ActionListener{
    private final MainFrame frame;
    private final GameEngine engine;
    private final Timer gameTimer;
    private boolean missionFinishedHandled = false;

    public GamePanel(MainFrame frame) {
        this.frame = frame;
        this.engine = new GameEngine();
        this.gameTimer = new Timer(1000 / GameConstants.FPS, this);
        setBackground(new Color(10, 12, 26));
        setupKeyBindings();
    }

    public void startGame(PlanetConfig config) {
        this.missionFinishedHandled = false;
        engine.startMission(config);
        gameTimer.start();
        requestFocusInWindow();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        engine.update();
        repaint();

        if (!missionFinishedHandled && engine.getState() != GameEngine.GameState.PLAYING) {
            missionFinishedHandled = true;
            gameTimer.stop();
            boolean won = engine.getState() == GameEngine.GameState.VICTORY;
            Timer delay = new Timer(1200, evt -> frame.onMissionEnded(won, engine));
            delay.setRepeats(false);
            delay.start();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (engine.getCurrentPlanet() == null) return;

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Sol HUD Paneli
        drawHud(g2d);

        // Tehlike Çizgisi
        g2d.setColor(Color.RED);
        g2d.setStroke(new BasicStroke(3f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{10}, 0));
        g2d.drawLine(GameConstants.HUD_WIDTH + 10, GameConstants.DANGER_LINE_Y, GameConstants.WINDOW_WIDTH - 20, GameConstants.DANGER_LINE_Y);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2d.drawString("DANGER LINE", GameConstants.WINDOW_WIDTH - 110, GameConstants.DANGER_LINE_Y - 6);

        // Bloklar
        for (List<MathBlock> col : engine.getGrid()) {
            for (MathBlock block : col) {
                block.draw(g2d);
            }
        }

        // Parçacıklar
        for (GameEngine.Particle p : engine.getParticles()) {
            g2d.setColor(p.color);
            g2d.fillOval((int) p.x, (int) p.y, 6, 6);
        }

        // Oyuncu Gemisi
        engine.getShip().draw(g2d);

        // Alt Durum Mesajı
        if (engine.getStatusMessage() != null) {
            g2d.setColor(Color.YELLOW);
            g2d.setFont(new Font("SansSerif", Font.BOLD, 15));
            g2d.drawString(engine.getStatusMessage(), GameConstants.HUD_WIDTH + 30, GameConstants.WINDOW_HEIGHT - 45);
        }
    }

    private void drawHud(Graphics2D g2d) {
        g2d.setColor(new Color(22, 28, 48));
        g2d.fillRect(0, 0, GameConstants.HUD_WIDTH, GameConstants.WINDOW_HEIGHT);
        g2d.setColor(Color.DARK_GRAY);
        g2d.drawLine(GameConstants.HUD_WIDTH, 0, GameConstants.HUD_WIDTH, GameConstants.WINDOW_HEIGHT);

        // Skor Kutusu
        g2d.setColor(new Color(180, 30, 30));
        g2d.fillRoundRect(20, 25, 200, 55, 12, 12);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Monospaced", Font.BOLD, 28));
        g2d.drawString(String.valueOf(engine.getScore()), 35, 62);

        // Gezegen & Hamle & Kalan Blok
        g2d.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2d.setColor(Color.CYAN);
        g2d.drawString("Gezegen: " + engine.getCurrentPlanet().getName(), 25, 115);

        g2d.setColor(engine.getRemainingMoves() <= 3 ? Color.RED : Color.WHITE);
        g2d.drawString("Kalan Hamle: " + engine.getRemainingMoves(), 25, 145);

        g2d.setColor(Color.LIGHT_GRAY);
        g2d.drawString("Kalan Blok: " + engine.getRemainingBlockCount(), 25, 175);

        // Super Laser (Combo Meter)
        g2d.setColor(Color.WHITE);
        g2d.drawString("SUPER LASER:", 25, 225);
        g2d.setColor(Color.DARK_GRAY);
        g2d.fillRect(25, 235, 190, 22);
        int charge = engine.getShip().getComboCharge();
        g2d.setColor(charge >= 100 ? Color.MAGENTA : new Color(155, 89, 182));
        g2d.fillRect(25, 235, (int) (190 * (charge / 100.0)), 22);
        g2d.setColor(Color.WHITE);
        g2d.drawRect(25, 235, 190, 22);
        if (charge >= 100) {
            g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2d.drawString("HAZIR! [ENTER] BAS", 48, 251);
        }

        // Kontroller Rehberi
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 13));
        g2d.setColor(new Color(180, 190, 210));
        int y = 310;
        String[] help = {
            "KONTROLLER:",
            "[← / →] veya [A / D]: Hareket",
            "[SPACE]: Çek / Ateş Et",
            "[1 / Q / +]: Toplama (+)",
            "[2 / W / -]: Çıkarma (-)",
            "[3 / E / *]: Çarpma (*)",
            "[4 / R / /]: Bölme (/)",
            "[ENTER]: Super Laser",
            "[C]: Hazneyi Boşalt (-1 Hamle)"
        };
        for (String line : help) {
            g2d.drawString(line, 20, y);
            y += 24;
        }
    }

    private void setupKeyBindings() {
        InputMap im = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();

        bindKey(im, am, KeyEvent.VK_LEFT, "left", () -> engine.getShip().moveLeft());
        bindKey(im, am, KeyEvent.VK_A, "leftA", () -> engine.getShip().moveLeft());
        bindKey(im, am, KeyEvent.VK_RIGHT, "right", () -> engine.getShip().moveRight(engine.getCurrentPlanet().getColumns()));
        bindKey(im, am, KeyEvent.VK_D, "rightD", () -> engine.getShip().moveRight(engine.getCurrentPlanet().getColumns()));

        bindKey(im, am, KeyEvent.VK_SPACE, "beam", engine::handleBeamAction);
        bindKey(im, am, KeyEvent.VK_UP, "beamUp", engine::handleBeamAction);

        bindKey(im, am, KeyEvent.VK_1, "opAdd1", () -> engine.handleOperatorSelection('+'));
        bindKey(im, am, KeyEvent.VK_Q, "opAddQ", () -> engine.handleOperatorSelection('+'));
        bindKey(im, am, KeyEvent.VK_ADD, "opAddNum", () -> engine.handleOperatorSelection('+'));

        bindKey(im, am, KeyEvent.VK_2, "opSub2", () -> engine.handleOperatorSelection('-'));
        bindKey(im, am, KeyEvent.VK_W, "opSubW", () -> engine.handleOperatorSelection('-'));
        bindKey(im, am, KeyEvent.VK_MINUS, "opSubMin", () -> engine.handleOperatorSelection('-'));
        bindKey(im, am, KeyEvent.VK_SUBTRACT, "opSubNum", () -> engine.handleOperatorSelection('-'));

        bindKey(im, am, KeyEvent.VK_3, "opMul3", () -> engine.handleOperatorSelection('*'));
        bindKey(im, am, KeyEvent.VK_E, "opMulE", () -> engine.handleOperatorSelection('*'));
        bindKey(im, am, KeyEvent.VK_MULTIPLY, "opMulNum", () -> engine.handleOperatorSelection('*'));

        bindKey(im, am, KeyEvent.VK_4, "opDiv4", () -> engine.handleOperatorSelection('/'));
        bindKey(im, am, KeyEvent.VK_R, "opDivR", () -> engine.handleOperatorSelection('/'));
        bindKey(im, am, KeyEvent.VK_DIVIDE, "opDivNum", () -> engine.handleOperatorSelection('/'));

        bindKey(im, am, KeyEvent.VK_ENTER, "laser", engine::fireSuperLaser);
        bindKey(im, am, KeyEvent.VK_C, "clear", engine::clearChamberWithPenalty);
    }

    private void bindKey(InputMap im, ActionMap am, int keyCode, String name, Runnable action) {
        im.put(KeyStroke.getKeyStroke(keyCode, 0), name);
        am.put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }
}
