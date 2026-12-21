package com.freshmarket.app.model;

/**
 * Representa un producto dentro del carrito de la compra.
 * Se guarda en SQLite (tabla carrito) y se envía a la API al confirmar el pedido.
 */
public class ItemCarrito {
    private int productoId;
    private String nombre;
    private double precio;
    private int cantidad;
    private String imagenUrl;
    private int stock;

    /** Constructor vacío. */
    public ItemCarrito() {
    }

    /**
     * Constructor completo (con stock).
     * Entradas: id del producto, nombre, precio unitario, cantidad, url de la imagen y stock.
     */
    public ItemCarrito(int productoId, String nombre, double precio, int cantidad, String imagenUrl, int stock) {
        this.productoId = productoId;
        this.nombre = nombre;
        this.precio = precio;
        this.cantidad = cantidad;
        this.imagenUrl = imagenUrl;
        this.stock = stock;
    }

    /**
     * NUEVO: constructor sin stock, usado por CarritoDao al leer de SQLite.
     * Entradas: id del producto, nombre, precio unitario, cantidad y url de la imagen.
     */
    public ItemCarrito(int productoId, String nombre, double precio, int cantidad, String imagenUrl) {
        this(productoId, nombre, precio, cantidad, imagenUrl, 0);
    }

    /**
     * NUEVO: calcula el subtotal de la línea (precio x cantidad).
     * Salida: subtotal (double).
     */
    public double getSubtotal() {
        return precio * cantidad;
    }

    public int getProductoId() {
        return productoId;
    }

    public void setProductoId(int productoId) {
        this.productoId = productoId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }
}