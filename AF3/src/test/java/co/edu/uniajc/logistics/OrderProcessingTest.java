package co.edu.uniajc.logistics;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.atomic.AtomicInteger;
import co.edu.uniajc.logistics.audit.AuditLogger;
import co.edu.uniajc.logistics.command.ApplyDiscountCommand;
import co.edu.uniajc.logistics.command.ChangeAddressCommand;
import co.edu.uniajc.logistics.command.CommandInvoker;
import co.edu.uniajc.logistics.domain.Order;
import co.edu.uniajc.logistics.domain.OrderItem;
import co.edu.uniajc.logistics.domain.OrderStatus;
import co.edu.uniajc.logistics.notification.CustomerNotifier;
import co.edu.uniajc.logistics.service.OrderService;
import co.edu.uniajc.logistics.shipping.*;
import co.edu.uniajc.logistics.validation.*;
import co.edu.uniajc.logistics.warehouse.WarehouseListener;

public class OrderProcessingTest {
    @FunctionalInterface
    private interface Check { void run() throws Exception; }

    public static void main(String[] args) {
        OrderProcessingTest suite = new OrderProcessingTest();
        List<Map.Entry<String, Check>> checks = List.of(
                Map.entry("cadena de validación acepta pedido", suite::acceptsOrderThroughConfiguredValidationChain),
                Map.entry("inventario insuficiente rechaza pedido", suite::rejectsOrderWhenStockIsInsufficient),
                Map.entry("fraude rechaza monto sospechoso", suite::rejectsSuspiciousAmountWithoutHistory),
                Map.entry("destino sin cobertura es rechazado", suite::rejectsDestinationWithoutCoverage),
                Map.entry("transiciones inválidas son bloqueadas", suite::disallowsPreparationBeforePaymentAndTerminalChanges),
                Map.entry("pedido enviado no se puede cancelar", suite::cannotCancelAfterShipment),
                Map.entry("estrategia de envío se recalcula", suite::recalculatesShippingWhenStrategyChangesBeforePayment),
                Map.entry("observadores reciben cambios", suite::publishesEventsToCustomerWarehouseAndAuditObservers),
                Map.entry("comandos administrativos se deshacen", suite::supportsReversibleAdministrativeCommands),
                Map.entry("comandos se bloquean tras el envío", suite::blocksCommandsAfterOrderWasShipped),
                Map.entry("se puede agregar una estrategia nueva", suite::allowsAddingNewShippingStrategyWithoutChangingOrder),
                Map.entry("se notifica cada transición", suite::notifiesEveryObserverForEachSuccessfulTransition));

        int passed = 0;
        for (Map.Entry<String, Check> check : checks) {
            try {
                check.getValue().run();
                passed++;
                System.out.println("[OK] " + check.getKey());
            } catch (Throwable failure) {
                System.out.println("[FALLÓ] " + check.getKey() + " - " + failure.getMessage());
            }
        }
        System.out.println("\nResultado: " + passed + "/" + checks.size() + " pruebas aprobadas.");
        if (passed != checks.size()) throw new AssertionError("Hay pruebas fallidas.");
    }

    private static void assertTrue(boolean value) {
        if (!value) throw new AssertionError("Se esperaba verdadero");
    }

    private static void assertFalse(boolean value) {
        if (value) throw new AssertionError("Se esperaba falso");
    }

    private static void assertEquals(Object expected, Object actual) {
        if (!Objects.equals(expected, actual))
            throw new AssertionError("Esperado: " + expected + "; obtenido: " + actual);
    }

    private static <T extends Throwable> void assertThrows(Class<T> expected, Runnable action) {
        try {
            action.run();
        } catch (Throwable actual) {
            if (expected.isInstance(actual)) return;
            throw new AssertionError("Se esperaba " + expected.getSimpleName() + " pero se obtuvo " + actual, actual);
        }
        throw new AssertionError("Se esperaba la excepción " + expected.getSimpleName());
    }

    private static BigDecimal money(String value) { return new BigDecimal(value); }
    private static ShippingStrategy standard() { return new StandardShipping(money("10"), money("2")); }
    private static Order order(boolean history, String destination) {
        return new Order("ORD-1", List.of(new OrderItem("SKU-1", 2, money("100"))), money("3"),
                destination, history, standard());
    }
    private static OrderService service(Map<String, Integer> stock, BigDecimal fraudLimit, Set<String> destinations) {
        OrderValidator chain = new StockValidator(stock);
        chain.then(new FraudValidator(fraudLimit)).then(new CoverageValidator(destinations));
        return new OrderService(chain);
    }

    private void acceptsOrderThroughConfiguredValidationChain() {
        Order order = order(true, "Bogota");
        assertTrue(service(Map.of("SKU-1", 5), money("500"), Set.of("Bogota")).accept(order).accepted());
        assertEquals(OrderStatus.PAGADO, order.status());
    }

    private void rejectsOrderWhenStockIsInsufficient() {
        var result = service(Map.of("SKU-1", 1), money("500"), Set.of("Bogota")).accept(order(true, "Bogota"));
        assertFalse(result.accepted());
        assertTrue(result.reason().contains("Inventario"));
    }

    private void rejectsSuspiciousAmountWithoutHistory() {
        var result = service(Map.of("SKU-1", 5), money("100"), Set.of("Bogota")).accept(order(false, "Bogota"));
        assertFalse(result.accepted());
        assertTrue(result.reason().contains("sospechoso"));
    }

    private void rejectsDestinationWithoutCoverage() {
        var result = service(Map.of("SKU-1", 5), money("500"), Set.of("Cali")).accept(order(true, "Bogota"));
        assertFalse(result.accepted());
        assertTrue(result.reason().contains("ruta logística"));
    }

    private void disallowsPreparationBeforePaymentAndTerminalChanges() {
        Order order = order(true, "Bogota");
        assertThrows(IllegalStateException.class, order::startPreparation);
        order.pay(); order.startPreparation(); order.ship(); order.deliver();
        assertEquals(OrderStatus.ENTREGADO, order.status());
        assertThrows(IllegalStateException.class, order::cancel);
    }

    private void cannotCancelAfterShipment() {
        Order order = order(true, "Bogota"); order.pay(); order.startPreparation(); order.ship();
        assertThrows(CancellationException.class, order::cancel);
    }

    private void recalculatesShippingWhenStrategyChangesBeforePayment() {
        Order order = order(true, "Bogota");
        BigDecimal standard = order.shippingCost();
        order.selectShipping(new ExpressShipping(money("10"), money("2")));
        assertTrue(order.shippingCost().compareTo(standard) > 0);
        order.pay();
        assertThrows(IllegalStateException.class, () -> order.selectShipping(new InternationalShipping(money("10"), money("2"), money("20"))));
    }

    private void publishesEventsToCustomerWarehouseAndAuditObservers() {
        Order order = order(true, "Bogota");
        CustomerNotifier customer = new CustomerNotifier(); WarehouseListener warehouse = new WarehouseListener(); AuditLogger audit = new AuditLogger();
        order.addObserver(customer); order.addObserver(warehouse); order.addObserver(audit);
        order.pay(); order.startPreparation();
        assertEquals(2, customer.messages().size());
        assertEquals(List.of("ORD-1"), warehouse.restockOrders());
        assertEquals(2, audit.entries().size());
        assertEquals(OrderStatus.PAGADO, audit.entries().get(0).newStatus());
    }

    private void supportsReversibleAdministrativeCommands() {
        Order order = order(true, "Bogota"); CommandInvoker invoker = new CommandInvoker();
        invoker.execute(new ChangeAddressCommand(order, "Cali"));
        assertEquals("Cali", order.destination()); invoker.undoLast(); assertEquals("Bogota", order.destination());
        invoker.execute(new ApplyDiscountCommand(order, money("25")));
        assertEquals(money("25"), order.discount()); invoker.undoLast(); assertEquals(BigDecimal.ZERO, order.discount());
    }

    private void blocksCommandsAfterOrderWasShipped() {
        Order order = order(true, "Bogota"); order.pay(); order.startPreparation(); order.ship();
        assertThrows(IllegalStateException.class, () -> new ChangeAddressCommand(order, "Cali").execute());
        assertThrows(IllegalStateException.class, () -> new ApplyDiscountCommand(order, money("5")).execute());
    }

    private void allowsAddingNewShippingStrategyWithoutChangingOrder() {
        ShippingStrategy newStrategy = new ShippingStrategy() {
            public BigDecimal calculate(List<OrderItem> items, BigDecimal weight, String destination) { return money("7"); }
            public String name() { return "Local"; }
        };
        Order order = order(true, "Bogota"); order.selectShipping(newStrategy);
        assertEquals(money("7"), order.shippingCost()); assertEquals("Local", order.shippingMethod());
    }

    private void notifiesEveryObserverForEachSuccessfulTransition() {
        Order order = order(true, "Bogota"); AtomicInteger count = new AtomicInteger();
        order.addObserver(event -> count.incrementAndGet()); order.pay(); order.startPreparation(); order.ship();
        assertEquals(3, count.get());
    }
}
