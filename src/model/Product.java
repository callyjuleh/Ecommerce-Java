package src.model;

public class Product {
    private int id;
    private String name;
    private int categoryId;
    private int brandId;
    private double price;
    private int quantity;
    private int isActive; // 1 = active, 0 = inactive
    private String dateAdded;

    public Product() {
    }

    public Product(int id, String name, int categoryId, int brandId,
            double price, int quantity, int isActive, String dateAdded) {
        this.id = id;
        this.name = name;
        this.categoryId = categoryId;
        this.brandId = brandId;
        this.price = price;
        this.quantity = quantity;
        this.isActive = isActive;
        this.dateAdded = dateAdded;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public int getBrandId() {
        return brandId;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getIsActive() {
        return isActive;
    }

    public String getDateAdded() {
        return dateAdded;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public void setBrandId(int brandId) {
        this.brandId = brandId;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setIsActive(int isActive) {
        this.isActive = isActive;
    }

    public void setDateAdded(String dateAdded) {
        this.dateAdded = dateAdded;
    }

    @Override
    public String toString() {
        return name;
    }
}