/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.julia.biblioteca.dao;

import com.julia.biblioteca.modelo.Libro;
import com.julia.biblioteca.utils.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LibroDAO {

    public void insertar(Libro libro) throws SQLException {
        String sql = "INSERT INTO libros (isbn, titulo, autor, genero, fecha_public, resumen_pdf, portada_img, disponible) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, libro.getIsbn());
            ps.setString(2, libro.getTitulo());
            ps.setString(3, libro.getAutor());
            ps.setString(4, libro.getGenero());
            ps.setDate(5, java.sql.Date.valueOf(libro.getFechaPublicacion())); // LocalDate -> sql.Date
            ps.setString(6, libro.getResumenPdf());
            ps.setString(7, libro.getPortadaImg());
            ps.setBoolean(8, libro.isDisponible());

            ps.executeUpdate();
        }
    }

    public void editar(Libro libro) throws SQLException {
        String sql = "UPDATE libros SET isbn=?, titulo=?, autor=?, genero=?, fecha_public=?, resumen_pdf=?, portada_img=?, disponible=? WHERE id_libro=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, libro.getIsbn());
            ps.setString(2, libro.getTitulo());
            ps.setString(3, libro.getAutor());
            ps.setString(4, libro.getGenero());
            ps.setDate(5, java.sql.Date.valueOf(libro.getFechaPublicacion()));
            ps.setString(6, libro.getResumenPdf());
            ps.setString(7, libro.getPortadaImg());
            ps.setBoolean(8, libro.isDisponible());
            ps.setInt(9, libro.getId());

            ps.executeUpdate();
        }
    }

    public Libro buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM libros WHERE id_libro=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if(rs.next()) {
                return mapearLibro(rs);
            }
        }
        return null;
    }

    public List<Libro> listarTodos() throws SQLException {
        List<Libro> lista = new ArrayList<>();
        String sql = "SELECT * FROM libros";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while(rs.next()) {
                lista.add(mapearLibro(rs));
            }
        }
        return lista;
    }

    public List<Libro> listarPorGenero(String genero) throws SQLException {
        List<Libro> lista = new ArrayList<>();
        String sql = "SELECT * FROM libros WHERE genero=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, genero);
            ResultSet rs = ps.executeQuery();
            while(rs.next()) {
                lista.add(mapearLibro(rs));
            }
        }
        return lista;
    }

    public List<Libro> listarDisponibles() throws SQLException {
        List<Libro> lista = new ArrayList<>();
        String sql = "SELECT * FROM libros WHERE disponible=TRUE";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while(rs.next()) {
                lista.add(mapearLibro(rs));
            }
        }
        return lista;
    }

    public void actualizarDisponibilidad(int idLibro, boolean estado) throws SQLException {
        String sql = "UPDATE libros SET disponible=? WHERE id_libro=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBoolean(1, estado);
            ps.setInt(2, idLibro);
            ps.executeUpdate();
        }
    }

    private Libro mapearLibro(ResultSet rs) throws SQLException {
        Libro l = new Libro();
        l.setId(rs.getInt("id_libro"));
        l.setIsbn(rs.getString("isbn"));
        l.setTitulo(rs.getString("titulo"));
        l.setAutor(rs.getString("autor"));
        l.setGenero(rs.getString("genero"));
        Date fecha = rs.getDate("fecha_public");
        if(fecha != null) l.setFechaPublicacion(fecha.toLocalDate()); // sql.Date -> LocalDate
        l.setResumenPdf(rs.getString("resumen_pdf"));
        l.setPortadaImg(rs.getString("portada_img"));
        l.setDisponible(rs.getBoolean("disponible"));
        return l;
    }
}
