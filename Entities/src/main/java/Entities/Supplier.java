package Entities;

import java.io.Serial;
import java.io.Serializable;

public class Supplier implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private int id;
    private String fullName;
    private String phoneNumber;
    private int productId;


    public Supplier() {}

    public Supplier(int id, String fullName, String phoneNumber, int productId) {
        this.id = id;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.productId = productId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }
}
