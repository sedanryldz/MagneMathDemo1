package model;

import engine.GameEngine;
import util.GameConstants;
import util.SpaceArtRenderer;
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
        engine.spawnParticles(x + 55, y + 25, Color.CYAN);
    }

    @Override
    public void draw(Graphics2D g2d) {
        if (frozen) {
            drawBaseBlock(g2d, new Color(41, 128, 185), String.valueOf(value));
            g2d.setColor(new Color(180, 245, 255, 85));
            g2d.fillRoundRect((int) x, (int) y, GameConstants.BLOCK_WIDTH, GameConstants.BLOCK_HEIGHT, 10, 10);
            g2d.setColor(Color.CYAN);
            g2d.setStroke(new BasicStroke(3f));
            g2d.drawRoundRect((int) x, (int) y, GameConstants.BLOCK_WIDTH, GameConstants.BLOCK_HEIGHT, 10, 10);
            SpaceArtRenderer.drawSnowflakeIcon(g2d, (int) x + 22, (int) y + 25);
        } else {
            drawBaseBlock(g2d, color, String.valueOf(value));
        }
    }
}