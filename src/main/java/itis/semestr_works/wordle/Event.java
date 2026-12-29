package itis.semestr_works.wordle;

public enum Event {
    // клиент -> сервер
    JOIN,           // JOIN:ник
    EXIT,           // EXIT:ник
    READY,          // READY
    GUESS,          // GUESS:слово

    // сервер -> клиент:
    GUESS_ERROR,      // одному: GUESS_ERROR:текст ошибки
    JOINED_ALL,       // всем: JOINED_ALL:ник1,ник2,..
    USERNAME_TAKEN,   // одному: USERNAME_TAKEN:ник
    USERNAME_INVALID, // одному: USERNAME_INVALID:текст ошибки
    ROOM_FULL,        // одному: ROOM_FULL:максимальное число игроков
    GAME_START,       // всем: GAME_START:длина слова
    GUESS_ADDED,      // всем: GUESS_ADDED:ник:слово:цвета
    ROUND_OVER,       // всем: ROUND_OVER:текст:Аня-120|Элина-45
    HISTORY;          // всем: HISTORY:Аня-120-2|Элина-45-0



    // собираем строку протокола: Event + аргументы через ":"
    public String message(String... args) {
        StringBuilder sb = new StringBuilder(name());
        for (String arg : args) {
            sb.append(":").append(arg);
        }
        return sb.toString();
    }

    // разбираем входящую строку на Event + аргументы
    public static Parsed parse(String line) {
        int colon = line.indexOf(':');
        String eventName = (colon == -1) ? line : line.substring(0, colon);
        Event event = Event.valueOf(eventName);

        if (event == Event.JOIN || event == Event.EXIT) {
            String rest = (colon == -1) ? "" : line.substring(colon + 1);
            return new Parsed(event, new String[]{rest});
        }

        String[] parts = line.split(":", -1);
        String[] args = new String[parts.length - 1];
        System.arraycopy(parts, 1, args, 0, args.length);
        return new Parsed(event, args);
    }

    public record Parsed(Event event, String[] args) {
    }
}

