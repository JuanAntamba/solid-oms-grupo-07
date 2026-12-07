/** Clientes REGULAR: 5 % de descuento. */
public class RegularDiscountPolicy implements DiscountPolicy {
    public boolean appliesTo(Order order) { return "REGULAR".equals(order.getCustomerType()); }
    public int percentage() { return 5; }
}
