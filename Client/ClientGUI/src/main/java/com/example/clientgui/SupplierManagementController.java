package com.example.clientgui;

import Entities.Supplier;
import Entities.UserType;
import connectionModule.ConnectionModule;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

public class SupplierManagementController {

    private boolean isShowAll;

    @FXML
    private Accordion supplierAccordion;
    @FXML
    private TableView<Supplier> typesTable;
    @FXML
    private TableColumn<Supplier, Integer> idColumn;
    @FXML
    private TableColumn<Supplier, String> nameColumn;
    @FXML
    private TableColumn<Supplier, String> phoneColumn;
    @FXML
    private TableColumn<Supplier, Integer> productIdColumn;

    @FXML
    private TextField searchField;
    @FXML
    private Button btnAddSupplier;
    @FXML
    private Button btnEditSupplier;
    @FXML
    private Button btnDelSupplier;
    @FXML
    private Button btnExit;

    private ObservableList<Supplier> supplierList;

    @FXML
    public void initialize() {
        isShowAll = true;
        supplierList = FXCollections.observableArrayList();

        if (Client.userType != UserType.ADMIN) {
            supplierAccordion.setVisible(false);
            btnAddSupplier.setVisible(false);
            btnEditSupplier.setVisible(false);
            btnDelSupplier.setVisible(false);
        }

        // Настройка колонок таблицы
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));
        productIdColumn.setCellValueFactory(new PropertyValueFactory<>("productId"));

        updatePage();
    }

    private void updatePage() {
        supplierList.clear();

        try {
            List<Supplier> suppliers = ConnectionModule.getAllSuppliers();
            supplierList.addAll(suppliers);
        } catch (Exception e) {
            AlertManager.getInstance().ErrorLog("Ошибка", "Ошибка соединения");
        }

        typesTable.setItems(supplierList);
    }

    @FXML
    void onSearch(ActionEvent event) {
        String searchText = searchField.getText().trim();
        if (searchText.isEmpty()) {
            updatePage();
        } else {
            searchSuppliers(searchText);
        }
    }

    private void searchSuppliers(String searchText) {
        ObservableList<Supplier> filteredSuppliers = FXCollections.observableArrayList();
        try {
            List<Supplier> suppliers = ConnectionModule.getAllSuppliers();
            for (Supplier supplier : suppliers) {
                if (supplier.getFullName().toLowerCase().contains(searchText.toLowerCase())) {
                    filteredSuppliers.add(supplier);
                }
            }
            typesTable.setItems(filteredSuppliers);
        } catch (Exception e) {
            AlertManager.getInstance().ErrorLog("Ошибка", "Не удалось выполнить поиск: " + e.getMessage());
        }
    }

    @FXML
    void onAddSupplier(ActionEvent event) {
        Client.supplier = null;
        Client.changingWindowUtility.showWindow(Client.changingWindowUtility.supplierEditView, Client.changingWindowUtility.supplierEditW, Client.changingWindowUtility.supplierEditH, "Добавление поставщика");
    }

    @FXML
    void onEditSupplier(ActionEvent event) {
        Supplier supplier = typesTable.getSelectionModel().getSelectedItem();
        if (supplier == null) return;

        Client.supplier = supplier;
        Client.changingWindowUtility.showWindow(Client.changingWindowUtility.supplierEditView, Client.changingWindowUtility.supplierEditW, Client.changingWindowUtility.supplierEditH, "Редактирование поставщика");
    }

    @FXML
    void onDelSupplier(ActionEvent event) {
        Supplier supplier = typesTable.getSelectionModel().getSelectedItem();
        if (supplier != null) {
            try {
                ConnectionModule.deleteSupplier(supplier.getId());
                AlertManager.getInstance().InformationLog("Успешно", "Поставщик успешно удалён.");
            } catch (Exception e) {
                AlertManager.getInstance().ErrorLog("Ошибка", "Ошибка соединения");
            }
        }
        updatePage();
    }

    @FXML
    void onExit(ActionEvent event) {
        Client.changingWindowUtility.showWindow(Client.changingWindowUtility.productView, Client.changingWindowUtility.productW, Client.changingWindowUtility.productH, "Товары");
    }
}
