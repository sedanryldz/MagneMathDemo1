
package util;

import model.*;
import java.awt.Color;
import java.util.*;

public class BoardGenerator {
    private static final Random random = new Random();
    private static final Color[] BLOCK_COLORS = {
        new Color(46, 204, 113),  // Yeşil
        new Color(52, 152, 219),  // Mavi
        new Color(231, 76, 60),   // Kırmızı
        new Color(241, 196, 15),  // Sarı
        new Color(155, 89, 182)   // Mor
    };

    public static List<List<MathBlock>> generateSolvableBoard(PlanetConfig config) {
        int totalBlocks = config.getTotalBlocks();
        if (totalBlocks % 3 != 0) {
            totalBlocks += (3 - (totalBlocks % 3));
        }

        int tripletCount = totalBlocks / 3;
        List<Integer> values = new ArrayList<>();
        char[] ops = config.getAllowedOperators().toCharArray();

        // %100 çözülebilirliği garanti etmek için (a op b = c) üçlüleri üretilir
        for (int i = 0; i < tripletCount; i++) {
            char op = ops[random.nextInt(ops.length)];
            int a = randomInRange(config.getMinNumber(), config.getMaxNumber());
            int b = randomInRange(config.getMinNumber(), config.getMaxNumber());
            int c;

            switch (op) {
                case '+':
                    c = a + b;
                    break;
                case '-':
                    c = a - b;
                    break;
                case '*':
                    a = randomInRange(Math.max(1, config.getMinNumber()), Math.min(9, config.getMaxNumber()));
                    b = randomInRange(Math.max(1, config.getMinNumber()), Math.min(9, config.getMaxNumber()));
                    c = a * b;
                    break;
                case '/':
                    b = randomInRange(1, Math.min(9, Math.max(2, config.getMaxNumber())));
                    c = randomInRange(Math.max(1, config.getMinNumber()), Math.min(9, config.getMaxNumber()));
                    a = b * c; // Tam bölünmeyi garanti eder
                    break;
                default:
                    c = a + b;
            }
            values.add(a);
            values.add(b);
            values.add(c);
        }

        Collections.shuffle(values);

        int cols = config.getColumns();
        List<List<MathBlock>> grid = new ArrayList<>();
        for (int c = 0; c < cols; c++) {
            grid.add(new ArrayList<>());
        }

        for (int i = 0; i < values.size(); i++) {
            int col = i % cols;
            int row = grid.get(col).size();
            int val = values.get(i);
            Color color = BLOCK_COLORS[Math.abs(val) % BLOCK_COLORS.length];

            MathBlock block = createBlockByProbability(val, row, col, color, config);
            grid.get(col).add(block);
        }

        return grid;
    }

    private static MathBlock createBlockByProbability(int val, int row, int col, Color color, PlanetConfig config) {
        double roll = random.nextDouble();
        if (roll < config.getBombSpawnRate()) {
            return new BombBlock(val, row, col, color);
        } else if (roll < config.getBombSpawnRate() + config.getIceSpawnRate()) {
            return new IceBlock(val, row, col, color);
        } else if (roll < config.getBombSpawnRate() + config.getIceSpawnRate() + config.getJokerSpawnRate()) {
            return new JokerBlock(val, row, col);
        }
        return new NormalBlock(val, row, col, color);
    }

    private static int randomInRange(int min, int max) {
        if (min >= max) return min;
        return random.nextInt((max - min) + 1) + min;
    }
}
