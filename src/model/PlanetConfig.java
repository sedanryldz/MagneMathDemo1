package model;

public class PlanetConfig {

    private int id;
    private String name;
    private int columns;
    private int totalBlocks;
    private int timeLimitSeconds;
    private String allowedOperators;
    private int minNumber;
    private int maxNumber;
    private double descentSpeed;
    private double iceSpawnRate;
    private double bombSpawnRate;
    private double jokerSpawnRate;
    private double scoreMultiplier;

    // Eski kodların bozulmaması için korunan 12 parametreli constructor
    public PlanetConfig(int id, String name, int columns, int totalBlocks, int timeLimitSeconds,
            String allowedOperators, int minNumber, int maxNumber,
            double descentSpeed, double iceSpawnRate, double bombSpawnRate, double jokerSpawnRate) {
        this(id, name, columns, totalBlocks, timeLimitSeconds, allowedOperators, minNumber, maxNumber,
                descentSpeed, iceSpawnRate, bombSpawnRate, jokerSpawnRate,
                calculateDefaultMultiplier(name, allowedOperators, iceSpawnRate));
    }

    // Katsayıyı elle vermek istersen kullanabileceğin 13 parametreli constructor
    public PlanetConfig(int id, String name, int columns, int totalBlocks, int timeLimitSeconds,
            String allowedOperators, int minNumber, int maxNumber,
            double descentSpeed, double iceSpawnRate, double bombSpawnRate, double jokerSpawnRate,
            double scoreMultiplier) {
        this.id = id;
        this.name = name;
        this.columns = columns;
        this.totalBlocks = totalBlocks;
        this.timeLimitSeconds = timeLimitSeconds;
        this.allowedOperators = allowedOperators;
        this.minNumber = minNumber;
        this.maxNumber = maxNumber;
        this.descentSpeed = descentSpeed;
        this.iceSpawnRate = iceSpawnRate;
        this.bombSpawnRate = bombSpawnRate;
        this.jokerSpawnRate = jokerSpawnRate;
        this.scoreMultiplier = scoreMultiplier;
    }

    private static double calculateDefaultMultiplier(String name, String allowedOperators, double iceSpawnRate) {
        if ("Moon".equalsIgnoreCase(name)) {
            return 1.0;
        }
        if ("Mars".equalsIgnoreCase(name)) {
            return 2.5;
        }
        // Mars dışındaki daha zor gezegenler için operatör sayısı ve buz oranına göre artan katsayı
        int opCount = (allowedOperators != null) ? allowedOperators.length() : 1;
        double raw = 1.0 + Math.max(0, opCount - 1) * 0.8 + iceSpawnRate * 2.0;
        return Math.round(raw * 10.0) / 10.0;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getColumns() {
        return columns;
    }

    public int getTotalBlocks() {
        return totalBlocks;
    }

    public int getTimeLimitSeconds() {
        return timeLimitSeconds;
    }

    public String getAllowedOperators() {
        return allowedOperators;
    }

    public int getMinNumber() {
        return minNumber;
    }

    public int getMaxNumber() {
        return maxNumber;
    }

    public double getDescentSpeed() {
        return descentSpeed;
    }

    public double getIceSpawnRate() {
        return iceSpawnRate;
    }

    public double getBombSpawnRate() {
        return bombSpawnRate;
    }

    public double getJokerSpawnRate() {
        return jokerSpawnRate;
    }

    public double getScoreMultiplier() {
        return scoreMultiplier;
    }
}
