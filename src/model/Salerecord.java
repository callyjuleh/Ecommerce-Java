package src.model;

/**
 * Represents one row in the SalesAnalyticsFrame transactions table.
 * Each row is one sale_item enriched with order + product + category + brand
 * info.
 *
 * Populated by SalesAnalyticsDAO.getSaleRecords()
 */
public class Salerecord {

    private int id; // sale_items.id
    private int orderId; // sale_items.sale_id (FK → orders.id)
    private String transactionNumber;// orders.transaction_number
    private int userId; // sale_items.user_id (the buyer)
    private int productId; // sale_items.product_id
    private String productName; // products.name
    private String categoryName; // categories.name
    private String brandName; // brands.name
    private double unitPrice; // sale_items.price
    private double subtotal; // sale_items.subtotal
    private String datetime; // orders.datetime

    // ===== Constructors =====
    public Salerecord() {
    }

    // ===== Getters & Setters =====
    public int getId() {
        return id;
    }

    public void setId(int v) {
        this.id = v;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int v) {
        this.orderId = v;
    }

    public String getTransactionNumber() {
        return transactionNumber;
    }

    public void setTransactionNumber(String v) {
        this.transactionNumber = v;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int v) {
        this.userId = v;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int v) {
        this.productId = v;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String v) {
        this.productName = v;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String v) {
        this.categoryName = v;
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String v) {
        this.brandName = v;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double v) {
        this.unitPrice = v;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double v) {
        this.subtotal = v;
    }

    public String getDatetime() {
        return datetime;
    }

    public void setDatetime(String v) {
        this.datetime = v;
    }
}