package itis.semestr_works.wordle;

import itis.semestr_works.wordle.game_logic.GameState;
import javafx.animation.ScaleTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;


public class WordleClient extends Application {
    private static final String SERVER_IP = "127.0.0.1";
    private static final int SERVER_PORT = 5002;

    private static final int SCENE_WIDTH = 850;
    private static final int SCENE_HEIGHT = 600;
    private static final int SPACING_BETWEEN_LETTERS = 5;
    private static final int SPACING_BETWEEN_WORDS = 5;
    private static final double WINDOW_SIZE_PERCENT_OF_ROOT = 0.75;
    private static final double SIDE_PANEL_SIZE_PERCENT_OF_ROOT = 0.25;
    private static final double GUESSES_PERCENT = 0.50;


    private Scene joinScene;
    private Scene lobbyScene;
    private Scene gameScene;

    private TextField nameField;
    private Label joinError;
    private Button joinButton;

    private Label joinedPlayers;
    private Label readyPlayers;
    private Button readyButton;
    private Button lobbyExitButton;

    private TextField guessField;
    private Button guessButton;
    private VBox guessesBox;
    private Label gameErrorMessage;
    private Button gameExitButton;
    private VBox historyBox;
    private Region dimmer;
    private VBox resultWindow;
    private Label resultLabel;
    private Label tableLabel;
    private Button windowExitButton;
    private Button nextRoundButton;
    private ScrollPane guessesScroll;
    private VBox playersList;

    private Stage stage;

    private PrintWriter writer;
    private BufferedReader reader;

    @Override
    public void start(Stage currentStage) {
        this.stage = currentStage;
        initScreens();

        connectToServer();

        // обрабатываем действия в окошке
        actionProcessing();
    }

    private void initJoinScreen() {
        Label joinTitle = new Label("Введите имя и нажмите войти");
        joinTitle.setStyle("-fx-font-size: 18px; -fx-padding: 20px;");

        nameField = new TextField();
        nameField.setPromptText("мое имя");
        nameField.setMaxWidth(280);
        nameField.setStyle("-fx-font-size: 16px;");

        joinError = new Label();
        joinError.setStyle("-fx-font-size: 16px; -fx-text-fill: red;");

        joinButton = new Button("Войти");
        joinButton.setStyle("-fx-font-size: 16px; -fx-padding: 10px 20px; -fx-background-radius: 15;");
        joinButton.setMaxWidth(Double.MAX_VALUE);

        VBox formBox = new VBox(SPACING_BETWEEN_WORDS, joinTitle, nameField, joinError, joinButton);
        formBox.setAlignment(Pos.CENTER);
        formBox.setMaxWidth(360);
        formBox.setTranslateX(-95);

        formBox.setStyle(
                "-fx-padding: 25;" +
                        "-fx-background-color: rgba(255, 255, 255, 0.75);" +
                        "-fx-background-radius: 15;"
        );

        VBox joinScreen = new VBox(formBox);
        joinScreen.setAlignment(Pos.CENTER);
        joinScreen.setStyle(
                "-fx-background-image: url('/join_screen.jpg');" +
                        "-fx-background-size: cover;" +
                        "-fx-background-position: center;"
        );

        joinScene = new Scene(joinScreen, SCENE_WIDTH, SCENE_HEIGHT);
    }

    private void initLobbyScreen() {
        Label lobbyTitle = new Label("Комната ожидания. Ждём всех...");
        lobbyTitle.setStyle("-fx-font-size: 16px;");

        joinedPlayers = new Label();
        joinedPlayers.setStyle("-fx-font-size: 16px;");

        readyPlayers = new Label();
        readyPlayers.setStyle("-fx-font-size: 16px;");

        readyButton = new Button("Готов/а");
        readyButton.setStyle("-fx-font-size: 16px; -fx-padding: 10px 20px; -fx-background-radius: 15;");

        lobbyExitButton = new Button("Выйти");
        lobbyExitButton.setStyle("-fx-font-size: 16px; -fx-padding: 10px 20px; -fx-background-radius: 15;");

        HBox buttonsRow = new HBox(15, readyButton, lobbyExitButton);
        buttonsRow.setAlignment(Pos.CENTER);

        VBox formBox = new VBox(SPACING_BETWEEN_WORDS, lobbyTitle, joinedPlayers, readyPlayers, buttonsRow);
        formBox.setAlignment(Pos.CENTER);
        formBox.setMaxWidth(420);
        formBox.setStyle("-fx-padding: 25; -fx-background-color: rgba(255, 255, 255, 0.75); -fx-background-radius: 15;");

        VBox lobbyScreen = new VBox(formBox);
        lobbyScreen.setAlignment(Pos.CENTER);
        lobbyScreen.setStyle(
                "-fx-background-image: url('/lobby_screen.jpg');" +
                        "-fx-background-size: cover;" +
                        "-fx-background-position: center;"
        );

        lobbyScene = new Scene(lobbyScreen, SCENE_WIDTH, SCENE_HEIGHT);
    }

    private void initGameScreen() {
        Label gameTitle = new Label("Загадано слово из " + GameState.WORD_LENGTH + " букв");
        gameTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white; -fx-padding: 20px");

        guessesBox = new VBox(SPACING_BETWEEN_WORDS);
        guessesBox.setAlignment(Pos.TOP_CENTER);

        guessField = new TextField();
        guessField.setPromptText("введите слово");
        guessField.setMaxWidth(280);
        guessField.setStyle("-fx-font-size: 18px; -fx-padding: 10px; -fx-background-radius: 10;");

        guessButton = new Button("Отправить");
        guessButton.setStyle("-fx-font-size: 18px; -fx-padding: 10px 25px; -fx-background-radius: 15;");

        gameErrorMessage = new Label();
        gameErrorMessage.setStyle("-fx-font-size: 20px;");


        guessesScroll = new ScrollPane(guessesBox);
        guessesScroll.setFitToWidth(true);
        guessesScroll.setPrefHeight(SCENE_HEIGHT*GUESSES_PERCENT);
        guessesScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        guessesScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        guessesScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        VBox gameContent = new VBox(SPACING_BETWEEN_WORDS, gameTitle, guessesScroll,
                guessField, guessButton, gameErrorMessage);


        // всплывающее окно
        dimmer = new Region();
        dimmer.setStyle("-fx-background-color: rgba(0,0,0,0.7);");
        dimmer.setVisible(false);

        resultLabel = new Label();
        tableLabel = new Label();
        nextRoundButton = new Button("Перейти к новому раунду");
        windowExitButton = new Button("Выйти");

        VBox resultText = new VBox(SPACING_BETWEEN_WORDS, resultLabel, tableLabel, nextRoundButton, windowExitButton);
        resultText.setStyle("-fx-padding: 25; -fx-background-color: rgba(255, 255, 255, 0.75); -fx-background-radius: 15; -fx-font-size: 20px;");

        resultWindow = new VBox(resultText);
        resultWindow.setAlignment(Pos.CENTER);
        resultWindow.setPrefSize(SCENE_WIDTH * WINDOW_SIZE_PERCENT_OF_ROOT, SCENE_HEIGHT * WINDOW_SIZE_PERCENT_OF_ROOT);
        resultWindow.setMaxSize(SCENE_WIDTH * WINDOW_SIZE_PERCENT_OF_ROOT, SCENE_HEIGHT * WINDOW_SIZE_PERCENT_OF_ROOT);
        resultWindow.setVisible(false);

        // центр: игра + всплывающее окно
        StackPane center = new StackPane(gameContent, dimmer, resultWindow);
        center.setAlignment(Pos.CENTER);
        center.setStyle(
                "-fx-background-image: url('/game.jpg');" +
                        "-fx-background-size: cover;" +
                        "-fx-background-position: center;"
        );

        // список игроков слева
        VBox playersBox = new VBox(SPACING_BETWEEN_WORDS);
        playersBox.setStyle("-fx-background-color: #f0edc0; -fx-padding: 10;");
        playersBox.setPrefWidth(SCENE_WIDTH * SIDE_PANEL_SIZE_PERCENT_OF_ROOT);

        Label playersTitle = new Label("Игроки:");
        playersList = new VBox(SPACING_BETWEEN_WORDS);


        Region playersSpacer = new Region();
        VBox.setVgrow(playersSpacer, Priority.ALWAYS);

        gameExitButton = new Button("Выйти");
        gameExitButton.setStyle("-fx-font-size: 20px; -fx-padding: 10px 20px; -fx-background-radius: 15;");
        gameExitButton.setMaxWidth(Double.MAX_VALUE);

        playersBox.getChildren().addAll(playersTitle, playersList, playersSpacer, gameExitButton);
        playersBox.setStyle("-fx-font-size: 20px; -fx-padding: 10px");

        // справа история раундов
        historyBox = new VBox(SPACING_BETWEEN_WORDS);
        historyBox.setStyle("-fx-padding: 10; -fx-font-size: 18px;");
        // прокрутка истории
        ScrollPane historyScroll = new ScrollPane(historyBox);
        historyScroll.setFitToWidth(true);
        historyScroll.setPrefWidth(SCENE_WIDTH*SIDE_PANEL_SIZE_PERCENT_OF_ROOT);
        historyScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        // корень
        BorderPane gameRoot = new BorderPane();
        gameRoot.setCenter(center);
        gameRoot.setLeft(playersBox);
        gameRoot.setRight(historyScroll);

        gameScene = new Scene(gameRoot, SCENE_WIDTH, SCENE_HEIGHT);
    }

    private void initScreens() {
        initJoinScreen();
        initLobbyScreen();
        initGameScreen();

        stage.setScene(joinScene);
        stage.setTitle("Wordle");
        stage.show();
    }

    private void actionProcessing() {
        joinButton.setOnAction(e -> {
            String name = nameField.getText().trim();
            if (!name.isEmpty() && writer != null) {
                writer.println(Event.JOIN.message(name));
            }
        });
        nameField.setOnAction(e -> joinButton.fire());

        readyButton.setOnAction(e -> {
            writer.println(Event.READY.message());
            readyButton.setDisable(true);
        });

        guessButton.setOnAction(e -> {
            String guess = guessField.getText().trim();
            if (!guess.isEmpty()) {
                writer.println(Event.GUESS.message(guess));
                guessField.clear();
            }
        });
        guessField.setOnAction(e -> guessButton.fire());
        lobbyExitButton.setOnAction(e -> doExit());
        gameExitButton.setOnAction(e -> doExit());
        windowExitButton.setOnAction(e -> doExit());

        nextRoundButton.setOnAction(e -> {
            resultWindow.setVisible(false);
            dimmer.setVisible(false);
            stage.setScene(lobbyScene);
            readyButton.setDisable(false);
        });
        stage.setOnCloseRequest(event -> {
            event.consume();
            doExit();
        });
    }

    private void connectToServer() {
        try {
            Socket socket = new Socket(SERVER_IP, SERVER_PORT);
            writer = new PrintWriter(new OutputStreamWriter(
                    socket.getOutputStream(), StandardCharsets.UTF_8), true);
            reader = new BufferedReader(new InputStreamReader(
                    socket.getInputStream(), StandardCharsets.UTF_8));

            new Thread(() -> {
                try {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        Event.Parsed parsed = Event.parse(line);
                        Platform.runLater(() -> handleEvent(parsed));
                    }
                } catch (IOException e) {
                    System.out.println(e.getMessage());
                }
            }).start();

        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    private void handleEvent(Event.Parsed parsed) {
        switch (parsed.event()) {
            case ROOM_FULL -> {
                joinError.setText(parsed.args()[0]);
            } case USERNAME_TAKEN ->
                    joinError.setText("Ник " + parsed.args()[0] + " уже занят");
            case USERNAME_INVALID -> {
                if (parsed.args().length>1) {
                    joinError.setText(parsed.args()[0]+":");
                } else {
                    joinError.setText(parsed.args()[0]);
                }
            }
            case JOINED_ALL -> {
                String all = parsed.args()[0];
                String ready = parsed.args()[1];
                String myName = nameField.getText().trim();

                boolean iAmIn = java.util.Arrays.asList(all.split(",")).contains(myName);
                if (!iAmIn) return;

                int readyCount = ready.isEmpty() ? 0 : ready.split(",").length;
                int allCount = all.split(",").length;
                joinedPlayers.setText("Игроки: " + all.replace(",", ", "));
                readyPlayers.setText("Готовы: " + readyCount + "/" + allCount);

                // обновляем боковую панель
                playersList.getChildren().clear();
                String[] players = all.split(",");
                for (String p : players) {
                    playersList.getChildren().add(new Label(p));
                }

                if (stage.getScene() == joinScene) {
                    stage.setScene(lobbyScene);
                    stage.setTitle("Wordle, " + nameField.getText().trim());
                }
            }
            case GAME_START -> {
                guessesBox.getChildren().clear();
                gameErrorMessage.setText("");
                guessField.setDisable(false);
                guessButton.setDisable(false);
                stage.setScene(gameScene);
                guessField.requestFocus();
            }
            case GUESS_ADDED -> {
                String playerName = parsed.args()[0];
                String word = parsed.args()[1];
                String[] colors = parsed.args()[2].split("#");

                HBox row = new HBox(SPACING_BETWEEN_LETTERS);
                row.setAlignment(Pos.CENTER_LEFT);

                Label nameLabel = new Label(playerName + ":");
                nameLabel.setMinWidth(90);
                nameLabel.setPrefWidth(90);
                nameLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: white;");
                row.getChildren().add(nameLabel);


                List<StackPane> cells = new ArrayList<>();
                for (int i = 0; i < word.length(); i++) {
                    String color = "#" + colors[i + 1];
                    StackPane cell = createCell(word.charAt(i), color);
                    cells.add(cell);
                    row.getChildren().add(cell);
                }
                guessesBox.getChildren().add(row);

                Platform.runLater(() -> {
                    guessesScroll.layout();
                    guessesScroll.setVvalue(1.0);
                });

                animateRow(cells, 0);
                gameErrorMessage.setText("");
            }
            case GUESS_ERROR -> {
                gameErrorMessage.setText("Ошибка: " + parsed.args()[0]);
                gameErrorMessage.setStyle("-fx-font-size: 14px; -fx-text-fill: #ff6b6b;");
            }

            case ROUND_OVER -> {
                String result = parsed.args()[0];
                String table = parsed.args()[1];  // "Аня-60|Элина-15|Боб-0"

                if (result.contains("Вы победили")) {
                    resultWindow.setStyle(
                            "-fx-background-image: url('/win_image.jpg');" +
                                    "-fx-background-size: cover;" +
                                    "-fx-background-position: center;");
                } else {
                    resultWindow.setStyle(
                            "-fx-background-image: url('/lose_image.jpg');" +
                                    "-fx-background-size: cover;" +
                                    "-fx-background-position: center;");
                }

                resultLabel.setText(result);
                tableLabel.setText(table.replace("|", "\n").replace("-", " - "));

                dimmer.setVisible(true);
                resultWindow.setVisible(true);
                guessField.setDisable(true);
                guessButton.setDisable(true);
            }
            case HISTORY -> {
                updateHistoryTable(parsed.args()[0]);
            }
            default -> System.out.println("Неизвестное событие: " + parsed.event());
        }
    }

    private StackPane createCell(char letter, String color) {
        Label label = new Label(String.valueOf(letter));
        label.setStyle("-fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold;");
        StackPane cell = new StackPane(label);
        cell.setMinSize(44, 44);
        cell.setPrefSize(44, 44);
        cell.setStyle("-fx-background-color: #d0d0d0; -fx-border-color: #999; -fx-background-radius: 4; -fx-border-radius: 4;");
        cell.setUserData(color);
        return cell;
    }

    private void animateRow(List<StackPane> cells, int index) {
        if (index >= cells.size()) return;

        StackPane cell = cells.get(index);
        String color = (String) cell.getUserData();

        ScaleTransition firstTransition = new ScaleTransition(Duration.millis(150), cell);
        firstTransition.setFromX(1);
        firstTransition.setToX(0);
        firstTransition.setOnFinished(e -> {
            cell.setStyle("-fx-background-color: " + color + "; -fx-border-color: #999;");
            ScaleTransition secondTransition = new ScaleTransition(Duration.millis(150), cell);
            secondTransition.setFromX(0);
            secondTransition.setToX(1);
            secondTransition.setOnFinished(e2 -> animateRow(cells, index + 1));
            secondTransition.play();
        });
        firstTransition.play();
    }

    private void updateHistoryTable(String summary) {
        historyBox.getChildren().clear();

        historyBox.getChildren().add(new Label("Очки за всё время:"));

        // заголовок таблицы
        HBox header = new HBox(10,
                fixedLabel("Игрок", SCENE_WIDTH*SIDE_PANEL_SIZE_PERCENT_OF_ROOT*0.33),
                fixedLabel("\uD83D\uDD76", SCENE_WIDTH*SIDE_PANEL_SIZE_PERCENT_OF_ROOT*0.33),
                fixedLabel("\uD83D\uDC51", SCENE_WIDTH*SIDE_PANEL_SIZE_PERCENT_OF_ROOT*0.33));
        historyBox.getChildren().add(header);

        // строки вида "Аня-120-2|Элина-45-0|Боб-30-1"
        for (String row : summary.split("\\|")) {
            String[] parts = row.split("-");
            if (parts.length < 3) continue;

            HBox hb = new HBox(10,
                    fixedLabel(parts[0], 80),
                    fixedLabel(parts[1], 80),
                    fixedLabel(parts[2], 80));
            historyBox.getChildren().add(hb);
        }
    }


    private Label fixedLabel(String text, double width) {
        Label l = new Label(text);
        l.setPrefWidth(width);
        return l;
    }

    private void doExit() {
        if (writer != null) {
            writer.println(Event.EXIT.message());
        }
        Platform.exit();
        System.exit(0);
    }
}
