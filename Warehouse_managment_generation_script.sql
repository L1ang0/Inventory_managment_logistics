CREATE SCHEMA IF NOT EXISTS warehouse_management_system;
USE warehouse_management_system;


CREATE TABLE IF NOT EXISTS products (
   id INT NOT NULL AUTO_INCREMENT,
   name VARCHAR(100) NOT NULL,
   category VARCHAR(50) NOT NULL,
   quantity INT NOT NULL,
   date DATE DEFAULT NULL,
   is_unloaded BOOLEAN DEFAULT FALSE,
   warehouseId INT NOT NULL,
   CONSTRAINT FK_products_warehouses FOREIGN KEY (warehouseId) REFERENCES warehouses(id),
   CONSTRAINT PK_products PRIMARY KEY (id ASC)
);

CREATE TABLE IF NOT EXISTS `profiles`(
    `id` INT NOT NULL AUTO_INCREMENT,
   `fullName` VARCHAR(100) NOT NULL,
    `age` INT NOT NULL,
    `sex` INT NOT NULL,
    CONSTRAINT `PK_profiles` PRIMARY KEY (`id` ASC)
);

CREATE TABLE IF NOT EXISTS `users`(
     `id` INT NOT NULL AUTO_INCREMENT,
     `login` VARCHAR(50) NOT NULL,
     `password` VARCHAR(50) NOT NULL,
     `status` INT NOT NULL,
     `profileId` INT NOT NULL,
     CONSTRAINT `PK_users` primary key (`id` ASC),
     CONSTRAINT `FK_users_profiles` FOREIGN KEY (`profileId`) REFERENCES `profiles`(`id`)
);

CREATE TABLE IF NOT EXISTS `admins`(
     `id` INT NOT NULL AUTO_INCREMENT,
     `login` VARCHAR(50) NOT NULL,
     `password` VARCHAR(50) NOT NULL,
     `profileId` INT NOT NULL,
     CONSTRAINT `PK_admins` PRIMARY KEY (`id` ASC),
     CONSTRAINT `FK_admins_profiles` FOREIGN KEY (`profileId`) REFERENCES `profiles`(`id`)
);

CREATE TABLE IF NOT EXISTS warehouses (
       id INT NOT NULL AUTO_INCREMENT,
       name VARCHAR(100) NOT NULL,
       total_capacity INT NOT NULL,
       available_capacity INT NOT NULL,
       CONSTRAINT PK_warehouses PRIMARY KEY (id ASC)
);

CREATE TABLE IF NOT EXISTS suppliers (
      id INT NOT NULL AUTO_INCREMENT,
      full_name VARCHAR(100) NOT NULL,
      phone_number VARCHAR(20) NOT NULL,
      product_id INT NOT NULL,
      CONSTRAINT FK_suppliers_products FOREIGN KEY (product_id) REFERENCES products(id),
      CONSTRAINT PK_suppliers PRIMARY KEY (id ASC)
);
