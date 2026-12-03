
package model;

import engine.GameEngine;
import java.awt.*;
public class BombBlock extends MathBlock{
    public BombBlock(int value, int row, int col, Color color) {
        super(value, row, col, color);
    }

    @Override
    public void onDestroy(GameEngine engine) {
        engine.addScore(250);
        engine.spawnParticles(x + 40, y + 20, Color.ORANGE);
        engine.triggerExplosion(this.row, this.col);
    }

    @Override
    public void draw(Graphics2D g2d) {
        drawBaseBlock(g2d, new Color(211, 84, 0), value + " [B]");
    }
}
