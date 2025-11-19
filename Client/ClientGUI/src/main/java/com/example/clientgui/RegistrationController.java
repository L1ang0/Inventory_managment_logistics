package com.example.clientgui;

import Entities.Sex;
import Entities.Response;
import connectionModule.ConnectionModule;
import Entities.UserType;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;

import java.util.ArrayList;

public class RegistrationController {

    @FXML
    public void initialize() {

        comboSex.setConverter(new StringConverter<Sex>() {
            @Override
            public String toString(Sex sex) {
                String text;
                if (sex == Sex.MAN)
                    text = "Муж.";
                else text = "Жен.";
                return text;
            }

            @Override
            public Sex fromString(String s) {
                Sex sex = Sex.MAN;
                if (s.contains("Ж"))
                    sex = Sex.WOMAN;
                return sex;
            }
        });
        ArrayList<Sex> list = new ArrayList<>();
        list.add(Sex.MAN);
        list.add(Sex.WOMAN);
        ObservableList<Sex> sexes = FXCollections.observableList(list);

        comboSex.setItems(sexes);
    }

    @FXML
    private TextField fullnameInput;

    @FXML
    private TextField lognInput;

    @FXML
    private TextField ageInput;

    @FXML
    private ComboBox<Sex> comboSex;

    @FXML
    private PasswordField passwordInput;

    @FXML
    private PasswordField repeatPasswordInput;

    @FXML
    void onCancel(ActionEvent event) {
        Client.changingWindowUtility.showWindow(Client.changingWindowUtility.authorizationView, Client.changingWindowUtility.authorizationW, Client.changingWindowUtility.authorizationH, "Авторизация");
    }

    @FXML
    void onEnter(ActionEvent event) {
        var login = lognInput.getText();
        var password = passwordInput.getText();
        var repeatPassword = repeatPasswordInput.getText();
        var fullname = fullnameInput.getText();
        var sAge = ageInput.getText();
        var sex = comboSex.getValue();

        if (login.isEmpty() || password.isEmpty() || repeatPassword.isEmpty() || fullname.isEmpty() || sAge.isEmpty() || sex == null) {
            AlertManager.getInstance().WarningLog("Поля должны быть заполнены", "Заполните все поля!");
            return;
        }

        if (!password.equals(repeatPassword)) {
            AlertManager.getInstance().WarningLog("Ошибка", "Пароли должны совпадать!");
            return;
        }

        int age;
        try {
            age = Integer.parseInt(sAge);
            if (age < 16 || age > 90) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            AlertManager.getInstance().WarningLog("Ошибка!", "Введите целое число в графу возраста от 16 до 90");
            return;
        }

        Task<Void> registrationTask = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                if (ConnectionModule.checkIfLoginExists(login)) {
                    throw new Exception("Пользователь с таким логином уже существует");
                }

                Response response = ConnectionModule.registration(login, password, fullname, age, sex);
                if (response != Response.SUCCESSFULLY) {
                    throw new Exception("Ошибка при регистрации");
                }

                return null;
            }

            @Override
            protected void succeeded() {
                Client.userType = UserType.USER;
                Client.changingWindowUtility.showWindow(Client.changingWindowUtility.productView, Client.changingWindowUtility.productW, Client.changingWindowUtility.productH, "Товары");
            }

            @Override
            protected void failed() {
                Throwable exception = getException();
                AlertManager.getInstance().ErrorLog("Ошибка", exception.getMessage());
            }
        };

        new Thread(registrationTask).start();
    }
}
