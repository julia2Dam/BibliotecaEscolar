/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.julia.biblioteca.dao;

import com.julia.biblioteca.modelo.Reserva;
import com.julia.biblioteca.utils.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservaDAO {

    public void insertarReserva(Reserva r) throws SQLException {
        String sql = "INSERT INTO reservas (id_usuario, id_libro, fecha_reserva) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, r.getIdUsuario());
            ps.setInt(2, r.getIdLibro());
            ps.setDate(3, java.sql.Date.valueOf(r.getFechaReserva())); // LocalDate -> sql.Date
            ps.executeUpdate();
        }
    }

    public List<Reserva> listarReservas() throws SQLException {
        List<Reserva> lista = new ArrayList<>();
        String sql = "SELECT * FROM reservas";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while(rs.next()) {
                lista.add(mapearReserva(rs));
            }
        }
        return lista;
    }

    public List<Reserva> listarPorUsuario(int idUsuario) throws SQLException {
        List<Reserva> lista = new ArrayList<>();
        String sql = "SELECT * FROM reservas WHERE id_usuario=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();
            while(rs.next()) {
                lista.add(mapearReserva(rs));
            }
        }
        return lista;
    }

    private Reserva mapearReserva(ResultSet rs) throws SQLException {
        Reserva r = new Reserva();
        r.setId(rs.getInt("id_reserva"));
        r.setIdUsuario(rs.getInt("id_usuario"));
        r.setIdLibro(rs.getInt("id_libro"));
        Date fecha = rs.getDate("fecha_reserva");
        if(fecha != null) r.setFechaReserva(fecha.toLocalDate());
        return r;
    }
}
