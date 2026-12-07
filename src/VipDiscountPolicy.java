/** Clientes VIP: 20 % de descuento. */
public class VipDiscountPolicy implements DiscountPolicy {
    public boolean appliesTo(Order order) { return "VIP".equals(order.getCustomerType()); }
    public int percentage() { return 20; }
}
