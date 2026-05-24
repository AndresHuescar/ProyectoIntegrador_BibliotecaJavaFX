package org.example;

public class Libro {

    private int id;
    private String titulo;
    private String autor;
    private String genero;
    private int anio;
    private boolean disponible;

    public Libro(int id, String titulo, String autor, String genero, int anio, boolean disponible) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.genero = genero;
        this.anio = anio;
        this.disponible = disponible;
    }

    public int getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public String getGenero() {
        return genero;
    }

    public int getAnio() {
        return anio;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public String getEstado() {
        return disponible ? "Disponible" : "Prestado";
    }
}