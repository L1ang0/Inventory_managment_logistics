package Entities;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

public class Product implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private int id;
    private String name;
    private String category;
    private int quantity;
    private LocalDate date;
    private boolean isUnloaded;
    private int warehouseId;

    public Product() {
    }

    public Product(int id, String name, String category, int quantity, LocalDate date, int warehouseId) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.date = date;
        this.warehouseId = warehouseId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public boolean isUnloaded() {
        return isUnloaded;
    }

    public void setUnloaded(boolean unloaded) {
        isUnloaded = unloaded;
    }

    public int getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(int warehouseId) {
        this.warehouseId = warehouseId;
    }
}
