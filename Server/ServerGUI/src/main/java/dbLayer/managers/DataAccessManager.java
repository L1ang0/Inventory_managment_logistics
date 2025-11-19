package dbLayer.managers;

import dbLayer.repositories.*;

import java.sql.Connection;

public class DataAccessManager {

    public final UsersRepository usersRepository;

    public final AdminsRepository adminsRepository;

    public final ProductRepository productRepository;

    public final WarehouseRepository warehouseRepository;

    public final SuppliersRepository suppliersRepository;

    public DataAccessManager(Connection connection) {

        usersRepository = new UsersRepository(connection);
        adminsRepository = new AdminsRepository(connection);
        productRepository = new ProductRepository(connection);
        warehouseRepository = new WarehouseRepository(connection);
        suppliersRepository = new SuppliersRepository(connection);
    }
}
