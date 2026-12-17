package model;

import engine.GameEngine;
import util.SpaceArtRenderer;
import java.awt.*;

public class JokerBlock extends MathBlock {
    public JokerBlock(int value, int row, int col) {
        super(value, row, col, new Color(142, 68, 173));
    }

    @Override
    public boolean matches(int projectileValue) {
        return true;
    }

    @Override
    public void onDestroy(GameEngine engine) {
        engine.addScore(200);
        engine.spawnParticles(x + 55, y + 25, Color.MAGENTA);
    }

    @Override
    public void draw(Graphics2D g2d) {
        drawBaseBlock(g2d, new Color(142, 68, 173), "?");
        SpaceArtRenderer.drawStarIcon(g2d, (int) x + 22, (int) y + 25, 10, Color.YELLOW);
    }
    
}