package com.julia.biblioteca.dao;

import com.julia.biblioteca.modelo.Usuario;
import com.julia.biblioteca.utils.ConexionBD;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    /**
     * Valida las credenciales (Login).
     * Devuelve el objeto Usuario si existe, o null si fallan las credenciales.
     */
    public Usuario login(String user, String pass) {
        // Ponemos las columnas directamente aquí
        String sql = "SELECT id_usuario, usuario, nombre, apellidos, email, fecha_alta, rol FROM usuarios WHERE usuario=? AND password=?";
        
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user);
            ps.setString(2, pass); 
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extraerUsuario(rs);
                }
            }
        } catch (SQLException e) {
            // En un examen, mejor imprimir el error para saber qué falla
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Recupera un usuario por su ID.
     */
    public Usuario buscarPorId(int id) {
        String sql = "SELECT id_usuario, usuario, nombre, apellidos, email, fecha_alta, rol FROM usuarios WHERE id_usuario=?";
        
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extraerUsuario(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Registra un nuevo usuario.
     * CUIDADO: La password se suele pasar aparte por seguridad.
     */
    public void insertar(Usuario u, String password) throws SQLException {
        String sql = "INSERT INTO usuarios (usuario, nombre, apellidos, email, password, fecha_alta, rol) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, u.getUsuario());
            ps.setString(2, u.getNombre());
            ps.setString(3, u.getApellidos());
            ps.setString(4, u.getEmail());
            ps.setString(5, password);
            
            // TRUCO EXAMEN: LocalDate.now() para la fecha de registro automática
            ps.setDate(6, Date.valueOf(java.time.LocalDate.now())); 
            ps.setString(7, u.getRol()); 
            
            ps.executeUpdate();
        }
    }

    /**
     * Lista solo a los estudiantes (Vista de Admin).
     */
    public List<Usuario> listarEstudiantes() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT id_usuario, usuario, nombre, apellidos, email, fecha_alta, rol FROM usuarios WHERE rol='estudiante'";
        
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(extraerUsuario(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    /**
     * Método auxiliar de mapeo.
     * CUIDADO: El orden de los parámetros en el constructor de Usuario debe ser igual al del ResultSet.
     */
    private Usuario extraerUsuario(ResultSet rs) throws SQLException {
        return new Usuario(
            rs.getInt("id_usuario"),
            rs.getString("usuario"), 
            rs.getString("nombre"),
            rs.getString("apellidos"),
            rs.getString("email"),
            // Conversión java.sql.Date -> LocalDate
            rs.getDate("fecha_alta") != null ? rs.getDate("fecha_alta").toLocalDate() : null,
            rs.getString("rol")
        );
    }
}