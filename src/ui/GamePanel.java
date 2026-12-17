package ui;

import engine.GameEngine;
import model.MathBlock;
import model.PlanetConfig;
import util.GameConstants;
import util.SoundManager;
import util.SpaceArtRenderer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class GamePanel extends JPanel implements ActionListener {
    private final MainFrame frame;
    private final GameEngine engine;
    private final Timer gameTimer;
    private final SoundManager warningSound = new SoundManager("sounds/warning.wav");
    private boolean missionFinishedHandled = false;
    private boolean warningActive = false;

    private final Rectangle[] operatorRects = new Rectangle[4];
    private final Rectangle superLaserRect = new Rectangle(25, 328, 228, 26);
    private final Rectangle returnChamberRect = new Rectangle(25, 675, 230, 38);
    private final Rectangle pauseButtonRect = new Rectangle(25, 723, 230, 38);

    private final Rectangle resumeRect = new Rectangle(470, 330, 340, 48);
    private final Rectangle restartRect = new Rectangle(470, 395, 340, 48);
    private final Rectangle mainMenuRect = new Rectangle(470, 460, 340, 48);

    private int hoveredColumn = -1;
    private Point mousePoint = new Point(-1, -1);

    public GamePanel(MainFrame frame) {
        this.frame = frame;
        this.engine = new GameEngine();
        this.gameTimer = new Timer(1000 / GameConstants.FPS, this);
        this.gameTimer.setCoalesce(true);
        setDoubleBuffered(true);
        setBackground(new Color(10, 12, 26));

        for (int i = 0; i < 4; i++) {
            operatorRects[i] = new Rectangle(25 + i * 58, 240, 50, 48);
        }

        setupKeyBindings();
        setupMouseControls();
    }

    public void startGame(PlanetConfig config) {
        this.missionFinishedHandled = false;
        this.hoveredColumn = -1;
        setWarningLoopAsync(false);
        engine.startMission(config);
        gameTimer.start();
        requestFocusInWindow();
    }

    private void setWarningLoopAsync(boolean active) {
        if (this.warningActive == active) return;
        this.warningActive = active;
        new Thread(() -> {
            if (active) {
                warningSound.startWarningLoop();
            } else {
                warningSound.stopWarningLoop();
            }
        }).start();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        engine.update();

        int remainingSec = engine.getRemainingMoves();
        boolean shouldWarn = engine.getState() == GameEngine.GameState.PLAYING
                && !engine.isPaused()
                && remainingSec <= 15
                && remainingSec > 0;
        setWarningLoopAsync(shouldWarn);

        repaint();

        if (!missionFinishedHandled && engine.getState() != GameEngine.GameState.PLAYING) {
            missionFinishedHandled = true;
            setWarningLoopAsync(false);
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

        SpaceArtRenderer.drawSpaceBackground(g2d, getWidth(), getHeight(), engine.getTick());

        int activeCol = engine.getShip().getCurrentColumn();
        if (!engine.isPaused() && activeCol >= 0 && activeCol < engine.getCurrentPlanet().getColumns()) {
            int colX = GameConstants.BOARD_START_X + activeCol * (GameConstants.BLOCK_WIDTH + GameConstants.BLOCK_GAP_X);
            g2d.setColor(new Color(0, 229, 255, 22));
            g2d.fillRoundRect(colX - 4, 25, GameConstants.BLOCK_WIDTH + 8, GameConstants.SHIP_Y - 55, 12, 12);
            g2d.setColor(new Color(0, 229, 255, 70));
            g2d.drawRoundRect(colX - 4, 25, GameConstants.BLOCK_WIDTH + 8, GameConstants.SHIP_Y - 55, 12, 12);
        }

        drawHud(g2d);

        for (List<MathBlock> col : engine.getGrid()) {
            for (MathBlock block : col) {
                block.draw(g2d);
            }
        }

        for (GameEngine.Particle p : engine.getParticles()) {
            g2d.setColor(p.color);
            g2d.fillOval((int) p.x, (int) p.y, 6, 6);
        }

        engine.getShip().draw(g2d);

        if (engine.getStatusMessage() != null) {
            g2d.setColor(new Color(15, 23, 42, 210));
            g2d.fillRoundRect(GameConstants.HUD_WIDTH + 30, GameConstants.WINDOW_HEIGHT - 68, 920, 34, 10, 10);
            g2d.setColor(Color.YELLOW);
            g2d.setFont(new Font("SansSerif", Font.BOLD, 16));
            g2d.drawString(engine.getStatusMessage(), GameConstants.HUD_WIDTH + 45, GameConstants.WINDOW_HEIGHT - 45);
        }

        if (engine.isPaused()) {
            drawPauseOverlay(g2d);
        }

        Toolkit.getDefaultToolkit().sync();
    }

    private void drawHud(Graphics2D g2d) {
        g2d.setColor(new Color(16, 22, 42, 235));
        g2d.fillRect(0, 0, GameConstants.HUD_WIDTH, GameConstants.WINDOW_HEIGHT);
        g2d.setColor(new Color(0, 229, 255, 90));
        g2d.drawLine(GameConstants.HUD_WIDTH, 0, GameConstants.HUD_WIDTH, GameConstants.WINDOW_HEIGHT);

        g2d.setColor(new Color(180, 35, 45));
        g2d.fillRoundRect(22, 18, 236, 54, 14, 14);
        SpaceArtRenderer.drawStarIcon(g2d, 48, 45, 14, Color.YELLOW);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Monospaced", Font.BOLD, 26));
        g2d.drawString(String.valueOf(engine.getScore()), 74, 54);

        SpaceArtRenderer.drawPlanetIcon(g2d, engine.getCurrentPlanet().getName(), 42, 98, 13);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 17));
        g2d.setColor(Color.CYAN);
        g2d.drawString(engine.getCurrentPlanet().getName(), 68, 104);

        int sec = engine.getRemainingMoves();
        Color timeColor = sec <= 15 ? new Color(255, 85, 85) : new Color(46, 204, 113);
        g2d.setColor(sec <= 15 ? new Color(75, 18, 28, 230) : new Color(18, 46, 38, 230));
        g2d.fillRoundRect(22, 122, 236, 56, 14, 14);
        g2d.setColor(timeColor);
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawRoundRect(22, 122, 236, 56, 14, 14);
        SpaceArtRenderer.drawClockIcon(g2d, 48, 150, 15, timeColor);
        g2d.setFont(new Font("Monospaced", Font.BOLD, 25));
        g2d.drawString("TIME: " + sec + "s", 74, 159);

        g2d.setColor(Color.LIGHT_GRAY);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2d.drawString("Blocks on Board: " + engine.getRemainingBlockCount(), 26, 200);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 15));
        g2d.drawString("SELECT OPERATOR:", 25, 230);

        char[] ops = {'+', '-', '*', '/'};
        String[] keys = {"1", "2", "3", "4"};
        String[] labels = {"+", "-", "×", "÷"};
        String allowed = engine.getCurrentPlanet().getAllowedOperators();
        Character selected = engine.getShip().getSelectedOperator();

        for (int i = 0; i < 4; i++) {
            Rectangle r = operatorRects[i];
            boolean isUnlocked = allowed.indexOf(ops[i]) != -1;
            boolean isSelected = selected != null && selected == ops[i];
            boolean isHovered = isUnlocked && r.contains(mousePoint);

            if (isSelected) {
                g2d.setColor(new Color(46, 204, 113));
            } else if (isHovered) {
                g2d.setColor(new Color(45, 72, 120));
            } else if (isUnlocked) {
                g2d.setColor(new Color(32, 48, 82));
            } else {
                g2d.setColor(new Color(22, 26, 38));
            }
            g2d.fillRoundRect(r.x, r.y, r.width, r.height, 10, 10);

            g2d.setColor(isSelected ? Color.WHITE : (isUnlocked ? Color.CYAN : Color.DARK_GRAY));
            g2d.setStroke(new BasicStroke(isSelected ? 3f : 1.5f));
            g2d.drawRoundRect(r.x, r.y, r.width, r.height, 10, 10);

            g2d.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2d.drawString("[" + keys[i] + "]", r.x + 6, r.y + 15);

            g2d.setFont(new Font("SansSerif", Font.BOLD, 22));
            g2d.setColor(isUnlocked ? Color.WHITE : Color.GRAY);
            g2d.drawString(labels[i], r.x + 18, r.y + 39);
        }

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 15));
        g2d.drawString("SUPER LASER:", 25, 318);
        g2d.setColor(Color.DARK_GRAY);
        g2d.fillRect(superLaserRect.x, superLaserRect.y, superLaserRect.width, superLaserRect.height);
        int charge = engine.getShip().getComboCharge();
        g2d.setColor(charge >= 100 ? Color.MAGENTA : new Color(155, 89, 182));
        g2d.fillRect(superLaserRect.x, superLaserRect.y, (int) (superLaserRect.width * (charge / 100.0)), superLaserRect.height);
        g2d.setColor(Color.WHITE);
        g2d.drawRect(superLaserRect.x, superLaserRect.y, superLaserRect.width, superLaserRect.height);
        if (charge >= 100) {
            g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2d.drawString("READY! CLICK OR [ENTER]", 55, 346);
        }

        g2d.setFont(new Font("SansSerif", Font.PLAIN, 13));
        g2d.setColor(new Color(185, 198, 220));
        int y = 386;
        String[] help = {
            "HOW TO PLAY:",
            "1. L-Click / [SPACE] Grab 1st",
            "2. L-Click / [1-4] Pick op",
            "3. L-Click / [SPACE] Grab 2nd",
            "4. Solve mentally & shoot!",
            "--------------------------------",
            "Mouse Move: Aim Ship Column",
            "[ENTER] / Click: Super Laser",
            "R-Click / [C]: Return Chamber",
            "[P / ESC]: Pause Menu"
        };
        for (String line : help) {
            g2d.drawString(line, 25, y);
            y += 23;
        }

        boolean hasChamber = engine.getShip().getFirstNumber() != null;
        drawHudButton(g2d, returnChamberRect, "[C / R-CLICK] RETURN",
                hasChamber ? new Color(192, 57, 43) : new Color(45, 52, 70),
                hasChamber && returnChamberRect.contains(mousePoint));

        drawHudButton(g2d, pauseButtonRect, "[P] PAUSE MISSION",
                new Color(41, 128, 185),
                pauseButtonRect.contains(mousePoint));
    }

    private void drawHudButton(Graphics2D g2d, Rectangle r, String text, Color baseColor, boolean hovered) {
        g2d.setColor(hovered ? baseColor.brighter() : baseColor);
        g2d.fillRoundRect(r.x, r.y, r.width, r.height, 10, 10);
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawRoundRect(r.x, r.y, r.width, r.height, 10, 10);

        g2d.setFont(new Font("SansSerif", Font.BOLD, 13));
        FontMetrics fm = g2d.getFontMetrics();
        int tx = r.x + (r.width - fm.stringWidth(text)) / 2;
        int ty = r.y + ((r.height - fm.getHeight()) / 2) + fm.getAscent();
        g2d.drawString(text, tx, ty);
    }

    private void drawPauseOverlay(Graphics2D g2d) {
        g2d.setColor(new Color(8, 12, 28, 200));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        int cardW = 420;
        int cardH = 320;
        int cardX = (getWidth() - cardW) / 2;
        int cardY = 230;

        g2d.setColor(new Color(20, 30, 58, 245));
        g2d.fillRoundRect(cardX, cardY, cardW, cardH, 20, 20);
        g2d.setColor(Color.CYAN);
        g2d.setStroke(new BasicStroke(3f));
        g2d.drawRoundRect(cardX, cardY, cardW, cardH, 20, 20);

        g2d.setFont(new Font("SansSerif", Font.BOLD, 30));
        g2d.setColor(Color.WHITE);
        String title = "MISSION PAUSED";
        FontMetrics fm = g2d.getFontMetrics();
        g2d.drawString(title, cardX + (cardW - fm.stringWidth(title)) / 2, cardY + 55);

        drawOverlayButton(g2d, resumeRect, "RESUME MISSION [P / ESC]", new Color(46, 204, 113));
        drawOverlayButton(g2d, restartRect, "RESTART PLANET", new Color(230, 126, 34));
        drawOverlayButton(g2d, mainMenuRect, "BACK TO MAIN MENU", new Color(231, 76, 60));
    }

    private void drawOverlayButton(Graphics2D g2d, Rectangle r, String label, Color bg) {
        boolean hovered = r.contains(mousePoint);
        g2d.setColor(hovered ? bg.brighter() : bg);
        g2d.fillRoundRect(r.x, r.y, r.width, r.height, 12, 12);
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawRoundRect(r.x, r.y, r.width, r.height, 12, 12);

        g2d.setFont(new Font("SansSerif", Font.BOLD, 16));
        FontMetrics fm = g2d.getFontMetrics();
        int tx = r.x + (r.width - fm.stringWidth(label)) / 2;
        int ty = r.y + ((r.height - fm.getHeight()) / 2) + fm.getAscent();
        g2d.drawString(label, tx, ty);
    }

    private void syncShipWithMouse(int mouseX) {
        if (engine.getCurrentPlanet() == null || engine.isPaused() || engine.getState() != GameEngine.GameState.PLAYING) {
            return;
        }
        int cols = engine.getCurrentPlanet().getColumns();
        int pitch = GameConstants.BLOCK_WIDTH + GameConstants.BLOCK_GAP_X;
        int boardStart = GameConstants.BOARD_START_X;
        int boardEnd = boardStart + cols * pitch - GameConstants.BLOCK_GAP_X;
        if (mouseX >= boardStart - 25 && mouseX <= boardEnd + 25) {
            int col = (mouseX - boardStart) / pitch;
            col = Math.max(0, Math.min(cols - 1, col));
            engine.getShip().setColumn(col, cols);
        }
    }

    private void setupMouseControls() {
        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                mousePoint = e.getPoint();
                syncShipWithMouse(e.getX());
                updateHoverState();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                mousePoint = e.getPoint();
                syncShipWithMouse(e.getX());
                updateHoverState();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (engine.getCurrentPlanet() == null || engine.getState() != GameEngine.GameState.PLAYING) return;
                Point p = e.getPoint();
                mousePoint = p;

                if (engine.isPaused()) {
                    if (SwingUtilities.isLeftMouseButton(e)) {
                        if (resumeRect.contains(p)) {
                            engine.togglePause();
                        } else if (restartRect.contains(p)) {
                            startGame(engine.getCurrentPlanet());
                        } else if (mainMenuRect.contains(p)) {
                            setWarningLoopAsync(false);
                            gameTimer.stop();
                            frame.showScreen("MENU");
                        }
                        repaint();
                    }
                    return;
                }

                if (SwingUtilities.isRightMouseButton(e)) {
                    int col = getColumnAtX(p.x);
                    if (col != -1) {
                        engine.getShip().setColumn(col, engine.getCurrentPlanet().getColumns());
                    }
                    engine.clearChamberWithPenalty();
                    repaint();
                    return;
                }

                if (!SwingUtilities.isLeftMouseButton(e)) {
                    return;
                }

                if (pauseButtonRect.contains(p)) {
                    engine.togglePause();
                    repaint();
                    return;
                }

                if (returnChamberRect.contains(p)) {
                    engine.clearChamberWithPenalty();
                    return;
                }

                char[] ops = {'+', '-', '*', '/'};
                for (int i = 0; i < 4; i++) {
                    if (operatorRects[i].contains(p)) {
                        engine.handleOperatorSelection(ops[i]);
                        return;
                    }
                }

                if (superLaserRect.contains(p) && engine.getShip().isSuperLaserReady()) {
                    engine.fireSuperLaser();
                    return;
                }

                int col = getColumnAtX(p.x);
                if (col != -1) {
                    engine.getShip().setColumn(col, engine.getCurrentPlanet().getColumns());
                    engine.handleBeamAction();
                }
            }
        };

        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
    }

    private void updateHoverState() {
        if (engine.getCurrentPlanet() == null) return;

        if (engine.isPaused()) {
            boolean overMenuBtn = resumeRect.contains(mousePoint) || restartRect.contains(mousePoint) || mainMenuRect.contains(mousePoint);
            setCursor(Cursor.getPredefinedCursor(overMenuBtn ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            repaint();
            return;
        }

        hoveredColumn = getColumnAtX(mousePoint.x);
        boolean hand = hoveredColumn != -1 || pauseButtonRect.contains(mousePoint)
                || (returnChamberRect.contains(mousePoint) && engine.getShip().getFirstNumber() != null)
                || (superLaserRect.contains(mousePoint) && engine.getShip().isSuperLaserReady());

        char[] ops = {'+', '-', '*', '/'};
        String allowed = engine.getCurrentPlanet().getAllowedOperators();
        for (int i = 0; i < 4; i++) {
            if (operatorRects[i].contains(mousePoint) && allowed.indexOf(ops[i]) != -1) {
                hand = true;
            }
        }

        setCursor(Cursor.getPredefinedCursor(hand ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
    }

    private int getColumnAtX(int x) {
        if (engine.getCurrentPlanet() == null || x < GameConstants.BOARD_START_X) return -1;
        int pitch = GameConstants.BLOCK_WIDTH + GameConstants.BLOCK_GAP_X;
        int col = (x - GameConstants.BOARD_START_X) / pitch;
        int offsetInPitch = (x - GameConstants.BOARD_START_X) % pitch;
        if (col >= 0 && col < engine.getCurrentPlanet().getColumns() && offsetInPitch <= GameConstants.BLOCK_WIDTH) {
            return col;
        }
        return -1;
    }

    private void setupKeyBindings() {
        InputMap im = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();

        setFocusTraversalKeysEnabled(false);

        bindKey(im, am, KeyEvent.VK_P, "pauseP", engine::togglePause);
        bindKey(im, am, KeyEvent.VK_ESCAPE, "pauseEsc", engine::togglePause);

        bindKey(im, am, KeyEvent.VK_LEFT, "left", () -> { if (!engine.isPaused()) engine.getShip().moveLeft(); });
        bindKey(im, am, KeyEvent.VK_A, "leftA", () -> { if (!engine.isPaused()) engine.getShip().moveLeft(); });
        bindKey(im, am, KeyEvent.VK_RIGHT, "right", () -> { if (!engine.isPaused()) engine.getShip().moveRight(engine.getCurrentPlanet().getColumns()); });
        bindKey(im, am, KeyEvent.VK_D, "rightD", () -> { if (!engine.isPaused()) engine.getShip().moveRight(engine.getCurrentPlanet().getColumns()); });

        bindKey(im, am, KeyEvent.VK_SPACE, "beam", engine::handleBeamAction);
        bindKey(im, am, KeyEvent.VK_UP, "beamUp", engine::handleBeamAction);
        bindKey(im, am, KeyEvent.VK_TAB, "cycleOp", engine::cycleAllowedOperator);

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