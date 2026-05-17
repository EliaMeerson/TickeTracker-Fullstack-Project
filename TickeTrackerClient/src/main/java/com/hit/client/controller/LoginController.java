package com.hit.client.controller;

import com.google.gson.Gson;
import com.hit.client.model.User;
import com.hit.client.network.ClientNetworkManager;
import com.hit.client.network.Request;
import com.hit.client.network.Response;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

import java.util.HashMap;
import java.util.Map;

public class LoginController {

    @FXML private HBox nameFieldsBox; // הקופסה של השמות
    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Button loginBtn;
    @FXML private Button registerBtn;

    private boolean isRegisterMode = false;
    private final Gson gson = new Gson();

    @FXML
    void handleLogin(ActionEvent event) {
        if (isRegisterMode) {
            isRegisterMode = false;
            nameFieldsBox.setVisible(false);
            nameFieldsBox.setManaged(false);
            loginBtn.setText("Login");
            registerBtn.setText("Sign Up / Register");
            errorLabel.setText("");
            return;
        }

        String email = emailField.getText();
        String pass = passwordField.getText();

        if (email.isEmpty() || pass.isEmpty()) {
            showError("Please enter email and password!");
            return;
        }

        new Thread(() -> {
            Map<String, String> credentials = new HashMap<>();
            credentials.put("email", email);
            credentials.put("password", pass);

            Request request = new Request("login", credentials);
            Response response = ClientNetworkManager.sendRequest(request);

            Platform.runLater(() -> {
                if (response != null && response.isSuccess()) {
                    String jsonStr = (String) response.getData();
                    User loggedInUser = gson.fromJson(jsonStr, User.class);
                    openMainScreen(loggedInUser.getFirstName() + " " + loggedInUser.getLastName(), loggedInUser.getRole());
                } else {
                    showError("Invalid email or password!");
                }
            });
        }).start();
    }

    @FXML
    void handleRegister(ActionEvent event) {
        if (!isRegisterMode) {
            isRegisterMode = true;
            nameFieldsBox.setVisible(true);
            nameFieldsBox.setManaged(true);
            loginBtn.setText("Back to Login");
            registerBtn.setText("Confirm Registration");
            errorLabel.setStyle("-fx-text-fill: #0071c2; -fx-font-weight: bold;");
            errorLabel.setText("Please enter your name to register.");
            return;
        }

        String email = emailField.getText();
        String pass = passwordField.getText();
        String fName = firstNameField.getText();
        String lName = lastNameField.getText();

        if (email.isEmpty() || pass.isEmpty() || fName.isEmpty() || lName.isEmpty()) {
            showError("Please fill all fields to register.");
            return;
        }

        new Thread(() -> {
            Map<String, String> data = new HashMap<>();
            data.put("email", email);
            data.put("password", pass);
            data.put("firstName", fName);
            data.put("lastName", lName);

            Request request = new Request("register", data);
            Response response = ClientNetworkManager.sendRequest(request);

            Platform.runLater(() -> {
                if (response != null && response.isSuccess()) {
                    errorLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                    errorLabel.setText("Registration successful! You can now login.");

                    isRegisterMode = false;
                    nameFieldsBox.setVisible(false);
                    nameFieldsBox.setManaged(false);
                    loginBtn.setText("Login");
                    registerBtn.setText("Register");
                    passwordField.clear();
                } else {
                    showError("Email already exists!");
                }
            });
        }).start();
    }

    @FXML
    void handleGuest(ActionEvent event) {
        openMainScreen("Guest", "GUEST");
    }

    private void showError(String message) {
        Platform.runLater(() -> {
            errorLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
            errorLabel.setText(message);
        });
    }

    private void openMainScreen(String name, String role) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/view/MainSearch.fxml"));
            javafx.scene.Parent root = loader.load();

            MainSearchController mainController = loader.getController();
            mainController.setUserData(name, role);

            javafx.stage.Stage stage = (javafx.stage.Stage) emailField.getScene().getWindow();

            javafx.scene.Scene scene = new javafx.scene.Scene(root, 1024, 768);
            stage.setScene(scene);
            stage.setTitle("TickeTracker - Search Concerts");
            stage.setResizable(true);
            stage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
            showError("System error: Could not load main screen.");
        }
    }
}