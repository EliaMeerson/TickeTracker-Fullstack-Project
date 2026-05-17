package com.hit.server;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.hit.controller.Controller;
import com.hit.controller.ControllerFactory;

import java.io.*;
import java.lang.reflect.Type;
import java.net.Socket;
import java.util.Scanner;

public class HandleRequest implements Runnable {
    private final Socket clientSocket;
    private final Gson gson;

    public HandleRequest(Socket clientSocket) {
        this.clientSocket = clientSocket;
        this.gson = new Gson();
    }

    @Override
    public void run() {
        try (
                Scanner reader = new Scanner(new InputStreamReader(clientSocket.getInputStream()));
                PrintWriter writer = new PrintWriter(new OutputStreamWriter(clientSocket.getOutputStream()), true)
        ) {
            if (reader.hasNextLine()) {
                String jsonRequest = reader.nextLine();

                Type requestType = new TypeToken<Request>(){}.getType();
                Request request = gson.fromJson(jsonRequest, requestType);

                String action = request.getAction();
                Controller controller = ControllerFactory.getInstance().getController(action);

                if (controller != null) {
                    Response response = controller.processRequest(request);
                    writer.println(gson.toJson(response));
                } else {
                    Response errorResponse = new Response(false, "Controller not found for action: " + action);
                    writer.println(gson.toJson(errorResponse));
                }
            }
        } catch (Exception e) {
            System.err.println("Communication error: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}