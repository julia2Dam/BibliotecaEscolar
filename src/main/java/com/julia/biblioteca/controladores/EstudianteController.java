package com.julia.biblioteca.controladores;

import com.julia.biblioteca.dao.PrestamoDAO;
import com.julia.biblioteca.dao.LibroDAO;
import com.julia.biblioteca.modelo.Prestamo;
import com.julia.biblioteca.modelo.Usuario;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.List;

public class EstudianteController {

    private Usuario usuarioActual; // setear al abrir la ventana

    @FXML private TableView<Prestamo> tablaPrestamos;
    @FXML private TableColumn<Prestamo, String> colLibro;
    @FXML private TableColumn<Prestamo, String> colFechaInicio;
    @FXML private TableColumn<Prestamo, String> colFechaFin;

    public void setUsuario(Usuario u) {
        this.usuarioActual = u;
        listarMisPrestamos();
    }

    @FXML
    private void listarMisPrestamos() {
        try {
            PrestamoDAO prestamoDAO = new PrestamoDAO();
            List<Prestamo> prestamos = prestamoDAO.listarPorUsuario(usuarioActual.getId());

            tablaPrestamos.getItems().clear();
            for(Prestamo p : prestamos) {
                tablaPrestamos.getItems().add(p);
            }
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void devolverPrestamo(ActionEvent event) {
        try {
            Prestamo p = tablaPrestamos.getSelectionModel().getSelectedItem();
            if(p == null) return;

            PrestamoDAO prestamoDAO = new PrestamoDAO();
            prestamoDAO.devolverLibro(p.getId());

            LibroDAO libroDAO = new LibroDAO();
            libroDAO.actualizarDisponibilidad(p.getIdLibro(), true);

            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Libro devuelto correctamente.");
            alert.show();
            listarMisPrestamos();
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void prorrogarPrestamo(ActionEvent event) {
        try {
            Prestamo p = tablaPrestamos.getSelectionModel().getSelectedItem();
            if(p == null) return;

            PrestamoDAO prestamoDAO = new PrestamoDAO();
            prestamoDAO.prorrogarPrestamo(p.getId());

            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Préstamo prorrogado.");
            alert.show();
            listarMisPrestamos();
        } catch(Exception e) {
            e.printStackTrace();
        }
    }
}
