package com.hit.controller;

import java.util.HashMap;
import java.util.Map;

public class ControllerFactory {
    private static ControllerFactory instance;
    private final Map<String, Controller> controllers;

    private ControllerFactory() {
        controllers = new HashMap<>();
    }

    public static synchronized ControllerFactory getInstance() {
        if (instance == null) {
            instance = new ControllerFactory();
        }

        return instance;
    }

    public void registerController(String controllerName, Controller controller) {
        controllers.put(controllerName, controller);
    }

    public Controller getController(String action) {
        return controllers.get("ConcertController");
    }
}