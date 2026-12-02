package co.edu.uniajc.logistics;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import co.edu.uniajc.logistics.audit.AuditLogger;
import co.edu.uniajc.logistics.domain.Order;
import co.edu.uniajc.logistics.domain.OrderItem;
import co.edu.uniajc.logistics.notification.CustomerNotifier;
import co.edu.uniajc.logistics.service.OrderService;
import co.edu.uniajc.logistics.shipping.ExpressShipping;
import co.edu.uniajc.logistics.shipping.InternationalShipping;
import co.edu.uniajc.logistics.shipping.ShippingStrategy;
import co.edu.uniajc.logistics.shipping.StandardShipping;
import co.edu.uniajc.logistics.validation.CoverageValidator;
import co.edu.uniajc.logistics.validation.FraudValidator;
import co.edu.uniajc.logistics.validation.OrderValidator;
import co.edu.uniajc.logistics.validation.StockValidator;
import co.edu.uniajc.logistics.validation.ValidationResult;
import co.edu.uniajc.logistics.warehouse.WarehouseListener;

public final class OrderProcessingDemo {
    private static final BigDecimal FRAUD_THRESHOLD = new BigDecimal("500000");
    private static final Set<String> COVERED_DESTINATIONS = Set.of("Bogota", "Cali", "Medellin", "Barranquilla");
    private static final Map<String, String> DESTINATIONS = Map.of(
            "bogota", "Bogota", "cali", "Cali", "medellin", "Medellin", "barranquilla", "Barranquilla");

    private OrderProcessingDemo() { }

    public static void main(String[] args) {
        try (Scanner input = new Scanner(System.in)) {
            System.out.println("=== Procesamiento de pedidos UNIAJC Logistics ===");
            String orderId = readText(input, "Identificador del pedido: ");
            int itemCount = readInteger(input, "¿Cuántos productos tiene el pedido?: ", 1);
            List<OrderItem> items = new ArrayList<>();
            Map<String, Integer> availableStock = new HashMap<>();

            for (int index = 1; index <= itemCount; index++) {
                System.out.println("\nProducto " + index + " de " + itemCount);
                String sku = readText(input, "Código/SKU: ");
                int quantity = readInteger(input, "Cantidad solicitada: ", 1);
                BigDecimal unitPrice = readDecimal(input, "Precio unitario: $", 0);
                int stock = readInteger(input, "Unidades disponibles en inventario: ", 0);
                items.add(new OrderItem(sku, quantity, unitPrice));
                availableStock.put(sku, stock);
            }

            BigDecimal weight = readDecimal(input, "Peso total del pedido en kg: ", 1);
            String destination = readChoice(input,
                    "Destino (Bogota, Cali, Medellin o Barranquilla): ", DESTINATIONS);
            boolean customerHasHistory = readChoice(input,
                    "¿El cliente tiene historial de compras? (s/n): ", Map.of("s", true, "n", false));

            Map<String, ShippingStrategy> shippingOptions = Map.of(
                    "1", new StandardShipping(new BigDecimal("10000"), new BigDecimal("2000")),
                    "2", new ExpressShipping(new BigDecimal("10000"), new BigDecimal("2000")),
                    "3", new InternationalShipping(new BigDecimal("10000"), new BigDecimal("2000"), new BigDecimal("20000")));
            ShippingStrategy shipping = readChoice(input,
                    "Envío: 1) Estándar  2) Express  3) Internacional. Elige 1, 2 o 3: ", shippingOptions);

            Order order = new Order(orderId, items, weight, destination, customerHasHistory, shipping);
            CustomerNotifier customer = new CustomerNotifier();
            WarehouseListener warehouse = new WarehouseListener();
            AuditLogger audit = new AuditLogger();
            order.addObserver(customer);
            order.addObserver(warehouse);
            order.addObserver(audit);

            OrderValidator validators = new StockValidator(availableStock);
            validators.then(new FraudValidator(FRAUD_THRESHOLD))
                    .then(new CoverageValidator(COVERED_DESTINATIONS));
            ValidationResult result = new OrderService(validators).accept(order);

            if (!result.accepted()) {
                System.out.println("\nPedido rechazado: " + result.reason());
                return;
            }

            order.startPreparation();
            order.ship();
            order.deliver();

            System.out.println("\n=== Resumen del pedido ===");
            System.out.println("Pedido: " + order.id());
            System.out.println("Estado final: " + order.status().label());
            System.out.println("Destino: " + order.destination());
            System.out.println("Envío " + order.shippingMethod() + ": $" + order.shippingCost());
            System.out.println("Subtotal: $" + order.subtotal());
            System.out.println("Total: $" + order.total());
            System.out.println("Notificaciones al cliente: " + customer.messages().size());
            System.out.println("Pedidos enviados a bodega: " + warehouse.restockOrders().size());
            System.out.println("Eventos registrados: " + audit.entries().size());
        }
    }

    private static String readText(Scanner input, String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = input.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("Ingresa un valor; no puede quedar vacío.");
        }
    }

    private static int readInteger(Scanner input, String prompt, int minimum) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(input.nextLine().trim());
                if (value >= minimum) return value;
            } catch (NumberFormatException ignored) {
                // Se vuelve a solicitar el valor si no es un entero.
            }
            System.out.println("Ingresa un número entero igual o mayor que " + minimum + ".");
        }
    }

    private static BigDecimal readDecimal(Scanner input, String prompt, int minimumSignum) {
        while (true) {
            System.out.print(prompt);
            try {
                BigDecimal value = new BigDecimal(input.nextLine().trim().replace(',', '.'));
                if (value.signum() >= minimumSignum) return value;
            } catch (NumberFormatException ignored) {
                // Se vuelve a solicitar el valor si no es un decimal.
            }
            System.out.println("Ingresa un valor numérico válido y no negativo.");
        }
    }

    private static <T> T readChoice(Scanner input, String prompt, Map<String, T> options) {
        while (true) {
            System.out.print(prompt);
            String answer = input.nextLine().trim().toLowerCase(Locale.ROOT);
            T choice = options.get(answer);
            if (choice != null) return choice;
            System.out.println("Opción no válida. Intenta de nuevo.");
        }
    }
}
