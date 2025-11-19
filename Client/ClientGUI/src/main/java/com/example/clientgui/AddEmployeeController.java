package com.example.clientgui;

import Entities.Response;
import Entities.Sex;
import Entities.UserProfile;
import connectionModule.ConnectionModule;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;

public class AddEmployeeController {

    @FXML
    private TextField lognInput;

    @FXML
    private PasswordField passwordInput;

    @FXML
    private PasswordField repeatPasswordInput;

    @FXML
    private TextField fullNameInput;

    @FXML
    private TextField ageInput;

    @FXML
    private ComboBox<Sex> comboSex;

    @FXML
    public void initialize() {
        // Установка элементов в comboSex
        comboSex.setConverter(new StringConverter<Sex>() {
            @Override
            public String toString(Sex sex) {
                return sex == Sex.MAN ? "Муж." : "Жен.";
            }

            @Override
            public Sex fromString(String s) {
                return s.contains("Ж") ? Sex.WOMAN : Sex.MAN;
            }
        });

        ObservableList<Sex> sexes = FXCollections.observableArrayList(Sex.MAN, Sex.WOMAN);
        comboSex.setItems(sexes);
    }

    @FXML
    void onCancel(ActionEvent event) {
        Client.changingWindowUtility.showWindow(Client.changingWindowUtility.authorizationView, Client.changingWindowUtility.authorizationW, Client.changingWindowUtility.authorizationH, "Авторизация");
    }

    @FXML
    void onEnter(ActionEvent event) {
        var login = lognInput.getText();
        var password = passwordInput.getText();
        var repeatPassword = repeatPasswordInput.getText();
        var fullName = fullNameInput.getText();
        var ageText = ageInput.getText();
        var sex = comboSex.getValue();

        // Проверка заполненности полей
        if (login.isEmpty() || password.isEmpty() || repeatPassword.isEmpty() || fullName.isEmpty() || ageText.isEmpty() || sex == null) {
            AlertManager.getInstance().WarningLog("Поля должны быть заполнены", "Заполните все поля!");
            return;
        }

        // Проверка совпадения паролей
        if (!password.equals(repeatPassword)) {
            AlertManager.getInstance().WarningLog("Ошибка", "Пароли должны совпадать!");
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageText);
            if (age < 16 || age > 90) {
                AlertManager.getInstance().WarningLog("Ошибка", "Возраст должен быть в диапазоне от 16 до 90 лет.");
                return;
            }
        } catch (NumberFormatException e) {
            AlertManager.getInstance().WarningLog("Ошибка", "Введите корректное число в графу возраста.");
            return;
        }

        UserProfile profile = new UserProfile(0, fullName, age, sex);

        try {
            if (ConnectionModule.addAdminWithProfile(login, password, fullName, age, sex) == Response.SUCCESSFULLY) {
                AlertManager.getInstance().InformationLog("Успешно", "Новый сотрудник зарегистрирован");
                Client.changingWindowUtility.showWindow(Client.changingWindowUtility.userView, Client.changingWindowUtility.userW, Client.changingWindowUtility.userH, "Пользователи");
            } else {
                AlertManager.getInstance().ErrorLog("Ошибка", "Пользователь с таким логином уже существует");
            }
        } catch (Exception e) {
            AlertManager.getInstance().ErrorLog("Ошибка соединения", "Не удалось подключиться к серверу. Попробуйте позже.");
        }
    }
}

