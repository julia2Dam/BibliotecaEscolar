/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.julia.biblioteca.controladores;

import com.julia.biblioteca.dao.LibroDAO;
import com.julia.biblioteca.modelo.Libro;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.List;

public class AdminController {

    @FXML private TableView<Libro> tablaLibros;
    @FXML private TableColumn<Libro, String> colTitulo;
    @FXML private TableColumn<Libro, String> colAutor;
    @FXML private TableColumn<Libro, String> colGenero;
    @FXML private TableColumn<Libro, String> colFecha;

    @FXML private TextField txtFiltroGenero;

    @FXML
    private void listarLibros(ActionEvent event) {
        try {
            LibroDAO libroDAO = new LibroDAO();
            List<Libro> libros;
            String filtro = txtFiltroGenero.getText();
            if(filtro == null || filtro.isEmpty()) {
                libros = libroDAO.listarTodos();
            } else {
                libros = libroDAO.listarPorGenero(filtro);
            }

            tablaLibros.getItems().clear();
            for(Libro l : libros) {
                tablaLibros.getItems().add(l);
            }
        } catch(Exception e) {
            e.printStackTrace();
        }
    }
}