package dbLayer.repositories;

import Entities.Product;
import Entities.UserType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductRepository {

    private final Connection dbConnection;

    public ProductRepository(Connection dbConnection) {
        this.dbConnection = dbConnection;
    }

    private Product convertResultSetToSingleObj(ResultSet resultSet) throws SQLException {
        resultSet.beforeFirst();
        if (!resultSet.next()) return new Product();
        return convertResultSetToObj(resultSet);
    }

    private Product convertResultSetToObj(ResultSet resultSet) throws SQLException {
        var obj = new Product();
        obj.setId(resultSet.getInt("id"));
        obj.setName(resultSet.getString("name"));
        obj.setCategory(resultSet.getString("category"));
        obj.setQuantity(resultSet.getInt("quantity"));
        obj.setUnloaded(resultSet.getBoolean("is_unloaded"));
        java.sql.Date sqlDate = resultSet.getDate("date");
        if (sqlDate != null) {
            obj.setDate(sqlDate.toLocalDate());
        }
        obj.setWarehouseId(resultSet.getInt("warehouseId"));
        return obj;
    }

    private List<Product> convertResultSetToList(ResultSet resultSet) throws SQLException {
        var list = new ArrayList<Product>();
        resultSet.beforeFirst();
        while (resultSet.next()) {
            list.add(convertResultSetToObj(resultSet));
        }
        return list;
    }

    private int getMaxId() throws SQLException {
        var statement = dbConnection.createStatement();
        var resultSet = statement.executeQuery("SELECT MAX(id) AS max_id FROM products");
        if (resultSet.next()) {
            return resultSet.getInt("max_id");
        }
        throw new SQLException("Failed to retrieve max ID.");
    }

    public int create(Product obj) throws SQLException {
        var insertStatement = dbConnection.prepareStatement(
                "INSERT INTO products (id, name, category, quantity, date, is_unloaded, warehouseId) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)"
        );

        insertStatement.setInt(1, obj.getId());
        insertStatement.setString(2, obj.getName());
        insertStatement.setString(3, obj.getCategory());
        insertStatement.setInt(4, obj.getQuantity());

        if (obj.getDate() != null) {
            insertStatement.setDate(5, java.sql.Date.valueOf(obj.getDate()));
        } else {
            insertStatement.setDate(5, null);
        }
        insertStatement.setBoolean(6, obj.isUnloaded());
        insertStatement.setInt(7, obj.getWarehouseId());

        insertStatement.executeUpdate();

        // Обновляем available_capacity, только если товар не разгружен
        if (!obj.isUnloaded()) {
            updateAvailableCapacity(obj.getWarehouseId());
        }

        return getMaxId();
    }


    public void update(Product obj, UserType userType) throws SQLException {
        // Получаем старый warehouseId для пересчета доступной вместимости
        int oldWarehouseId = getWarehouseIdByProductId(obj.getId());

        String query;
        if (userType == UserType.ADMIN) {
            query = "UPDATE products SET id=?, name=?, category=?, quantity=?, date=?, warehouseId=? WHERE id=?";
        } else {
            query = "UPDATE products SET id=?, name=?, category=?, quantity=?, date=?, is_unloaded=?, warehouseId=? WHERE id=?";
        }

        try (PreparedStatement updateStatement = dbConnection.prepareStatement(query)) {
            updateStatement.setInt(1, obj.getId());
            updateStatement.setString(2, obj.getName());
            updateStatement.setString(3, obj.getCategory());
            updateStatement.setInt(4, obj.getQuantity());

            if (obj.getDate() != null) {
                updateStatement.setDate(5, java.sql.Date.valueOf(obj.getDate()));
            } else {
                updateStatement.setDate(5, null);
            }

            if (userType != UserType.ADMIN) {
                updateStatement.setBoolean(6, obj.isUnloaded());
                updateStatement.setInt(7, obj.getWarehouseId());
                updateStatement.setInt(8, obj.getId());
            } else {
                updateStatement.setInt(6, obj.getWarehouseId());
                updateStatement.setInt(7, obj.getId());
            }

            updateStatement.executeUpdate();
        }

        // Пересчет вместимости, только если изменился склад или количество
        if (oldWarehouseId != obj.getWarehouseId() || hasQuantityChanged(obj)) {
            updateAvailableCapacity(oldWarehouseId);
            updateAvailableCapacity(obj.getWarehouseId());
        }
    }


    private boolean hasQuantityChanged(Product obj) throws SQLException {
        Product existingProduct = getById(obj.getId());
        return existingProduct.getQuantity() != obj.getQuantity();
    }


    public void delete(int id) throws SQLException {
        // Получаем warehouseId перед удалением
        int warehouseId = getWarehouseIdByProductId(id);

        // Удаляем продукт
        var deleteStatement = dbConnection.prepareStatement(
                "DELETE FROM products WHERE id=?");
        deleteStatement.setInt(1, id);
        deleteStatement.executeUpdate();


        // Обновляем доступный объем склада
        updateAvailableCapacity(warehouseId);
    }

    // Метод для обновления доступного объема склада
    private void updateAvailableCapacity(int warehouseId) throws SQLException {
        String query = """
        UPDATE warehouses 
        SET available_capacity = warehouses.total_capacity - 
            (SELECT COALESCE(SUM(quantity), 0) 
             FROM products 
             WHERE warehouseId = ? AND is_unloaded = false)
        WHERE id = ?""";

        try (PreparedStatement updateStatement = dbConnection.prepareStatement(query)) {
            updateStatement.setInt(1, warehouseId);
            updateStatement.setInt(2, warehouseId);
            updateStatement.executeUpdate();
        }
    }




    public Product getById(int id) throws SQLException {
        var statement = dbConnection.prepareStatement(
                "SELECT * FROM products WHERE id=?;",
                ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
        statement.setInt(1, id);
        statement.executeQuery();
        return convertResultSetToSingleObj(statement.getResultSet());
    }

    public List<Product> getAll() throws SQLException {
        var statement = dbConnection.prepareStatement(
                "SELECT * FROM products;",
                ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
        statement.executeQuery();
        return convertResultSetToList(statement.getResultSet());
    }

    public boolean updateProductWarehouse(int productId, int warehouseId) throws SQLException {
        String query = "UPDATE products SET warehouseId = ? WHERE id = ?";
        try (PreparedStatement statement = dbConnection.prepareStatement(query)) {
            statement.setInt(1, warehouseId);
            statement.setInt(2, productId);
            return statement.executeUpdate() > 0;

        }
    }

    public int getTotalProductsByWarehouseId(int warehouseId) throws SQLException {
        String query = "SELECT total_capacity FROM warehouses WHERE id = ?";
        int totalCapacity = 0;

        try (PreparedStatement statement = dbConnection.prepareStatement(query)) {
            statement.setInt(1, warehouseId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                totalCapacity = resultSet.getInt("total_capacity");
            }
        }

        String productCountQuery = "SELECT SUM(quantity) AS totalProducts FROM products WHERE warehouseId = ?";
        int totalProducts = 0;

        try (PreparedStatement statement = dbConnection.prepareStatement(productCountQuery)) {
            statement.setInt(1, warehouseId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                totalProducts = resultSet.getInt("totalProducts");
                if (totalProducts == 0) {
                    totalProducts = 0;
                }
            }
        }

        return totalCapacity - totalProducts;
    }
    public int getWarehouseIdByProductId(int productId) throws SQLException {
        var query = dbConnection.prepareStatement(
                "SELECT warehouseId FROM products WHERE id = ?");
        query.setInt(1, productId);

        var resultSet = query.executeQuery();
        if (resultSet.next()) {
            return resultSet.getInt("warehouseId");
        }
        throw new SQLException("Product with ID " + productId + " not found.");
    }

    public boolean existsById(int productId) throws SQLException {
        var statement = dbConnection.prepareStatement("SELECT COUNT(*) FROM products WHERE id = ?");
        statement.setInt(1, productId);
        ResultSet resultSet = statement.executeQuery();

        if (resultSet.next()) {
            return resultSet.getInt(1) > 0;
        }
        return false;
    }
    public boolean hasProductsInWarehouse(int warehouseId) throws SQLException {
        var statement = dbConnection.prepareStatement("SELECT COUNT(*) FROM products WHERE warehouseId = ?");
        statement.setInt(1, warehouseId);
        ResultSet resultSet = statement.executeQuery();

        if (resultSet.next()) {
            return resultSet.getInt(1) > 0;
        }
        return false;
    }

}
