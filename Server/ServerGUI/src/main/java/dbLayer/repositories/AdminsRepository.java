package dbLayer.repositories;

import Entities.Admin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AdminsRepository {

    private final Connection dbConnection;

    public AdminsRepository(Connection dbConnection) {
        this.dbConnection = dbConnection;
    }

    private Admin convertResultSetToSingleObj(ResultSet resultSet) throws SQLException {

        resultSet.beforeFirst();
        if (!resultSet.next()) return new Admin();
        return convertResultSetToObj(resultSet);
    }

    private Admin convertResultSetToObj(ResultSet resultSet) throws SQLException {

        var obj = new Admin();
        obj.setId(resultSet.getInt("id"));
        obj.setLogin(resultSet.getString("login"));
        obj.setPassword(resultSet.getString("password"));
        return obj;
    }

    private List<Admin> convertResultSetToList(ResultSet resultSet) throws SQLException {

        var list = new ArrayList<Admin>();
        resultSet.beforeFirst();
        while (resultSet.next()) {

            list.add(convertResultSetToObj(resultSet));
        }
        return list;
    }

    private int getMaxId() throws SQLException {

        var statement = dbConnection.prepareStatement(
                "SELECT MAX(id) from admins;");
        var resultSet = statement.executeQuery();
        resultSet.next();
        return resultSet.getInt(1);
    }

    public int create(Admin admin) throws SQLException {
        var insertAdminStatement = dbConnection.prepareStatement(
                "INSERT INTO admins (login, password, profileId) VALUES (?, ?, ?)",
                PreparedStatement.RETURN_GENERATED_KEYS
        );
        insertAdminStatement.setString(1, admin.getLogin());
        insertAdminStatement.setString(2, admin.getPassword());
        insertAdminStatement.setInt(3, admin.getProfileId());
        insertAdminStatement.executeUpdate();

        var resultSet = insertAdminStatement.getGeneratedKeys();
        if (resultSet.next()) {
            return resultSet.getInt(1);  // Возвращаем сгенерированный ID администратора
        } else {
            throw new SQLException("Не удалось создать администратора.");
        }
    }


    public void update(Admin obj) throws SQLException {

        var updateStatement = dbConnection.prepareStatement(
                "UPDATE admins SET login=?, password=?  where id = ?");
        updateStatement.setString(1, obj.getLogin());
        updateStatement.setString(2, obj.getPassword());
        updateStatement.setInt(3, obj.getId());
        updateStatement.executeUpdate();
    }

    public void delete(int id) throws SQLException {

        var deleteStatement = dbConnection.prepareStatement(
                "DELETE from admins where id=?");
        deleteStatement.setInt(1, id);
        deleteStatement.executeUpdate();
    }

    public Admin getById(int id) throws SQLException {

        var statement = dbConnection.prepareStatement(
                "SELECT * FROM admins where id = ?;",
                ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
        statement.setInt(1, id);
        statement.executeQuery();
        return convertResultSetToSingleObj(statement.getResultSet());
    }

    public Admin get(String login, String password) throws SQLException {

        var statement = dbConnection.prepareStatement(
                "SELECT * FROM admins where login = ? AND password = ?;",
                ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
        statement.setString(1, login);
        statement.setString(2, password);
        statement.executeQuery();
        return convertResultSetToSingleObj(statement.getResultSet());
    }

    public Admin get(String login) throws SQLException {

        var statement = dbConnection.prepareStatement(
                "SELECT * FROM admins where login = ?;",
                ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
        statement.setString(1, login);
        statement.executeQuery();
        return convertResultSetToSingleObj(statement.getResultSet());
    }

    public List<Admin> getAll() throws SQLException {

        var statement = dbConnection.prepareStatement(
                "SELECT * FROM admins;",
                ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
        statement.executeQuery();
        return convertResultSetToList(statement.getResultSet());
    }
}
