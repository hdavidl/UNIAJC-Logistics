package co.edu.uniajc.logistics.domain;

public enum OrderStatus {
    PENDIENTE("Pendiente"), PAGADO("Pagado"), EN_PREPARACION("En preparación"),
    ENVIADO("Enviado"), ENTREGADO("Entregado"), CANCELADO("Cancelado");

    private final String label;

    OrderStatus(String label) { this.label = label; }

    public String label() { return label; }
}
