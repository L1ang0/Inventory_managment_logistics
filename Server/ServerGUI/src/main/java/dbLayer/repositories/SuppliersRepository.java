package dbLayer.repositories;

import Entities.Supplier;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SuppliersRepository {

    private final Connection dbConnection;

    public SuppliersRepository(Connection dbConnection) {
        this.dbConnection = dbConnection;
    }

    // Создание записи поставщика
    public int create(Supplier supplier) throws SQLException {
        var insertStatement = dbConnection.prepareStatement(
                "INSERT INTO suppliers (full_name, phone_number, product_id) VALUES (?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
        );

        insertStatement.setString(1, supplier.getFullName());
        insertStatement.setString(2, supplier.getPhoneNumber());
        insertStatement.setInt(3, supplier.getProductId());

        insertStatement.executeUpdate();

        try (ResultSet generatedKeys = insertStatement.getGeneratedKeys()) {
            if (generatedKeys.next()) {
                return generatedKeys.getInt(1);
            } else {
                throw new SQLException("Не удалось создать поставщика, не был получен ID.");
            }
        }
    }

    // Метод для обновления данных о поставщике
    public void update(Supplier supplier) throws SQLException {
        var updateStatement = dbConnection.prepareStatement(
                "UPDATE suppliers SET full_name = ?, phone_number = ?, product_id = ? WHERE id = ?"
        );

        updateStatement.setString(1, supplier.getFullName());
        updateStatement.setString(2, supplier.getPhoneNumber());
        updateStatement.setInt(3, supplier.getProductId());
        updateStatement.setInt(4, supplier.getId());

        updateStatement.executeUpdate();
    }

    // Удаление поставщика по ID
    public void delete(int id) throws SQLException {
        var deleteStatement = dbConnection.prepareStatement("DELETE FROM suppliers WHERE id = ?");
        deleteStatement.setInt(1, id);
        deleteStatement.executeUpdate();
    }

    // Получение всех поставщиков
    public List<Supplier> getAll() throws SQLException {
        var statement = dbConnection.prepareStatement("SELECT * FROM suppliers");
        ResultSet resultSet = statement.executeQuery();

        List<Supplier> suppliers = new ArrayList<>();
        while (resultSet.next()) {
            suppliers.add(new Supplier(
                    resultSet.getInt("id"),
                    resultSet.getString("full_name"),
                    resultSet.getString("phone_number"),
                    resultSet.getInt("product_id")
            ));
        }
        return suppliers;
    }
    public boolean hasSuppliersForProduct(int productId) throws SQLException {
        var statement = dbConnection.prepareStatement("SELECT COUNT(*) FROM suppliers WHERE product_id = ?");
        statement.setInt(1, productId);
        ResultSet resultSet = statement.executeQuery();

        if (resultSet.next()) {
            return resultSet.getInt(1) > 0;
        }
        return false;
    }

}
