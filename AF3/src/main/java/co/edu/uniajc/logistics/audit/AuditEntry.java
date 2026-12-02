package co.edu.uniajc.logistics.audit;

import java.time.Instant;
import co.edu.uniajc.logistics.domain.OrderStatus;

public record AuditEntry(String orderId, OrderStatus previousStatus, OrderStatus newStatus, Instant occurredAt) { }
