package dbLayer.repositories;

import Entities.Warehouse;
import Entities.WarehouseRecord;
import org.junit.jupiter.api.*;

import java.sql.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class WarehouseRepositoryTest {

    private WarehouseRepository warehouseRepository;
    private Connection dbConnection;
    private ProductRepository productRepository;

    @BeforeEach
    void setUp() throws SQLException {
        dbConnection = mock(Connection.class);
        productRepository = mock(ProductRepository.class);
        warehouseRepository = new WarehouseRepository(dbConnection);
    }

    @Test
    void testConvertResultSetToSingleObj_NoResult() throws SQLException {
        ResultSet resultSet = mock(ResultSet.class);
        when(resultSet.next()).thenReturn(false);
        WarehouseRecord result = warehouseRepository.convertResultSetToSingleObj(resultSet);
        assertNotNull(result);
    }

    @Test
    void testConvertResultSetToObj() throws SQLException {
        ResultSet resultSet = mock(ResultSet.class);
        when(resultSet.getInt("id")).thenReturn(1);
        when(resultSet.getInt("productId")).thenReturn(101);
        when(resultSet.getInt("quantity")).thenReturn(50);
        when(resultSet.getDate("date")).thenReturn(Date.valueOf("2023-10-10"));
        when(resultSet.next()).thenReturn(true);

        WarehouseRecord record = warehouseRepository.convertResultSetToObj(resultSet);

        assertEquals(1, record.getId());
        assertEquals(101, record.getProductId());
        assertEquals(50, record.getQuantity());
        assertEquals(Date.valueOf("2023-10-10"), record.getDate());
    }

    @Test
    void testConvertResultSetToList() throws SQLException {
        ResultSet resultSet = mock(ResultSet.class);
        when(resultSet.next()).thenReturn(true).thenReturn(true).thenReturn(false);
        when(resultSet.getInt("id")).thenReturn(1).thenReturn(2);
        when(resultSet.getString("name")).thenReturn("Warehouse 1").thenReturn("Warehouse 2");
        when(resultSet.getInt("total_capacity")).thenReturn(100);
        when(resultSet.getInt("available_capacity")).thenReturn(50);

        List<Warehouse> warehouses = warehouseRepository.convertResultSetToList(resultSet);
        assertEquals(2, warehouses.size());
        assertEquals("Warehouse 1", warehouses.get(0).getName());
        assertEquals("Warehouse 2", warehouses.get(1).getName());
    }

    @Test
    void testCreateWarehouse() throws SQLException {
        PreparedStatement preparedStatement = mock(PreparedStatement.class);
        ResultSet resultSet = mock(ResultSet.class);

        when(dbConnection.prepareStatement(anyString(), anyInt())).thenReturn(preparedStatement);
        when(preparedStatement.getGeneratedKeys()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getInt(1)).thenReturn(1);

        Warehouse warehouse = new Warehouse();
        warehouse.setName("New Warehouse");
        warehouse.setTotalCapacity(500);
        warehouse.setAvailableCapacity(200);

        int warehouseId = warehouseRepository.createWarehouse(warehouse);
        assertEquals(1, warehouseId);
    }

    @Test
    void testDeleteWarehouse() throws SQLException {
        PreparedStatement preparedStatement = mock(PreparedStatement.class);
        when(dbConnection.prepareStatement(anyString())).thenReturn(preparedStatement);

        warehouseRepository.deleteWarehouse(1);

        verify(preparedStatement, times(1)).executeUpdate();
    }

    @Test
    void testExistsById() throws SQLException {
        PreparedStatement preparedStatement = mock(PreparedStatement.class);
        ResultSet resultSet = mock(ResultSet.class);

        when(dbConnection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getInt(1)).thenReturn(1);

        boolean exists = warehouseRepository.existsById(1);
        assertTrue(exists);
    }

    @Test
    void testUpdateAvailableCapacity() throws SQLException {
        PreparedStatement capacityStatement = mock(PreparedStatement.class);
        ResultSet capacityResultSet = mock(ResultSet.class);

        when(dbConnection.prepareStatement(anyString())).thenReturn(capacityStatement);
        when(capacityStatement.executeQuery()).thenReturn(capacityResultSet);
        when(capacityResultSet.next()).thenReturn(true);
        when(capacityResultSet.getInt("total_capacity")).thenReturn(500);

        warehouseRepository.updateAvailableCapacity(1);
        verify(capacityStatement, times(1)).executeUpdate();
    }
    @AfterEach
    public void print() {
        System.out.println("Тестирование окончено");
    }
}
