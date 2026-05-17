package com.hit.server;

import com.hit.controller.ConcertController;
import com.hit.controller.ControllerFactory;
import com.hit.dao.ConcertDaoImpl;
import com.hit.service.CityGraphService;
import com.hit.service.ConcertService;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server implements Runnable {
    private ServerSocket serverSocket;
    private final int port;
    private volatile boolean stop = false;
    private ExecutorService threadPool;

    public Server(int port) {
        this.port = port;
        try {
            this.serverSocket = new ServerSocket(port);
        } catch (IOException e) {
            System.err.println("Could not open port " + port);
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        ConcertDaoImpl dao = new ConcertDaoImpl();
        CityGraphService graphService = new CityGraphService();
        ConcertService concertService = new ConcertService(dao, graphService);
        ConcertController controller = new ConcertController(concertService);

        ControllerFactory.getInstance().registerController("ConcertController", controller);

        this.threadPool = Executors.newFixedThreadPool(10);
        System.out.println("Server is running and listening on port " + port + "...");

        try {
            while (!stop) {
                Socket clientSocket = serverSocket.accept();
                threadPool.execute(new HandleRequest(clientSocket));
            }
        } catch (IOException e) {
            if (!stop) {
                e.printStackTrace();
            }
        } finally {
            if (threadPool != null) {
                threadPool.shutdown();
            }
        }
    }

    public void stop() {
        this.stop = true;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}