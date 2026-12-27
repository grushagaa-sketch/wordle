package itis.semestr_works.wordle.game_logic;

public enum LetterStatus {
    CORRECT("#41a642"),
    PRESENT("#e6de55"),
    ABSENT("#7e807e");

    private final String symbol;

    LetterStatus(String symbol) {
        this.symbol = symbol;
    }

    public String getSymbol() {
        return symbol;
    }
}
