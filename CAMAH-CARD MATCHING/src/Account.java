import java.io.Serializable;

public class Account implements Serializable {
    private static final long serialVersionUID = 1L;

    private String username;
    private int bestScoreEasy;
    private int bestScoreMedium;
    private int bestScoreHard;
    private int totalGamesPlayed;

    public Account(String username) {
        this.username = username;
        this.bestScoreEasy = 0;
        this.bestScoreMedium = 0;
        this.bestScoreHard = 0;
        this.totalGamesPlayed = 0;
    }

    public String getUsername() { return username; }
    public int getBestScoreEasy() { return bestScoreEasy; }
    public int getBestScoreMedium() { return bestScoreMedium; }
    public int getBestScoreHard() { return bestScoreHard; }
    public int getTotalGamesPlayed() { return totalGamesPlayed; }

    public void updateBestScore(int score, String difficulty) {
        switch (difficulty) {
            case "Easy":   bestScoreEasy = Math.max(bestScoreEasy, score); break;
            case "Medium": bestScoreMedium = Math.max(bestScoreMedium, score); break;
            case "Hard":   bestScoreHard = Math.max(bestScoreHard, score); break;
        }
        totalGamesPlayed++;
    }

    @Override
    public String toString() {
        return String.format("%s - E:%d M:%d H:%d", username, bestScoreEasy, bestScoreMedium, bestScoreHard);
    }
}