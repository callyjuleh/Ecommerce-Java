package src.model;

public class SaleItem {
    private int    id;
    private int    saleId;
    private int    userId;
    private int    productId;
    private double price;
    private double subtotal;

    public SaleItem() {}

    public SaleItem(int id, int saleId, int userId, int productId,
                    double price, double subtotal) {
        this.id        = id;
        this.saleId    = saleId;
        this.userId    = userId;
        this.productId = productId;
        this.price     = price;
        this.subtotal  = subtotal;
    }

    public int    getId()        { return id; }
    public int    getSaleId()    { return saleId; }
    public int    getUserId()    { return userId; }
    public int    getProductId() { return productId; }
    public double getPrice()     { return price; }
    public double getSubtotal()  { return subtotal; }

    public void setId(int id)            { this.id = id; }
    public void setSaleId(int saleId)    { this.saleId = saleId; }
    public void setUserId(int userId)    { this.userId = userId; }
    public void setProductId(int productId){ this.productId = productId; }
    public void setPrice(double price)   { this.price = price; }
    public void setSubtotal(double subtotal){ this.subtotal = subtotal; }
}