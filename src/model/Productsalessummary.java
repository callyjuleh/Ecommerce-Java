package src.model;

/**
 * Aggregated sales data for a single product.
 * Used in SalesAnalyticsFrame per-product cards.
 *
 * Populated by SalesAnalyticsDAO.getProductSalesSummaries()
 * via JOIN on sale_items → orders → products
 */
public class Productsalessummary {

    private int productId;
    private String productName;
    private int numberOfCustomers; // DISTINCT user_id count from sale_items
    private double cumulativeSales; // SUM(sale_items.subtotal) for this product
    private double averageSales; // cumulativeSales / numberOfCustomers

    // ===== Constructors =====
    public Productsalessummary() {
    }

    public Productsalessummary(int productId, String productName,
            int numberOfCustomers, double cumulativeSales,
            double averageSales) {
        this.productId = productId;
        this.productName = productName;
        this.numberOfCustomers = numberOfCustomers;
        this.cumulativeSales = cumulativeSales;
        this.averageSales = averageSales;
    }

    // ===== Getters & Setters =====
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

    public int getNumberOfCustomers() {
        return numberOfCustomers;
    }

    public void setNumberOfCustomers(int v) {
        this.numberOfCustomers = v;
    }

    public double getCumulativeSales() {
        return cumulativeSales;
    }

    public void setCumulativeSales(double v) {
        this.cumulativeSales = v;
    }

    public double getAverageSales() {
        return averageSales;
    }

    public void setAverageSales(double v) {
        this.averageSales = v;
    }

    @Override
    public String toString() {
        return productName;
    }
}