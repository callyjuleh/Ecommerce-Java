package src.model;

public class Order {
    private int    id;
    private String transactionNumber;
    private int    userId;
    private String datetime;
    private double subtotal;
    private double tax;
    private double total;

    public Order() {}

    public Order(int id, String transactionNumber, int userId,
                 String datetime, double subtotal, double tax, double total) {
        this.id                = id;
        this.transactionNumber = transactionNumber;
        this.userId            = userId;
        this.datetime          = datetime;
        this.subtotal          = subtotal;
        this.tax               = tax;
        this.total             = total;
    }

    public int    getId()                  { return id; }
    public String getTransactionNumber()   { return transactionNumber; }
    public int    getUserId()              { return userId; }
    public String getDatetime()            { return datetime; }
    public double getSubtotal()            { return subtotal; }
    public double getTax()                 { return tax; }
    public double getTotal()               { return total; }

    public void setId(int id)                              { this.id = id; }
    public void setTransactionNumber(String t)             { this.transactionNumber = t; }
    public void setUserId(int userId)                      { this.userId = userId; }
    public void setDatetime(String datetime)               { this.datetime = datetime; }
    public void setSubtotal(double subtotal)               { this.subtotal = subtotal; }
    public void setTax(double tax)                         { this.tax = tax; }
    public void setTotal(double total)                     { this.total = total; }
}