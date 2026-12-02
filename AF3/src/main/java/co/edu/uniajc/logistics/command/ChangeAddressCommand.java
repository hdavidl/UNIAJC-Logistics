package co.edu.uniajc.logistics.command;

import co.edu.uniajc.logistics.domain.Order;

public final class ChangeAddressCommand implements OrderCommand {
    private final Order order;
    private final String newAddress;
    private String previousAddress;
    private boolean executed;
    public ChangeAddressCommand(Order order, String newAddress) { this.order = order; this.newAddress = newAddress; }
    public void execute() {
        if (executed) throw new IllegalStateException("El comando ya se ejecutó");
        previousAddress = order.destination(); order.changeDestination(newAddress); executed = true;
    }
    public void undo() {
        if (!executed) throw new IllegalStateException("El comando no se ha ejecutado");
        order.changeDestination(previousAddress); executed = false;
    }
}
