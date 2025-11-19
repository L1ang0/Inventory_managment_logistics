package dbLayer.repositories;

import Entities.Sex;
import Entities.User;
import Entities.UserStatus;
import Entities.UserProfile;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UsersRepository {

    private final Connection dbConnection;

    public UsersRepository(Connection dbConnection) {
        this.dbConnection = dbConnection;
    }

    // Метод для изменения уровня доступа пользователя
//    public void changeAccess(int userId, AccessLevel newAccessLevel) throws SQLException {
//        var statement = dbConnection.prepareStatement(
//                "UPDATE accounts SET role=? WHERE id=?"
//        );
//        statement.setInt(1, newAccessLevel.ordinal());
//        statement.setInt(2, userId);
//        statement.executeUpdate();
//    }

    // Метод для получения профиля пользователя
    public UserProfile getUserProfile(int userId, boolean isAdmin) throws SQLException {
        String query = isAdmin ?
                "SELECT profileId FROM admins WHERE id=?" :
                "SELECT profileId FROM users WHERE id=?";

        var statement = dbConnection.prepareStatement(query);
        statement.setInt(1, userId);

        var resultSet = statement.executeQuery();
        if (resultSet.next()) {
            int profileId = resultSet.getInt("profileId");
            return getProfileById(profileId);  // Метод, который получает профиль по profileId
        }
        return null;
    }


    // Метод для получения профиля по profileId
    public UserProfile getProfileById(int profileId) throws SQLException {
        var statement = dbConnection.prepareStatement("SELECT * FROM profiles WHERE id=?");
        statement.setInt(1, profileId);

        var resultSet = statement.executeQuery();
        if (resultSet.next()) {
            return convertResultSetToProfile(resultSet);
        }
        return null;
    }

    // Метод для редактирования профиля пользователя
    public void editUserProfile(int userId, UserProfile updatedProfile) throws SQLException {
        var statement = dbConnection.prepareStatement(
                "UPDATE profiles SET fullName=?, age=?, sex=? WHERE id=?"
        );
        statement.setString(1, updatedProfile.getFullName());
        statement.setInt(2, updatedProfile.getAge());
        statement.setInt(3, updatedProfile.getSex().ordinal());
        statement.setInt(4, userId);
        statement.executeUpdate();
    }

    private UserProfile convertResultSetToProfile(ResultSet resultSet) throws SQLException {
        var profile = new UserProfile();
        profile.setId(resultSet.getInt("id"));
        profile.setFullName(resultSet.getString("fullName"));
        profile.setAge(resultSet.getInt("age"));
        switch (resultSet.getInt("sex")) {
            case 0 -> profile.setSex(Sex.MAN);
            case 1 -> profile.setSex(Sex.WOMAN);
        }
        return profile;
    }

    protected static User convertResultSetToSingleObj(ResultSet resultSet) throws SQLException {
        resultSet.beforeFirst();
        if (!resultSet.next()) return new User();
        return convertResultSetToObj(resultSet);
    }

    private static User convertResultSetToObj(ResultSet resultSet) throws SQLException {
        var obj = new User();
        obj.setId(resultSet.getInt("users.id"));
        obj.setLogin(resultSet.getString("login"));
        obj.setPassword(resultSet.getString("password"));
        switch (resultSet.getInt("status")) {
            case 0 -> obj.setStatus(UserStatus.NOT_BANNED);
            case 1 -> obj.setStatus(UserStatus.BANNED);
            default -> obj.setStatus(UserStatus.BANNED);
        }

        var profile = new UserProfile();
        profile.setId(resultSet.getInt("p.id"));
        profile.setAge(resultSet.getInt("age"));
        profile.setFullName(resultSet.getString("fullName"));
        switch (resultSet.getInt("sex")) {
            case 0 -> profile.setSex(Sex.MAN);
            case 1 -> profile.setSex(Sex.WOMAN);
        }
        obj.setProfile(profile);
        return obj;
    }

    protected static List<User> convertResultSetToList(ResultSet resultSet) throws SQLException {
        var list = new ArrayList<User>();
        resultSet.beforeFirst();
        while (resultSet.next()) {
            list.add(convertResultSetToObj(resultSet));
        }
        return list;
    }

    private int getMaxId() throws SQLException {
        var statement = dbConnection.prepareStatement(
                "SELECT MAX(id) from users;"
        );
        var resultSet = statement.executeQuery();
        resultSet.next();
        return resultSet.getInt(1);
    }

    private int getMaxProfilesId() throws SQLException {
        var statement = dbConnection.prepareStatement(
                "SELECT MAX(id) from profiles;"
        );
        var resultSet = statement.executeQuery();
        resultSet.next();
        return resultSet.getInt(1);
    }

    public int create(User obj) throws SQLException {
        var insertProfileStatement = dbConnection.prepareStatement(
                "INSERT INTO profiles (fullName, age, sex) " +
                        "values (?, ?, ?)"
        );
        insertProfileStatement.setString(1, obj.getProfile().getFullName());
        insertProfileStatement.setInt(2, obj.getProfile().getAge());
        insertProfileStatement.setInt(3, obj.getProfile().getSex().ordinal());
        insertProfileStatement.executeUpdate();
        var profileId = getMaxProfilesId();

        var insertStatement = dbConnection.prepareStatement(
                "INSERT INTO users (login, password, status, profileId) " +
                        "values (?, ?, ?, ?)"
        );
        insertStatement.setString(1, obj.getLogin());
        insertStatement.setString(2, obj.getPassword());
        insertStatement.setInt(3, obj.getStatus().ordinal());
        insertStatement.setInt(4, profileId);
        insertStatement.executeUpdate();
        return getMaxId();
    }

    public int createProfile(UserProfile profile) throws SQLException {
        var insertProfileStatement = dbConnection.prepareStatement(
                "INSERT INTO profiles (fullName, age, sex) VALUES (?, ?, ?)",
                PreparedStatement.RETURN_GENERATED_KEYS
        );
        insertProfileStatement.setString(1, profile.getFullName());
        insertProfileStatement.setInt(2, profile.getAge());
        insertProfileStatement.setInt(3, profile.getSex().ordinal());
        insertProfileStatement.executeUpdate();

        var resultSet = insertProfileStatement.getGeneratedKeys();
        if (resultSet.next()) {
            return resultSet.getInt(1);  // Возвращаем сгенерированный ID профиля
        } else {
            throw new SQLException("Не удалось создать профиль.");
        }
    }

    public void update(User obj) throws SQLException {
        var insertProfileStatement = dbConnection.prepareStatement(
                "UPDATE profiles SET fullName=?, age=?, sex=? where id = ?"
        );
        insertProfileStatement.setString(1, obj.getProfile().getFullName());
        insertProfileStatement.setInt(2, obj.getProfile().getAge());
        insertProfileStatement.setInt(3, obj.getProfile().getSex().ordinal());
        insertProfileStatement.setInt(4, obj.getProfile().getId());
        insertProfileStatement.executeUpdate();

        var updateStatement = dbConnection.prepareStatement(
                "UPDATE users SET login=?, password=?, status=?, profileId=? where id = ?"
        );
        updateStatement.setString(1, obj.getLogin());
        updateStatement.setString(2, obj.getPassword());
        updateStatement.setInt(3, obj.getStatus().ordinal());
        updateStatement.setInt(4, obj.getProfile().getId());
        updateStatement.setInt(5, obj.getId());
        updateStatement.executeUpdate();
    }

    public void delete(int id) throws SQLException {
        var deleteProfileStatement = dbConnection.prepareStatement(
                "DELETE from profiles where id=?"
        );
        deleteProfileStatement.setInt(1, getById(id).getProfile().getId());
        deleteProfileStatement.executeUpdate();

        var deleteStatement = dbConnection.prepareStatement(
                "DELETE from users where id=?"
        );
        deleteStatement.setInt(1, id);
        deleteStatement.executeUpdate();
    }

    public User getById(int id) throws SQLException {
        var statement = dbConnection.prepareStatement(
                "SELECT * FROM users join profiles p on p.id = users.profileId where users.id = ?;",
                ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY
        );
        statement.setInt(1, id);
        statement.executeQuery();
        return convertResultSetToSingleObj(statement.getResultSet());
    }

    public User get(String login, String password) throws SQLException {
        var statement = dbConnection.prepareStatement(
                "SELECT * FROM users join profiles p on p.id = users.profileId where login = ? AND password = ?;",
                ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY
        );
        statement.setString(1, login);
        statement.setString(2, password);
        statement.executeQuery();
        return convertResultSetToSingleObj(statement.getResultSet());
    }

    public User get(String login) throws SQLException {
        var statement = dbConnection.prepareStatement(
                "SELECT * FROM users join profiles p on p.id = users.profileId where login = ?;",
                ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY
        );
        statement.setString(1, login);
        statement.executeQuery();
        return convertResultSetToSingleObj(statement.getResultSet());
    }

    public List<User> getAll() throws SQLException {
        var statement = dbConnection.prepareStatement(
                "SELECT * FROM users join profiles p on p.id = users.profileId;",
                ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY
        );
        statement.executeQuery();
        return convertResultSetToList(statement.getResultSet());
    }
    public void deleteById(int userId, int profileId) throws SQLException {

        // Удаление из таблицы profiles
        String deleteProfileSQL = "DELETE FROM users WHERE profileId = ?";
        try (PreparedStatement profileStatement = dbConnection.prepareStatement(deleteProfileSQL)) {
            profileStatement.setInt(1, userId);
            profileStatement.executeUpdate();
        }

        String sql = "DELETE FROM users WHERE id = ?";
        try (PreparedStatement statement = dbConnection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.executeUpdate();
        }
        String deleteProfileSQLa = "DELETE FROM profiles WHERE id = ?";
        try (PreparedStatement profileStatement = dbConnection.prepareStatement(deleteProfileSQLa)) {
            profileStatement.setInt(1, profileId);
            profileStatement.executeUpdate();
        }
    }
}
