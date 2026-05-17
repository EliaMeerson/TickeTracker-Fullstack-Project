package com.hit.client.controller;

import com.hit.client.model.Concert;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

import java.util.Map;

public class CartController {

    @FXML private ListView<Concert> cartListView;
    @FXML private Label totalPriceLabel;

    private Map<Concert, Integer> cartMap;
    private Runnable onCartUpdated;

    public void initData(Map<Concert, Integer> cartMap, Runnable onCartUpdated) {
        this.cartMap = cartMap;
        this.onCartUpdated = onCartUpdated;

        setupCartListView();
        refreshCart();
    }

    private void setupCartListView() {
        cartListView.setCellFactory(param -> new ListCell<Concert>() {
            @Override
            protected void updateItem(Concert concert, boolean empty) {
                super.updateItem(concert, empty);
                if (empty || concert == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    HBox hbox = new HBox(15);
                    hbox.setAlignment(Pos.CENTER_LEFT);

                    Label info = new Label(concert.getName() + " | $" + concert.getPrice() + " per ticket");

                    Region spacer = new Region();
                    HBox.setHgrow(spacer, Priority.ALWAYS);

                    Label qtyLabel = new Label("Qty:");
                    qtyLabel.setStyle("-fx-font-weight: bold;");
                    ComboBox<Integer> qtyCombo = new ComboBox<>();
                    qtyCombo.getItems().addAll(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
                    qtyCombo.setValue(cartMap.get(concert));
                    qtyCombo.setStyle("-fx-pref-width: 65px;");
                    qtyCombo.setOnAction(e -> {
                        cartMap.put(concert, qtyCombo.getValue());
                        updateTotal();
                        if (onCartUpdated != null) onCartUpdated.run();
                    });

                    Button removeBtn = new Button("🗑️ Remove");
                    removeBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-background-radius: 5;");
                    removeBtn.setOnAction(e -> {
                        cartMap.remove(concert);
                        refreshCart();
                        if (onCartUpdated != null) onCartUpdated.run();
                    });

                    hbox.getChildren().addAll(info, spacer, qtyLabel, qtyCombo, removeBtn);
                    setGraphic(hbox);
                }
            }
        });
    }

    private void refreshCart() {
        cartListView.getItems().clear();
        cartListView.getItems().addAll(cartMap.keySet());
        updateTotal();
    }

    private void updateTotal() {
        double total = 0;
        for (Map.Entry<Concert, Integer> entry : cartMap.entrySet()) {
            total += entry.getKey().getPrice() * entry.getValue();
        }
        totalPriceLabel.setText(String.format("$%.2f", total));
    }

    @FXML
    void handleCheckout(ActionEvent event) {
        if (cartMap.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Your cart is empty!");
            alert.show();
            return;
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION, "Purchase successful! Enjoy your concerts!");
        alert.setHeaderText("Order Confirmed");
        alert.showAndWait();

        cartMap.clear();
        if (onCartUpdated != null) onCartUpdated.run();
        handleClose(null);
    }

    @FXML
    void handleClose(ActionEvent event) {
        Stage stage = (Stage) cartListView.getScene().getWindow();
        stage.close();
    }
}