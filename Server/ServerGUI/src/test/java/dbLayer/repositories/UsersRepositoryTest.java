package dbLayer.repositories;

import Entities.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UsersRepositoryTest {

    private UsersRepository usersRepository;
    private Connection mockConnection;
    private PreparedStatement mockPreparedStatement;
    private ResultSet mockResultSet;

    @BeforeEach
    void setUp() throws SQLException {
        mockConnection = mock(Connection.class);
        mockPreparedStatement = mock(PreparedStatement.class);
        mockResultSet = mock(ResultSet.class);
        usersRepository = new UsersRepository(mockConnection);

        when(mockConnection.prepareStatement(anyString(), anyInt(), anyInt())).thenReturn(mockPreparedStatement);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    }

    @Test //тест для чтения профиля работника склада
    void testGetUserProfile() throws SQLException {
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt("id")).thenReturn(1);
        when(mockResultSet.getString("fullName")).thenReturn("Michael Jordan");
        when(mockResultSet.getInt("age")).thenReturn(30);
        when(mockResultSet.getInt("sex")).thenReturn(Sex.MAN.ordinal());

        UserProfile profile = usersRepository.getUserProfile(1,true);

        assertNotNull(profile);
        assertEquals(1, profile.getId());
        assertEquals("Michael Jordan", profile.getFullName());
        assertEquals(30, profile.getAge());
        assertEquals(Sex.MAN, profile.getSex());
    }

    @Test //тест для изменения профиля работника
    void testEditUserProfile() throws SQLException {
        UserProfile profile = new UserProfile(1, "Michael Jordan", 30, Sex.MAN);

        usersRepository.editUserProfile(1, profile);

        verify(mockPreparedStatement, times(1)).setString(1, "Michael Jordan");
        verify(mockPreparedStatement, times(1)).setInt(2, 30);
        verify(mockPreparedStatement, times(1)).setInt(3, Sex.MAN.ordinal());
        verify(mockPreparedStatement, times(1)).setInt(4, 1);
        verify(mockPreparedStatement, times(1)).executeUpdate();
    }

    @Test //тест для создания работника склада
    void testCreateUser() throws SQLException {
        UserProfile profile = new UserProfile(0, "Michael Jordan", 25, Sex.WOMAN);
        User user = new User(0, "Michael_Jordan123", "password", UserStatus.NOT_BANNED, profile);

        when(mockPreparedStatement.executeUpdate()).thenReturn(1);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt(1)).thenReturn(1);

        int userId = usersRepository.create(user);

        assertEquals(1, userId);
    }

    @Test//тест для удаления работника
    void testDeleteById() throws SQLException {
        usersRepository.deleteById(1, 2);

        verify(mockPreparedStatement, times(3)).setInt(anyInt(), anyInt());
        verify(mockPreparedStatement, times(3)).executeUpdate();
    }

    @AfterEach
    public void print() {
        System.out.println("Тестирование окончено");
    }
}
