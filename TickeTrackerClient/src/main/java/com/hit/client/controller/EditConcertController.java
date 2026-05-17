package com.hit.client.controller;

import com.hit.client.model.Concert;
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

public class EditConcertController {

    @FXML private TextField nameField;
    @FXML private TextField countryField;
    @FXML private TextField cityField;
    @FXML private TextField dateField;
    @FXML private TextField priceField;
    @FXML private Label statusLabel;

    private Concert currentConcert;
    private Runnable onComplete;

    public void initData(Concert concert, Runnable onComplete) {
        this.currentConcert = concert;
        this.onComplete = onComplete;

        nameField.setText(concert.getName());
        countryField.setText(concert.getCountry());
        cityField.setText(concert.getCity());
        dateField.setText(concert.getDate().toString());
        priceField.setText(String.valueOf(concert.getPrice()));
    }

    @FXML
    void handleSave(ActionEvent event) {
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("id", currentConcert.getId());
            data.put("name", nameField.getText());
            data.put("country", countryField.getText());
            data.put("city", cityField.getText());
            data.put("date", dateField.getText());
            data.put("price", Double.parseDouble(priceField.getText()));

            new Thread(() -> {
                Response response = ClientNetworkManager.sendRequest(new Request("update_concert", data));
                Platform.runLater(() -> finishAction(response));
            }).start();
        } catch (Exception e) {
            statusLabel.setText("Invalid price format!");
        }
    }

    @FXML
    void handleDelete(ActionEvent event) {
        new Thread(() -> {
            Map<String, Long> data = new HashMap<>();
            data.put("id", currentConcert.getId());
            Response response = ClientNetworkManager.sendRequest(new Request("delete_concert", data));
            Platform.runLater(() -> finishAction(response));
        }).start();
    }

    private void finishAction(Response response) {
        if (response != null && response.isSuccess()) {
            if (onComplete != null) onComplete.run();
            ((Stage) nameField.getScene().getWindow()).close();
        } else {
            statusLabel.setText("Operation failed!");
        }
    }
}