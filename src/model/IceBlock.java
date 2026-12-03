package model;

import engine.GameEngine;
import util.GameConstants;
import java.awt.*;

public class IceBlock extends MathBlock {
    private boolean frozen = true;

    public IceBlock(int value, int row, int col, Color color) {
        super(value, row, col, color);
    }

    @Override
    public boolean canBeGrabbed() {
        return !frozen;
    }

    public void melt() {
        this.frozen = false;
    }

    public boolean isFrozen() {
        return frozen;
    }

    @Override
    public void onDestroy(GameEngine engine) {
        engine.addScore(150);
        engine.spawnParticles(x + 40, y + 20, Color.CYAN);
    }

    @Override
    public void draw(Graphics2D g2d) {
        drawBaseBlock(g2d, color, String.valueOf(value));
        if (frozen) {
            g2d.setColor(new Color(135, 206, 250, 150));
            g2d.fillRoundRect((int) x, (int) y, GameConstants.BLOCK_WIDTH, GameConstants.BLOCK_HEIGHT, 10, 10);
            g2d.setColor(Color.CYAN);
            g2d.drawRoundRect((int) x, (int) y, GameConstants.BLOCK_WIDTH, GameConstants.BLOCK_HEIGHT, 10, 10);
        }
    }
}
