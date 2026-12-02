public class Order {
    private final String id;
    private final long totalCents;
    private final String customerType;
    public Order(String id, long totalCents, String customerType) {
        if (id == null || totalCents <= 0 || customerType == null)
            throw new IllegalArgumentException("Invalid order");
        this.id = id;
        this.totalCents = totalCents;
        this.customerType = customerType;
    }
    public String getId() { return id; }
    public long getTotalCents() { return totalCents; }
    public String getCustomerType() { return customerType; }
}
