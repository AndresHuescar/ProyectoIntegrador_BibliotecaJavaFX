package org.example;

public class Prestamo {

    private int id;
    private String tituloLibro;
    private String nombreUsuario;
    private String fechaPrestamo;
    private String fechaDevolucion;
    private String estado;

    public Prestamo(int id, String tituloLibro, String nombreUsuario, String fechaPrestamo, String fechaDevolucion, String estado) {
        this.id = id;
        this.tituloLibro = tituloLibro;
        this.nombreUsuario = nombreUsuario;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaDevolucion = fechaDevolucion;
        this.estado = estado;
    }

    public int getId() {
        return id;
    }

    public String getTituloLibro() {
        return tituloLibro;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getFechaPrestamo() {
        return fechaPrestamo;
    }

    public String getFechaDevolucion() {
        return fechaDevolucion;
    }

    public String getEstado() {
        return estado;
    }
}