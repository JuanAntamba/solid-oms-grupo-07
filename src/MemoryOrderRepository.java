import java.util.HashMap;
import java.util.Map;
public class MemoryOrderRepository {
    private final Map<String, Order> orders = new HashMap<>();
    public void save(Order order) { orders.put(order.getId(), order); }
    public Order find(String id) { return orders.get(id); }
}
