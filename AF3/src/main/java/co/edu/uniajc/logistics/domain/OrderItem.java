package co.edu.uniajc.logistics.domain;

import java.math.BigDecimal;
import java.util.Objects;

public record OrderItem(String sku, int quantity, BigDecimal unitPrice) {
    public OrderItem {
        Objects.requireNonNull(sku, "El SKU es obligatorio");
        Objects.requireNonNull(unitPrice, "El precio es obligatorio");
        if (sku.isBlank() || quantity <= 0 || unitPrice.signum() < 0)
            throw new IllegalArgumentException("Artículo inválido");
    }

    public BigDecimal subtotal() { return unitPrice.multiply(BigDecimal.valueOf(quantity)); }
}
