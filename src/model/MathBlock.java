
package model;

import engine.GameEngine;
import util.GameConstants;
import java.awt.*;
public abstract class MathBlock {
    protected int value;
    protected int row;
    protected int col;
    protected double x;
    protected double y;
    protected Color color;
    protected boolean destroyed;

    public MathBlock(int value, int row, int col, Color color) {
        this.value = value;
        this.row = row;
        this.col = col;
        this.color = color;
        this.destroyed = false;
        this.x = GameConstants.BOARD_START_X + col * (GameConstants.BLOCK_WIDTH + GameConstants.BLOCK_GAP_X);
        this.y = 40 + row * (GameConstants.BLOCK_HEIGHT + GameConstants.BLOCK_GAP_Y);
    }

    public boolean canBeGrabbed() {
        return true;
    }

    public boolean matches(int projectileValue) {
        return this.value == projectileValue;
    }

    public abstract void onDestroy(GameEngine engine);
    public abstract void draw(Graphics2D g2d);

    protected void drawBaseBlock(Graphics2D g2d, Color fillColor, String label) {
        int ix = (int) x;
        int iy = (int) y;
        int w = GameConstants.BLOCK_WIDTH;
        int h = GameConstants.BLOCK_HEIGHT;

        g2d.setColor(fillColor);
        g2d.fillRoundRect(ix, iy, w, h, 10, 10);

        // Üst parlama efekti
        g2d.setColor(new Color(255, 255, 255, 70));
        g2d.fillRoundRect(ix + 3, iy + 3, w - 6, h / 2 - 2, 8, 8);

        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawRoundRect(ix, iy, w, h, 10, 10);

        g2d.setFont(new Font("SansSerif", Font.BOLD, 20));
        FontMetrics fm = g2d.getFontMetrics();
        int textX = ix + (w - fm.stringWidth(label)) / 2;
        int textY = iy + ((h - fm.getHeight()) / 2) + fm.getAscent();
        g2d.drawString(label, textX, textY);
    }

    public int getValue() { return value; }
    public int getRow() { return row; }
    public void setRow(int row) { this.row = row; }
    public int getCol() { return col; }
    public void setCol(int col) { this.col = col; }
    public double getX() { return x; }
    public void setX(double x) { this.x = x; }
    public double getY() { return y; }
    public void setY(double y) { this.y = y; }
    public Color getColor() { return color; }
    public boolean isDestroyed() { return destroyed; }
    public void setDestroyed(boolean destroyed) { this.destroyed = destroyed; }
}
