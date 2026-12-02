package co.edu.uniajc.logistics.domain;

import java.time.Instant;

public record OrderEvent(String orderId, OrderStatus previousStatus, OrderStatus newStatus, Instant occurredAt) { }
