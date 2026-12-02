package co.edu.uniajc.logistics.validation;

import java.util.Set;
import co.edu.uniajc.logistics.domain.Order;

public final class CoverageValidator extends OrderValidator {
    private final Set<String> destinations;
    public CoverageValidator(Set<String> destinations) { this.destinations = Set.copyOf(destinations); }
    protected ValidationResult check(Order order) {
        return destinations.contains(order.destination()) ? ValidationResult.accept()
                : ValidationResult.reject("No existe ruta logística para el destino " + order.destination());
    }
}
