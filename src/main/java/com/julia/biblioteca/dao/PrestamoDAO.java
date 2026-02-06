/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.julia.biblioteca.dao;

import com.julia.biblioteca.modelo.Prestamo;
import com.julia.biblioteca.utils.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PrestamoDAO {

    public void insertarPrestamo(Prestamo p) throws SQLException {
        String sql = "INSERT INTO prestamos (id_usuario, id_libro, fecha_inicio, fecha_fin, prorrogado) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, p.getIdUsuario());
            ps.setInt(2, p.getIdLibro());
            ps.setDate(3, java.sql.Date.valueOf(p.getFechaInicio())); // LocalDate -> sql.Date
            ps.setDate(4, java.sql.Date.valueOf(p.getFechaFin()));
            ps.setBoolean(5, p.isProrrogado());
            ps.executeUpdate();
        }
    }

    public void devolverLibro(int idPrestamo) throws SQLException {
        String sql = "DELETE FROM prestamos WHERE id_prestamo=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idPrestamo);
            ps.executeUpdate();
        }
    }

    public void prorrogarPrestamo(int idPrestamo) throws SQLException {
        String sql = "UPDATE prestamos SET prorrogado=TRUE WHERE id_prestamo=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idPrestamo);
            ps.executeUpdate();
        }
    }

    public List<Prestamo> listarPorUsuario(int idUsuario) throws SQLException {
        List<Prestamo> lista = new ArrayList<>();
        String sql = "SELECT * FROM prestamos WHERE id_usuario=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();
            while(rs.next()) {
                lista.add(mapearPrestamo(rs));
            }
        }
        return lista;
    }

    public List<Prestamo> listarTodos() throws SQLException {
        List<Prestamo> lista = new ArrayList<>();
        String sql = "SELECT * FROM prestamos";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while(rs.next()) {
                lista.add(mapearPrestamo(rs));
            }
        }
        return lista;
    }

    private Prestamo mapearPrestamo(ResultSet rs) throws SQLException {
        Prestamo p = new Prestamo();
        p.setId(rs.getInt("id_prestamo"));
        p.setIdUsuario(rs.getInt("id_usuario"));
        p.setIdLibro(rs.getInt("id_libro"));
        Date fechaInicio = rs.getDate("fecha_inicio");
        Date fechaFin = rs.getDate("fecha_fin");
        if(fechaInicio != null) p.setFechaInicio(fechaInicio.toLocalDate());
        if(fechaFin != null) p.setFechaFin(fechaFin.toLocalDate());
        p.setProrrogado(rs.getBoolean("prorrogado"));
        return p;
    }
}