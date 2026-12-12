package cl.duoc.gestionpedidos.gestion_pedidos.model;

public class ItemMenu {
    private int idItem;
    private String nombre;
    private int precio;
    private boolean disponible;

    public ItemMenu(int idItem, String nombre, int precio, boolean disponible) {
        this.idItem = idItem;
        this.nombre = nombre;
        this.precio = precio;
        this.disponible = disponible;
    }

    public int getIdItem() { return idItem; }
    public void setIdItem(int idItem) { this.idItem = idItem; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getPrecio() { return precio; }
    public void setPrecio(int precio) { this.precio = precio; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    @Override
    public String toString() {
        return nombre + " ($" + precio + ")";
    }
}

