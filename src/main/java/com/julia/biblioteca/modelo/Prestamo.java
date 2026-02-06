/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.julia.biblioteca.modelo;

import java.time.LocalDate;

public class Prestamo {

    private int id;
    private int idUsuario;
    private int idLibro;
    private LocalDate fechaInicio;  // LocalDate
    private LocalDate fechaFin;     // LocalDate
    private boolean prorrogado;

    public Prestamo() { }

    public Prestamo(int id, int idUsuario, int idLibro, LocalDate fechaInicio, LocalDate fechaFin, boolean prorrogado) {
        this.id = id;
        this.idUsuario = idUsuario;
        this.idLibro = idLibro;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.prorrogado = prorrogado;
    }

    // Getters y setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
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