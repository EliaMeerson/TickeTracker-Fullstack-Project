package com.hit.client.controller;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.hit.client.model.Concert;
import com.hit.client.network.ClientNetworkManager;
import com.hit.client.network.Request;
import com.hit.client.network.Response;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainSearchController {

    @FXML private ComboBox<String> countryCombo;
    @FXML private ComboBox<String> cityCombo;
    @FXML private TextField rangeField;
    @FXML private ListView<Concert> resultsListView;
    @FXML private Label statusLabel;
    @FXML private Button addConcertBtn;
    @FXML private Label userNameLabel;
    @FXML private Button cartBtn;
    private String userRole;
    private final Gson gson = new Gson();

    private final Map<Concert, Integer> shoppingCart = new HashMap<>();

    @FXML
    public void initialize() {
        countryCombo.setItems(FXCollections.observableArrayList("Show All", "Israel", "USA", "Russia", "Germany", "England"));
        cityCombo.setDisable(true);
        countryCombo.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            updateCityDropdown(newValue);
        });
    }

    public void setUserData(String name, String role) {
        this.userRole = role;
        userNameLabel.setText("Hello, " + name);
        statusLabel.setText("System is ready to search.");

        if ("ADMIN".equals(role)) {
            addConcertBtn.setVisible(true);
            addConcertBtn.setManaged(true);
        } else {
            addConcertBtn.setVisible(false);
            addConcertBtn.setManaged(false);
        }

        setupListView();
    }

    private void setupListView() {
        resultsListView.setCellFactory(param -> new ListCell<Concert>() {
            @Override
            protected void updateItem(Concert concert, boolean empty) {
                super.updateItem(concert, empty);
                if (empty || concert == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    HBox hbox = new HBox(10);
                    hbox.setAlignment(Pos.CENTER_LEFT);

                    Label info = new Label(concert.getName() + " | " + concert.getCity() + ", " + concert.getCountry() + " | $" + concert.getPrice());

                    Region spacer = new Region();
                    HBox.setHgrow(spacer, Priority.ALWAYS);

                    ComboBox<Integer> qtyCombo = new ComboBox<>();
                    qtyCombo.getItems().addAll(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
                    qtyCombo.getSelectionModel().selectFirst();
                    qtyCombo.setStyle("-fx-pref-width: 65px; -fx-background-radius: 5;");

                    Button addToCartBtn = new Button("ADD TO CART");
                    addToCartBtn.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5; -fx-cursor: hand; -fx-padding: 5 10;");
                    addToCartBtn.setOnAction(e -> addToCartSafe(concert, qtyCombo.getValue()));

                    hbox.getChildren().addAll(info, spacer, qtyCombo, addToCartBtn);

                    if ("ADMIN".equals(userRole)) {
                        Button editBtn = new Button("✏️");
                        editBtn.setStyle("-fx-background-radius: 50em; -fx-min-width: 35px; -fx-min-height: 35px; -fx-max-width: 35px; -fx-max-height: 35px; -fx-background-color: #e0e0e0; -fx-cursor: hand;");
                        editBtn.setOnAction(e -> openEditWindow(concert));
                        hbox.getChildren().add(editBtn);
                    }

                    setGraphic(hbox);
                }
            }
        });
    }

    private void addToCartSafe(Concert newConcert, int qty) {
        Concert existing = null;
        for (Concert c : shoppingCart.keySet()) {
            if (c.getId().equals(newConcert.getId())) {
                existing = c;
                break;
            }
        }
        if (existing != null) {
            shoppingCart.put(existing, shoppingCart.get(existing) + qty);
        } else {
            shoppingCart.put(newConcert, qty);
        }
        updateCartButton();
    }

    private void updateCartButton() {
        int totalItems = shoppingCart.values().stream().mapToInt(Integer::intValue).sum();
        Platform.runLater(() -> cartBtn.setText("🛒 Cart (" + totalItems + ")"));
    }

    private void updateCityDropdown(String selectedCountry) {
        if (selectedCountry == null || selectedCountry.equals("Show All")) {
            cityCombo.setItems(FXCollections.observableArrayList());
            cityCombo.setDisable(true);
            return;
        }
        cityCombo.setDisable(false);
        switch (selectedCountry) {
            case "Israel": cityCombo.setItems(FXCollections.observableArrayList("Tel Aviv", "Jerusalem", "Haifa", "Beersheba", "Eilat", "Ashkelon")); break;
            case "USA": cityCombo.setItems(FXCollections.observableArrayList("New York", "Los Angeles", "Chicago", "Houston", "Miami", "San Francisco")); break;
            case "Russia": cityCombo.setItems(FXCollections.observableArrayList("Moscow", "Saint Petersburg", "Novosibirsk", "Yekaterinburg", "Kazan", "Saratov")); break;
            case "Germany": cityCombo.setItems(FXCollections.observableArrayList("Berlin", "Munich", "Frankfurt", "Hamburg", "Cologne", "Stuttgart")); break;
            case "England": cityCombo.setItems(FXCollections.observableArrayList("London", "Manchester", "Birmingham", "Liverpool", "Leeds", "Bristol")); break;
        }
    }

    @FXML
    void handleSearch(ActionEvent event) {
        String country = countryCombo.getValue();
        String city = cityCombo.getValue();
        String rangeText = rangeField.getText();

        resultsListView.getItems().clear();
        statusLabel.setText("Searching...");

        new Thread(() -> {
            Response response;
            boolean needsClientFilter = false;

            if (country == null || country.equals("Show All")) {
                response = ClientNetworkManager.sendRequest(new Request("get_all_concerts", null));
            } else if (rangeText == null || rangeText.trim().isEmpty()) {
                response = ClientNetworkManager.sendRequest(new Request("get_all_concerts", null));
                needsClientFilter = true;
            } else {
                if (city == null || city.isEmpty()) {
                    updateStatusOnUI("Error: Range requires a specific city!", true);
                    return;
                }
                int range;
                try { range = Integer.parseInt(rangeText); }
                catch (NumberFormatException e) {
                    updateStatusOnUI("Error: Range must be a valid number!", true);
                    return;
                }
                Map<String, Object> body = new HashMap<>();
                body.put("country", country);
                body.put("city", city);
                body.put("range", range);
                response = ClientNetworkManager.sendRequest(new Request("find_in_range", body));
            }

            if (response != null && response.isSuccess()) {
                Type listType = new TypeToken<List<Concert>>(){}.getType();
                List<Concert> concerts = gson.fromJson((String) response.getData(), listType);

                if (needsClientFilter) {
                    concerts = concerts.stream()
                            .filter(c -> c.getCountry().equalsIgnoreCase(country))
                            .filter(c -> city == null || city.isEmpty() || c.getCity().equalsIgnoreCase(city))
                            .collect(java.util.stream.Collectors.toList());
                }

                List<Concert> finalConcerts = concerts;
                Platform.runLater(() -> {
                    if (finalConcerts.isEmpty()) {
                        statusLabel.setStyle("-fx-text-fill: #e74c3c;");
                        statusLabel.setText("No concerts found in this area.");
                    } else {
                        statusLabel.setStyle("-fx-text-fill: #27ae60;");
                        statusLabel.setText("Found " + finalConcerts.size() + " concerts!");
                        resultsListView.getItems().addAll(finalConcerts);
                    }
                });
            } else {
                updateStatusOnUI("Server Error: " + (response != null ? response.getData() : "Offline"), true);
            }
        }).start();
    }

    private void updateStatusOnUI(String message, boolean isError) {
        Platform.runLater(() -> {
            statusLabel.setStyle(isError ? "-fx-text-fill: #e74c3c;" : "-fx-text-fill: #2c3e50;");
            statusLabel.setText(message);
        });
    }

    @FXML
    void handleLogout(ActionEvent event) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/view/Login.fxml"));
            javafx.scene.Parent root = loader.load();

            javafx.stage.Stage stage = (javafx.stage.Stage) userNameLabel.getScene().getWindow();
            stage.setScene(new javafx.scene.Scene(root, 800, 600));
            stage.setTitle("TickeTracker - Login");
            stage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    void openCartWindow(ActionEvent event) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/view/Cart.fxml"));
            javafx.scene.Parent root = loader.load();

            CartController controller = loader.getController();
            controller.initData(shoppingCart, this::updateCartButton);

            Stage stage = new Stage();
            stage.setTitle("Shopping Cart");
            stage.setScene(new javafx.scene.Scene(root, 700, 500));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    void openAddConcertWindow(ActionEvent event) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/view/AddConcert.fxml"));
            javafx.scene.Parent root = loader.load();

            AddConcertController controller = loader.getController();
            controller.setOnComplete(() -> handleSearch(new ActionEvent()));

            Stage stage = new Stage();
            stage.setTitle("Add New Concert");
            stage.setScene(new javafx.scene.Scene(root, 600, 750));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openEditWindow(Concert concert) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/view/EditConcert.fxml"));
            javafx.scene.Parent root = loader.load();

            EditConcertController controller = loader.getController();
            controller.initData(concert, () -> handleSearch(new ActionEvent()));

            Stage stage = new Stage();
            stage.setTitle("Edit Concert");
            stage.setScene(new javafx.scene.Scene(root, 600, 750));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}