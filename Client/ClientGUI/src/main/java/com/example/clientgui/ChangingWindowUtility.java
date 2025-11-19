package com.example.clientgui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Pair;

import java.io.IOException;

public class ChangingWindowUtility {

    public final String addEmployeeView = "AddEmployeeView.fxml";
    public final double addEmployeeW = 310;
    public final double addEmployeeH = 420;
    public final String authorizationView = "AuthorizationView.fxml";
    public final double authorizationW = 350;
    public final double authorizationH = 350;

    public final String registrationView = "RegistrationView.fxml";
    public final double registrationW = 310;
    public final double registrationH = 420;

    public final String profileView = "ProfileView.fxml";
    public final double profileW = 350;
    public final double profileH = 420;

    public final String ProductEditView = "ProductEditView.fxml";
    public final double productEditW = 480;
    public final double productEditH = 400;

    public final String productView = "ProductManagementView.fxml";
    public final double productW = 1000;
    public final double productH = 700;

    public final String warehouseEditView = "WarehouseEditView.fxml";
    public final double warehouseEditW = 400;
    public final double warehouseEditH = 300;

    public final String warehouseView = "WarehouseManagementView.fxml";
    public final double warehouseW = 900;
    public final double warehouseH = 700;

    public final String supplierEditView = "SupplierEditView.fxml";
    public final double supplierEditW = 400;
    public final double supplierEditH = 300;

    public final String supplierView = "SupplierManagementView.fxml";
    public final double supplierW = 900;
    public final double supplierH = 700;

    public final String userView = "UserManagementView.fxml";
    public final double userW = 800;
    public final double userH = 400;
    private final Stage stage;
    public <ControllerType> Pair<ControllerType, Scene> getScene(String viewName, double width, double height) {

        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource( viewName));
            Scene scene = new Scene(fxmlLoader.load(), width, height);
            ControllerType controller = fxmlLoader.getController();
            return new Pair<>(controller, scene);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public <ControllerType, ItemType> Pair<ControllerType, ItemType> getItem(String itemName) {

        try {
            FXMLLoader fxmlLoader = new FXMLLoader(Client.class.getResource(itemName));
            ItemType item = fxmlLoader.load();
            ControllerType controller = fxmlLoader.getController();
            return new Pair<>(controller, item);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void showWindow(Scene scene, String title) {
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        stage.setTitle(title);
        stage.setScene(scene);
        stage.show();
    }

    public void showWindow(String name, double width, double height, String title) {
        stage.setTitle(title);
        var scene = getScene(name, width, height).getValue();
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
    }

    public ChangingWindowUtility(Stage stage) {
        this.stage = stage;
    }
}
