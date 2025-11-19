package dbLayer.repositories;

import Entities.Supplier;
import org.junit.jupiter.api.*;
import org.mockito.Mockito;

import java.sql.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SuppliersRepositoryTest {

    private SuppliersRepository suppliersRepository;
    private Connection dbConnection;

    @BeforeEach
    void setUp() throws SQLException {
        dbConnection = Mockito.mock(Connection.class);
        suppliersRepository = new SuppliersRepository(dbConnection);
    }

    @Test //тест на создание поставщика
    void testCreateSupplier() throws SQLException {
        var preparedStatement = mock(PreparedStatement.class);
        var resultSet = mock(ResultSet.class);

        when(dbConnection.prepareStatement(anyString(), anyInt())).thenReturn(preparedStatement);
        when(preparedStatement.getGeneratedKeys()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getInt(1)).thenReturn(1);

        Supplier supplier = new Supplier(0, "Supplier A", "123456789", 10);
        int generatedId = suppliersRepository.create(supplier);

        assertEquals(1, generatedId, "Generated ID should be 1");
        verify(preparedStatement).executeUpdate();
    }

    @Test //тест на отображения исключения если не сгенерировался айди
    void testCreateSupplierThrowsExceptionIfNoGeneratedId() throws SQLException {
        var preparedStatement = mock(PreparedStatement.class);
        var resultSet = mock(ResultSet.class);

        when(dbConnection.prepareStatement(anyString(), anyInt())).thenReturn(preparedStatement);
        when(preparedStatement.getGeneratedKeys()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        Supplier supplier = new Supplier(0, "Supplier B", "987654321", 20);

        assertThrows(SQLException.class, () -> suppliersRepository.create(supplier),
                "Should throw SQLException if no ID generated");
    }

    @Test //тест на редактирование поставщика
    void testUpdateSupplier() throws SQLException {
        var preparedStatement = mock(PreparedStatement.class);

        when(dbConnection.prepareStatement(anyString())).thenReturn(preparedStatement);

        Supplier supplier = new Supplier(1, "Updated Supplier", "111222333", 30);
        suppliersRepository.update(supplier);

        verify(preparedStatement).executeUpdate();
    }

    @Test //тест на удаление поставщика
    void testDeleteSupplier() throws SQLException {
        var preparedStatement = mock(PreparedStatement.class);

        when(dbConnection.prepareStatement(anyString())).thenReturn(preparedStatement);

        int supplierId = 1;
        suppliersRepository.delete(supplierId);

        verify(preparedStatement).setInt(1, supplierId);
        verify(preparedStatement).executeUpdate();
    }

    @Test //тест на чтение всех поставщиков
    void testGetAllSuppliers() throws SQLException {
        var preparedStatement = mock(PreparedStatement.class);
        var resultSet = mock(ResultSet.class);

        when(dbConnection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);

        when(resultSet.next()).thenReturn(true, true, false);
        when(resultSet.getInt("id")).thenReturn(1, 2);
        when(resultSet.getString("full_name")).thenReturn("Supplier One", "Supplier Two");
        when(resultSet.getString("phone_number")).thenReturn("123456789", "987654321");
        when(resultSet.getInt("product_id")).thenReturn(10, 20);

        List<Supplier> suppliers = suppliersRepository.getAll();

        assertEquals(2, suppliers.size(), "Should return 2 suppliers");
        assertEquals("Supplier One", suppliers.get(0).getFullName());
        assertEquals("Supplier Two", suppliers.get(1).getFullName());
    }

    @Test //тест на отображение пустого списка при отсутствии поставщиков
    void testGetAllSuppliersReturnsEmptyListIfNoneFound() throws SQLException {
        var preparedStatement = mock(PreparedStatement.class);
        var resultSet = mock(ResultSet.class);

        when(dbConnection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        List<Supplier> suppliers = suppliersRepository.getAll();

        assertTrue(suppliers.isEmpty(), "Should return empty list if no suppliers are found");
    }

    @Test //тест на проверку имеет ли поставщик свой товар
    void testHasSuppliersForProductReturnsTrueIfExists() throws SQLException {
        var preparedStatement = mock(PreparedStatement.class);
        var resultSet = mock(ResultSet.class);

        when(dbConnection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);

        when(resultSet.next()).thenReturn(true);
        when(resultSet.getInt(1)).thenReturn(1);

        boolean hasSuppliers = suppliersRepository.hasSuppliersForProduct(10);

        assertTrue(hasSuppliers, "Should return true if there are suppliers for the product");
    }

    @Test //тест на проверку имеет ли поставщик свой товар
    void testHasSuppliersForProductReturnsFalseIfNoneExist() throws SQLException {
        var preparedStatement = mock(PreparedStatement.class);
        var resultSet = mock(ResultSet.class);

        when(dbConnection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);

        when(resultSet.next()).thenReturn(true);
        when(resultSet.getInt(1)).thenReturn(0);

        boolean hasSuppliers = suppliersRepository.hasSuppliersForProduct(99);

        assertFalse(hasSuppliers, "Should return false if there are no suppliers for the product");
    }
    @AfterEach
    public void print() {
        System.out.println("Тестирование окончено");
    }
}
