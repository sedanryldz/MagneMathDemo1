package db;

import model.OperationStats;
import model.PlanetConfig;
import model.ScoreEntry;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DatabaseManager {
    private static final String FIREBASE_DB_URL = "https://magnemath-130117-default-rtdb.europe-west1.firebasedatabase.app";
    private static final String DATA_DIR = System.getProperty("user.home") + File.separator + ".magnemath";
    private static final String PLANETS_FILE = DATA_DIR + File.separator + "planets.txt";
    private static final String SCORES_FILE = DATA_DIR + File.separator + "scores.txt";
    private static final String STATS_FILE = DATA_DIR + File.separator + "operation_stats.txt";

    private boolean lastFetchOnline = false;

    public DatabaseManager() {
        initializeFiles();
    }

    private void initializeFiles() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        File planetFile = new File(PLANETS_FILE);
        if (!planetFile.exists()) {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(planetFile))) {
                bw.write("1;Moon;6;18;90;+;1;9;0.0;0.05;0.08;0.08\n");
                bw.write("2;Mars;6;18;100;+-;1;12;0.0;0.12;0.10;0.06\n");
                bw.write("3;Saturn;7;21;110;+-*;1;12;0.0;0.18;0.10;0.05\n");
                bw.write("4;Neptune;7;21;120;+-*/;1;15;0.0;0.22;0.12;0.05\n");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        File scoreFile = new File(SCORES_FILE);
        if (!scoreFile.exists()) {
            try {
                scoreFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        File statsFile = new File(STATS_FILE);
        if (!statsFile.exists()) {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(statsFile))) {
                bw.write("0;0;0;0\n");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public List<PlanetConfig> getAllPlanets() {
        List<PlanetConfig> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(PLANETS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(";");
                list.add(new PlanetConfig(
                        Integer.parseInt(p[0]),
                        p[1],
                        Integer.parseInt(p[2]),
                        Integer.parseInt(p[3]),
                        Integer.parseInt(p[4]),
                        p[5],
                        Integer.parseInt(p[6]),
                        Integer.parseInt(p[7]),
                        Double.parseDouble(p[8]),
                        Double.parseDouble(p[9]),
                        Double.parseDouble(p[10]),
                        Double.parseDouble(p[11])
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public String getNextCaptainName() {
        List<ScoreEntry> scores = getAllScores();
        return "Captain #" + computeNextCaptainNumber(scores);
    }

    public void saveScore(ScoreEntry entry) {
        List<ScoreEntry> existingScores = fetchScoresFromFirebase();
        if (existingScores == null) {
            existingScores = getLocalScores();
        }
        String cleanName = resolvePlayerName(entry.getPlayerName(), existingScores);
        saveScoreLocal(cleanName, entry);

        String json = String.format(
                "{\"player\":\"%s\",\"planet\":\"%s\",\"correct\":%d,\"wrong\":%d,\"score\":%d,\"createdAt\":%d}",
                escapeJson(cleanName),
                escapeJson(entry.getPlanetName()),
                Math.max(0, entry.getCorrectCount()),
                Math.max(0, entry.getWrongCount()),
                Math.max(0, entry.getScore()),
                System.currentTimeMillis()
        );

        try {
            sendHttpRequest(FIREBASE_DB_URL + "/scores.json", "POST", json);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void saveScoreLocal(String cleanName, ScoreEntry entry) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(SCORES_FILE, true))) {
            String safeName = cleanName.replace(";", " ");
            bw.write(safeName + ";" + entry.getPlanetName() + ";" +
                    entry.getCorrectCount() + ";" + entry.getWrongCount() + ";" + entry.getScore());
            bw.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public List<ScoreEntry> getAllScores() {
        List<ScoreEntry> onlineScores = fetchScoresFromFirebase();
        if (onlineScores != null) {
            lastFetchOnline = true;
            onlineScores.sort(Comparator.comparingInt(ScoreEntry::getScore).reversed());
            return onlineScores;
        }
        lastFetchOnline = false;
        return getLocalScores();
    }

    public List<ScoreEntry> getTopScores(int limit) {
        List<ScoreEntry> all = getAllScores();
        if (all.size() > limit) {
            return new ArrayList<>(all.subList(0, limit));
        }
        return all;
    }

    public boolean isLastFetchOnline() {
        return lastFetchOnline;
    }

    private List<ScoreEntry> fetchScoresFromFirebase() {
        try {
            String response = sendHttpRequest(FIREBASE_DB_URL + "/scores.json", "GET", null);
            if (response == null || response.trim().equals("null") || response.trim().isEmpty()) {
                return new ArrayList<>();
            }

            List<ScoreEntry> list = new ArrayList<>();
            Pattern objPattern = Pattern.compile("\\{[^{}]*\\}");
            Matcher objMatcher = objPattern.matcher(response);

            while (objMatcher.find()) {
                String item = objMatcher.group();
                String player = extractJsonString(item, "player");
                String planet = extractJsonString(item, "planet");
                int correct = extractJsonInt(item, "correct");
                int wrong = extractJsonInt(item, "wrong");
                int score = extractJsonInt(item, "score");

                if (player != null && planet != null) {
                    list.add(new ScoreEntry(player, planet, correct, wrong, score));
                }
            }
            return list;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private List<ScoreEntry> getLocalScores() {
        List<ScoreEntry> scores = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(SCORES_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(";");
                if (p.length >= 5) {
                    scores.add(new ScoreEntry(
                            p[0],
                            p[1],
                            Integer.parseInt(p[2]),
                            Integer.parseInt(p[3]),
                            Integer.parseInt(p[4])
                    ));
                } else if (p.length == 4) {
                    scores.add(new ScoreEntry(
                            p[0],
                            p[1],
                            0,
                            0,
                            Integer.parseInt(p[2])
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        scores.sort(Comparator.comparingInt(ScoreEntry::getScore).reversed());
        return scores;
    }

    public void updateOperationStats(OperationStats stats) {
        int add = 0, sub = 0, mul = 0, div = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(STATS_FILE))) {
            String line = br.readLine();
            if (line != null && !line.trim().isEmpty()) {
                String[] p = line.split(";");
                add = Integer.parseInt(p[0]);
                sub = Integer.parseInt(p[1]);
                mul = Integer.parseInt(p[2]);
                div = Integer.parseInt(p[3]);
            }
        } catch (Exception ignored) {}

        add += stats.getAddCount();
        sub += stats.getSubCount();
        mul += stats.getMulCount();
        div += stats.getDivCount();

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(STATS_FILE))) {
            bw.write(add + ";" + sub + ";" + mul + ";" + div);
            bw.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }

        try {
            String existing = sendHttpRequest(FIREBASE_DB_URL + "/operation_stats.json", "GET", null);
            int rAdd = stats.getAddCount();
            int rSub = stats.getSubCount();
            int rMul = stats.getMulCount();
            int rDiv = stats.getDivCount();

            if (existing != null && !existing.trim().equals("null")) {
                rAdd += extractJsonInt(existing, "add");
                rSub += extractJsonInt(existing, "sub");
                rMul += extractJsonInt(existing, "mul");
                rDiv += extractJsonInt(existing, "div");
            }

            String payload = String.format("{\"add\":%d,\"sub\":%d,\"mul\":%d,\"div\":%d}", rAdd, rSub, rMul, rDiv);
            sendHttpRequest(FIREBASE_DB_URL + "/operation_stats.json", "PUT", payload);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String sendHttpRequest(String urlStr, String method, String jsonBody) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) URI.create(urlStr).toURL().openConnection();
        conn.setRequestMethod(method);
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);
        conn.setRequestProperty("Accept", "application/json");

        if (jsonBody != null) {
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
            }
        }

        int status = conn.getResponseCode();
        InputStream is = (status >= 200 && status < 300) ? conn.getInputStream() : conn.getErrorStream();
        if (is == null) return null;

        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
        }
        conn.disconnect();
        if (status < 200 || status >= 300) {
            throw new IOException("HTTP " + status + ": " + sb);
        }
        return sb.toString();
    }

    private int computeNextCaptainNumber(List<ScoreEntry> scoresList) {
        int maxNum = 0;
        Pattern p = Pattern.compile("^captain\\s*#(\\d+)$", Pattern.CASE_INSENSITIVE);
        for (ScoreEntry item : scoresList) {
            if (item == null || item.getPlayerName() == null) continue;
            Matcher m = p.matcher(item.getPlayerName().trim());
            if (m.matches()) {
                int num = Integer.parseInt(m.group(1));
                if (num > maxNum) {
                    maxNum = num;
                }
            }
        }
        return maxNum + 1;
    }

    private String resolvePlayerName(String rawName, List<ScoreEntry> scoresList) {
        String cleaned = rawName == null ? "" : rawName.replace("{", "").replace("}", "").trim();
        if (cleaned.length() > 20) {
            cleaned = cleaned.substring(0, 20);
        }
        if (cleaned.isEmpty() || cleaned.equalsIgnoreCase("captain")) {
            return "Captain #" + computeNextCaptainNumber(scoresList);
        }
        Matcher m = Pattern.compile("^captain\\s*#(\\d+)$", Pattern.CASE_INSENSITIVE).matcher(cleaned);
        if (m.matches()) {
            String normalized = "Captain #" + Integer.parseInt(m.group(1));
            for (ScoreEntry item : scoresList) {
                if (item != null && item.getPlayerName() != null && item.getPlayerName().trim().equalsIgnoreCase(normalized)) {
                    return "Captain #" + computeNextCaptainNumber(scoresList);
                }
            }
            return normalized;
        }
        return cleaned;
    }

    private String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private String extractJsonString(String json, String key) {
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*\"((?:\\\\\"|[^\"])*)\"");
        Matcher m = p.matcher(json);
        if (m.find()) {
            return m.group(1).replace("\\\"", "\"").replace("\\\\", "\\");
        }
        return null;
    }

    private int extractJsonInt(String json, String key) {
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*(-?\\d+)");
        Matcher m = p.matcher(json);
        if (m.find()) {
            return Integer.parseInt(m.group(1));
        }
        return 0;
    }
}