package dbLayer.repositories;

import Entities.Warehouse;
import Entities.WarehouseRecord;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WarehouseRepository {

    private final Connection dbConnection;
    private final ProductRepository productRepository;

    public WarehouseRepository(Connection dbConnection) {
        this.dbConnection = dbConnection;
        this.productRepository = new ProductRepository(dbConnection);
    }

    // Преобразуем результат в объект WarehouseRecord
    WarehouseRecord convertResultSetToSingleObj(ResultSet resultSet) throws SQLException {
        resultSet.beforeFirst();
        if (!resultSet.next()) return new WarehouseRecord();
        return convertResultSetToObj(resultSet);
    }

    // Преобразуем результат запроса в объект WarehouseRecord
    WarehouseRecord convertResultSetToObj(ResultSet resultSet) throws SQLException {
        var record = new WarehouseRecord();
        record.setId(resultSet.getInt("id"));
        record.setProductId(resultSet.getInt("productId"));
        record.setQuantity(resultSet.getInt("quantity"));
        record.setDate(resultSet.getDate("date"));
        return record;
    }

    // Вспомогательный метод для преобразования ResultSet в список складов
    List<Warehouse> convertResultSetToList(ResultSet resultSet) throws SQLException {
        List<Warehouse> warehouses = new ArrayList<>();
        while (resultSet.next()) {
            Warehouse warehouse = new Warehouse();
            warehouse.setId(resultSet.getInt("id"));
            warehouse.setName(resultSet.getString("name"));
            warehouse.setTotalCapacity(resultSet.getInt("total_capacity"));
            warehouse.setAvailableCapacity(resultSet.getInt("available_capacity"));
            warehouses.add(warehouse);
        }
        return warehouses;
    }

    public void updateProductQuantity(int productId, int warehouseId, int quantityChange) throws SQLException {
        String updateQuery = "UPDATE products SET quantity = quantity + ? WHERE id = ? AND warehouseId = ?";

        try (PreparedStatement statement = dbConnection.prepareStatement(updateQuery)) {
            statement.setInt(1, quantityChange); // изменение в количестве
            statement.setInt(2, productId);
            statement.setInt(3, warehouseId);

            int rowsAffected = statement.executeUpdate();

            if (rowsAffected == 0) {
                throw new SQLException("Product update failed: No rows affected");
            }
        }
        dbConnection.commit();
    }

    public void deleteProduct(int productId, int warehouseId) throws SQLException {
        var deleteStatement = dbConnection.prepareStatement(
                "DELETE FROM products WHERE id = ? AND warehouseId = ?");
        deleteStatement.setInt(1, productId);
        deleteStatement.setInt(2, warehouseId);
        deleteStatement.executeUpdate();

        // Пересчитываем available_capacity
        recalculateAvailableCapacity(warehouseId);
    }


    // Получение списка всех записей на складе
    public List<Warehouse> getAll() throws SQLException {
        var statement = dbConnection.prepareStatement(
                "SELECT * FROM warehouserecords;",
                ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
        statement.executeQuery();
        return convertResultSetToList(statement.getResultSet());
    }

    public void addProductToWarehouse(int warehouseId, int productId, int quantity) throws SQLException {
        String updateQuery = "UPDATE products SET quantity = quantity + ? WHERE id = ? AND warehouseId = ?";
        try (PreparedStatement statement = dbConnection.prepareStatement(updateQuery)) {
            statement.setInt(1, quantity);
            statement.setInt(2, productId);
            statement.setInt(3, warehouseId);
            int rowsUpdated = statement.executeUpdate();

            if (rowsUpdated == 0) {
                String insertQuery = "INSERT INTO products (id, warehouseId, quantity) VALUES (?, ?, ?)";
                try (PreparedStatement insertStatement = dbConnection.prepareStatement(insertQuery)) {
                    insertStatement.setInt(1, productId);
                    insertStatement.setInt(2, warehouseId);
                    insertStatement.setInt(3, quantity);
                    insertStatement.executeUpdate();
                }
            }
            // Добавляем вызов для обновления available_capacity
            recalculateAvailableCapacity(warehouseId);
        }
    }

    public void removeProductFromWarehouse(int productId, int warehouseId, int quantity) throws SQLException {
        var updateStatement = dbConnection.prepareStatement(
                "UPDATE products SET quantity = quantity - ? WHERE id = ? AND warehouseId = ?");
        updateStatement.setInt(1, quantity);
        updateStatement.setInt(2, productId);
        updateStatement.setInt(3, warehouseId);

        updateStatement.executeUpdate();
        // Обновляем available_capacity после изменения
        recalculateAvailableCapacity(warehouseId);
    }


//    // Получение всех записей на складе для пользователя
//    public List<Warehouse> getWarehouseRecordsByUser(int userId) throws SQLException {
//        var statement = dbConnection.prepareStatement(
//                "SELECT * FROM warehouserecords " +
//                        "JOIN products p ON p.id = warehouserecords.productId " +
//                        "WHERE warehouserecords.employeeId = ?;",
//                ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
//        statement.setInt(1, userId);
//        statement.executeQuery();
//
//        UsersRepository userRepository = new UsersRepository(dbConnection);
//        User user = userRepository.getById(userId);
//        return convertResultSetToList(statement.getResultSet());
//    }

    // Метод для создания нового склада
    public int createWarehouse(Warehouse warehouse) throws SQLException {
        var insertStatement = dbConnection.prepareStatement(
                "INSERT INTO warehouses (name, total_capacity, available_capacity) VALUES (?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS);
        insertStatement.setString(1, warehouse.getName());
        insertStatement.setInt(2, warehouse.getTotalCapacity());
        insertStatement.setInt(3, warehouse.getAvailableCapacity());

        insertStatement.executeUpdate();

        try (ResultSet generatedKeys = insertStatement.getGeneratedKeys()) {
            if (generatedKeys.next()) {
                return generatedKeys.getInt(1);
            } else {
                throw new SQLException("Не удалось создать склад, не был получен ID.");
            }
        }
    }

    // Метод для обновления данных о складе
    public void updateWarehouse(Warehouse warehouse) throws SQLException {
        var updateStatement = dbConnection.prepareStatement(
                "UPDATE warehouses SET name=?, total_capacity=?, available_capacity=? WHERE id=?");

        updateStatement.setString(1, warehouse.getName());
        updateStatement.setInt(2, warehouse.getTotalCapacity());
        updateStatement.setInt(3, warehouse.getAvailableCapacity());
        updateStatement.setInt(4, warehouse.getId());

        updateStatement.executeUpdate();
    }

    // Метод для удаления склада по ID
    public void deleteWarehouse(int id) throws SQLException {
        var deleteStatement = dbConnection.prepareStatement(
                "DELETE FROM warehouses WHERE id=?");
        deleteStatement.setInt(1, id);
        deleteStatement.executeUpdate();
    }

    // Метод для получения всех складов
    public List<Warehouse> getAllWarehouses() throws SQLException {
        var statement = dbConnection.prepareStatement(
                "SELECT * FROM warehouses;",
                ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
        statement.executeQuery();
        return convertResultSetToList(statement.getResultSet());
    }

    public int getTotalProductsOnWarehouse(int warehouseId) throws SQLException {
        var statement = dbConnection.prepareStatement(
                "SELECT SUM(quantity) FROM products WHERE warehouseId = ?"
        );
        statement.setInt(1, warehouseId);
        ResultSet resultSet = statement.executeQuery();

        if (resultSet.next()) {
            return resultSet.getInt(1);
        }
        return 0; // Если нет товаров, возвращаем 0
    }

    // Метод для проверки существования склада по ID
    public boolean existsById(int warehouseId) throws SQLException {
        String query = "SELECT COUNT(*) FROM warehouses WHERE id = ?;";
        try (PreparedStatement statement = dbConnection.prepareStatement(query)) {
            statement.setInt(1, warehouseId);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                int count = resultSet.getInt(1);
                return count > 0; // Если есть хотя бы одна запись, значит склад существует
            }
            return false;
        }
    }

    public int getTotalProductsByWarehouseId(int warehouseId) throws SQLException {
        // Запрос для суммирования количества всех товаров на складе
        String query = "SELECT COALESCE(SUM(quantity), 0) AS totalProducts FROM products WHERE warehouseId = ?";
        try (PreparedStatement statement = dbConnection.prepareStatement(query)) {
            statement.setInt(1, warehouseId);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("totalProducts");
            }
        }
        return 0;
    }

    public void updateAvailableCapacity(int warehouseId) throws SQLException {
        // Получаем полную вместимость склада
        String capacityQuery = "SELECT total_capacity FROM warehouses WHERE id = ?";
        int totalCapacity = 0;
        try (PreparedStatement statement = dbConnection.prepareStatement(capacityQuery)) {
            statement.setInt(1, warehouseId);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                totalCapacity = resultSet.getInt("total_capacity");
            }
        }

        // Получаем общее количество товаров на складе
        int totalOccupied = productRepository.getTotalProductsByWarehouseId(warehouseId);

        // Рассчитываем доступное место
        int availableCapacity = Math.max(totalCapacity - totalOccupied, 0);

        // Обновляем available_capacity в базе данных
        String updateQuery = "UPDATE warehouses SET available_capacity = ? WHERE id = ?";
        try (PreparedStatement updateStatement = dbConnection.prepareStatement(updateQuery)) {
            updateStatement.setInt(1, availableCapacity);
            updateStatement.setInt(2, warehouseId);
            updateStatement.executeUpdate();
            dbConnection.commit(); // Фиксируем изменения
        }
    }


    public void recalculateAvailableCapacity(int warehouseId) throws SQLException {
        // Получаем полную вместимость склада
        String capacityQuery = "SELECT total_capacity FROM warehouses WHERE id = ?";
        int totalCapacity = 0;
        try (PreparedStatement statement = dbConnection.prepareStatement(capacityQuery)) {
            statement.setInt(1, warehouseId);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                totalCapacity = resultSet.getInt("total_capacity");
            }
        }

        // Получаем общее количество товаров на складе
        int totalOccupied = getTotalProductsByWarehouseId(warehouseId);

        // Рассчитываем доступное место
        int availableCapacity = Math.max(totalCapacity - totalOccupied, 0);

        // Обновляем available_capacity в базе данных
        String updateQuery = "UPDATE warehouses SET available_capacity = ? WHERE id = ?";
        try (PreparedStatement updateStatement = dbConnection.prepareStatement(updateQuery)) {
            updateStatement.setInt(1, availableCapacity);
            updateStatement.setInt(2, warehouseId);
            updateStatement.executeUpdate();
        }
    }
}


