
package engine;

import model.*;
import util.BoardGenerator;
import util.GameConstants;

import java.awt.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class GameEngine {
    public enum GameState { PLAYING, VICTORY, GAME_OVER }

    public static class Particle {
        public double x, y, vx, vy;
        public Color color;
        public int life = 25;

        public Particle(double x, double y, double vx, double vy, Color color) {
            this.x = x; this.y = y; this.vx = vx; this.vy = vy; this.color = color;
        }
    }

    private List<List<MathBlock>> grid;
    private CollectorShip ship;
    private PlanetConfig currentPlanet;
    private OperationStats sessionStats;
    private GameState state;

    private int score;
    private int remainingMoves;
    private double descentOffset;
    private String statusMessage;
    private int statusTimer;

    private final List<Particle> particles = new ArrayList<>();
    private final Random random = new Random();

    public void startMission(PlanetConfig config) {
        this.currentPlanet = config;
        this.grid = BoardGenerator.generateSolvableBoard(config);
        this.ship = new CollectorShip(config.getColumns() / 2);
        this.sessionStats = new OperationStats();
        this.state = GameState.PLAYING;
        this.score = 0;
        this.remainingMoves = config.getMoveLimit();
        this.descentOffset = 0;
        this.particles.clear();
        setStatus("Görev Başladı: " + config.getName() + "!");
    }

    public void update() {
        if (state != GameState.PLAYING) return;

        ship.updatePosition();
        descentOffset += currentPlanet.getDescentSpeed();

        if (statusTimer > 0) statusTimer--;

        // Blok konumlarını güncelle ve tehlike çizgisini kontrol et
        for (int c = 0; c < grid.size(); c++) {
            List<MathBlock> colBlocks = grid.get(c);
            for (int r = 0; r < colBlocks.size(); r++) {
                MathBlock b = colBlocks.get(r);
                b.setRow(r);
                b.setCol(c);
                double targetY = 30 + descentOffset + r * (GameConstants.BLOCK_HEIGHT + GameConstants.BLOCK_GAP_Y);
                b.setY(targetY);

                if (targetY + GameConstants.BLOCK_HEIGHT >= GameConstants.DANGER_LINE_Y) {
                    state = GameState.GAME_OVER;
                    setStatus("TEHLİKE ÇİZGİSİ AŞILDI!");
                    return;
                }
            }
        }

        // Parçacık efektlerini güncelle
        Iterator<Particle> it = particles.iterator();
        while (it.hasNext()) {
            Particle p = it.next();
            p.x += p.vx;
            p.y += p.vy;
            p.life--;
            if (p.life <= 0) it.remove();
        }

        checkWinLossConditions();
    }

    public void handleBeamAction() {
        if (state != GameState.PLAYING) return;

        int col = ship.getCurrentColumn();
        List<MathBlock> colBlocks = grid.get(col);

        // 1. Aşama: İlk sayıyı çek
        if (ship.getFirstNumber() == null) {
            if (colBlocks.isEmpty()) {
                setStatus("Bu sütun boş!");
                return;
            }
            MathBlock bottom = colBlocks.get(colBlocks.size() - 1);
            if (!bottom.canBeGrabbed()) {
                setStatus("Buz bloğu çekilemez! Önce yan sütunda işlem yap.");
                return;
            }
            colBlocks.remove(colBlocks.size() - 1);
            ship.grabFirstNumber(bottom.getValue());
            setStatus("1. Sayı alındı: " + bottom.getValue() + " -> Operatör seç (+ - * /)");
            return;
        }

        // 2. Aşama: İkinci sayıyı çek ve hesapla
        if (ship.getSelectedOperator() != null && ship.getProjectileValue() == null) {
            if (colBlocks.isEmpty()) {
                setStatus("2. sayı için dolu bir sütun seç!");
                return;
            }
            MathBlock bottom = colBlocks.get(colBlocks.size() - 1);
            if (!bottom.canBeGrabbed()) {
                setStatus("Buz bloğu çekilemez!");
                return;
            }
            char op = ship.getSelectedOperator();
            boolean validMath = ship.grabSecondAndCompute(bottom.getValue());
            if (!validMath) {
                setStatus("Geçersiz bölme işlemi! Başka sayı seç.");
                return;
            }
            colBlocks.remove(colBlocks.size() - 1);
            sessionStats.increment(op);
            setStatus("Mermi hazır: [" + ship.getProjectileValue() + "] -> Eşleşen hedefe ateş et!");
            return;
        }

        // 3. Aşama: Hesaplanan mermiyi hedef bloğa ateşle
        if (ship.getProjectileValue() != null) {
            if (colBlocks.isEmpty()) {
                setStatus("Hedef sütun boş!");
                return;
            }
            MathBlock target = colBlocks.get(colBlocks.size() - 1);
            int projVal = ship.getProjectileValue();

            if (target.matches(projVal)) {
                colBlocks.remove(colBlocks.size() - 1);
                target.onDestroy(this);
                ship.resetChamber();
                ship.addComboCharge(35);
                meltAdjacentIce(col);
                setStatus("TAM İSABET! 3 blok temizlendi.");
                checkWinLossConditions();
            } else {
                remainingMoves--;
                ship.resetCombo();
                setStatus("YANLIŞ HEDEF (" + projVal + " != " + target.getValue() + ")! -1 Hamle.");
                checkWinLossConditions();
            }
        } else {
            setStatus("Önce operatör seçmelisin (+, -, *, /)");
        }
    }

    public void handleOperatorSelection(char op) {
        if (state != GameState.PLAYING) return;
        if (currentPlanet.getAllowedOperators().indexOf(op) == -1) {
            setStatus("Bu gezegende '" + op + "' operatörü kilitli!");
            return;
        }
        if (ship.setOperator(op)) {
            setStatus("Operatör seçildi: " + ship.getFirstNumber() + " " + op + " ?");
        }
    }

    public void clearChamberWithPenalty() {
        if (state != GameState.PLAYING || ship.getFirstNumber() == null) return;
        // Haznedeki sayıları tahtaya geri bırakır ve 1 hamle keser
        int col = ship.getCurrentColumn();
        grid.get(col).add(new NormalBlock(ship.getFirstNumber(), grid.get(col).size(), col, Color.LIGHT_GRAY));
        ship.resetChamber();
        remainingMoves--;
        setStatus("Hazne boşaltıldı (-1 Hamle).");
        checkWinLossConditions();
    }

    public void fireSuperLaser() {
        if (state != GameState.PLAYING || !ship.isSuperLaserReady()) return;

        int tallestCol = -1;
        int maxCount = 0;
        for (int c = 0; c < grid.size(); c++) {
            if (grid.get(c).size() > maxCount) {
                maxCount = grid.get(c).size();
                tallestCol = c;
            }
        }

        if (tallestCol != -1) {
            List<MathBlock> targetCol = grid.get(tallestCol);
            for (MathBlock b : targetCol) {
                spawnParticles(b.getX() + 40, b.getY() + 20, Color.MAGENTA);
                addScore(100);
            }
            targetCol.clear();
            ship.resetCombo();
            setStatus("SUPER LASER ATEŞLENDİ! En uzun sütun yok edildi!");
            checkWinLossConditions();
        }
    }

    public void triggerExplosion(int row, int col) {
        int[] dCols = {-1, 1};
        for (int dc : dCols) {
            int nc = col + dc;
            if (nc >= 0 && nc < grid.size() && !grid.get(nc).isEmpty()) {
                int targetRow = Math.min(row, grid.get(nc).size() - 1);
                MathBlock removed = grid.get(nc).remove(targetRow);
                spawnParticles(removed.getX() + 40, removed.getY() + 20, Color.ORANGE);
                addScore(100);
            }
        }
    }

    private void meltAdjacentIce(int col) {
        int[] dCols = {-1, 1};
        for (int dc : dCols) {
            int nc = col + dc;
            if (nc >= 0 && nc < grid.size()) {
                for (MathBlock b : grid.get(nc)) {
                    if (b instanceof IceBlock) {
                        ((IceBlock) b).melt();
                    }
                }
            }
        }
    }

    private void checkWinLossConditions() {
        int remaining = getRemainingBlockCount();
        if (remaining == 0 && ship.getFirstNumber() == null) {
            score += remainingMoves * 250; // Kullanılmayan hamle bonusu
            state = GameState.VICTORY;
            setStatus("GÖREV BAŞARILI! Bonus: +" + (remainingMoves * 250));
            return;
        }
        if (remainingMoves <= 0 && remaining > 0) {
            state = GameState.GAME_OVER;
            setStatus("HAMLE HAKKI BİTTİ!");
        }
    }

    public int getRemainingBlockCount() {
        int total = 0;
        for (List<MathBlock> col : grid) total += col.size();
        return total;
    }

    public void spawnParticles(double x, double y, Color color) {
        for (int i = 0; i < 12; i++) {
            double vx = (random.nextDouble() - 0.5) * 8;
            double vy = (random.nextDouble() - 0.5) * 8;
            particles.add(new Particle(x, y, vx, vy, color));
        }
    }

    public void addScore(int points) { this.score += points; }
    private void setStatus(String msg) { this.statusMessage = msg; this.statusTimer = 180; }

    public List<List<MathBlock>> getGrid() { return grid; }
    public CollectorShip getShip() { return ship; }
    public PlanetConfig getCurrentPlanet() { return currentPlanet; }
    public OperationStats getSessionStats() { return sessionStats; }
    public GameState getState() { return state; }
    public int getScore() { return score; }
    public int getRemainingMoves() { return remainingMoves; }
    public String getStatusMessage() { return statusMessage; }
    public List<Particle> getParticles() { return particles; }
}
