package com.julia.biblioteca.modelo;

import java.time.LocalDate;

public class Libro {
    private int id;
    private String isbn;
    private String titulo;
    private String autor;
    private String genero;
    private LocalDate fechaPublicacion;
    private String resumenPdf;
    private String portadaImg;
    private boolean disponible;

    public Libro() {}

    public Libro(int id, String isbn, String titulo, String autor, String genero, 
                 LocalDate fechaPublicacion, String resumenPdf, String portadaImg, boolean disponible) {
        this.id = id;
        this.isbn = isbn;
        this.titulo = titulo;
        this.autor = autor;
        this.genero = genero;
        this.fechaPublicacion = fechaPublicacion;
        this.resumenPdf = resumenPdf;
        this.portadaImg = portadaImg;
        this.disponible = disponible;
    }


    public String getEstadoTexto() {
        if (this.disponible) {
            return "Disponible";
        } else {
            return "Prestado";
        }
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }
    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }
    public LocalDate getFechaPublicacion() { return fechaPublicacion; }
    public void setFechaPublicacion(LocalDate fechaPublicacion) { this.fechaPublicacion = fechaPublicacion; }
    public String getResumenPdf() { return resumenPdf; }
    public void setResumenPdf(String resumenPdf) { this.resumenPdf = resumenPdf; }
    public String getPortadaImg() { return portadaImg; }
    public void setPortadaImg(String portadaImg) { this.portadaImg = portadaImg; }
    public boolean isDisponible() { return disponible; }
    public boolean getDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    @Override
    public String toString() {
        return titulo + " - " + autor;
    }
}