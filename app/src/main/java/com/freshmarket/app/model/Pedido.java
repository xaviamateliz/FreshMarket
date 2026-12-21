package com.freshmarket.app.model;

public class Pedido {
    private int id;
    private String fecha;
    private String nombreCliente;
    private int numArticulos;
    private double total;

    public Pedido() {
    }

    public Pedido(int id, String fecha, String nombreCliente, int numArticulos, double total) {
        this.id = id;
        this.fecha = fecha;
        this.nombreCliente = nombreCliente;
        this.numArticulos = numArticulos;
        this.total = total;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public int getNumArticulos() {
        return numArticulos;
    }

    public void setNumArticulos(int numArticulos) {
        this.numArticulos = numArticulos;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }
}
