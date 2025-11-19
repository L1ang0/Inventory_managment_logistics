package com.example.clientgui;

import Entities.Product;
import connectionModule.ConnectionModule;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class ProductEditController {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public void initialize() {
        if (Client.product != null) {
            nameInput.setText(Client.product.getName());
            categoryInput.setText(Client.product.getCategory());
            quantityInput.setText(String.valueOf(Client.product.getQuantity()));

            if (Client.product.getDate() != null) {
                dateInput.setText(Client.product.getDate().format(DATE_FORMATTER));
            }

            if (Client.product != null) {
                warehouseIdInput.setText(String.valueOf(Client.product.getWarehouseId()));
            }
        }
    }

    @FXML
    private TextField nameInput;

    @FXML
    private TextField categoryInput;

    @FXML
    private TextField dateInput;

    @FXML
    private TextField quantityInput;
    @FXML
    private TextField warehouseIdInput;

    @FXML
    void onCancel(ActionEvent event) {

        Client.changingWindowUtility.showWindow(Client.changingWindowUtility.productView, Client.changingWindowUtility.productW, Client.changingWindowUtility.productH, "Продукты");
    }

    @FXML
    void onOK(ActionEvent event) {
        String name = nameInput.getText();
        String category = categoryInput.getText();
        String quantityText = quantityInput.getText();
        String dateText = dateInput.getText();
        String warehouseIdText = warehouseIdInput.getText();


        if (name.isEmpty() || category.isEmpty() || quantityText.isEmpty() || dateText.isEmpty() || warehouseIdText.isEmpty()) {
            System.out.println("Ошибка: Не все поля заполнены.");
            AlertManager.getInstance().ErrorLog("Ошибка!", "Введите все поля");
            return;
        }

        int totalInWarehouse = 0;
        if (Client.product != null) {
            try {
                var list = ConnectionModule.getAllWarehouseRecordsForAllUsers();
                for (var record : list) {
                    if (Client.product.getId() == record.getProduct().getId()) {
                        totalInWarehouse += record.getQuantity();
                    }
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        int quantity;
        LocalDate date;
        int warehouseId;
        try {
            quantity = Integer.parseInt(quantityText);
            date = LocalDate.parse(dateText, DATE_FORMATTER);
            warehouseId = Integer.parseInt(warehouseIdText);

            System.out.println("Количество: " + quantity + ", Дата: " + date + ", ID склада: " + warehouseId);

            // Проверка количества
            if (quantity < totalInWarehouse) {
                System.out.println("Ошибка: Количество меньше, чем на складе (" + totalInWarehouse + ").");
                AlertManager.getInstance().ErrorLog("Ошибка", "Количество должно быть больше чем " + totalInWarehouse + " (уже на складе)");
                return;
            }

            // Проверка существования склада
            if (!ConnectionModule.doesWarehouseExist(warehouseId)) {
                System.out.println("Ошибка: Склад с ID " + warehouseId + " не существует.");
                AlertManager.getInstance().ErrorLog("Ошибка!", "Склад с ID " + warehouseId + " не существует.");
                return;
            }

        } catch (NumberFormatException e) {
            System.out.println("Ошибка: Неверный формат данных (Количество и ID склада должны быть числами).");
            AlertManager.getInstance().ErrorLog("Ошибка", "Количество и ID склада должны быть числом, а дата в формате YYYY-MM-DD");
            return;
        } catch (DateTimeParseException e) {
            System.out.println("Ошибка: Неверный формат даты (должна быть в формате YYYY-MM-DD).");
            AlertManager.getInstance().ErrorLog("Ошибка", "Дата должна быть в формате YYYY-MM-DD");
            return;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        try {
            if (Client.product == null) {
                Product newProduct = new Product(0, name, category, quantity, date, warehouseId);
                System.out.println("Создание нового продукта: " + newProduct);
                ConnectionModule.createProduct(newProduct);

            } else {
                Client.product.setName(name);
                Client.product.setCategory(category);
                Client.product.setQuantity(quantity);
                Client.product.setDate(date);
                Client.product.setWarehouseId(warehouseId);
                System.out.println("Отправка команды EDIT_PRODUCT с данными: " + Client.product);
                ConnectionModule.editProduct(Client.product);
            }

            Client.changingWindowUtility.showWindow(Client.changingWindowUtility.productView, Client.changingWindowUtility.productW, Client.changingWindowUtility.productH, "Продукты");

        } catch (Exception e) {
            System.out.println("Ошибка при сохранении продукта.");
            AlertManager.getInstance().ErrorLog("Ошибка!", "Не удалось сохранить продукт.");
        }
    }
}
