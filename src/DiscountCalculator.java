public class DiscountCalculator {
    public long finalAmount(Order order) {
        int percentage = 0;
        if (order.getCustomerType().equals("REGULAR")) {
            percentage = 5;
        } else if (order.getCustomerType().equals("PREMIUM")) {
            percentage = 10;
        }
        return order.getTotalCents() - order.getTotalCents() * percentage / 100;
    }
}
