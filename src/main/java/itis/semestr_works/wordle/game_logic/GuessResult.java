package itis.semestr_works.wordle.game_logic;

public class GuessResult {
    private final LetterStatus[] statuses;

    public GuessResult(int length) {
        statuses = new LetterStatus[length];
    }

    public void add(LetterStatus status, int id) {
        this.statuses[id] = status;
    }

    public LetterStatus getById(int id) {
        return statuses[id];
    }

    public String toColorString() {
        StringBuilder sb = new StringBuilder();
        for (LetterStatus s : statuses) {
            sb.append(s.getSymbol());
        }
        return sb.toString();
    }
}
