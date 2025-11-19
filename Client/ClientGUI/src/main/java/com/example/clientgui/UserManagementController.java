package com.example.clientgui;

import Entities.*;
import connectionModule.ConnectionModule;
import javafx.beans.value.ObservableValue;
import javafx.beans.value.ObservableValueBase;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.Callback;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.util.List;

public class UserManagementController {

    @FXML
    public void initialize() {
        if (Client.userType == UserType.ADMIN) {
            if (Client.login != null) {
                btnStatus.setDisable(!Client.login.equals("admin"));
                btnEdit.setDisable(!Client.login.equals("admin"));
                btnAddEmployee.setDisable(!Client.login.equals("admin"));
            } else {

                btnStatus.setDisable(true);
                btnEdit.setDisable(true);
                btnAddEmployee.setDisable(true);
            }
        }

        columnFullName.setCellValueFactory(userStringCellDataFeatures -> new ObservableValueBase<>() {
            @Override
            public String getValue() {
                return userStringCellDataFeatures.getValue().getProfile().getFullName();
            }
        });

        columnAge.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<User, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<User, String> userIntegerCellDataFeatures) {
                return new ObservableValueBase<>() {
                    @Override
                    public String getValue() {
                        return String.valueOf(userIntegerCellDataFeatures.getValue().getProfile().getAge());
                    }
                };
            }
        });

        columnSex.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<User, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<User, String> userStringCellDataFeatures) {
                return new ObservableValueBase<>() {
                    @Override
                    public String getValue() {
                        String text;
                        if (userStringCellDataFeatures.getValue().getProfile().getSex() == Sex.MAN) {
                            text = "Муж.";
                        } else {
                            text = "Жен.";
                        }
                        return text;
                    }
                };
            }
        });

        columnStatus.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<User, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<User, String> userStringCellDataFeatures) {
                return new ObservableValueBase<>() {
                    @Override
                    public String getValue() {
                        String text;
                        if (userStringCellDataFeatures.getValue().getStatus() == UserStatus.BANNED) {
                            text = "Заблокирован";
                        } else {
                            text = "";
                        }
                        return text;
                    }
                };
            }
        });

        updatePage();
    }

    private void updatePage() {
        if (Client.userType == UserType.ADMIN) {
            if (Client.login != null) {
                btnStatus.setDisable(!Client.login.equals("admin"));
                btnEdit.setDisable(!Client.login.equals("admin"));
            } else {
                btnStatus.setDisable(false);
                btnEdit.setDisable(false);
                btnAddEmployee.setDisable(false);
            }
        }

        ObservableList<User> users = FXCollections.observableArrayList();

        try {
            var list = ConnectionModule.getAllUsers();
            for (var item : list) {
                users.add(item);
            }
        } catch (Exception e) {
            AlertManager.getInstance().ErrorLog("Ошибка", "Ошибка соединения");
        }

        usersTable.setItems(null);
        usersTable.refresh();
        usersTable.setItems(users);
    }


    @FXML
    private Button btnStatus;

    @FXML
    private Button btnAddEmployee;
    @FXML
    private Button btnEdit;
    @FXML
    private TableView<User> usersTable;
    @FXML
    private TableColumn<User, String> columnFullName;

    @FXML
    private TableColumn<User, String> columnAge;

    @FXML
    private TableColumn<User, String> columnSex;
    @FXML
    private TableColumn<User, String> columnStatus;
    @FXML
    void onEdit(ActionEvent event) {
        var user = usersTable.getSelectionModel().getSelectedItem();
        if(user == null){
            AlertManager.getInstance().ErrorLog("Выберите пользователя в таблице!", "");
            return;
        }

        Client.user = user;
        Client.profile = user.getProfile();
        Client.changingWindowUtility.showWindow(Client.changingWindowUtility.profileView, Client.changingWindowUtility.profileW, Client.changingWindowUtility.profileH, "Редактирование профиля");
    }

    @FXML
    void onGoBack(ActionEvent event) {
        Client.changingWindowUtility.showWindow(Client.changingWindowUtility.productView, Client.changingWindowUtility.productW, Client.changingWindowUtility.productH, "Товары");
    }

    @FXML
    void onReport(ActionEvent event) {
        try {
            generateProductReport();

            generateWarehouseReport();

            generateSupplierReport();
            AlertManager.getInstance().InformationLog("Отчет", "Отчеты успешно созданы");
        } catch (Exception e) {
            AlertManager.getInstance().ErrorLog("Ошибка", "Не удалось создать отчеты: " + e.getMessage());
        }
    }

    private void generateProductReport() throws Exception {
        List<Product> products = ConnectionModule.getAllProducts();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter("products_report.txt", false))) {
            writer.write(String.format("%-10s %-20s %-15s %-20s %-20s %-20s%n" , "ID", "Название", "Количество", "Склад","Категория","Дата приезда"));
            writer.write("-------------------------------------------------------------------------------------------------------------\n");

            for (Product product : products) {
                writer.write(String.format("%-10d %-20s %-15d %-20s %-20s %-20s%n",
                        product.getId(), product.getName(), product.getQuantity(), product.getWarehouseId(), product.getCategory(),product.getDate()));
            }
        }
    }

    private void generateWarehouseReport() throws Exception {
        List<Warehouse> warehouses = ConnectionModule.getAllWarehouses();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter("warehouses_report.txt", false))) {
            writer.write(String.format("%-10s %-20s %-20s%n", "ID", "Название", "Общая вместимость"));
            writer.write("--------------------------------------------------------\n");

            for (Warehouse warehouse : warehouses) {
                writer.write(String.format("%-10d %-20s %-20d %n",
                        warehouse.getId(), warehouse.getName(), warehouse.getTotalCapacity()));
            }
        }
    }

    private void generateSupplierReport() throws Exception {
        List<Supplier> suppliers = ConnectionModule.getAllSuppliers();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("suppliers_report.txt", false))) {
            writer.write(String.format("%-15s %-20s %-20s %-15s%n", "ID поставщика", "ФИО", "Номер телефона", "ID товара"));
            writer.write("--------------------------------------------------------------------------------\n");
            for (Supplier supplier : suppliers) {
                writer.write(String.format("%-15s %-20s %-20s %-15s%n",
                        supplier.getId(), supplier.getFullName(), supplier.getPhoneNumber(), supplier.getProductId()));
            }
        }
    }

    @FXML
    void onAddEmployee(ActionEvent event) {
        Client.changingWindowUtility.showWindow(Client.changingWindowUtility.addEmployeeView, Client.changingWindowUtility.addEmployeeW, Client.changingWindowUtility.addEmployeeH, "Добавление библиотекаря");
    }

    @FXML
    void onChangeAccess(ActionEvent event) {
        var user = usersTable.getSelectionModel().getSelectedItem();
        if(user == null){
            AlertManager.getInstance().ErrorLog("Выберите пользователя в таблице!", "");
            return;
        }

        user.setStatus(user.getStatus() == UserStatus.BANNED? UserStatus.NOT_BANNED:UserStatus.BANNED);
        try {
            ConnectionModule.updateProfile(user.getId(), user);
            updatePage();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
