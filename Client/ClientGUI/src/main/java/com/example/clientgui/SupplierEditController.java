package com.example.clientgui;

import Entities.Supplier;
import connectionModule.ConnectionModule;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;

public class SupplierEditController {

    @FXML
    private TextField nameColumn;

    @FXML
    private TextField phoneColumn;

    @FXML
    private TextField productIdColumn;

    @FXML
    public void initialize() {
        // Если выбран поставщик, загружаем его данные
        if (Client.supplier != null) {
            nameColumn.setText(Client.supplier.getFullName());
            phoneColumn.setText(Client.supplier.getPhoneNumber());
            productIdColumn.setText(String.valueOf(Client.supplier.getProductId()));
        }
    }

    @FXML
    void onCancel(ActionEvent event) {
        Client.changingWindowUtility.showWindow(Client.changingWindowUtility.supplierView, Client.changingWindowUtility.supplierW, Client.changingWindowUtility.supplierH, "Поставщики");
    }

    @FXML
    void onOK(ActionEvent event) {
        String name = nameColumn.getText();
        String phone = phoneColumn.getText();
        String productIdText = productIdColumn.getText();

        // Проверка на пустые поля
        if (name.isEmpty() || phone.isEmpty() || productIdText.isEmpty()) {
            AlertManager.getInstance().ErrorLog("Ошибка", "Заполните все поля.");
            return;
        }

        // Проверка формата телефона
        if (!phone.matches("\\d{3}-\\d{2}-\\d{2}")) {
            AlertManager.getInstance().ErrorLog("Ошибка", "Номер телефона должен быть в формате ***-**-**.");
            return;
        }

        int productId;
        try {
            productId = Integer.parseInt(productIdText);
        } catch (NumberFormatException e) {
            AlertManager.getInstance().ErrorLog("Ошибка", "ID товара должен быть числом.");
            return;
        }

        try {
            // Проверка на существование товара с данным ID
            if (!ConnectionModule.productExistsById(productId)) {
                AlertManager.getInstance().ErrorLog("Ошибка", "Товар с ID \"" + productId + "\" не найден.");
                return;
            }

            // Сохранение или обновление данных о поставщике
            if (Client.supplier == null) {
                ConnectionModule.createSupplier(new Supplier(0, name, phone, productId));
            } else {
                Client.supplier.setFullName(name);
                Client.supplier.setPhoneNumber(phone);
                Client.supplier.setProductId(productId);
                ConnectionModule.editSupplier(Client.supplier);
            }

            // Переход на экран списка поставщиков
            Client.changingWindowUtility.showWindow(Client.changingWindowUtility.supplierView, Client.changingWindowUtility.supplierW, Client.changingWindowUtility.supplierH, "Поставщики");

        } catch (Exception e) {
            AlertManager.getInstance().ErrorLog("Ошибка", "Не удалось сохранить изменения.");
        }
    }
}
