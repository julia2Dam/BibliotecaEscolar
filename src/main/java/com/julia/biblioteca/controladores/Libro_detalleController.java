package com.julia.biblioteca.controladores;

import com.julia.biblioteca.dao.LibroDAO;
import com.julia.biblioteca.dao.PrestamoDAO;
import com.julia.biblioteca.dao.ReservaDAO;
import com.julia.biblioteca.modelo.Libro;
import com.julia.biblioteca.modelo.Prestamo;
import com.julia.biblioteca.modelo.Reserva;
import com.julia.biblioteca.modelo.Usuario;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;

import java.time.LocalDate;

public class Libro_detalleController {

    private Usuario usuarioActual; // setear al abrir la ventana
    private Libro libro;           // libro seleccionado

    public void setUsuario(Usuario u) {
        this.usuarioActual = u;
    }

    public void setLibro(Libro l) {
        this.libro = l;
    }

    @FXML
    private void pedirPrestamo(ActionEvent event) {
        try {
            Prestamo p = new Prestamo();
            p.setIdUsuario(usuarioActual.getId());
            p.setIdLibro(libro.getId());
            p.setFechaInicio(LocalDate.now());            // LocalDate en modelo
            p.setFechaFin(LocalDate.now().plusDays(14));  // LocalDate en modelo
            p.setProrrogado(false);

            PrestamoDAO prestamoDAO = new PrestamoDAO();
            prestamoDAO.insertarPrestamo(p);

            LibroDAO libroDAO = new LibroDAO();
            libroDAO.actualizarDisponibilidad(libro.getId(), false);

            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Préstamo realizado correctamente.");
            alert.show();
        } catch(Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR, "Error al realizar el préstamo.");
            alert.show();
        }
    }

    @FXML
    private void reservarLibro(ActionEvent event) {
        try {
            Reserva r = new Reserva();
            r.setIdUsuario(usuarioActual.getId());
            r.setIdLibro(libro.getId());
            r.setFechaReserva(LocalDate.now());  // LocalDate en modelo

            ReservaDAO reservaDAO = new ReservaDAO();
            reservaDAO.insertarReserva(r);

            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Reserva realizada correctamente.");
            alert.show();
        } catch(Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR, "Error al reservar el libro.");
            alert.show();
        }
    }
}