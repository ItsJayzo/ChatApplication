package chatapp;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;
    private String clientName;

    public ClientHandler(Socket socket) {
        this.socket = socket;

        try {
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            writer = new PrintWriter(socket.getOutputStream(), true);

            clientName = reader.readLine();
            ChatServer.broadcastMessage(clientName + " has joined the chat.", this);

        } catch (IOException e) {
            closeEverything();
        }
    }

    @Override
    public void run() {
        String messageFromClient;

        try {
            while ((messageFromClient = reader.readLine()) != null) {
                String fullMessage = clientName + ": " + messageFromClient;
                System.out.println(fullMessage);
                ChatServer.broadcastMessage(fullMessage, this);
            }
        } catch (IOException e) {
            // client disconnected
        } finally {
            closeEverything();
        }
    }

    public void sendMessage(String message) {
        writer.println(message);
    }

    public void closeEverything() {
        ChatServer.removeClient(this);

        try {
            if (reader != null) reader.close();
            if (writer != null) writer.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            System.out.println("Error closing client connection.");
        }
    }
}