package Entities;

import java.io.Serializable;
import java.util.Date;

public class WarehouseRecord implements Serializable {
    private int id;
    private int productId;
    private Product product;
    private int quantity;
    private Date date;

    public WarehouseRecord() {}

    public WarehouseRecord(int id, Product product, int quantity, Date date) { // Update constructor
        this.id = id;
        this.product = product;
        this.productId = product.getId();
        this.quantity = quantity;
        this.date = date;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
        this.productId = product.getId();
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }
}
