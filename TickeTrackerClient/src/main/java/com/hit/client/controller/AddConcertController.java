package com.hit.client.controller;

import com.hit.client.network.ClientNetworkManager;
import com.hit.client.network.Request;
import com.hit.client.network.Response;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.Map;

public class AddConcertController {

    @FXML private TextField nameField;
    @FXML private TextField countryField;
    @FXML private TextField cityField;
    @FXML private TextField dateField;
    @FXML private TextField priceField;
    @FXML private Label statusLabel;

    private Runnable onComplete;

    public void setOnComplete(Runnable onComplete) {
        this.onComplete = onComplete;
    }

    @FXML
    void handleAdd(ActionEvent event) {
        String name = nameField.getText();
        String country = countryField.getText();
        String city = cityField.getText();
        String date = dateField.getText();
        String priceStr = priceField.getText();

        if (name.isEmpty() || country.isEmpty() || city.isEmpty() || date.isEmpty() || priceStr.isEmpty()) {
            statusLabel.setText("Please fill all fields!");
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceStr);
        } catch (NumberFormatException e) {
            statusLabel.setText("Invalid price format! Must be a number.");
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        data.put("country", country.substring(0, 1).toUpperCase() + country.substring(1).toLowerCase());
        data.put("city", city);
        data.put("date", date);
        data.put("price", price);

        new Thread(() -> {
            Response response = ClientNetworkManager.sendRequest(new Request("add_concert", data));
            Platform.runLater(() -> {
                if (response != null && response.isSuccess()) {
                    if (onComplete != null) onComplete.run();
                    ((Stage) nameField.getScene().getWindow()).close();
                } else {
                    statusLabel.setText("Failed to add concert!");
                }
            });
        }).start();
    }
}