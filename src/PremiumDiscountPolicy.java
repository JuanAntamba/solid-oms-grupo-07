/** Clientes PREMIUM: 10 % de descuento. */
public class PremiumDiscountPolicy implements DiscountPolicy {
    public boolean appliesTo(Order order) { return "PREMIUM".equals(order.getCustomerType()); }
    public int percentage() { return 10; }
}
