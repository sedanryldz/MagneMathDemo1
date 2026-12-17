package model;

public class ScoreEntry {
    private String playerName;
    private String planetName;
    private int correctCount;
    private int wrongCount;
    private int score;

    public ScoreEntry(String playerName, String planetName, int correctCount, int wrongCount, int score) {
        this.playerName = playerName;
        this.planetName = planetName;
        this.correctCount = correctCount;
        this.wrongCount = wrongCount;
        this.score = score;
    }

    public String getPlayerName() { return playerName; }
    public String getPlanetName() { return planetName; }
    public int getCorrectCount() { return correctCount; }
    public int getWrongCount() { return wrongCount; }
    public int getScore() { return score; }
}