package com.example.clientgui;

import connectionModule.ConnectionModule;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import Entities.UserType;

public class AuthorizationController {

    @FXML
    private TextField loginInput;

    @FXML
    private PasswordField passwordInput;

    @FXML
    public void onEnter() {
        String login = loginInput.getText();
        String password = passwordInput.getText();

        Task<Void> task = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                try {
                    if (ConnectionModule.connectToServer()) {
                        UserType userType = ConnectionModule.singUp(login, password);
                        Platform.runLater(() -> {
                            if (userType == UserType.ADMIN) {
                                showAlert(AlertType.INFORMATION, "Успех", "Вы вошли как администратор.");
                                Client.userType = UserType.ADMIN;
                                Client.changingWindowUtility.showWindow(Client.changingWindowUtility.productView, Client.changingWindowUtility.productW, Client.changingWindowUtility.productH, "Товары");
                            } else if (userType == UserType.USER) {
                                showAlert(AlertType.INFORMATION, "Успех", "Вы вошли как пользователь.");
                                Client.userType = UserType.USER;
                                Client.changingWindowUtility.showWindow(Client.changingWindowUtility.productView, Client.changingWindowUtility.productW, Client.changingWindowUtility.productH, "Товары");
                            } else {
                                showAlert(AlertType.ERROR, "Ошибка", "Неверный логин или пароль.");
                            }
                        });
                    }
                } catch (Exception e) {
                    Platform.runLater(() -> {
                        showAlert(AlertType.ERROR, "Ошибка", "Произошла ошибка при попытке подключения.");
                    });
                }
                return null;
            }

        };

        new Thread(task).start();
    }
    @FXML
    void onRegistration(ActionEvent event) {
        Client.changingWindowUtility.showWindow(Client.changingWindowUtility.registrationView, Client.changingWindowUtility.registrationW, Client.changingWindowUtility.registrationH, "Регистрация");
    }
    private void showAlert(AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
