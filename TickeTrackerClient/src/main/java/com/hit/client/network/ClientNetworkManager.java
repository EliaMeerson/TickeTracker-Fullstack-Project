package com.hit.client.network;

import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ClientNetworkManager {

    private static final String SERVER_IP = "127.0.0.1";
    private static final int SERVER_PORT = 12345;
    private static final Gson gson = new Gson();

    public static Response sendRequest(Request request) {
        String jsonRequest = gson.toJson(request);

        try (
                Socket socket = new Socket(SERVER_IP, SERVER_PORT);
                PrintWriter writer = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
                Scanner reader = new Scanner(new InputStreamReader(socket.getInputStream()))
        ) {
            writer.println(jsonRequest);

            if (reader.hasNextLine()) {
                String jsonResponse = reader.nextLine();
                return gson.fromJson(jsonResponse, Response.class);
            }
        } catch (Exception e) {
            System.err.println("Communication error: " + e.getMessage());
        }

        return new Response(false, "Failed to connect to server.");
    }
}