package Entities;

import java.io.Serializable;

public class Warehouse implements Serializable {

    private int id;
    private String name;
    private int totalCapacity;
    private int availableCapacity;

    public Warehouse() {
    }

    public Warehouse(int id, String name, int totalCapacity, int availableCapacity) {
        this.id = id;
        this.name = name;
        this.totalCapacity = totalCapacity;
        this.availableCapacity = availableCapacity;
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

    public int getTotalCapacity() {
        return totalCapacity;
    }

    public void setTotalCapacity(int totalCapacity) {
        this.totalCapacity = totalCapacity;
    }

    public int getAvailableCapacity() {
        return availableCapacity;
    }

    public void setAvailableCapacity(int availableCapacity) {
        this.availableCapacity = availableCapacity;
    }

    // В классе Warehouse
    public void calculateAvailableCapacity(int totalProducts) {
        this.availableCapacity = this.totalCapacity - totalProducts;
        if (this.availableCapacity < 0) {
            this.availableCapacity = 0;
        }
    }

}

