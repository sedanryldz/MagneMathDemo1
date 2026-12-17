package model;

import util.GameConstants;
import util.SpaceArtRenderer;
import java.awt.*;

public class CollectorShip {

    private int currentColumn;
    private double x;
    private double y;

    private Integer firstNumber;
    private Color firstBlockColor;
    private Character selectedOperator;
    private Integer secondNumber;
    private Color secondBlockColor;
    private Integer projectileValue;

    private int comboCharge;
    private boolean beamActive;
    private boolean superLaserBeam;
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

    public void setColumn(int col, int maxCols) {
        if (col >= 0 && col < maxCols) {
            this.currentColumn = col;
        }
    }

    public void updatePosition() {
        double targetX = GameConstants.BOARD_START_X
                + currentColumn * (GameConstants.BLOCK_WIDTH + GameConstants.BLOCK_GAP_X)
                + (GameConstants.BLOCK_WIDTH / 2.0);
        this.x += (targetX - this.x) * 0.45;
        if (beamTimer > 0) {
            beamTimer--;
            if (beamTimer == 0) {
                beamActive = false;
                superLaserBeam = false;
            }
        }
    }

    private void updateTargetX() {
        this.x = GameConstants.BOARD_START_X
                + currentColumn * (GameConstants.BLOCK_WIDTH + GameConstants.BLOCK_GAP_X)
                + (GameConstants.BLOCK_WIDTH / 2.0);
    }

    public void triggerBeamEffect() {
        this.beamActive = true;
        this.superLaserBeam = false;
        this.beamTimer = 8;
    }

    public void triggerSuperLaserEffect() {
        this.beamActive = true;
        this.superLaserBeam = true;
        this.beamTimer = 14;
    }

    public void grabFirstNumber(int number) {
        grabFirstNumber(number, new Color(52, 152, 219));
    }

    public void grabFirstNumber(int number, Color blockColor) {
        this.firstNumber = number;
        this.firstBlockColor = blockColor != null ? blockColor : new Color(52, 152, 219);
        this.selectedOperator = null;
        this.secondNumber = null;
        this.secondBlockColor = null;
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
        return grabSecondAndCompute(secondNumber, new Color(46, 204, 113));
    }

    public boolean grabSecondAndCompute(int secondNumber, Color blockColor) {
        if (firstNumber == null || selectedOperator == null) {
            return false;
        }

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
                    return false;
                }
                result = firstNumber / secondNumber;
                break;
            default:
                return false;
        }
        this.secondNumber = secondNumber;
        this.secondBlockColor = blockColor != null ? blockColor : new Color(46, 204, 113);
        this.projectileValue = result;
        triggerBeamEffect();
        return true;
    }

    public void resetChamber() {
        this.firstNumber = null;
        this.firstBlockColor = null;
        this.selectedOperator = null;
        this.secondNumber = null;
        this.secondBlockColor = null;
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

    private String formatOp(char op) {
        if (op == '*') {
            return "×";
        }
        if (op == '/') {
            return "÷";
        }
        return String.valueOf(op);
    }

    public String getChamberDisplay() {
        if (projectileValue != null && secondNumber != null && selectedOperator != null) {
            return firstNumber + " " + formatOp(selectedOperator) + " " + secondNumber + " = ?";
        }
        if (firstNumber != null && selectedOperator != null) {
            return firstNumber + " " + formatOp(selectedOperator) + " ?";
        }
        if (firstNumber != null) {
            return firstNumber + "  [PICK OP]";
        }
        return "READY [CLICK/SPACE]";
    }

    public void draw(Graphics2D g2d) {
        int ix = (int) x;
        int iy = (int) y;

        g2d.setColor(projectileValue != null ? new Color(46, 204, 113, 75) : new Color(0, 229, 255, 45));
        g2d.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{6}, 0));
        g2d.drawLine(ix, 35, ix, iy - 25);
        g2d.setStroke(new BasicStroke(1f));

        if (beamActive) {
            if (superLaserBeam) {
                g2d.setColor(new Color(255, 0, 255, 130));
                g2d.fillRect(ix - 34, 30, 68, iy - 30);
                g2d.setColor(new Color(255, 255, 255, 180));
                g2d.fillRect(ix - 12, 30, 24, iy - 30);
            } else {
                g2d.setColor(new Color(0, 255, 255, 95));
                g2d.fillRect(ix - 20, 35, 40, iy - 35);
            }
        }

        g2d.setColor(new Color(243, 156, 18));
        int[] fx = {ix - 12, ix + 12, ix};
        int[] fy = {iy + 22, iy + 22, iy + 31};
        g2d.fillPolygon(fx, fy, 3);

        g2d.setColor(new Color(236, 240, 241));
        int[] px = {ix, ix - 38, ix + 38};
        int[] py = {iy - 24, iy + 22, iy + 22};
        g2d.fillPolygon(px, py, 3);

        g2d.setColor(new Color(231, 76, 60));
        g2d.fillRect(ix - 28, iy - 16, 10, 15);
        g2d.fillRect(ix + 18, iy - 16, 10, 15);

        SpaceArtRenderer.drawOperationBadge(g2d, selectedOperator, ix, iy + 5, 13);


        if (firstNumber != null) {
            int stackY = iy - 58;
            drawStackedBlock(g2d, ix, stackY, firstNumber, firstBlockColor);

            int opBadgeX = ix + 52; 
            int opBadgeY;

            if (secondNumber != null) {
                int secondBlockY = stackY - 32;
                drawStackedBlock(g2d, ix, secondBlockY, secondNumber, secondBlockColor);

                opBadgeY = secondBlockY + 30;
                SpaceArtRenderer.drawOperationBadge(g2d, selectedOperator, opBadgeX, opBadgeY, 14);

                int eqY = secondBlockY - 26;
                g2d.setColor(new Color(15, 23, 42, 235));
                g2d.fillRoundRect(ix - 28, eqY, 56, 22, 8, 8);
                g2d.setColor(new Color(46, 204, 113));
                g2d.setStroke(new BasicStroke(2f));
                g2d.drawRoundRect(ix - 28, eqY, 56, 22, 8, 8);
                g2d.setFont(new Font("Monospaced", Font.BOLD, 14));
                g2d.drawString("= ?", ix - 13, eqY + 16);
            } else {
                opBadgeY = stackY + 14;
                SpaceArtRenderer.drawOperationBadge(g2d, selectedOperator, opBadgeX, opBadgeY, 14);
            }
        }

        String display = getChamberDisplay();
        g2d.setFont(new Font("Monospaced", Font.BOLD, 14));
        FontMetrics fm = g2d.getFontMetrics();
        int boxW = Math.max(134, fm.stringWidth(display) + 20);
        g2d.setColor(new Color(15, 23, 42, 235));
        g2d.fillRoundRect(ix - boxW / 2, iy + 32, boxW, 26, 10, 10);
        g2d.setColor(projectileValue != null ? new Color(46, 204, 113) : Color.CYAN);
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawRoundRect(ix - boxW / 2, iy + 32, boxW, 26, 10, 10);
        g2d.drawString(display, ix - fm.stringWidth(display) / 2, iy + 50);
    }

    private void drawStackedBlock(Graphics2D g2d, int cx, int topY, int value, Color fillColor) {
        int w = 72;
        int h = 28;
        int bx = cx - w / 2;

        g2d.setColor(fillColor != null ? fillColor : new Color(52, 152, 219));
        g2d.fillRoundRect(bx, topY, w, h, 8, 8);

        g2d.setColor(new Color(255, 255, 255, 70));
        g2d.fillRoundRect(bx + 2, topY + 2, w - 4, h / 2 - 2, 6, 6);

        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawRoundRect(bx, topY, w, h, 8, 8);

        String txt = String.valueOf(value);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 16));
        FontMetrics fm = g2d.getFontMetrics();
        g2d.drawString(txt, cx - fm.stringWidth(txt) / 2, topY + ((h - fm.getHeight()) / 2) + fm.getAscent());
    }

    public int getCurrentColumn() {
        return currentColumn;
    }

    public Integer getFirstNumber() {
        return firstNumber;
    }

    public Color getFirstBlockColor() {
        return firstBlockColor;
    }

    public Character getSelectedOperator() {
        return selectedOperator;
    }

    public Integer getSecondNumber() {
        return secondNumber;
    }

    public Color getSecondBlockColor() {
        return secondBlockColor;
    }

    public Integer getProjectileValue() {
        return projectileValue;
    }

    public int getComboCharge() {
        return comboCharge;
    }
}
