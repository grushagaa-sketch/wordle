package itis.semestr_works.wordle.game_logic;
import static itis.semestr_works.wordle.game_logic.GameState.WORD_LENGTH;

public class GameSession {
    private final String answer;
    public GameSession(String answer) {
        this.answer = answer;
    }
    public  void isValid(String guess) {
        if (guess == null || guess.length() != WORD_LENGTH) {
            throw new IllegalArgumentException("слово содержит ровно " + WORD_LENGTH + " букв");
        }

        if (!guess.matches("^[а-я]+$")) {
            throw new IllegalArgumentException("слово состоит только из букв русского алфавита");
        }
    }

    public GuessResult applyGuess(String guess) {

        guess = guess.toLowerCase();

        isValid(guess);

        GuessResult guessResult = new GuessResult(WORD_LENGTH);

        if (guess.equals(answer)) {
            for (int i = 0; i < WORD_LENGTH; i++) {
                guessResult.add(LetterStatus.CORRECT, i);
            }
            return guessResult;
        }

        StringBuilder answerSb = new StringBuilder(answer);

        for (int i = 0; i < WORD_LENGTH; i++) {
            if (answerSb.charAt(i) == guess.charAt(i)) {
                answerSb.setCharAt(i, ' ');
                guessResult.add(LetterStatus.CORRECT, i);
            }
        }

        for (int i = 0; i < WORD_LENGTH; i++) {
            if (guessResult.getById(i) == LetterStatus.CORRECT) {
                continue;
            }
            int index = isInWord(answerSb.toString(), guess.charAt(i));
            if (index >= 0) {
                answerSb.setCharAt(index, ' ');
                guessResult.add(LetterStatus.PRESENT, i);
            } else {
                guessResult.add(LetterStatus.ABSENT, i);
            }
        }

        return guessResult;
    }

    private int isInWord(String word, char letter) {
        for (int i = 0; i < word.length(); i++) {
            if (word.charAt(i) == letter) {
                return i;
            }
        }
        return -1;
    }

    public String getAnswer() {
        return answer;
    }
}


