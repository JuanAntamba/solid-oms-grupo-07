import java.util.HashMap;
import java.util.Map;

/** Repositorio original: almacena los pedidos en memoria, indexados por id. */
public class MemoryOrderRepository implements OrderRepository {
    private final Map<String, Order> orders = new HashMap<>();
    public void save(Order order) { orders.put(order.getId(), order); }
    public Order find(String id) { return orders.get(id); }
}
