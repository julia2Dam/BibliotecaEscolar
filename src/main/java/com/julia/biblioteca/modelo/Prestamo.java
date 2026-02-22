package com.julia.biblioteca.modelo;

import java.time.LocalDate;

public class Prestamo {
    private int idPrestamo;
    private int idUsuario;
    private int idLibro;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private boolean prorrogado;

    public Prestamo() {}

    public Prestamo(int idPrestamo, int idUsuario, int idLibro, LocalDate fechaInicio, LocalDate fechaFin, boolean prorrogado) {
        this.idPrestamo = idPrestamo;
        this.idUsuario = idUsuario;
        this.idLibro = idLibro;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.prorrogado = prorrogado;
    }

    public int getIdPrestamo() { return idPrestamo; }
    public void setIdPrestamo(int idPrestamo) { this.idPrestamo = idPrestamo; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public int getIdLibro() { return idLibro; }
    public void setIdLibro(int idLibro) { this.idLibro = idLibro; }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }

    public boolean isProrrogado() { return prorrogado; }
    public void setProrrogado(boolean prorrogado) { this.prorrogado = prorrogado; }
}