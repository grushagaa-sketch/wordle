package itis.semestr_works.wordle.game_logic;

import java.util.*;

public class GameState {
    public static final int MAX_PLAYERS = 5;
    public static final int WORD_LENGTH = 5;
    public static final int OPEN_YELLOW_LETTER_SCORE = 5;
    public static final int OPEN_GREEN_LETTER_SCORE = 10;
    public static final int OPEN_FULL_WORD_SCORE = 50;

    private static final Set<String> readyPlayers = new HashSet<>();
    private static final Map<String, Integer> wins = new HashMap<>();
    private static final Map<String, Integer> totalScores = new HashMap<>();
    private static final Map<String, Integer> roundScores = new HashMap<>();
    private static final Set<Character> openedYellow = new HashSet<>();
    private static final Set<Character> openedGreen = new HashSet<>();
    private static final List<RoundRecord> history = new ArrayList<>();

    private static boolean gameRunning = false;
    private static GameSession session;

    public static synchronized void startRound() {
        session = new GameSession(Dictionary.chooseRandomWord());
        gameRunning = true;
        roundScores.clear();
        openedYellow.clear();
        openedGreen.clear();
        System.out.println("Загаданное слово: " + session.getAnswer());
    }

    // начисляем очки за попытку
    // возвращает очки которые игрок получил за ход
    public static synchronized int applyScores(String player, String guess, GuessResult result) {
        int score = 0;
        if (guess.equals(session.getAnswer())) {
            score += OPEN_FULL_WORD_SCORE;
        } else {
            for (int i = 0; i < guess.length(); i++) {
                char c = guess.charAt(i);
                LetterStatus status = result.getById(i);

                if (status == LetterStatus.CORRECT && openedGreen.add(c)) {
                    score += OPEN_GREEN_LETTER_SCORE;
                } else if (status == LetterStatus.PRESENT && openedYellow.add(c)) {
                    score += OPEN_YELLOW_LETTER_SCORE;
                }
            }
        }

        roundScores.merge(player, score, Integer::sum);
        totalScores.merge(player, score, Integer::sum);
        return score;
    }

    public static synchronized String finishRound() {
        String winner = null;
        int best = -1;
        for (Map.Entry<String, Integer> e : roundScores.entrySet()) {
            if (e.getValue() > best) {
                best = e.getValue();
                winner = e.getKey();
            }
        }
        if (winner != null) {
            wins.merge(winner, 1, Integer::sum);
        }
        history.add(new RoundRecord(new HashMap<>(roundScores), winner, session.getAnswer(), getRoundNumber()));
        gameRunning = false;
        return winner;
    }

    public static synchronized String buildHistoryTable(String allNames) {
        StringBuilder sb = new StringBuilder();
        for (String name : allNames.split(",")) {
            if (name.isEmpty()) continue;
            if (!sb.isEmpty()) sb.append("|");
            sb.append(name).append("-")
                    .append(totalScores.getOrDefault(name, 0)).append("-")
                    .append(wins.getOrDefault(name, 0));
        }
        return sb.toString();
    }


    public static synchronized void playerReady(String name) {
        readyPlayers.add(name);
        System.out.println("Готовы: " + readyPlayers.size());
    }

    public static synchronized boolean allReady(int currentPlayers) {
        return currentPlayers > 1 && readyPlayers.size() >= currentPlayers;
    }

    public static synchronized void removePlayer(String name) {
        readyPlayers.remove(name);
    }

    public static synchronized void reset() {
        readyPlayers.clear();
    }

    public static synchronized boolean isHistoryEmpty() {
        return history.isEmpty();
    }

    public static synchronized Set<String> getReadyPlayers() {
        return new HashSet<>(readyPlayers);
    }

    public static synchronized GameSession getSession() {
        return session;
    }

    public static synchronized Map<String, Integer> getRoundScores() {
        return new HashMap<>(roundScores);
    }

    public static synchronized int getRoundNumber() {
        return history.size()+1;
    }

    public static synchronized boolean isGameRunning() {
        return gameRunning;
    }
}
