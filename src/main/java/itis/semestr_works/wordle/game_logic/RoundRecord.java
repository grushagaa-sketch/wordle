package itis.semestr_works.wordle.game_logic;

import java.util.Map;

public record RoundRecord(Map<String, Integer> roundScores, String winner, String answer, int roundNumber) {
}