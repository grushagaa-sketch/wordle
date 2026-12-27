package itis.semestr_works.wordle;

import itis.semestr_works.wordle.game_logic.Dictionary;

import java.io.IOException;
import java.net.ServerSocket;

public class WordleServer {
    private static final int PORT = 5002;

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server started...");
            Dictionary.loadWords("words.txt");
            while (true) {
                new Handler(serverSocket.accept()).start();
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }
}
