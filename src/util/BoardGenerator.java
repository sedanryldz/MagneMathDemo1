package util;

import model.*;
import java.awt.Color;
import java.util.*;

public class BoardGenerator {
    private static final Random random = new Random();
    private static final Color[] BLOCK_COLORS = {
        new Color(46, 204, 113),
        new Color(52, 152, 219),
        new Color(231, 76, 60),
        new Color(241, 196, 15),
        new Color(155, 89, 182)
    };

    public static List<List<MathBlock>> generateSolvableBoard(PlanetConfig config) {
        int cols = config.getColumns();
        int initialRows = Math.max(3, config.getTotalBlocks() / cols);

        List<List<MathBlock>> grid = new ArrayList<>();
        for (int c = 0; c < cols; c++) {
            grid.add(new ArrayList<>());
        }

        for (int r = 0; r < initialRows; r++) {
            List<MathBlock> rowBlocks = generateSingleRow(config, r);
            for (int c = 0; c < cols; c++) {
                grid.get(c).add(rowBlocks.get(c));
            }
        }

        return grid;
    }

    public static List<MathBlock> generateSingleRow(PlanetConfig config, int rowIndex) {
        int cols = config.getColumns();
        List<Integer> values = new ArrayList<>();
        char[] ops = config.getAllowedOperators().toCharArray();

        while (values.size() + 3 <= cols) {
            char op = ops[random.nextInt(ops.length)];
            int a, b, c;

            switch (op) {
                case '+':
                    a = randomInRange(config.getMinNumber(), config.getMaxNumber());
                    b = randomInRange(config.getMinNumber(), config.getMaxNumber());
                    c = a + b;
                    break;
                case '-':
                    b = randomInRange(config.getMinNumber(), config.getMaxNumber());
                    c = randomInRange(config.getMinNumber(), config.getMaxNumber());
                    a = b + c;
                    break;
                case '*':
                    a = randomInRange(1, Math.min(9, config.getMaxNumber()));
                    b = randomInRange(1, Math.min(9, config.getMaxNumber()));
                    c = a * b;
                    break;
                case '/':
                    b = randomInRange(2, Math.min(9, Math.max(2, config.getMaxNumber())));
                    c = randomInRange(1, Math.min(9, config.getMaxNumber()));
                    a = b * c;
                    break;
                default:
                    a = randomInRange(1, 9);
                    b = randomInRange(1, 9);
                    c = a + b;
            }
            values.add(a);
            values.add(b);
            values.add(c);
        }
        
        while (values.size() < cols) {
            if (values.size() >= 2 && config.getAllowedOperators().indexOf('+') != -1) {
                int v1 = values.get(random.nextInt(values.size()));
                int v2 = values.get(random.nextInt(values.size()));
                values.add(v1 + v2);
            } else {
                values.add(randomInRange(config.getMinNumber(), config.getMaxNumber()));
            }
        }

        Collections.shuffle(values);

        List<MathBlock> rowBlocks = new ArrayList<>();
        for (int i = 0; i < cols; i++) {
            if (i < values.size()) {
                int val = values.get(i);
                Color color = BLOCK_COLORS[Math.abs(val) % BLOCK_COLORS.length];
                rowBlocks.add(createBlockByProbability(val, rowIndex, i, color, config));
            } else {
                
                rowBlocks.add(new JokerBlock(1, rowIndex, i));
            }
        }

        Collections.shuffle(rowBlocks);
        for (int c = 0; c < cols; c++) {
            rowBlocks.get(c).setCol(c);
        }

        return rowBlocks;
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