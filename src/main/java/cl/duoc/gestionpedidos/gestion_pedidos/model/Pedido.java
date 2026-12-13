package cl.duoc.gestionpedidos.gestion_pedidos.model;

import cl.duoc.gestionpedidos.gestion_pedidos.exception.PedidoInvalidoException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public abstract class Pedido implements Calculable {
    private int idPedido;
    private String cliente;
    private LocalDateTime fecha;
    private List<DetallePedido> detalles;

    public Pedido(int idPedido, String cliente) {
        this.idPedido = idPedido;
        this.cliente = cliente;
        this.fecha = LocalDateTime.now();
        this.detalles = new ArrayList<>();
    }


    public void agregarItem(ItemMenu item) throws PedidoInvalidoException {
        agregarItem(item, 1);
    }


    public void agregarItem(ItemMenu item, int cantidad) throws PedidoInvalidoException {
        if (item == null) {
            throw new PedidoInvalidoException("Debe seleccionar un producto válido del menú.");
        }
        if (cantidad <= 0) {
            throw new PedidoInvalidoException("La cantidad debe ser mayor a cero.");
        }
        for (DetallePedido detalle : detalles) {
            if (detalle.getItem().getIdItem() == item.getIdItem()) {
                detalle.setCantidad(detalle.getCantidad() + cantidad);
                return;
            }
        }
        detalles.add(new DetallePedido(item, cantidad));
    }

    protected int calcularSubtotalItems() {
        int suma = 0;
        for (DetallePedido d : detalles) {
            suma += d.calcularSubtotal();
        }
        return suma;
    }

    public int getCantidadTotalItems() {
        int totalItems = 0;
        for (DetallePedido d : detalles) {
            totalItems += d.getCantidad();
        }
        return totalItems;
    }

    public abstract String getTipo();

    public int getIdPedido() { return idPedido; }
    public void setIdPedido(int idPedido) { this.idPedido = idPedido; }

    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    public List<DetallePedido> getDetalles() { return detalles; }
    public void setDetalles(List<DetallePedido> detalles) { this.detalles = detalles; }
}

