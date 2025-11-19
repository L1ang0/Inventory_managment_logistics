package com.example.clientgui;

import Entities.Product;
import Entities.UserType;
import connectionModule.ConnectionModule;
import javafx.beans.value.ObservableValueBase;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ProductManagementController {


    boolean isShowAll;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @FXML
    private TableColumn<Product, Boolean> unloadedColumn;

    @FXML
    private TableView<Product> typesTable;
    @FXML
    private TableColumn<Product, String> nameColumn;
    @FXML
    private TableColumn<Product, String> categoryColumn;
    @FXML
    private TableColumn<Product, String> stockColumn;
    @FXML
    private TableColumn<Product, Integer> warehouseColumn;
    @FXML
    private TableColumn<Product, String> dateColumn;

    @FXML
    private TableColumn<Product, Integer> IdColumn;
    @FXML
    private Label labelShow;
    @FXML
    private Button btnShow;
    @FXML
    private Button usersButton;
    @FXML
    private Button WarehouseButton;
    @FXML
    private Button btnAdd;
    @FXML
    private Button btnEdit;
    @FXML
    private Button btnDel;
    @FXML
    private Button SupplierButton;

    @FXML
    private TextField searchField;

    @FXML
    public void initialize() {
        isShowAll = true;

        setupTableColumns();

        updatePage();


        if (Client.userType != UserType.ADMIN) {
            usersButton.setText("Профиль");
            btnAdd.setVisible(true);
            btnEdit.setVisible(true);
            btnDel.setVisible(true);
            WarehouseButton.setVisible(true);
            SupplierButton.setVisible(true);
        } else {
            labelShow.setVisible(true);
            btnShow.setVisible(true);
        }
        IdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        unloadedColumn.setCellValueFactory(new PropertyValueFactory<>("unloaded"));
        warehouseColumn.setCellValueFactory(new PropertyValueFactory<>("warehouseId")); // Отображение warehouseId

        stockColumn.setCellValueFactory(cellData -> new ObservableValueBase<>() {
            @Override
            public String getValue() {
                return String.valueOf(cellData.getValue().getQuantity());
            }
        });

        dateColumn.setCellValueFactory(cellData -> new ObservableValueBase<>() {
            @Override
            public String getValue() {
                LocalDate date = cellData.getValue().getDate();
                return (date != null) ? date.format(DATE_FORMATTER) : "";
            }
        });

        unloadedColumn.setCellFactory(tc -> new TableCell<>() {
            private final CheckBox checkBox = new CheckBox();

            @Override
            protected void updateItem(Boolean isUnloaded, boolean empty) {
                super.updateItem(isUnloaded, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    checkBox.setSelected(isUnloaded);
                    checkBox.setDisable(Client.userType == UserType.ADMIN);
                    if (Client.userType != UserType.ADMIN) {
                        checkBox.setOnAction(e -> {
                            Product product = getTableView().getItems().get(getIndex());
                            product.setUnloaded(checkBox.isSelected());
                            try {
                                ConnectionModule.editProduct(product);
                            } catch (Exception ex) {
                                AlertManager.getInstance().ErrorLog("Ошибка", "Не удалось обновить статус разгрузки");
                            }
                        });
                    }
                    setGraphic(checkBox);
                }
            }
        });
    }

    private void setupTableColumns() {
        IdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        unloadedColumn.setCellValueFactory(new PropertyValueFactory<>("unloaded"));
        warehouseColumn.setCellValueFactory(new PropertyValueFactory<>("warehouseId")); // Прямое отображение warehouseId

        stockColumn.setCellValueFactory(cellData -> new ObservableValueBase<>() {
            @Override
            public String getValue() {
                return String.valueOf(cellData.getValue().getQuantity());
            }
        });

        dateColumn.setCellValueFactory(cellData -> new ObservableValueBase<>() {
            @Override
            public String getValue() {
                LocalDate date = cellData.getValue().getDate();
                return (date != null) ? date.format(DATE_FORMATTER) : "";
            }
        });
    }

    private void loadProductData() {
        try {
            ObservableList<Product> products = FXCollections.observableArrayList(ConnectionModule.getAllProducts());
            typesTable.setItems(products);
        } catch (Exception e) {
            AlertManager.getInstance().ErrorLog("Ошибка", "Не удалось загрузить данные продуктов");
        }
    }

    private void updatePage() {
        ObservableList<Product> listEntities = FXCollections.observableArrayList();
        try {
            List<Product> list = isShowAll ? ConnectionModule.getAllProducts() : new ArrayList<>(ConnectionModule.getAllLowStockProducts());
            listEntities.addAll(list);
        } catch (Exception e) {
            AlertManager.getInstance().ErrorLog("Ошибка", "Ошибка соединения");
        }
        typesTable.setItems(listEntities);
    }

    @FXML
    void onAbout(ActionEvent event) {
        String textInfo = switch (Client.userType) {
            case ADMIN -> "Вы являетесь администратором. Вы можете проводить все операции с товарами, складами и поставщиками, кроме разгрузки, а также управлять всеми пользователями.";
            case USER -> "Вы являетесь пользователем. Вы можете проводить все операции с товарами, просматривать поставщиков и склады, а также управлять своим профилем.";
            default -> "";
        };
        AlertManager.getInstance().InformationLoga("Информация о проекте", textInfo);
    }

    @FXML
    void onSearch(ActionEvent event) {
        String searchText = searchField.getText().trim();
        if (searchText.isEmpty()) {
            // Если строка поиска пустая, обновляем страницу с полным списком продуктов
            updatePage();
        } else {
            // Если введен текст, ищем по названию продукта
            searchProducts(searchText);
        }
    }

    private void searchProducts(String searchText) {
        ObservableList<Product> filteredProducts = FXCollections.observableArrayList();
        try {
            List<Product> products = ConnectionModule.getAllProducts(); // Получаем все продукты
            for (Product product : products) {
                if (product.getName().toLowerCase().contains(searchText.toLowerCase())) {
                    filteredProducts.add(product); // Добавляем в список только те, которые соответствуют поиску
                }
            }
            typesTable.setItems(filteredProducts);
        } catch (Exception e) {
            AlertManager.getInstance().ErrorLog("Ошибка", "Не удалось выполнить поиск: " + e.getMessage());
        }
    }

    @FXML
    void onExit(ActionEvent event) {
        try {

            ConnectionModule.exit();
            Client.userType = UserType.UNDEFINED;
            Client.changingWindowUtility.showWindow(Client.changingWindowUtility.authorizationView, Client.changingWindowUtility.authorizationW, Client.changingWindowUtility.authorizationH, "Авторизация");
        } catch (IOException e) {
            AlertManager.getInstance().ErrorLog("Ошибка", "Ошибка соединения");
        }
    }

    @FXML
    void onAdd(ActionEvent event) {
        Client.product = null;
        Client.changingWindowUtility.showWindow(Client.changingWindowUtility.ProductEditView, Client.changingWindowUtility.productEditW, Client.changingWindowUtility.productEditH, "Добавление товара");
    }

    @FXML
    void onEdit(ActionEvent event) {
        Product product = typesTable.getSelectionModel().getSelectedItem();
        if (product == null) return;
        Client.product = product;
        Client.changingWindowUtility.showWindow(Client.changingWindowUtility.ProductEditView, Client.changingWindowUtility.productEditW, Client.changingWindowUtility.productEditH, "Редактирование товара");
    }

    @FXML
    void onDel(ActionEvent event) {
        Product product = typesTable.getSelectionModel().getSelectedItem();
        if (product != null) {
            try {
                // Добавляем проверку на наличие поставщиков для товара
                if (ConnectionModule.hasSuppliersForProduct(product.getId())) {
                    AlertManager.getInstance().ErrorLog("Ошибка", "Невозможно удалить товар, пока существуют связанные с ним поставщики.");
                    return;
                }
                // Если проверка пройдена, удаляем товар
                ConnectionModule.deleteProduct(product.getId());
                AlertManager.getInstance().InformationLog("Успешно", "Товар успешно удалён.");
            } catch (Exception e) {
                AlertManager.getInstance().ErrorLog("Ошибка", "Ошибка соединения");
            }
        } else {
            AlertManager.getInstance().ErrorLog("Ошибка", "Выберите товар для удаления.");
        }
        updatePage(); // Обновляем UI после успешного удаления
    }

    @FXML
    void onChangeShow(ActionEvent event) {
        isShowAll = !isShowAll;
        updatePage();
        btnShow.setText(isShowAll ? "Все товары" : "Разгружено");
        updatePage();
    }

    @FXML
    void onUsersManagement(ActionEvent event) {
        if (Client.userType == UserType.ADMIN)
            Client.changingWindowUtility.showWindow(Client.changingWindowUtility.userView, Client.changingWindowUtility.userW, Client.changingWindowUtility.userH, "Управление пользователями");
        else {
            Client.profile = null;
            Client.changingWindowUtility.showWindow(Client.changingWindowUtility.profileView, Client.changingWindowUtility.profileW, Client.changingWindowUtility.profileH, "Профиль");
        }
    }

    @FXML
    public void onWarehouseManagement(ActionEvent event) {
        Client.changingWindowUtility.showWindow(Client.changingWindowUtility.warehouseView, Client.changingWindowUtility.warehouseW, Client.changingWindowUtility.warehouseH, "Склады");
    }

    @FXML
    public void onSupplierManagement(ActionEvent event) {
        Client.changingWindowUtility.showWindow(Client.changingWindowUtility.supplierView, Client.changingWindowUtility.supplierW, Client.changingWindowUtility.supplierH, "Поставщики");
    }
}
