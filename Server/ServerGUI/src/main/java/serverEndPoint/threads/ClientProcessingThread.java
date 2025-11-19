package serverEndPoint.threads;

import Entities.*;
import Entities.Response;
import com.example.clientgui.Client;
import dbLayer.managers.DataAccessManager;
import Entities.Sex;
import Entities.UserStatus;
import Entities.UserType;
import serverEndPoint.ConnectedClientInfo;

import java.io.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;

//В этом потоке происходит взаимодействие с клиентом
public class ClientProcessingThread extends Thread {

    private final DataAccessManager dataAccessManager;

    private final ConnectedClientInfo clientInfo;

    private final ObjectOutputStream objectOutputStream;

    private final ObjectInputStream objectInputStream;

    public ClientProcessingThread(ConnectedClientInfo clientInfo, Connection dbConnection) throws IOException {
        this.clientInfo = clientInfo;
        var socket = clientInfo.getConnectionSocket();
        objectOutputStream = new ObjectOutputStream(socket.getOutputStream());
        objectInputStream = new ObjectInputStream(socket.getInputStream());
        dataAccessManager = new DataAccessManager(dbConnection);
    }

    private void sendObject(Serializable object) throws IOException {

        objectOutputStream.writeObject(object);
        objectOutputStream.flush();
    }

    private <T> T receiveObject() throws IOException, ClassNotFoundException {
        try {
            return (T) objectInputStream.readObject();
        } catch (EOFException e) {
            System.out.println("Client disconnected or stream ended.");
            throw e;
        }
    }


    @Override
    public void run() {

        while (true) {
            try {
                // Запускаем clientLobby(), которая выполняет авторизацию и возвращает тип пользователя
                UserType userType = clientLobby();

                switch (userType) {
                    case ADMIN, USER -> {
                        processing();
                    }
                    default -> {
                        System.out.println("Не удалось определить тип пользователя");
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    public void interrupt() {
        try {

            clientInfo.getConnectionSocket().close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        super.interrupt();
    }

    public ConnectedClientInfo getClientInfo() {
        return clientInfo;
    }

    private UserType clientLobby() throws Exception {

        while (true) {

            AuthorizationCommand command = receiveObject();
            switch (command) {
                case AUTHORIZE -> {
                    String login = receiveObject();
                    String password = receiveObject();
                    System.out.println("Авторизация для логина: " + login);
                    var user = dataAccessManager.usersRepository.get(login, password);
                    if (user.getId() != 0 && user.getStatus() == UserStatus.NOT_BANNED) {
                        sendObject(UserType.USER);
                        clientInfo.setIdInDB(user.getId());
                        return UserType.USER;
                    }
                    var admin = dataAccessManager.adminsRepository.get(login, password);
                    if (admin.getId() != 0) {
                        sendObject(UserType.ADMIN);
                        clientInfo.setIdInDB(admin.getId());
                        return UserType.ADMIN;
                    }
                    clientInfo.setIdInDB(0);
                    sendObject(UserType.UNDEFINED);
                    System.out.println("Авторизация не удалась");
                }
                case CHECK_IF_LOGIN_EXISTS -> {

                    String login = receiveObject();
                    var user = dataAccessManager.usersRepository.get(login);
                    var admin = dataAccessManager.adminsRepository.get(login);
                    if (user.getId() == 0 && admin.getId() == 0) {
                        sendObject(Response.NOT_FOUND);
                    } else {
                        sendObject(Response.SUCCESSFULLY);
                    }
                }
                case REGISTER -> {

                    String login = receiveObject();
                    String password = receiveObject();
                    String fullName = receiveObject();
                    int age = receiveObject();
                    Sex sex = receiveObject();
                    try {
                        int id = dataAccessManager.usersRepository.create(
                                new User(0, login, password, UserStatus.NOT_BANNED, new UserProfile(0, fullName, age, sex)));
                        clientInfo.setIdInDB(id);
                        sendObject(Response.SUCCESSFULLY);
                        return UserType.USER;
                    } catch (Exception e) {
                        sendObject(Response.ERROR);
                    }
                }
                default -> {
                    sendObject(Response.UNKNOWN_COMMAND);
                }
            }
        }
    }

    private void processing() throws IOException, ClassNotFoundException {

        while (true) {

            Command command = receiveObject();
            switch (command) {
                case EXIT -> {
                    return;
                }
                case GET_ALL_PRODUCTS -> {
                    try {
                        var list = dataAccessManager.productRepository.getAll();
                        sendObject(new ArrayList<>(list));
                    } catch (SQLException e) {
                        sendObject(new ArrayList<>());
                    }
                }
                case CREATE_PRODUCT -> {
                    Product product = receiveObject();
                    try {
                        dataAccessManager.productRepository.create(product);

                        sendObject(Response.SUCCESSFULLY);
                    } catch (SQLException e) {
                        sendObject(Response.ERROR);
                    }
                }

                case EDIT_PRODUCT -> {
                    Product product = receiveObject();
                    try {
                        dataAccessManager.productRepository.update(product, Client.userType);
                        sendObject(Response.SUCCESSFULLY);
                    } catch (SQLException e) {
                        sendObject(Response.ERROR);
                    }
                }
                case DELETE_PRODUCT -> {
                    int productId = receiveObject();
                    try {
                        dataAccessManager.productRepository.delete(productId);
                        sendObject(Response.SUCCESSFULLY);
                    } catch (SQLException e) {
                        sendObject(Response.ERROR);
                    }
                }
                case ADD_PRODUCT_TO_WAREHOUSE -> {
                    int productId = receiveObject();
                    int warehouseId = receiveObject();
                    int quantity = receiveObject();
                    try {
                        dataAccessManager.warehouseRepository.addProductToWarehouse(productId,warehouseId ,quantity);
                        dataAccessManager.warehouseRepository.updateAvailableCapacity(warehouseId);
                        sendObject(Response.SUCCESSFULLY);
                    } catch (SQLException e) {
                        sendObject(Response.ERROR);
                    }
                }
                case REMOVE_PRODUCT_FROM_WAREHOUSE -> {
                    int productId = receiveObject();
                    int warehouseId = receiveObject();
                    int quantity = receiveObject();
                    try {
                        dataAccessManager.warehouseRepository.removeProductFromWarehouse(productId, quantity,warehouseId);
                        dataAccessManager.productRepository.getWarehouseIdByProductId(productId);
                        dataAccessManager.warehouseRepository.updateAvailableCapacity(warehouseId);
                        sendObject(Response.SUCCESSFULLY);
                    } catch (SQLException e) {
                        sendObject(Response.ERROR);
                    }
                }
                case GET_ALL_WAREHOUSE_RECORDS -> {
                    try {
                        var warehouseRecords = dataAccessManager.warehouseRepository.getAll();
                        sendObject(new ArrayList<>(warehouseRecords));
                    } catch (SQLException e) {
                        sendObject(new ArrayList<>());
                    }
                }
//
//                case GET_WAREHOUSE_RECORD -> {
//                    int productId = receiveObject();
//                    try {
//                        WarehouseRecord record = dataAccessManager.warehouseRepository.getById(productId);
//                        sendObject(record);
//                    } catch (SQLException e) {
//                        sendObject(null);
//                    }
//                }

                case ADD_ADMIN -> {
                    String username = receiveObject();
                    String password = receiveObject();
                    Admin adm = new Admin(0, username, password, 0);
                    try{
                        dataAccessManager.adminsRepository.create(adm);
                        sendObject(Response.SUCCESSFULLY);
                    } catch (SQLException e) {
                        sendObject(Response.ERROR);
                    }
                }

                case ADD_ADMIN_WITH_PROFILE -> {
                    String fullName = receiveObject();
                    int age = receiveObject();
                    Sex sex = receiveObject();

                    String login = receiveObject();
                    String password = receiveObject();

                    try {
                        // Создаем профиль и получаем его ID
                        UserProfile profile = new UserProfile(0, fullName, age, sex);
                        int profileId = dataAccessManager.usersRepository.createProfile(profile);

                        // Создаем администратора с полученным profileId
                        Admin admin = new Admin(0, login, password, profileId);

                        // Сохраняем администратора в таблице admins
                        int adminId = dataAccessManager.adminsRepository.create(admin);

                        if (adminId > 0) {
                            sendObject(Response.SUCCESSFULLY);
                        } else {
                            sendObject(Response.ERROR);
                        }
                    } catch (SQLException e) {
                        sendObject(Response.ERROR);
                    }
                }



                case GET_ALL_USERS -> {
                    try{
                        var list = dataAccessManager.usersRepository.getAll();
                        sendObject(new ArrayList<>(list));
                    } catch (SQLException e) {
                        sendObject(new ArrayList<>());
                    }
                }
//                case CHANGE_ACCESS -> {
//                    int userId = receiveObject();
//                    AccessLevel newAccessLevel = receiveObject();
//                    try {
//                        dataAccessManager.usersRepository.changeAccess(userId, newAccessLevel);
//                        sendObject(Response.SUCCESSFULLY);
//                    } catch (SQLException e) {
//                        sendObject(Response.ERROR);
//                    }
//                }

                case GET_PROFILE -> {
                    try {
                        boolean isAdmin = clientInfo.isAdmin(); // Предполагается, что этот метод возвращает true для админа и false для обычного пользователя
                        UserProfile userProfile = dataAccessManager.usersRepository.getUserProfile(clientInfo.getIdInDB(), isAdmin);

                        if (userProfile == null) {
                            sendObject(null);
                        } else {
                            sendObject(userProfile);
                        }
                    } catch (SQLException e) {
                        sendObject(null);
                    }
                }
                case EDIT_CURRENT_PROFILE -> {
                    UserProfile userProfile = receiveObject();
                    try{
                        var user = dataAccessManager.usersRepository.getById(clientInfo.getIdInDB());
                        user.setProfile(userProfile);
                        dataAccessManager.usersRepository.update(user);
                        sendObject(Response.SUCCESSFULLY);
                    } catch (SQLException e) {
                        sendObject(Response.ERROR);
                    }
                }
                case EDIT_PROFILE -> {
                    int userId = receiveObject();
                    User user = receiveObject();
                    try{
                        dataAccessManager.usersRepository.update(user);
                        sendObject(Response.SUCCESSFULLY);
                    } catch (SQLException e) {
                        sendObject(Response.ERROR);
                    }
                }

//                case GET_WAREHOUSE_RECORDS_CURRENT_PROFILE -> {
//                    try {
//                        var records = dataAccessManager.warehouseRepository.getWarehouseRecordsByUser(clientInfo.getIdInDB());
//                        sendObject(new ArrayList<>(records));
//                    } catch (SQLException e) {
//                        sendObject(new ArrayList<>());
//                    }
//                }
                case DELETE_PROFILE -> {
                    try {
                        int profileId = receiveObject();
                        int userId = receiveObject();
                        dataAccessManager.usersRepository.deleteById(userId,profileId);
                        sendObject(Response.SUCCESSFULLY);
                    } catch (SQLException e) {
                        sendObject(Response.ERROR);
                    }
                }

                case DELETE_CURRENT_PROFILE -> {
                    try {
                        int profileId = clientInfo.getIdInDB();
                        int userId = clientInfo.getIdInDB();
                        dataAccessManager.usersRepository.deleteById(userId,profileId);
                        sendObject(Response.SUCCESSFULLY);
                    } catch (SQLException e) {
                        sendObject(Response.ERROR);
                    }
                }
                case GET_ALL_WAREHOUSES -> {
                    try {
                        var warehouses = dataAccessManager.warehouseRepository.getAllWarehouses();
                        sendObject(new ArrayList<>(warehouses));
                    } catch (SQLException e) {
                        sendObject(new ArrayList<>());
                    }
                }
                case CREATE_WAREHOUSE -> {
                    Warehouse warehouse = receiveObject();
                    try {
                        dataAccessManager.warehouseRepository.createWarehouse(warehouse);
                        sendObject(Response.SUCCESSFULLY);
                    } catch (SQLException e) {
                        sendObject(Response.ERROR);
                    }
                }
                case EDIT_WAREHOUSE -> {
                    Warehouse warehouse = receiveObject();
                    try {
                        dataAccessManager.warehouseRepository.updateWarehouse(warehouse);
                        sendObject(Response.SUCCESSFULLY);
                    } catch (SQLException e) {
                        sendObject(Response.ERROR);
                    }
                }
                case DELETE_WAREHOUSE -> {
                    int warehouseId = receiveObject();
                    try {
                        dataAccessManager.warehouseRepository.deleteWarehouse(warehouseId);
                        sendObject(Response.SUCCESSFULLY);
                    } catch (SQLException e) {
                        sendObject(Response.ERROR);
                    }
                }

                case GET_TOTAL_PRODUCTS_ON_WAREHOUSE -> {
                    int warehouseId = receiveObject();
                    try {
                        int totalProducts = dataAccessManager.warehouseRepository.getTotalProductsOnWarehouse(warehouseId);
                        sendObject(totalProducts);
                    } catch (SQLException e) {
                        sendObject(0);
                    }
                }

                case UPDATE_PRODUCT_WAREHOUSE -> {
                    int productId = receiveObject();
                    int warehouseId = receiveObject();
                    try {
                        boolean isUpdated = dataAccessManager.productRepository.updateProductWarehouse(productId, warehouseId);
                        sendObject(isUpdated ? Response.SUCCESSFULLY : Response.ERROR);
                    } catch (SQLException e) {
                        sendObject(Response.ERROR);
                    }
                }

                case CHECK_WAREHOUSE_EXISTENCE -> {
                    int warehouseId = receiveObject();
                    try {
                        boolean exists = dataAccessManager.warehouseRepository.existsById(warehouseId);
                        sendObject(exists ? Response.SUCCESSFULLY : Response.ERROR);
                    } catch (SQLException e) {
                        sendObject(Response.ERROR);
                    }
                }
                case GET_TOTAL_PRODUCTS_BY_WAREHOUSE -> {
                    int warehouseId = receiveObject();
                    try {
                        int totalProducts = dataAccessManager.warehouseRepository.getTotalProductsByWarehouseId(warehouseId);
                        sendObject(Response.SUCCESSFULLY);
                        sendObject(totalProducts);
                    } catch (SQLException e) {
                        sendObject(Response.ERROR);
                    }
                }
                // В обработчике команд добавляем обработку новых команд
                case GET_ALL_SUPPLIERS -> {
                    try {
                        var suppliers = dataAccessManager.suppliersRepository.getAll();
                        sendObject(new ArrayList<>(suppliers));
                    } catch (SQLException e) {
                        sendObject(new ArrayList<>());
                    }
                }
                case CREATE_SUPPLIER -> {
                    Supplier supplier = receiveObject();
                    try {
                        dataAccessManager.suppliersRepository.create(supplier);
                        sendObject(Response.SUCCESSFULLY);
                    } catch (SQLException e) {
                        sendObject(Response.ERROR);
                    }
                }
                case EDIT_SUPPLIER -> {
                    Supplier supplier = receiveObject();
                    try {
                        dataAccessManager.suppliersRepository.update(supplier);
                        sendObject(Response.SUCCESSFULLY);
                    } catch (SQLException e) {
                        sendObject(Response.ERROR);
                    }
                }
                case DELETE_SUPPLIER -> {
                    int supplierId = receiveObject();
                    try {
                        dataAccessManager.suppliersRepository.delete(supplierId);
                        sendObject(Response.SUCCESSFULLY);
                    } catch (SQLException e) {
                        sendObject(Response.ERROR);
                    }
                }
                case CHECK_PRODUCT_EXISTENCE_BY_ID -> {
                    int productId = receiveObject();
                    try {
                        boolean exists = dataAccessManager.productRepository.existsById(productId);
                        sendObject(exists);
                    } catch (SQLException e) {
                        sendObject(false);
                    }
                }
                case CHECK_SUPPLIERS_FOR_PRODUCT -> {
                    int productId = receiveObject();
                    try {
                        boolean hasSuppliers = dataAccessManager.suppliersRepository.hasSuppliersForProduct(productId);
                        sendObject(hasSuppliers);
                    } catch (SQLException e) {
                        sendObject(false);
                    }
                }
                case CHECK_PRODUCTS_IN_WAREHOUSE -> {
                    int warehouseId = receiveObject();
                    try {
                        boolean hasProducts = dataAccessManager.productRepository.hasProductsInWarehouse(warehouseId);
                        sendObject(hasProducts);
                    } catch (SQLException e) {
                        sendObject(false);
                    }
                }

            }
        }
    }
}