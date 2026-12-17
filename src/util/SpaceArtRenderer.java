package util;

import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.image.BufferedImage;

public class SpaceArtRenderer {

    public static Image createAppIcon() {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = img.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2d.setColor(new Color(14, 20, 42));
        g2d.fillRoundRect(0, 0, 64, 64, 16, 16);
        g2d.setColor(new Color(0, 229, 255));
        g2d.setStroke(new BasicStroke(3f));
        g2d.drawRoundRect(2, 2, 60, 60, 14, 14);

        g2d.setColor(Color.WHITE);
        int[] px = {32, 14, 50};
        int[] py = {12, 48, 48};
        g2d.fillPolygon(px, py, 3);

        g2d.setColor(new Color(231, 76, 60));
        g2d.fillRect(18, 22, 7, 10);
        g2d.fillRect(39, 22, 7, 10);

        g2d.setColor(new Color(241, 196, 15));
        g2d.fillOval(27, 30, 10, 10);

        g2d.dispose();
        return img;
    }

    public static void drawSpaceBackground(Graphics2D g2d, int width, int height, int tick) {
        GradientPaint spaceGrad = new GradientPaint(
                0, 0, new Color(8, 11, 28),
                width, height, new Color(20, 14, 46)
        );
        g2d.setPaint(spaceGrad);
        g2d.fillRect(0, 0, width, height);

        g2d.setColor(new Color(0, 180, 255, 18));
        g2d.fillOval(width / 4, height / 6, 480, 320);
        g2d.setColor(new Color(155, 89, 182, 20));
        g2d.fillOval(width / 2, height / 2, 520, 350);

        int px = width - 170;
        int py = 120;
        g2d.setColor(new Color(45, 65, 115, 70));
        g2d.fillOval(px, py, 90, 90);
        g2d.setColor(new Color(100, 180, 255, 65));
        g2d.setStroke(new BasicStroke(3f));
        g2d.draw(new Arc2D.Double(px - 25, py + 32, 140, 26, -20, 220, Arc2D.OPEN));

        for (int i = 0; i < 65; i++) {
            int sx = (i * 197 + 43) % Math.max(1, width);
            int sy = (i * 131 + 29) % Math.max(1, height);
            int twinkle = (int) (140 + 115 * Math.sin((tick * 0.06) + i));
            twinkle = Math.max(40, Math.min(255, twinkle));

            g2d.setColor(new Color(255, 255, 255, twinkle));
            int size = (i % 5 == 0) ? 3 : 2;
            g2d.fillOval(sx, sy, size, size);
        }
    }

    public static void drawOperationBadge(Graphics2D g2d, Character op, int cx, int cy, int r) {
        Color bg;
        Color border;
        if (op == null) {
            bg = new Color(24, 38, 68);
            border = Color.CYAN;
        } else {
            switch (op) {
                case '+':
                    bg = new Color(39, 174, 96);
                    border = new Color(130, 255, 180);
                    break;
                case '-':
                    bg = new Color(211, 84, 0);
                    border = new Color(255, 190, 120);
                    break;
                case '*':
                    bg = new Color(142, 68, 173);
                    border = new Color(230, 170, 255);
                    break;
                case '/':
                    bg = new Color(41, 128, 185);
                    border = new Color(140, 225, 255);
                    break;
                default:
                    bg = new Color(24, 38, 68);
                    border = Color.CYAN;
            }
        }

        g2d.setColor(bg);
        g2d.fillOval(cx - r, cy - r, r * 2, r * 2);
        g2d.setColor(border);
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawOval(cx - r, cy - r, r * 2, r * 2);

        g2d.setColor(Color.WHITE);
        int arm = Math.max(4, r - 6);
        g2d.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        if (op == null) {
            g2d.setFont(new Font("SansSerif", Font.BOLD, Math.max(12, r + 2)));
            FontMetrics fm = g2d.getFontMetrics();
            g2d.drawString("?", cx - fm.stringWidth("?") / 2, cy + fm.getAscent() / 2 - 2);
        } else if (op == '+') {
            g2d.drawLine(cx - arm, cy, cx + arm, cy);
            g2d.drawLine(cx, cy - arm, cx, cy + arm);
        } else if (op == '-') {
            g2d.drawLine(cx - arm, cy, cx + arm, cy);
        } else if (op == '*') {
            int d = (int) (arm * 0.75);
            g2d.drawLine(cx - d, cy - d, cx + d, cy + d);
            g2d.drawLine(cx - d, cy + d, cx + d, cy - d);
        } else if (op == '/') {
            g2d.drawLine(cx - arm, cy, cx + arm, cy);
            g2d.fillOval(cx - 2, cy - arm + 1, 4, 4);
            g2d.fillOval(cx - 2, cy + arm - 5, 4, 4);
        }
        g2d.setStroke(new BasicStroke(1f));
    }

    public static void drawPlanetIcon(Graphics2D g2d, String planetName, int cx, int cy, int r) {
        String name = planetName == null ? "" : planetName.toLowerCase();
        if (name.contains("moon")) {
            g2d.setColor(new Color(189, 195, 199));
            g2d.fillOval(cx - r, cy - r, r * 2, r * 2);
            g2d.setColor(new Color(149, 165, 166));
            g2d.fillOval(cx - r / 2, cy - r / 3, r / 2, r / 2);
            g2d.fillOval(cx + r / 6, cy + r / 6, r / 3, r / 3);
        } else if (name.contains("mars")) {
            g2d.setColor(new Color(211, 84, 0));
            g2d.fillOval(cx - r, cy - r, r * 2, r * 2);
            g2d.setColor(new Color(230, 126, 34));
            g2d.fillArc(cx - r, cy - r, r * 2, r * 2, 30, 140);
            g2d.setColor(new Color(255, 240, 230, 180));
            g2d.fillOval(cx - r / 3, cy - r + 2, (int) (r * 0.66), r / 4);
        } else if (name.contains("saturn")) {
            g2d.setColor(new Color(243, 156, 18));
            g2d.fillOval(cx - r + 4, cy - r + 4, (r - 4) * 2, (r - 4) * 2);
            g2d.setColor(new Color(241, 196, 15, 210));
            g2d.setStroke(new BasicStroke(3f));
            g2d.drawOval(cx - r - 8, cy - r / 3, (r + 8) * 2, (int) (r * 0.66));
        } else {
            g2d.setColor(new Color(41, 128, 185));
            g2d.fillOval(cx - r, cy - r, r * 2, r * 2);
            g2d.setColor(new Color(52, 152, 219));
            g2d.fillRect(cx - r + 4, cy - 3, (r - 4) * 2, 5);
        }
        g2d.setColor(new Color(255, 255, 255, 120));
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawOval(cx - r, cy - r, r * 2, r * 2);
    }

    public static void drawStarIcon(Graphics2D g2d, int cx, int cy, int r, Color color) {
        g2d.setColor(color);
        int[] xs = new int[10];
        int[] ys = new int[10];
        for (int i = 0; i < 10; i++) {
            double angle = Math.toRadians(i * 36 - 90);
            int rad = (i % 2 == 0) ? r : r / 2;
            xs[i] = cx + (int) (Math.cos(angle) * rad);
            ys[i] = cy + (int) (Math.sin(angle) * rad);
        }
        g2d.fillPolygon(xs, ys, 10);
    }

    public static void drawClockIcon(Graphics2D g2d, int cx, int cy, int r, Color color) {
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(2.5f));
        g2d.drawOval(cx - r, cy - r, r * 2, r * 2);
        g2d.drawLine(cx, cy, cx, cy - r + 4);
        g2d.drawLine(cx, cy, cx + r - 4, cy);
    }

    public static void drawTrophyIcon(Graphics2D g2d, int cx, int cy) {
        g2d.setColor(new Color(241, 196, 15));
        g2d.fillArc(cx - 12, cy - 14, 24, 22, 180, 180);
        g2d.fillRect(cx - 12, cy - 12, 24, 9);
        g2d.fillRect(cx - 3, cy + 6, 6, 8);
        g2d.fillRect(cx - 10, cy + 13, 20, 4);
    }

    public static void drawBombIcon(Graphics2D g2d, int cx, int cy) {
        g2d.setColor(new Color(30, 30, 30));
        g2d.fillOval(cx - 8, cy - 6, 16, 16);
        g2d.setColor(Color.ORANGE);
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawLine(cx + 3, cy - 6, cx + 8, cy - 11);
        g2d.setColor(Color.YELLOW);
        g2d.fillOval(cx + 6, cy - 13, 5, 5);
    }

    public static void drawSnowflakeIcon(Graphics2D g2d, int cx, int cy) {
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawLine(cx - 8, cy, cx + 8, cy);
        g2d.drawLine(cx, cy - 8, cx, cy + 8);
        g2d.drawLine(cx - 6, cy - 6, cx + 6, cy + 6);
        g2d.drawLine(cx - 6, cy + 6, cx + 6, cy - 6);
    }
}