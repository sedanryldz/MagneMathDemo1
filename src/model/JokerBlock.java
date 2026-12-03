
package model;

import engine.GameEngine;
import java.awt.*;
public class JokerBlock extends MathBlock{
    public JokerBlock(int value, int row, int col) {
        super(value, row, col, new Color(243, 156, 18));
    }

    @Override
    public boolean matches(int projectileValue) {
        return true; // Her hesaplanan değerle eşleşir
    }

    @Override
    public void onDestroy(GameEngine engine) {
        engine.addScore(200);
        engine.spawnParticles(x + 40, y + 20, Color.MAGENTA);
    }

    @Override
    public void draw(Graphics2D g2d) {
        drawBaseBlock(g2d, new Color(142, 68, 173), "?");
    }
}
