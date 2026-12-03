
package model;

import util.GameConstants;
import java.awt.*;

public class CollectorShip {
    private int currentColumn;
    private double x;
    private double y;

    private Integer firstNumber;
    private Character selectedOperator;
    private Integer projectileValue;

    private int comboCharge; // 0 - 100
    private boolean beamActive;
    private int beamTimer;

    public CollectorShip(int startCol) {
        this.currentColumn = startCol;
        this.y = GameConstants.SHIP_Y;
        updateTargetX();
        resetChamber();
    }

    public void moveLeft() {
        if (currentColumn > 0) {
            currentColumn--;
        }
    }

    public void moveRight(int maxCols) {
        if (currentColumn < maxCols - 1) {
            currentColumn++;
        }
    }

    public void updatePosition() {
        double targetX = GameConstants.BOARD_START_X +
                currentColumn * (GameConstants.BLOCK_WIDTH + GameConstants.BLOCK_GAP_X) +
                (GameConstants.BLOCK_WIDTH / 2.0);
        this.x += (targetX - this.x) * 0.35; // Yumuşak kayma
        if (beamTimer > 0) {
            beamTimer--;
            if (beamTimer == 0) beamActive = false;
        }
    }

    private void updateTargetX() {
        this.x = GameConstants.BOARD_START_X +
                currentColumn * (GameConstants.BLOCK_WIDTH + GameConstants.BLOCK_GAP_X) +
                (GameConstants.BLOCK_WIDTH / 2.0);
    }

    public void triggerBeamEffect() {
        this.beamActive = true;
        this.beamTimer = 8;
    }

    public void grabFirstNumber(int number) {
        this.firstNumber = number;
        this.selectedOperator = null;
        this.projectileValue = null;
        triggerBeamEffect();
    }

    public boolean setOperator(char op) {
        if (firstNumber != null && projectileValue == null) {
            this.selectedOperator = op;
            return true;
        }
        return false;
    }

    public boolean grabSecondAndCompute(int secondNumber) {
        if (firstNumber == null || selectedOperator == null) return false;

        int result;
        switch (selectedOperator) {
            case '+':
                result = firstNumber + secondNumber;
                break;
            case '-':
                result = firstNumber - secondNumber;
                break;
            case '*':
                result = firstNumber * secondNumber;
                break;
            case '/':
                if (secondNumber == 0 || firstNumber % secondNumber != 0) {
                    return false; // Sıfıra bölme veya tam bölünmeme engeli
                }
                result = firstNumber / secondNumber;
                break;
            default:
                return false;
        }
        this.projectileValue = result;
        triggerBeamEffect();
        return true;
    }

    public void resetChamber() {
        this.firstNumber = null;
        this.selectedOperator = null;
        this.projectileValue = null;
    }

    public void addComboCharge(int amount) {
        this.comboCharge = Math.min(100, this.comboCharge + amount);
    }

    public void resetCombo() {
        this.comboCharge = 0;
    }

    public boolean isSuperLaserReady() {
        return comboCharge >= 100;
    }

    public String getChamberDisplay() {
        if (projectileValue != null) {
            return "[" + projectileValue + "]";
        }
        if (firstNumber != null && selectedOperator != null) {
            return firstNumber + " " + selectedOperator + " ?";
        }
        if (firstNumber != null) {
            return firstNumber + " (OP?)";
        }
        return "HAZIR";
    }

    public void draw(Graphics2D g2d) {
        int ix = (int) x;
        int iy = (int) y;

        // Manyetik çekim ışını
        if (beamActive) {
            g2d.setColor(new Color(0, 255, 255, 90));
            g2d.fillRect(ix - 18, 60, 36, iy - 60);
        }

        // Gemi gövdesi
        g2d.setColor(new Color(236, 240, 241));
        int[] px = {ix, ix - 32, ix + 32};
        int[] py = {iy - 22, iy + 24, iy + 24};
        g2d.fillPolygon(px, py, 3);

        // Mıknatıs uçları
        g2d.setColor(new Color(231, 76, 60));
        g2d.fillRect(ix - 24, iy - 16, 10, 14);
        g2d.fillRect(ix + 14, iy - 16, 10, 14);

        // Hazne göstergesi
        String display = getChamberDisplay();
        g2d.setFont(new Font("Monospaced", Font.BOLD, 14));
        FontMetrics fm = g2d.getFontMetrics();
        int boxW = Math.max(76, fm.stringWidth(display) + 16);
        g2d.setColor(new Color(20, 30, 48, 220));
        g2d.fillRoundRect(ix - boxW / 2, iy + 28, boxW, 24, 8, 8);
        g2d.setColor(projectileValue != null ? Color.GREEN : Color.CYAN);
        g2d.drawRoundRect(ix - boxW / 2, iy + 28, boxW, 24, 8, 8);
        g2d.drawString(display, ix - fm.stringWidth(display) / 2, iy + 45);
    }

    public int getCurrentColumn() { return currentColumn; }
    public Integer getFirstNumber() { return firstNumber; }
    public Character getSelectedOperator() { return selectedOperator; }
    public Integer getProjectileValue() { return projectileValue; }
    public int getComboCharge() { return comboCharge; }
}
