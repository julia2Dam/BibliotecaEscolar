package com.julia.biblioteca.dao;

import com.julia.biblioteca.modelo.Prestamo;
import com.julia.biblioteca.utils.ConexionBD;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

public class PrestamoDAO {

    public void insertarPrestamo(Prestamo p) throws SQLException {
        String sql = "INSERT INTO prestamos (id_usuario, id_libro, fecha_inicio, fecha_fin, prorrogado) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            // CUIDADO: Asegúrate de que el objeto Prestamo no tenga los IDs en null
            ps.setInt(1, p.getIdUsuario());
            ps.setInt(2, p.getIdLibro());
            ps.setDate(3, java.sql.Date.valueOf(p.getFechaInicio())); 
            ps.setDate(4, java.sql.Date.valueOf(p.getFechaFin()));
            ps.setBoolean(5, p.isProrrogado());
            ps.executeUpdate();
        }
    }

    public void insertarReserva(int idUsuario, int idLibro) throws SQLException {
        String sql = "INSERT INTO reservas (id_usuario, id_libro, fecha_reserva) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idLibro);
            // TRUCO EXAMEN: LocalDate.now() para grabar la fecha de hoy directamente
            ps.setDate(3, java.sql.Date.valueOf(LocalDate.now()));
            ps.executeUpdate();
        }
    }

    public void devolverLibro(int idPrestamo) throws SQLException {
        // En un examen, "devolver" suele ser borrar de la tabla prestamos
        String sql = "DELETE FROM prestamos WHERE id_prestamo=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPrestamo);
            ps.executeUpdate();
        }
    }

    public void prorrogarPrestamo(int idPrestamo) throws SQLException {
        // SQL directo: DATE_ADD le suma 7 días a la fecha de la base de datos
        String sql = "UPDATE prestamos SET prorrogado=TRUE, fecha_fin = DATE_ADD(fecha_fin, INTERVAL 7 DAY) WHERE id_prestamo=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPrestamo);
            ps.executeUpdate();
        }
    }

    public List<Prestamo> listarPorUsuario(int idUsuario) throws SQLException {
        List<Prestamo> lista = new ArrayList<>();
        // Hemos puesto las columnas directamente aquí
        String sql = "SELECT id_prestamo, id_usuario, id_libro, fecha_inicio, fecha_fin, prorrogado FROM prestamos WHERE id_usuario=?";
        
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while(rs.next()) {
                    lista.add(mapearPrestamo(rs));
                }
            }
        }
        return lista; 
    }

    public List<Prestamo> listarTodosGeneral() throws SQLException {
        List<Prestamo> lista = new ArrayList<>();
        String sql = "SELECT id_prestamo, id_usuario, id_libro, fecha_inicio, fecha_fin, prorrogado FROM prestamos";
        
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearPrestamo(rs));
            }
        }
        return lista;
    }

    public List<Prestamo> listarReservas() {
        List<Prestamo> lista = new ArrayList<>();
        String sql = "SELECT id_reserva, id_usuario, id_libro, fecha_reserva FROM reservas";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                // Como no hay una clase "Reserva", usamos Prestamo para ahorrar tiempo
                Prestamo r = new Prestamo();
                r.setIdPrestamo(rs.getInt("id_reserva"));
                r.setIdUsuario(rs.getInt("id_usuario"));
                r.setIdLibro(rs.getInt("id_libro"));
                Date f = rs.getDate("fecha_reserva");
                r.setFechaInicio(f != null ? f.toLocalDate() : LocalDate.now());
                r.setFechaFin(r.getFechaInicio()); 
                r.setProrrogado(false);
                lista.add(r);
            }
        } catch (Exception e) {
            e.printStackTrace(); 
        }
        return lista;
    }

    /**
     * ¡MUCHO CUIDADO! El orden del constructor de Prestamo debe coincidir 
     * con los datos que sacas del ResultSet.
     */
    private Prestamo mapearPrestamo(ResultSet rs) throws SQLException {
        Date fInicio = rs.getDate("fecha_inicio");
        Date fFin = rs.getDate("fecha_fin");
        
        return new Prestamo(
            rs.getInt("id_prestamo"),
            rs.getInt("id_usuario"),
            rs.getInt("id_libro"),
            fInicio != null ? fInicio.toLocalDate() : null,
            fFin != null ? fFin.toLocalDate() : null,
            rs.getBoolean("prorrogado")
        );
    }
}