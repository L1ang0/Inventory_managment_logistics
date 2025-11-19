package connectionModule;

import Entities.*;
import Entities.Response;
import Entities.WarehouseRecord;
import Entities.UserProfile;
import Entities.Sex;
import Entities.UserType;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

public class ConnectionModule {

    static Socket connectionSocket;
    private static final String serverIp;
    private static final int serverPort;
    static ObjectOutputStream objectOutputStream;
    static ObjectInputStream objectInputStream;

    private static Properties getPropertiesFromConfig() throws IOException {

        var properties = new Properties();
        String propFileName = "Client/ConnectionModule/src/main/resources/config.properties";
        var inputStream = new FileInputStream(propFileName);
        if (inputStream == null)
            throw new FileNotFoundException("property file '" + propFileName + "' not found in the classpath");
        properties.load(inputStream);
        return properties;
    }

    static {
        try {
            var properties = getPropertiesFromConfig();
            serverIp = properties.getProperty("serverIp");
            serverPort = Integer.parseInt(properties.getProperty("serverPort"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static boolean connectToServer() throws IOException {

        connectionSocket = new Socket(serverIp, serverPort);
        if (!connectionSocket.isConnected()) return false;
        objectOutputStream = new ObjectOutputStream(connectionSocket.getOutputStream());
        objectInputStream = new ObjectInputStream(connectionSocket.getInputStream());
        return true;
    }

    private static void sendObject(Serializable object) throws IOException {

        objectOutputStream.writeObject(object);
        objectOutputStream.flush();
    }

    private static  <T> T receiveObject() throws Exception {
        try {

            return (T) objectInputStream.readObject();
        } catch (EOFException e) {
            System.out.println("Client disconnected or stream ended.");
            throw e;
        }
    }

    public static UserType singUp(String login, String password) throws Exception {
        sendObject(AuthorizationCommand.AUTHORIZE);
        sendObject(login);
        sendObject(password);
        return receiveObject();
    }


    public static Response registration(String login, String password, String fullName, int age, Sex sex) throws Exception {

        sendObject(AuthorizationCommand.REGISTER);
        sendObject(login);
        sendObject(password);
        sendObject(fullName);
        sendObject(age);
        sendObject(sex);
        return receiveObject();
    }

    //ТОЛЬКО ПРИ РЕГИСТРАЦИИ
    public static boolean checkIfLoginExists(String login) throws Exception {

        sendObject(AuthorizationCommand.CHECK_IF_LOGIN_EXISTS);
        sendObject(login);
        Response response = receiveObject();
        return response == Response.SUCCESSFULLY;
    }

    public static void exit() throws IOException {
        sendObject(Command.EXIT);
    }

    public static List<Product> getAllProducts() throws Exception {
        sendObject(Command.GET_ALL_PRODUCTS);
        return receiveObject();
    }

    public static List<WarehouseRecord> getAllWarehouseRecordsForAllUsers() throws Exception {
        sendObject(Command.GET_ALL_WAREHOUSE_RECORDS);
        return receiveObject();
    }

    public static Response createProduct(Product product) throws Exception {
        sendObject(Command.CREATE_PRODUCT);
        sendObject(product);
        return receiveObject();
    }

    public static Response editProduct(Product product) throws Exception {

        sendObject(Command.EDIT_PRODUCT);
        sendObject(product);
        return receiveObject();
    }

    public static Response deleteProduct(int productId) throws Exception {
        sendObject(Command.DELETE_PRODUCT);
        sendObject(productId);
        return receiveObject();
    }

    public static Response addProductToWarehouse(int productId, int quantity) throws Exception {
        sendObject(Command.ADD_PRODUCT_TO_WAREHOUSE);
        sendObject(productId);
        sendObject(quantity);
        return receiveObject();
    }

    public static Response removeProductFromWarehouse(int productId, int quantity) throws Exception {
        sendObject(Command.REMOVE_PRODUCT_FROM_WAREHOUSE);
        sendObject(productId);
        sendObject(quantity);
        return receiveObject();
    }

    //public static List<WarehouseRecord> getWarehouseRecordsForUser(int userId) throws Exception {
    //   sendObject(Command.GET_WAREHOUSE_RECORDS_FOR_USER);
    //   sendObject(userId);
    //  return receiveObject();
    //}

    public static WarehouseRecord getWarehouseRecord(int productId) throws Exception {
        sendObject(Command.GET_WAREHOUSE_RECORD);
        sendObject(productId);
        return receiveObject();
    }

    public static List<WarehouseRecord> getWarehouseRecordsCurrentProfile() throws Exception {
        sendObject(Command.GET_WAREHOUSE_RECORDS_CURRENT_PROFILE);
        return receiveObject();
    }

    public static List<Product> getAllLowStockProducts() {
        List<Product> products = new ArrayList<>();
        try {
            products = getAllProducts();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return products.stream()
                .filter(p -> p.isUnloaded())
                .collect(Collectors.toList());
    }

    public static Response updateCurrentProfile(UserProfile profile) throws Exception {
        sendObject(Command.EDIT_CURRENT_PROFILE);
        sendObject(profile);
        return receiveObject();
    }

    public static Response updateProfile(int userId, User profile) throws Exception {
        sendObject(Command.EDIT_PROFILE);
        sendObject(userId);
        sendObject(profile);
        return receiveObject();
    }

    public static Response addAdmin(String username, String password) throws Exception {
        sendObject(Command.ADD_ADMIN);
        sendObject(username);
        sendObject(password);
        return receiveObject();
    }

    public static Response addAdminWithProfile(String login, String password, String fullName, int age, Sex sex) throws Exception {
        sendObject(Command.ADD_ADMIN_WITH_PROFILE);

        // Отправка данных профиля
        sendObject(fullName);
        sendObject(age);
        sendObject(sex);

        // Отправка данных администратора
        sendObject(login);
        sendObject(password);

        return receiveObject();
    }


    public static List<User> getAllUsers() throws Exception {
        sendObject(Command.GET_ALL_USERS);
        return receiveObject();
    }

    public static UserProfile getProfile() throws Exception {
        sendObject(Command.GET_PROFILE);
        Object receivedObject = receiveObject();
        if (receivedObject instanceof UserProfile) {
            return (UserProfile) receivedObject;
        } else if (receivedObject == null) {
            System.out.println("Профиль не найден.");
            return null;
        } else {
            throw new Exception("Получен некорректный объект вместо UserProfile");
        }
    }

    public static void deleteProfile(int userId) throws Exception {
        sendObject(Command.DELETE_PROFILE);
        sendObject(userId);
        Response response = receiveObject();

        if (response != Response.SUCCESSFULLY) {
            throw new Exception("Ошибка при удалении профиля");
        }
    }

    public static void deleteCurrentProfile() throws Exception {
        sendObject(Command.DELETE_CURRENT_PROFILE);
        Response response = receiveObject();

        if (response != Response.SUCCESSFULLY) {
            throw new Exception("Ошибка при удалении текущего профиля");
        }
    }

    public static List<Warehouse> getAllWarehouses() throws Exception {
        sendObject(Command.GET_ALL_WAREHOUSES);
        return receiveObject();
    }

    public static Response createWarehouse(Warehouse warehouse) throws Exception {
        sendObject(Command.CREATE_WAREHOUSE);
        sendObject(warehouse);
        return receiveObject();
    }

    public static Response editWarehouse(Warehouse warehouse) throws Exception {
        sendObject(Command.EDIT_WAREHOUSE);
        sendObject(warehouse);
        return receiveObject();
    }

    public static Response deleteWarehouse(int warehouseId) throws Exception {
        sendObject(Command.DELETE_WAREHOUSE);
        sendObject(warehouseId);
        return receiveObject();
    }
    public static int getTotalProductsOnWarehouse(int warehouseId) throws Exception {
        sendObject(Command.GET_TOTAL_PRODUCTS_ON_WAREHOUSE);
        sendObject(warehouseId);
        return receiveObject();
    }

    public static Response updateProductWarehouse(int productId, int warehouseId) throws Exception {
        sendObject(Command.UPDATE_PRODUCT_WAREHOUSE);
        sendObject(productId);
        sendObject(warehouseId);
        return receiveObject();
    }
    public static boolean doesWarehouseExist(int warehouseId) throws Exception {
        sendObject(Command.CHECK_WAREHOUSE_EXISTENCE);
        sendObject(warehouseId);
        Response response = receiveObject();

        return response != null && response.isSuccessful();
    }
    public static int getTotalProductsByWarehouseId(int warehouseId) throws Exception {
        sendObject(Command.GET_TOTAL_PRODUCTS_BY_WAREHOUSE);
        sendObject(warehouseId);

        Response response = (Response) receiveObject();
        if (response.isSuccessful()) {
            Integer totalProducts = (Integer) receiveObject();
            return totalProducts != null ? totalProducts : 0;
        } else {
            throw new Exception("Ошибка получения количества товаров: " + response);
        }
    }
    public static List<Supplier> getAllSuppliers() throws Exception {
        sendObject(Command.GET_ALL_SUPPLIERS);
        return receiveObject();
    }

    public static Response createSupplier(Supplier supplier) throws Exception {
        sendObject(Command.CREATE_SUPPLIER);
        sendObject(supplier);
        return receiveObject();
    }

    public static Response editSupplier(Supplier supplier) throws Exception {
        sendObject(Command.EDIT_SUPPLIER);
        sendObject(supplier);
        return receiveObject();
    }

    public static Response deleteSupplier(int supplierId) throws Exception {
        sendObject(Command.DELETE_SUPPLIER);
        sendObject(supplierId);
        return receiveObject();
    }

    public static boolean productExistsById(int productId) throws Exception {
        sendObject(Command.CHECK_PRODUCT_EXISTENCE_BY_ID);
        sendObject(productId);
        return receiveObject();
    }

    public static boolean hasSuppliersForProduct(int productId) throws Exception {
        sendObject(Command.CHECK_SUPPLIERS_FOR_PRODUCT);
        sendObject(productId);
        return receiveObject();
    }


    public static boolean hasProductsInWarehouse(int warehouseId) throws Exception {
        sendObject(Command.CHECK_PRODUCTS_IN_WAREHOUSE);
        sendObject(warehouseId);
        return receiveObject();
    }
}

