package engine;

import model.*;
import util.BoardGenerator;
import util.GameConstants;

import java.awt.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
// Object Pooling - Procedural Content Generation - S.O.L.I.D Principles

public class GameEngine {

    public enum GameState {
        PLAYING, VICTORY, GAME_OVER
    }

    public static class Particle {

        public double x, y, vx, vy;
        public Color color;
        public int life = 25;

        public Particle(double x, double y, double vx, double vy, Color color) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.color = color;
        }
    }

    private List<List<MathBlock>> grid;
    private CollectorShip ship;
    private PlanetConfig currentPlanet;
    private OperationStats sessionStats;
    private GameState state;

    private boolean paused;
    private int score;
    private int correctOperations;
    private int wrongOperations;
    private int remainingFrames;
    private int clearedInCurrentRow;
    private int tick;
    private String statusMessage;

    private final List<Particle> particles = new ArrayList<>();
    private final Random random = new Random();

    public void startMission(PlanetConfig config) {
        this.currentPlanet = config;
        this.grid = BoardGenerator.generateSolvableBoard(config);
        this.ship = new CollectorShip(config.getColumns() / 2);
        this.sessionStats = new OperationStats();
        this.state = GameState.PLAYING;
        this.paused = false;
        this.score = 0;
        this.correctOperations = 0;
        this.wrongOperations = 0;
        this.remainingFrames = config.getTimeLimitSeconds() * GameConstants.FPS;
        this.clearedInCurrentRow = 0;
        this.tick = 0;
        this.particles.clear();
        ensurePlayableBoard();
        setStatus("Mission Started: " + config.getName() + "! Move mouse to aim & click to grab.");
    }

    public void togglePause() {
        if (state == GameState.PLAYING) {
            this.paused = !this.paused;
        }
    }

    public boolean isPaused() {
        return paused;
    }

    public void update() {
        if (state != GameState.PLAYING || paused) {
            return;
        }

        tick++;
        ship.updatePosition();
        remainingFrames--;

        if (remainingFrames <= 0) {
            remainingFrames = 0;
            state = GameState.VICTORY;
            setStatus("TIME'S UP! Mission Complete! Final Score: " + score);
            return;
        }

        for (int c = 0; c < grid.size(); c++) {
            List<MathBlock> colBlocks = grid.get(c);
            for (int r = 0; r < colBlocks.size(); r++) {
                MathBlock b = colBlocks.get(r);
                b.setRow(r);
                b.setCol(c);
                double targetX = GameConstants.BOARD_START_X + c * (GameConstants.BLOCK_WIDTH + GameConstants.BLOCK_GAP_X);
                double targetY = 35 + r * (GameConstants.BLOCK_HEIGHT + GameConstants.BLOCK_GAP_Y);
                b.setX(targetX);
                b.setY(targetY);
            }
        }

        Iterator<Particle> it = particles.iterator();
        while (it.hasNext()) {
            Particle p = it.next();
            p.x += p.vx;
            p.y += p.vy;
            p.life--;
            if (p.life <= 0) {
                it.remove();
            }
        }
    }

    public void handleBeamAction() {
        if (state != GameState.PLAYING || paused) {
            return;
        }

        int col = ship.getCurrentColumn();
        List<MathBlock> colBlocks = grid.get(col);

        if (ship.getFirstNumber() == null) {
            if (colBlocks.isEmpty()) {
                setStatus("This column is empty!");
                return;
            }
            MathBlock bottom = colBlocks.get(colBlocks.size() - 1);
            if (!bottom.canBeGrabbed()) {
                setStatus("Ice block is frozen! Grab from a neighbor column or melt it with the right answer.");
                return;
            }
            colBlocks.remove(colBlocks.size() - 1);
            int firstVal = bottom.getValue();
            ship.grabFirstNumber(firstVal, bottom.getColor());
            meltAdjacentIce(col);

            String allowed = currentPlanet.getAllowedOperators();
            if (allowed.length() == 1) {
                ship.setOperator(allowed.charAt(0));
                setStatus("1st Number: " + firstVal + " (" + allowed.charAt(0) + ") -> Now grab the 2nd number!");
            } else {
                setStatus("1st Number: " + firstVal + " -> Click or press [1]+ [2]- [3]* [4]/ (or TAB)");
            }
            return;
        }

        if (ship.getSelectedOperator() != null && ship.getProjectileValue() == null) {
            if (colBlocks.isEmpty()) {
                setStatus("Pick a non-empty column for the 2nd number!");
                return;
            }
            MathBlock bottom = colBlocks.get(colBlocks.size() - 1);
            if (!bottom.canBeGrabbed()) {
                setStatus("Ice block is frozen! Melt it first.");
                return;
            }
            char op = ship.getSelectedOperator();
            boolean validMath = ship.grabSecondAndCompute(bottom.getValue(), bottom.getColor());
            if (!validMath) {
                setStatus(ship.getFirstNumber() + " is not evenly divisible by " + bottom.getValue() + "!");
                return;
            }
            colBlocks.remove(colBlocks.size() - 1);
            meltAdjacentIce(col);
            sessionStats.increment(op);
            setStatus("Equation ready: " + ship.getChamberDisplay() + " -> Solve it and shoot the matching block!");
            return;
        }

        if (ship.getProjectileValue() != null) {
            if (colBlocks.isEmpty()) {
                setStatus("Target column is empty!");
                return;
            }
            MathBlock target = colBlocks.get(colBlocks.size() - 1);
            int projVal = ship.getProjectileValue();

            if (target instanceof IceBlock && ((IceBlock) target).isFrozen()) {
                if (target.matches(projVal)) {
                    ((IceBlock) target).melt();
                    ship.resetChamber();
                    correctOperations++;
                    addScore(150);
                    spawnParticles(target.getX() + 55, target.getY() + 25, Color.CYAN);
                    setStatus("CORRECT! Ice block (" + target.getValue() + ") melted (+" + scalePoints(150) + " Pts)!");
                    ensurePlayableBoard();
                } else {
                    wrongOperations++;
                    applyPenalty(50, 5);
                    setStatus("WRONG ANSWER! Ice did not melt (-50 Pts, -5s).");
                }
                return;
            }

            if (target.matches(projVal)) {
                colBlocks.remove(colBlocks.size() - 1);
                target.onDestroy(this);
                ship.resetChamber();
                correctOperations++;
                ship.addComboCharge(35);
                meltAdjacentIce(col);
                registerClearedBlocks(3);
                setStatus("GREAT SHOT! Answer = " + projVal + " (+" + scalePoints(100) + " Pts)");
                ensurePlayableBoard();
            } else {
                wrongOperations++;
                applyPenalty(50, 5);
                setStatus("WRONG ANSWER! Target is not " + target.getValue() + " (-50 Pts, -5s).");
            }
        } else {
            setStatus("Pick an operator first: Click or press [1]+ [2]- [3]* [4]/");
        }
    }

    public void handleOperatorSelection(char op) {
        if (state != GameState.PLAYING || paused) {
            return;
        }
        if (ship.getFirstNumber() == null) {
            setStatus("Grab the 1st number first!");
            return;
        }
        if (ship.getProjectileValue() != null) {
            setStatus("Equation already built (" + ship.getChamberDisplay() + "), shoot the target!");
            return;
        }
        if (currentPlanet.getAllowedOperators().indexOf(op) == -1) {
            setStatus("Operator '" + op + "' is locked on this planet! Allowed: [ " + currentPlanet.getAllowedOperators() + " ]");
            return;
        }
        if (ship.setOperator(op)) {
            setStatus("Operator selected: " + ship.getFirstNumber() + " " + op + " ? -> Now grab the 2nd number!");
        }
    }

    public void cycleAllowedOperator() {
        if (state != GameState.PLAYING || paused || ship.getFirstNumber() == null || ship.getProjectileValue() != null) {
            return;
        }
        String allowed = currentPlanet.getAllowedOperators();
        Character current = ship.getSelectedOperator();
        int idx = (current == null) ? -1 : allowed.indexOf(current);
        char nextOp = allowed.charAt((idx + 1) % allowed.length());
        handleOperatorSelection(nextOp);
    }

    private void applyPenalty(int scorePenalty, int secPenalty) {
        score = Math.max(0, score - scorePenalty);
        remainingFrames = Math.max(0, remainingFrames - secPenalty * GameConstants.FPS);
        ship.resetCombo();
    }

    private void registerClearedBlocks(int count) {
        clearedInCurrentRow += count;
        int cols = currentPlanet.getColumns();

        while (clearedInCurrentRow >= cols) {
            clearedInCurrentRow -= cols;
            addScore(300);
            insertNewTopRow();
            setStatus("ROW CLEARED! +" + scalePoints(300) + " Bonus & New Row Added!");
        }

        if (getRemainingBlockCount() <= 3) {
            insertNewTopRow();
        }
    }

    private boolean insertNewTopRow() {
        for (List<MathBlock> col : grid) {
            if (col.size() >= GameConstants.MAX_COLUMN_ROWS) {
                return false;
            }
        }
        List<MathBlock> newRow = BoardGenerator.generateSingleRow(currentPlanet, 0);
        for (int c = 0; c < grid.size(); c++) {
            grid.get(c).add(0, newRow.get(c));
            for (int r = 0; r < grid.get(c).size(); r++) {
                grid.get(c).get(r).setRow(r);
                grid.get(c).get(r).setCol(c);
            }
        }
        return true;
    }

    private void ensurePlayableBoard() {
        if (ship.getFirstNumber() != null || ship.isSuperLaserReady()) {
            return;
        }
        if (hasValidMove()) {
            return;
        }
        if (insertNewTopRow() && hasValidMove()) {
            setStatus("No valid moves left — Reinforcement row deployed!");
            return;
        }
        for (int c = 0; c < grid.size(); c++) {
            List<MathBlock> col = grid.get(c);
            if (!col.isEmpty()) {
                int lastIdx = col.size() - 1;
                MathBlock b = col.get(lastIdx);
                if (b.canBeGrabbed()) {
                    col.set(lastIdx, new JokerBlock(b.getValue(), lastIdx, c));
                    setStatus("Board unstuck — Joker block deployed!");
                    return;
                }
            }
        }
    }

    private boolean hasValidMove() {
        List<Integer> grabCols = new ArrayList<>();
        List<Integer> grabVals = new ArrayList<>();

        for (int c = 0; c < grid.size(); c++) {
            List<MathBlock> col = grid.get(c);
            if (!col.isEmpty()) {
                MathBlock bottom = col.get(col.size() - 1);
                if (bottom.canBeGrabbed()) {
                    grabCols.add(c);
                    grabVals.add(bottom.getValue());
                }
            }
        }

        if (grabCols.size() < 2) {
            return false;
        }

        String ops = currentPlanet.getAllowedOperators();
        for (int i = 0; i < grabCols.size(); i++) {
            for (int j = 0; j < grabCols.size(); j++) {
                if (i == j) {
                    continue;
                }
                int c1 = grabCols.get(i);
                int c2 = grabCols.get(j);
                int a = grabVals.get(i);
                int b = grabVals.get(j);

                for (int k = 0; k < ops.length(); k++) {
                    char op = ops.charAt(k);
                    Integer res = computeOp(a, b, op);
                    if (res == null) {
                        continue;
                    }

                    for (int tc = 0; tc < grid.size(); tc++) {
                        List<MathBlock> tCol = grid.get(tc);
                        int removeCount = (tc == c1 || tc == c2) ? 1 : 0;
                        int targetIdx = tCol.size() - 1 - removeCount;
                        if (targetIdx >= 0) {
                            MathBlock target = tCol.get(targetIdx);
                            if (target.matches(res)) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    private Integer computeOp(int a, int b, char op) {
        switch (op) {
            case '+':
                return a + b;
            case '-':
                return a - b;
            case '*':
                return a * b;
            case '/':
                if (b == 0 || a % b != 0) {
                    return null;
                }
                return a / b;
            default:
                return null;
        }
    }

    public void clearChamberWithPenalty() {
        if (state != GameState.PLAYING || paused || ship.getFirstNumber() == null) {
            return;
        }

        int col = ship.getCurrentColumn();
        Color firstColor = ship.getFirstBlockColor() != null ? ship.getFirstBlockColor() : new Color(52, 152, 219);
        grid.get(col).add(new NormalBlock(ship.getFirstNumber(), grid.get(col).size(), col, firstColor));

        if (ship.getSecondNumber() != null) {
            int nextCol = (col + 1) % grid.size();
            Color secondColor = ship.getSecondBlockColor() != null ? ship.getSecondBlockColor() : new Color(46, 204, 113);
            grid.get(nextCol).add(new NormalBlock(ship.getSecondNumber(), grid.get(nextCol).size(), nextCol, secondColor));
        }

        ship.resetChamber();
        applyPenalty(30, 4);
        setStatus("Chamber numbers returned to board (-30 Pts, -4s).");
        ensurePlayableBoard();
    }

    public void fireSuperLaser() {
        if (state != GameState.PLAYING || paused || !ship.isSuperLaserReady()) {
            return;
        }

        int targetColIndex = ship.getCurrentColumn();
        List<MathBlock> targetCol = grid.get(targetColIndex);

        if (targetCol.isEmpty()) {
            setStatus("Current column is empty! Move ship to a column with blocks.");
            return;
        }

        int destroyed = targetCol.size();
        for (MathBlock b : targetCol) {
            spawnParticles(b.getX() + 55, b.getY() + 25, Color.MAGENTA);
            addScore(100);
        }
        targetCol.clear();
        ship.triggerSuperLaserEffect();
        ship.resetCombo();
        registerClearedBlocks(destroyed);
        setStatus("SUPER LASER FIRED! Column " + (targetColIndex + 1) + " cleared!");
        ensurePlayableBoard();
    }

    public void triggerExplosion(int row, int col) {
        int[] dCols = {-1, 1};
        int exploded = 0;
        for (int dc : dCols) {
            int nc = col + dc;
            if (nc >= 0 && nc < grid.size() && !grid.get(nc).isEmpty()) {
                int targetRow = Math.min(row, grid.get(nc).size() - 1);
                MathBlock removed = grid.get(nc).remove(targetRow);
                for (int r = 0; r < grid.get(nc).size(); r++) {
                    grid.get(nc).get(r).setRow(r);
                }
                spawnParticles(removed.getX() + 55, removed.getY() + 25, Color.ORANGE);
                addScore(100);

                if (!(removed instanceof BombBlock)) {
                    removed.onDestroy(this);
                }
                exploded++;
            }
        }
        if (exploded > 0) {
            registerClearedBlocks(exploded);
        }
    }

    private void meltAdjacentIce(int col) {
        int[] dCols = {-1, 1};
        for (int dc : dCols) {
            int nc = col + dc;
            if (nc >= 0 && nc < grid.size()) {
                List<MathBlock> neighborCol = grid.get(nc);
                if (!neighborCol.isEmpty()) {
                    MathBlock bottomBlock = neighborCol.get(neighborCol.size() - 1);
                    if (bottomBlock instanceof IceBlock && ((IceBlock) bottomBlock).isFrozen()) {
                        ((IceBlock) bottomBlock).melt();
                        spawnParticles(bottomBlock.getX() + 55, bottomBlock.getY() + 25, Color.CYAN);
                    }
                }
            }
        }
    }

    public int getRemainingBlockCount() {
        int total = 0;
        for (List<MathBlock> col : grid) {
            total += col.size();
        }
        return total;
    }

    public void spawnParticles(double x, double y, Color color) {
        for (int i = 0; i < 12; i++) {
            double vx = (random.nextDouble() - 0.5) * 8;
            double vy = (random.nextDouble() - 0.5) * 8;
            particles.add(new Particle(x, y, vx, vy, color));
        }
    }

    private int scalePoints(int basePoints) {
        double multiplier = (currentPlanet != null) ? currentPlanet.getScoreMultiplier() : 1.0;
        return (int) Math.round(basePoints * multiplier);
    }

    public void addScore(int points) {
        this.score += scalePoints(points);
    }

    private void setStatus(String msg) {
        this.statusMessage = msg;
    }

    public List<List<MathBlock>> getGrid() {
        return grid;
    }

    public CollectorShip getShip() {
        return ship;
    }

    public PlanetConfig getCurrentPlanet() {
        return currentPlanet;
    }

    public OperationStats getSessionStats() {
        return sessionStats;
    }

    public GameState getState() {
        return state;
    }

    public int getScore() {
        return score;
    }

    public int getCorrectOperations() {
        return correctOperations;
    }

    public int getWrongOperations() {
        return wrongOperations;
    }

    public int getRemainingMoves() {
        return (int) Math.ceil(remainingFrames / (double) GameConstants.FPS);
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public List<Particle> getParticles() {
        return particles;
    }

    public int getTick() {
        return tick;
    }
}
