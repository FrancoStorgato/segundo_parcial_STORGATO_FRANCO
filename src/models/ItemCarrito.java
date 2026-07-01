package models;

import modelo.Producto;

public class ItemCarrito {

    private final Producto producto;
    private int cantidad;

    public ItemCarrito(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void sumarCantidad(int cantidad) {
        this.cantidad += cantidad;
    }

    public double getSubtotal() {
        return producto.getPrecio() * cantidad;
    }

    
    public String toDisplayString() {
        String nombre = producto.getNombre();
        String cantStr = String.valueOf(cantidad);
        int anchoTotal = 32;
        int cantidadGuiones = anchoTotal - nombre.length() - cantStr.length();
        if (cantidadGuiones < 3) {
            cantidadGuiones = 3;
        }
        StringBuilder sb = new StringBuilder(nombre);
        for (int i = 0; i < cantidadGuiones; i++) {
            sb.append('-');
        }
        sb.append(cantStr);
        return sb.toString();
    }
}
