package dbLayer.repositories;

import Entities.Product;
import Entities.UserType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.sql.*;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductRepositoryTest {

    private ProductRepository productRepository;

    @Mock
    private Connection dbConnection;

    @Mock
    private PreparedStatement preparedStatement;

    @Mock
    private ResultSet resultSet;

    @BeforeEach
    void setUp() throws SQLException {
        MockitoAnnotations.openMocks(this);
        productRepository = new ProductRepository(dbConnection);
        when(dbConnection.prepareStatement(anyString(), anyInt(), anyInt())).thenReturn(preparedStatement);
        when(dbConnection.prepareStatement(anyString())).thenReturn(preparedStatement);
    }

    @Test
    void testCreateProduct() throws SQLException {
        Product product = new Product();
        product.setId(1);
        product.setName("Product1");
        product.setCategory("Category1");
        product.setQuantity(100);
        product.setDate(LocalDate.of(2023, 10, 1));
        product.setUnloaded(false);
        product.setWarehouseId(10);

        when(preparedStatement.executeUpdate()).thenReturn(1);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getInt(1)).thenReturn(1);

        int generatedId = productRepository.create(product);
        assertEquals(1, generatedId);
    }

    @Test
    void testUpdateProductAsAdmin() throws SQLException {
        Product product = new Product();
        product.setId(1);
        product.setName("UpdatedProduct");
        product.setCategory("UpdatedCategory");
        product.setQuantity(200);
        product.setDate(LocalDate.of(2023, 10, 10));
        product.setWarehouseId(20);

        when(preparedStatement.executeUpdate()).thenReturn(1);

        productRepository.update(product, UserType.ADMIN);
        verify(preparedStatement, times(1)).executeUpdate();
    }

    @Test
    void testUpdateProductAsNonAdmin() throws SQLException {
        Product product = new Product();
        product.setId(1);
        product.setName("UpdatedProduct");
        product.setCategory("UpdatedCategory");
        product.setQuantity(200);
        product.setDate(LocalDate.of(2023, 10, 10));
        product.setWarehouseId(20);
        product.setUnloaded(true);

        when(preparedStatement.executeUpdate()).thenReturn(1);

        productRepository.update(product, UserType.USER);
        verify(preparedStatement, times(1)).executeUpdate();
    }

    @Test
    void testDeleteProduct() throws SQLException {
        int productId = 1;

        when(preparedStatement.executeUpdate()).thenReturn(1);

        productRepository.delete(productId);
        verify(preparedStatement, times(1)).executeUpdate();
    }

    @Test
    void testUpdateProductWarehouse() throws SQLException {
        int productId = 1;
        int newWarehouseId = 20;

        when(preparedStatement.executeUpdate()).thenReturn(1);

        boolean result = productRepository.updateProductWarehouse(productId, newWarehouseId);
        assertTrue(result);
    }

    @Test
    void testGetTotalProductsByWarehouseId() throws SQLException {
        int warehouseId = 10;

        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getInt("total_capacity")).thenReturn(1000);
        when(resultSet.getInt("totalProducts")).thenReturn(200);

        int availableCapacity = productRepository.getTotalProductsByWarehouseId(warehouseId);
        assertEquals(800, availableCapacity);
    }

    @Test
    void testGetWarehouseIdByProductId() throws SQLException {
        int productId = 1;
        int warehouseId = 20;

        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getInt("warehouseId")).thenReturn(warehouseId);

        int result = productRepository.getWarehouseIdByProductId(productId);
        assertEquals(warehouseId, result);
    }

    @Test
    void testExistsById() throws SQLException {
        int productId = 1;

        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getInt(1)).thenReturn(1);

        boolean exists = productRepository.existsById(productId);
        assertTrue(exists);
    }

    @Test
    void testHasProductsInWarehouse() throws SQLException {
        int warehouseId = 10;

        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getInt(1)).thenReturn(5);

        boolean hasProducts = productRepository.hasProductsInWarehouse(warehouseId);
        assertTrue(hasProducts);
    }
    @AfterEach
    public void print() {
        System.out.println("Тестирование окончено");
    }
}
