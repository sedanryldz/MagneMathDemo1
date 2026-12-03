
package model;


public class ScoreEntry {
    private String playerName;
    private String planetName;
    private int score;
    private int remainingMoves;

    public ScoreEntry(String playerName, String planetName, int score, int remainingMoves) {
        this.playerName = playerName;
        this.planetName = planetName;
        this.score = score;
        this.remainingMoves = remainingMoves;
    }

    public String getPlayerName() { return playerName; }
    public String getPlanetName() { return planetName; }
    public int getScore() { return score; }
    public int getRemainingMoves() { return remainingMoves; }
}
