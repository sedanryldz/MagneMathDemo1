
package model;

import engine.GameEngine;
import java.awt.*;
public class NormalBlock extends MathBlock{
    public NormalBlock(int value, int row, int col, Color color) {
        super(value, row, col, color);
    }

    @Override
    public void onDestroy(GameEngine engine) {
        engine.addScore(100);
        engine.spawnParticles(x + 40, y + 20, color);
    }

    @Override
    public void draw(Graphics2D g2d) {
        drawBaseBlock(g2d, color, String.valueOf(value));
    }
}
