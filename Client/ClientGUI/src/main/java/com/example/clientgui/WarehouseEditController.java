package com.example.clientgui;

import Entities.Warehouse;
import connectionModule.ConnectionModule;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;

public class WarehouseEditController {

    @FXML
    private TextField nameColumn;

    @FXML
    private TextField totalCapacityColumn;

    @FXML
    private TextField availabilityColumn;

    private int usedCapacity = 0;

    @FXML
    public void initialize() {
        availabilityColumn.setVisible(false);

        if (Client.warehouse != null) {
            nameColumn.setText(Client.warehouse.getName());
            totalCapacityColumn.setText(String.valueOf(Client.warehouse.getTotalCapacity()));

            loadUsedCapacity();
        }

        totalCapacityColumn.textProperty().addListener((observable, oldValue, newValue) -> updateAvailableCapacity());
    }

    private void loadUsedCapacity() {
        try {
            if (Client.warehouse != null) {
                usedCapacity = ConnectionModule.getTotalProductsOnWarehouse(Client.warehouse.getId());
            }
            updateAvailableCapacity();
        } catch (Exception e) {
            AlertManager.getInstance().ErrorLog("Ошибка", "Не удалось загрузить данные о товарах на складе");
        }
    }

    private void updateAvailableCapacity() {
        try {
            int totalCapacity = Integer.parseInt(totalCapacityColumn.getText());
            int availableCapacity = totalCapacity - usedCapacity;
            availabilityColumn.setText(String.valueOf(availableCapacity));
        } catch (NumberFormatException e) {
            availabilityColumn.setText("");
        }
    }

    @FXML
    void onCancel(ActionEvent event) {
        Client.changingWindowUtility.showWindow(Client.changingWindowUtility.warehouseView, Client.changingWindowUtility.warehouseW, Client.changingWindowUtility.warehouseH, "Склады");
    }

    @FXML
    void onOK(ActionEvent event) {
        String name = nameColumn.getText();
        String totalCapacityText = totalCapacityColumn.getText();

        if (name.isEmpty() || totalCapacityText.isEmpty()) {
            AlertManager.getInstance().ErrorLog("Ошибка", "Введите все поля");
            return;
        }

        int totalCapacity;

        try {
            totalCapacity = Integer.parseInt(totalCapacityText);
        } catch (NumberFormatException e) {
            AlertManager.getInstance().ErrorLog("Ошибка", "Вместимость должна быть числом");
            return;
        }

        try {
            if (Client.warehouse == null) {
                usedCapacity = 0;
                int availableCapacity = totalCapacity - usedCapacity;
                ConnectionModule.createWarehouse(new Warehouse(0, name, totalCapacity, availableCapacity));
            } else {
                Client.warehouse.setName(name);
                Client.warehouse.setTotalCapacity(totalCapacity);
                loadUsedCapacity();
                int availableCapacity = totalCapacity - usedCapacity;
                Client.warehouse.setAvailableCapacity(availableCapacity);
                ConnectionModule.editWarehouse(Client.warehouse);
            }
            Client.changingWindowUtility.showWindow(Client.changingWindowUtility.warehouseView, Client.changingWindowUtility.warehouseW, Client.changingWindowUtility.warehouseH, "Склады");
        } catch (Exception e) {
            AlertManager.getInstance().ErrorLog("Ошибка", "Не удалось сохранить изменения");
        }
    }
}
