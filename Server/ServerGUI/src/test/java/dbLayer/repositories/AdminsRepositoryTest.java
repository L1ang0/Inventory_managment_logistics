package dbLayer.repositories;

import Entities.Admin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.sql.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminsRepositoryTest {

    private AdminsRepository adminsRepository;

    @Mock
    private Connection dbConnection;

    @Mock
    private PreparedStatement preparedStatement;

    @Mock
    private ResultSet resultSet;

    @BeforeEach
    void setUp() throws SQLException {
        MockitoAnnotations.openMocks(this);
        adminsRepository = new AdminsRepository(dbConnection);
        when(dbConnection.prepareStatement(anyString(), anyInt(), anyInt())).thenReturn(preparedStatement);
        when(dbConnection.prepareStatement(anyString())).thenReturn(preparedStatement);
    }

    @Test
    void testCreateAdmin() throws SQLException {
        Admin admin = new Admin();
        admin.setLogin("admin1");
        admin.setPassword("password1");

        when(preparedStatement.executeUpdate()).thenReturn(1);
        when(dbConnection.prepareStatement("SELECT MAX(id) from admins;")).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getInt(1)).thenReturn(1);

        int generatedId = adminsRepository.create(admin);
        assertEquals(1, generatedId);
    }

    @Test
    void testUpdateAdmin() throws SQLException {
        Admin admin = new Admin();
        admin.setId(1);
        admin.setLogin("updatedAdmin");
        admin.setPassword("updatedPassword");

        when(preparedStatement.executeUpdate()).thenReturn(1);

        adminsRepository.update(admin);
        verify(preparedStatement, times(1)).executeUpdate();
    }

    @Test
    void testDeleteAdmin() throws SQLException {
        int adminId = 1;

        when(preparedStatement.executeUpdate()).thenReturn(1);

        adminsRepository.delete(adminId);
        verify(preparedStatement, times(1)).executeUpdate();
    }

    @Test
    void testGetMaxAdminId() throws SQLException {
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getInt(1)).thenReturn(10);

        int maxId = adminsRepository.create(new Admin());
        assertEquals(10, maxId);
    }

}
