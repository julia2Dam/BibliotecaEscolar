package com.julia.biblioteca.modelo;

import java.time.LocalDate;

public class Reserva {
    private int idReserva;
    private int idUsuario;
    private int idLibro;
    private LocalDate fechaReserva;

    public Reserva() {}

    public Reserva(int idReserva, int idUsuario, int idLibro, LocalDate fechaReserva) {
        this.idReserva = idReserva;
        this.idUsuario = idUsuario;
        this.idLibro = idLibro;
        this.fechaReserva = fechaReserva;
    }

    public int getIdReserva() { return idReserva; }
    public void setIdReserva(int idReserva) { this.idReserva = idReserva; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public int getIdLibro() { return idLibro; }
    public void setIdLibro(int idLibro) { this.idLibro = idLibro; }

    public LocalDate getFechaReserva() { return fechaReserva; }
    public void setFechaReserva(LocalDate fechaReserva) { this.fechaReserva = fechaReserva; }
}