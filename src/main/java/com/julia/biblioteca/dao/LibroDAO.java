package com.julia.biblioteca.dao;

import com.julia.biblioteca.modelo.Libro;
import com.julia.biblioteca.utils.ConexionBD;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LibroDAO {

    /**
     * INSERTAR: Fíjate que el orden de los '?' en el String SQL 
     * debe ser IDÉNTICO al orden de los ps.set...
     */
    public void insertar(Libro libro) throws SQLException {
        String sql = "INSERT INTO libros (isbn, titulo, autor, genero, fecha_public, resumen_pdf, portada_img, disponible) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, libro.getIsbn());
            ps.setString(2, libro.getTitulo());
            ps.setString(3, libro.getAutor());
            ps.setString(4, libro.getGenero());
            
            // CUIDADO: java.time.LocalDate (Java) -> java.sql.Date (Base de Datos)
            if (libro.getFechaPublicacion() != null) {
                ps.setDate(5, java.sql.Date.valueOf(libro.getFechaPublicacion()));
            } else {
                ps.setNull(5, Types.DATE); // Evita el NullPointerException si no hay fecha
            }
            
            ps.setString(6, libro.getResumenPdf());
            ps.setString(7, libro.getPortadaImg());
            ps.setBoolean(8, libro.isDisponible());

            ps.executeUpdate(); // Para cambios en la BD (Insert, Update, Delete)
        }
    }

    /**
     * EDITAR: El parámetro ID es el último en el WHERE, 
     * por tanto es el último ps.setInt.
     */
    public void editar(Libro libro) throws SQLException {
        String sql = "UPDATE libros SET isbn=?, titulo=?, autor=?, genero=?, fecha_public=?, resumen_pdf=?, portada_img=?, disponible=? WHERE id_libro=?";
        
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, libro.getIsbn());
            ps.setString(2, libro.getTitulo());
            ps.setString(3, libro.getAutor());
            ps.setString(4, libro.getGenero());
            
            if (libro.getFechaPublicacion() != null) {
                ps.setDate(5, java.sql.Date.valueOf(libro.getFechaPublicacion()));
            } else {
                ps.setNull(5, Types.DATE);
            }
            
            ps.setString(6, libro.getResumenPdf());
            ps.setString(7, libro.getPortadaImg());
            ps.setBoolean(8, libro.isDisponible());
            ps.setInt(9, libro.getId()); // ¡IMPORTANTE! Es el parámetro nº 9

            ps.executeUpdate();
        }
    }

    /**
     * ELIMINAR: Operación por ID (Clave Primaria).
     */
    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM libros WHERE id_libro = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /**
     * ACTUALIZAR DISPONIBILIDAD: Solo cambia un campo. 
     * Se usa mucho en procesos de préstamo/devolución.
     */
    public void actualizarDisponibilidad(int idLibro, boolean estado) throws SQLException {
        String sql = "UPDATE libros SET disponible=? WHERE id_libro=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, estado);
            ps.setInt(2, idLibro);
            ps.executeUpdate();
        }
    }

    /**
     * LISTAR TODOS: Usamos executeQuery() porque devuelve datos (ResultSet).
     */
    public List<Libro> listarTodos() throws SQLException {
        List<Libro> lista = new ArrayList<>();
        String sql = "SELECT id_libro, isbn, titulo, autor, genero, fecha_public, resumen_pdf, portada_img, disponible FROM libros";
        
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while(rs.next()) {
                lista.add(mapearLibro(rs)); // Delegamos el mapeo al método auxiliar
            }
        }
        return lista;
    }

    /**
     * FILTRAR: El uso de 'LIKE' y '%' permite búsquedas parciales.
     */
    public List<Libro> listarDisponibles(boolean soloDisponibles, String genero) throws SQLException {
        List<Libro> lista = new ArrayList<>();
        String sql = "SELECT id_libro, isbn, titulo, autor, genero, fecha_public, resumen_pdf, portada_img, disponible FROM libros WHERE 1=1";
        
        if (soloDisponibles) sql += " AND disponible = 1";
        if (genero != null && !genero.isEmpty()) sql += " AND genero LIKE ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (genero != null && !genero.isEmpty()) {
                ps.setString(1, "%" + genero + "%"); // El '%' es necesario para el LIKE
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearLibro(rs));
                }
            }
        }
        return lista;
    }

    /**
     * MÉTODO AUXILIAR: Transforma una fila de la BD en un Objeto Java.
     * Si en el examen añades/quitas columnas, se modifica AQUÍ.
     */
    private Libro mapearLibro(ResultSet rs) throws SQLException {
        Libro l = new Libro();
        l.setId(rs.getInt("id_libro")); // El nombre debe coincidir con la columna en la BD
        l.setIsbn(rs.getString("isbn"));
        l.setTitulo(rs.getString("titulo"));
        l.setAutor(rs.getString("autor"));
        l.setGenero(rs.getString("genero"));
        
        // Conversión inversa: java.sql.Date -> java.time.LocalDate
        Date fechaBD = rs.getDate("fecha_public");
        if(fechaBD != null) {
            l.setFechaPublicacion(fechaBD.toLocalDate());
        }
        
        l.setResumenPdf(rs.getString("resumen_pdf"));
        l.setPortadaImg(rs.getString("portada_img"));
        l.setDisponible(rs.getBoolean("disponible"));
        return l;
    }
    
    public List<Libro> listarPorGenero(String genero) {
        List<Libro> lista = new ArrayList<>();
        String sql = "SELECT * FROM libros WHERE genero LIKE ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + genero + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearLibro(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
}