
package db;

import model.OperationStats;
import model.PlanetConfig;
import model.ScoreEntry;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:magnemath.db";
    private Connection connection;
    private boolean dbAvailable = false;

    public DatabaseManager() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);
            dbAvailable = true;
            initializeTables();
        } catch (Exception e) {
            System.err.println("SQLite JDBC sürücüsü bulunamadı, varsayılan ayarlar kullanılacak: " + e.getMessage());
            dbAvailable = false;
        }
    }

    private void initializeTables() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS planets (" +
                    "id INTEGER PRIMARY KEY, name TEXT, columns INTEGER, total_blocks INTEGER, " +
                    "move_limit INTEGER, allowed_operators TEXT, min_num INTEGER, max_num INTEGER, " +
                    "descent_speed REAL, ice_rate REAL, bomb_rate REAL, joker_rate REAL)");

            stmt.execute("CREATE TABLE IF NOT EXISTS leaderboard (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, player_name TEXT, planet_name TEXT, " +
                    "score INTEGER, remaining_moves INTEGER, played_at DATETIME DEFAULT CURRENT_TIMESTAMP)");

            stmt.execute("CREATE TABLE IF NOT EXISTS operation_stats (" +
                    "id INTEGER PRIMARY KEY CHECK (id = 1), add_cnt INTEGER, sub_cnt INTEGER, mul_cnt INTEGER, div_cnt INTEGER)");

            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM planets");
            if (rs.next() && rs.getInt(1) == 0) {
                seedPlanets(stmt);
            }
            stmt.execute("INSERT OR IGNORE INTO operation_stats (id, add_cnt, sub_cnt, mul_cnt, div_cnt) VALUES (1, 0, 0, 0, 0)");
        }
    }

    private void seedPlanets(Statement stmt) throws SQLException {
        stmt.execute("INSERT INTO planets VALUES (1, 'Moon', 6, 18, 12, '+-', 1, 9, 0.12, 0.05, 0.08, 0.08)");
        stmt.execute("INSERT INTO planets VALUES (2, 'Mars', 6, 24, 10, '+-*', 1, 12, 0.18, 0.12, 0.10, 0.06)");
        stmt.execute("INSERT INTO planets VALUES (3, 'Saturn', 7, 30, 9, '+-*/', -5, 15, 0.24, 0.18, 0.10, 0.05)");
        stmt.execute("INSERT INTO planets VALUES (4, 'Neptune', 7, 36, 8, '+-*/', -9, 20, 0.30, 0.22, 0.12, 0.05)");
    }

    public List<PlanetConfig> getAllPlanets() {
        List<PlanetConfig> list = new ArrayList<>();
        if (dbAvailable) {
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT * FROM planets ORDER BY id ASC")) {
                while (rs.next()) {
                    list.add(new PlanetConfig(
                            rs.getInt("id"), rs.getString("name"), rs.getInt("columns"),
                            rs.getInt("total_blocks"), rs.getInt("move_limit"), rs.getString("allowed_operators"),
                            rs.getInt("min_num"), rs.getInt("max_num"), rs.getDouble("descent_speed"),
                            rs.getDouble("ice_rate"), rs.getDouble("bomb_rate"), rs.getDouble("joker_rate")
                    ));
                }
                return list;
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        // Fallback (JDBC eklenmediyse demo yine de çalışır)
        list.add(new PlanetConfig(1, "Moon", 6, 18, 12, "+-", 1, 9, 0.12, 0.05, 0.08, 0.08));
        list.add(new PlanetConfig(2, "Mars", 6, 24, 10, "+-*", 1, 12, 0.18, 0.12, 0.10, 0.06));
        list.add(new PlanetConfig(3, "Saturn", 7, 30, 9, "+-*/", -5, 15, 0.24, 0.18, 0.10, 0.05));
        list.add(new PlanetConfig(4, "Neptune", 7, 36, 8, "+-*/", -9, 20, 0.30, 0.22, 0.12, 0.05));
        return list;
    }

    public void saveScore(ScoreEntry entry) {
        if (!dbAvailable) return;
        String sql = "INSERT INTO leaderboard (player_name, planet_name, score, remaining_moves) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, entry.getPlayerName());
            ps.setString(2, entry.getPlanetName());
            ps.setInt(3, entry.getScore());
            ps.setInt(4, entry.getRemainingMoves());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<ScoreEntry> getTopScores(int limit) {
        List<ScoreEntry> scores = new ArrayList<>();
        if (!dbAvailable) return scores;
        String sql = "SELECT player_name, planet_name, score, remaining_moves FROM leaderboard ORDER BY score DESC LIMIT ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                scores.add(new ScoreEntry(
                        rs.getString("player_name"),
                        rs.getString("planet_name"),
                        rs.getInt("score"),
                        rs.getInt("remaining_moves")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return scores;
    }

    public void updateOperationStats(OperationStats stats) {
        if (!dbAvailable) return;
        String sql = "UPDATE operation_stats SET add_cnt = add_cnt + ?, sub_cnt = sub_cnt + ?, mul_cnt = mul_cnt + ?, div_cnt = div_cnt + ? WHERE id = 1";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, stats.getAddCount());
            ps.setInt(2, stats.getSubCount());
            ps.setInt(3, stats.getMulCount());
            ps.setInt(4, stats.getDivCount());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
