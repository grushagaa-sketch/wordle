package itis.semestr_works.wordle;

import itis.semestr_works.wordle.game_logic.GameSession;
import itis.semestr_works.wordle.game_logic.GameState;
import itis.semestr_works.wordle.game_logic.GuessResult;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Handler extends Thread {
    private static final Set<Handler> handlers = new HashSet<>();
    private String playerName;
    private final Socket socket;
    private PrintWriter writer;

    public Handler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try (
                BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))
        ) {
            writer = new PrintWriter(new OutputStreamWriter(
                    socket.getOutputStream(), StandardCharsets.UTF_8), true);
            synchronized (handlers) {
                handlers.add(this);
            }
            System.out.println("Клиент подключился: " + socket.getInetAddress());


            String line;
            while ((line = reader.readLine()) != null) {


                Event.Parsed parsed;
                try {
                    parsed = Event.parse(line);
                } catch (IllegalArgumentException e) {
                    System.out.println("Неизвестное сообщение: " + line);
                    continue;
                }

                switch (parsed.event()) {
                    case JOIN -> {
                        if (parsed.args().length < 1) break;
                        String name = parsed.args()[0];

                        if (GameState.isGameRunning()) {
                            sendTo(this, Event.ROOM_FULL.message("Игра уже началась, попробуйте позже"));
                            continue;
                        }

                        int count;
                        synchronized (handlers) {
                            count = (int) handlers.stream().filter(h -> h.playerName != null).count();
                        }
                        if (count >= GameState.MAX_PLAYERS) {
                            sendTo(this, Event.ROOM_FULL.message("Комната заполнена (максимум " + GameState.MAX_PLAYERS + " игроков)"));
                            continue;
                        }

                        boolean taken = false;
                        synchronized (handlers) {
                            for (Handler h : handlers) {
                                if (h != this && name.equals(h.playerName)) {
                                    taken = true;
                                    break;
                                }
                            }
                        }
                        if (taken) {
                            sendTo(this, Event.USERNAME_TAKEN.message(name));
                            continue;
                        }

                        try {
                            validateUsername(name);
                        } catch (IllegalArgumentException e) {
                            sendTo(this, Event.USERNAME_INVALID.message(e.getMessage()));
                            continue;
                        }

                        playerName = name;
                        broadcast(Event.JOINED_ALL.message(allNames(), readyNames()));
                    }

                    case READY -> {
                        GameState.playerReady(playerName);

                        int count;
                        synchronized (handlers) { count = (int) handlers.stream().filter(h -> h.playerName != null).count(); }

                        if (GameState.allReady(count)) {
                            GameState.startRound();
                            GameState.reset();
                            broadcast(Event.JOINED_ALL.message(allNames(), readyNames()));
                            broadcast(Event.GAME_START.message(String.valueOf(GameState.WORD_LENGTH)));
                            if (!GameState.isHistoryEmpty()) {
                                broadcast(Event.HISTORY.message(GameState.buildHistoryTable(allNames())));
                            }
                        } else {
                            broadcast(Event.JOINED_ALL.message(allNames(), readyNames()));
                        }
                    }

                    case GUESS -> {
                        if (parsed.args().length < 1) break;
                        String guess = parsed.args()[0].toLowerCase();
                        GameSession session = GameState.getSession();

                        GuessResult result;
                        try {
                            result = session.applyGuess(guess);
                            GameState.applyScores(playerName, guess, result);
                            broadcast(Event.GUESS_ADDED.message(playerName, guess, result.toColorString()));

                            if (guess.equals(session.getAnswer())) {
                                String winner = GameState.finishRound();
                                sendRoundOver(winner);
                            }
                        } catch (IllegalArgumentException e) {
                            sendTo(this, Event.GUESS_ERROR.message(e.getMessage()));
                        }
                    }

                    case EXIT -> {
                        return;
                    }

                    default -> System.out.println("Неизвестное событие: " + parsed.event());
                }
            }

        } catch (
                IOException e) {
            throw new RuntimeException(e);
        } finally {
            synchronized (handlers) {
                handlers.remove(this);
            }
            if (playerName != null) {
                GameState.removePlayer(playerName);
            }
            broadcast(Event.JOINED_ALL.message(allNames(), readyNames()));
        }
    }

    private void sendRoundOver(String winner) {
        Map<String, Integer> roundScores = GameState.getRoundScores();
        String all = allNames();

        StringBuilder table = new StringBuilder();
        for (String name : all.split(",")) {
            if (name.isEmpty()) continue;
            if (!table.isEmpty()) table.append("|");
            table.append(name).append("-").append(roundScores.getOrDefault(name, 0));
        }
        String tableStr = table.toString();

        synchronized (handlers) {
            for (Handler h : handlers) {
                if (h.playerName == null) continue;
                String text = h.playerName.equals(winner) ? "Вы победили!!" : "Вы проиграли..";
                h.getWriter().println(Event.ROUND_OVER.message(text, tableStr));
            }
        }
    }

    private void sendTo(Handler target, String message) {
        target.getWriter().println(message);
    }

    private void broadcast(String message) {
        synchronized (handlers) {
            for (Handler h : handlers) {
                if (h.playerName != null) {
                    h.getWriter().println(message);
                }
            }
        }
    }

    private void validateUsername(String name) {
        if (name.matches(".*[|\\-:].*")) {
            throw new IllegalArgumentException("Ник не должен содержать символы |, -, :");
        } if (name.length() > 12) {
            throw new IllegalArgumentException("Длина ника не должна превышать 12 символов");
        }
    }

    private String allNames() {
        StringBuilder sb = new StringBuilder();
        synchronized (handlers) {
            for (Handler h : handlers) {
                if (h.playerName != null) {
                    if (!sb.isEmpty()) sb.append(",");
                    sb.append(h.playerName);
                }
            }
        }
        return sb.toString();
    }

    private String readyNames() {
        return String.join(",", GameState.getReadyPlayers());
    }

    public PrintWriter getWriter() {
        return writer;
    }
}
