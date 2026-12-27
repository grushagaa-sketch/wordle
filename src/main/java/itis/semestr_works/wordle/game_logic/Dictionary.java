package itis.semestr_works.wordle.game_logic;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;


public class Dictionary {
    private static final List<String> words = new ArrayList<>();
    private static final Random random = new Random();

    public static synchronized void loadWords(String path) {
        try {
            String content = Files.readString(Path.of(path), StandardCharsets.UTF_8);
            for (String w : content.split(",")) {
                String trimmed = w.trim().toLowerCase();
                if (trimmed.length() == GameState.WORD_LENGTH && trimmed.matches("[а-яА-ЯёЁ]+")) {
                    words.add(trimmed.toLowerCase());
                }
            }
            if (words.isEmpty()) {
                throw new RuntimeException("Нет доступных для игры слов");
            }
            System.out.println("Загружено слов: " + words.size());
        } catch (IOException e) {
            throw new RuntimeException("Не удалось прочитать файл слов: " + path, e);
        }
    }

    public static String chooseRandomWord() {
        int randomIndex = random.nextInt(words.size());
        return words.get(randomIndex);
    }
}
