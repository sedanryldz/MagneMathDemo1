package model;

import engine.GameEngine;
import util.SpaceArtRenderer;
import java.awt.*;

public class BombBlock extends MathBlock {
    public BombBlock(int value, int row, int col, Color color) {
        super(value, row, col, color);
    }

    @Override
    public void onDestroy(GameEngine engine) {
        engine.addScore(250);
        engine.spawnParticles(x + 55, y + 25, Color.ORANGE);
        engine.triggerExplosion(this.row, this.col);
    }

    @Override
    public void draw(Graphics2D g2d) {
        drawBaseBlock(g2d, new Color(211, 84, 0), String.valueOf(value));
        SpaceArtRenderer.drawBombIcon(g2d, (int) x + 22, (int) y + 25);
    }
}