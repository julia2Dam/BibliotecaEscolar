package com.julia.biblioteca.dao;

import com.julia.biblioteca.modelo.Reserva;
import com.julia.biblioteca.utils.ConexionBD;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservaDAO {

    /**
     * Inserta una nueva reserva.
     * CUIDADO: El id_reserva no se pone porque es AUTO_INCREMENT.
     */
    public void insertarReserva(Reserva r) throws SQLException {
        String sql = "INSERT INTO reservas (id_usuario, id_libro, fecha_reserva) VALUES (?, ?, ?)";
        
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, r.getIdUsuario());
            ps.setInt(2, r.getIdLibro());
            
            // CONVERSIÓN OBLIGATORIA: De LocalDate a java.sql.Date
            if (r.getFechaReserva() != null) {
                ps.setDate(3, java.sql.Date.valueOf(r.getFechaReserva()));
            } else {
                ps.setNull(3, Types.DATE);
            }
            
            ps.executeUpdate();
        }
    }

    /**
     * Lista todas las reservas (Vista de Administrador).
     */
    public List<Reserva> listarReservas() throws SQLException {
        List<Reserva> lista = new ArrayList<>();
        // Nombres de columnas integrados directamente para evitar errores de variables globales
        String sql = "SELECT id_reserva, id_usuario, id_libro, fecha_reserva FROM reservas";
        
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearReserva(rs));
            }
        }
        return lista;
    }

    /**
     * Lista reservas de un usuario específico (Vista de Estudiante).
     */
    public List<Reserva> listarPorUsuario(int idUsuario) throws SQLException {
        List<Reserva> lista = new ArrayList<>();
        String sql = "SELECT id_reserva, id_usuario, id_libro, fecha_reserva FROM reservas WHERE id_usuario=?";
        
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearReserva(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Método auxiliar de mapeo.
     * TRUCO: Si en el examen cambian un nombre de columna en la BD, solo lo tocas aquí.
     */
    private Reserva mapearReserva(ResultSet rs) throws SQLException {
        Reserva res = new Reserva();
        
        res.setIdReserva(rs.getInt("id_reserva"));
        res.setIdUsuario(rs.getInt("id_usuario"));
        res.setIdLibro(rs.getInt("id_libro"));
        
        // Manejo de fechas para evitar NullPointerException
        Date sqlDate = rs.getDate("fecha_reserva");
        if (sqlDate != null) {
            res.setFechaReserva(sqlDate.toLocalDate());
        }
        
        return res;
    }
}