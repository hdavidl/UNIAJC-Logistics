package co.edu.uniajc.logistics.warehouse;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import co.edu.uniajc.logistics.domain.OrderEvent;
import co.edu.uniajc.logistics.domain.OrderObserver;

public final class WarehouseListener implements OrderObserver {
    private final CopyOnWriteArrayList<String> restockOrders = new CopyOnWriteArrayList<>();
    public void onOrderEvent(OrderEvent event) { }
    public void onOrderPaid(OrderEvent event) { restockOrders.add(event.orderId()); }
    public List<String> restockOrders() { return List.copyOf(restockOrders); }
}
