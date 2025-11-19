package com.example.clientgui;

import Entities.Warehouse;
import Entities.UserType;
import connectionModule.ConnectionModule;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

public class WarehouseManagementController {

    boolean isShowAll;
    @FXML
    private Accordion warehouseAccordion;
    @FXML
    private TableView<Warehouse> typesTable;
    @FXML
    private TableColumn<Warehouse, Integer> idColumn;
    @FXML
    private TableColumn<Warehouse, String> nameColumn;
    @FXML
    private TableColumn<Warehouse, Integer> totalCapacityColumn;
    @FXML
    private TableColumn<Warehouse, Integer> availableCapacityColumn;

    @FXML
    private TextField searchField;
    private ObservableList<Warehouse> warehouseList;
    @FXML
    public void initialize() {
        isShowAll = true;
        warehouseList = FXCollections.observableArrayList();
        if (Client.userType != UserType.ADMIN) {
            warehouseAccordion.setVisible(false);
            btnAddWarehouse.setVisible(false);
            btnEditWarehouse.setVisible(false);
            btnDelWarehouse.setVisible(false);
        }

        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        totalCapacityColumn.setCellValueFactory(new PropertyValueFactory<>("totalCapacity"));
        availableCapacityColumn.setCellValueFactory(new PropertyValueFactory<>("availableCapacity"));

        updatePage();
    }
    @FXML
    private Button btnAddWarehouse;
    @FXML
    private Button btnEditWarehouse;
    @FXML
    private Button btnDelWarehouse;
    @FXML
    public Button btnExit;

    private void updatePage() {
        ObservableList<Warehouse> warehouseList = FXCollections.observableArrayList();

        try {
            List<Warehouse> warehouses = ConnectionModule.getAllWarehouses();

            for (Warehouse warehouse : warehouses) {
                int totalProducts = ConnectionModule.getTotalProductsByWarehouseId(warehouse.getId());
                warehouse.calculateAvailableCapacity(totalProducts);
            }

            warehouseList.addAll(warehouses);
        } catch (Exception e) {
            AlertManager.getInstance().ErrorLog("Ошибка", "Ошибка соединения");
        }

        typesTable.setItems(warehouseList);
    }
    @FXML
    void onSearch(ActionEvent event) {
        String searchText = searchField.getText().trim();
        if (searchText.isEmpty()) {
            updatePage();
        } else {
            searchWarehouses(searchText);
        }
    }

    private void searchWarehouses(String searchText) {
        ObservableList<Warehouse> filteredWarehouses = FXCollections.observableArrayList();
        try {
            List<Warehouse> warehouses = ConnectionModule.getAllWarehouses();
            for (Warehouse warehouse : warehouses) {
                if (warehouse.getName().toLowerCase().contains(searchText.toLowerCase())) {
                    filteredWarehouses.add(warehouse);
                }
            }
            typesTable.setItems(filteredWarehouses); 
        } catch (Exception e) {
            AlertManager.getInstance().ErrorLog("Ошибка", "Не удалось выполнить поиск: " + e.getMessage());
        }
    }
    @FXML
    void onAddWarehouse(ActionEvent event) {
        Client.warehouse = null;
        Client.changingWindowUtility.showWindow(Client.changingWindowUtility.warehouseEditView, Client.changingWindowUtility.warehouseEditW, Client.changingWindowUtility.warehouseEditH, "Добавление склада");
    }

    @FXML
    void onEditWarehouse(ActionEvent event) {
        Warehouse warehouse = typesTable.getSelectionModel().getSelectedItem();
        if (warehouse == null) return;

        Client.warehouse = warehouse;
        Client.changingWindowUtility.showWindow(Client.changingWindowUtility.warehouseEditView, Client.changingWindowUtility.warehouseEditW, Client.changingWindowUtility.warehouseEditH, "Редактирование склада");
    }

    @FXML
    void onDelWarehouse(ActionEvent event) {
        Warehouse warehouse = typesTable.getSelectionModel().getSelectedItem();
        if (warehouse != null) {
            try {
                if (ConnectionModule.hasProductsInWarehouse(warehouse.getId())) {
                    AlertManager.getInstance().ErrorLog("Ошибка", "Невозможно удалить склад, пока на складе имеются товары.");
                    return;
                }
                ConnectionModule.deleteWarehouse(warehouse.getId());
                AlertManager.getInstance().InformationLog("Успешно", "Склад успешно удалён.");
            } catch (Exception e) {
                AlertManager.getInstance().ErrorLog("Ошибка", "Ошибка соединения");
            }
        } else {
            AlertManager.getInstance().ErrorLog("Ошибка", "Выберите склад для удаления.");
        }
        updatePage();
    }

    @FXML
    void onExit(ActionEvent event) {
        Client.changingWindowUtility.showWindow(Client.changingWindowUtility.productView, Client.changingWindowUtility.productW, Client.changingWindowUtility.productH, "Товары");
    }
}
