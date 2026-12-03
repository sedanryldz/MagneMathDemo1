
package model;



public class PlanetConfig {
    private int id;
    private String name;
    private int columns;
    private int totalBlocks;
    private int moveLimit;
    private String allowedOperators;
    private int minNumber;
    private int maxNumber;
    private double descentSpeed;
    private double iceSpawnRate;
    private double bombSpawnRate;
    private double jokerSpawnRate;

    public PlanetConfig(int id, String name, int columns, int totalBlocks, int moveLimit,
                        String allowedOperators, int minNumber, int maxNumber,
                        double descentSpeed, double iceSpawnRate, double bombSpawnRate, double jokerSpawnRate) {
        this.id = id;
        this.name = name;
        this.columns = columns;
        this.totalBlocks = totalBlocks;
        this.moveLimit = moveLimit;
        this.allowedOperators = allowedOperators;
        this.minNumber = minNumber;
        this.maxNumber = maxNumber;
        this.descentSpeed = descentSpeed;
        this.iceSpawnRate = iceSpawnRate;
        this.bombSpawnRate = bombSpawnRate;
        this.jokerSpawnRate = jokerSpawnRate;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getColumns() { return columns; }
    public int getTotalBlocks() { return totalBlocks; }
    public int getMoveLimit() { return moveLimit; }
    public String getAllowedOperators() { return allowedOperators; }
    public int getMinNumber() { return minNumber; }
    public int getMaxNumber() { return maxNumber; }
    public double getDescentSpeed() { return descentSpeed; }
    public double getIceSpawnRate() { return iceSpawnRate; }
    public double getBombSpawnRate() { return bombSpawnRate; }
    public double getJokerSpawnRate() { return jokerSpawnRate; }
}
