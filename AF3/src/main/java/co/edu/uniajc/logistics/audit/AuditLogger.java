package co.edu.uniajc.logistics.audit;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import co.edu.uniajc.logistics.domain.OrderEvent;
import co.edu.uniajc.logistics.domain.OrderObserver;

public final class AuditLogger implements OrderObserver {
    private final CopyOnWriteArrayList<AuditEntry> entries = new CopyOnWriteArrayList<>();
    public void onOrderEvent(OrderEvent event) {
        entries.add(new AuditEntry(event.orderId(), event.previousStatus(), event.newStatus(), event.occurredAt()));
    }
    public List<AuditEntry> entries() { return List.copyOf(entries); }
}
