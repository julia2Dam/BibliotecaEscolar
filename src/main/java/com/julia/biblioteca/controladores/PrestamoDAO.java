import com.julia.biblioteca.modelo.Prestamo;
import com.julia.biblioteca.utils.ConexionBD;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

/**
 * DAO para la gestión de Préstamos y Reservas.
 * Nota para examen: Fíjate cómo se manejan las fechas con java.sql.Date.
 */
public class PrestamoDAO {

    public void insertarPrestamo(Prestamo p) throws SQLException {
        String sql = "INSERT INTO prestamos (id_usuario, id_libro, fecha_inicio, fecha_fin, prorrogado) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, p.getIdUsuario());
            ps.setInt(2, p.getIdLibro());
            // Conversión LocalDate -> java.sql.Date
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
            ps.setDate(3, java.sql.Date.valueOf(LocalDate.now())); // Fecha actual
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
        // TRUCO: DATE_ADD es una función de MySQL para sumar días directamente en SQL
        String sql = "UPDATE prestamos SET prorrogado=TRUE, fecha_fin = DATE_ADD(fecha_fin, INTERVAL 7 DAY) WHERE id_prestamo=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPrestamo);
            ps.executeUpdate();
        }
    }

    public List<Prestamo> listarPorUsuario(int idUsuario) {
        List<Prestamo> lista = new ArrayList<>();
        String sql = "SELECT id_prestamo, id_usuario, id_libro, fecha_inicio, fecha_fin, prorrogado FROM prestamos WHERE id_usuario=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while(rs.next()) {
                    lista.add(mapearPrestamo(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar por usuario: " + e.getMessage());
        }
        return lista; 
    }

    public List<Prestamo> listarTodosGeneral() {
        List<Prestamo> lista = new ArrayList<>();
        String sql = "SELECT id_prestamo, id_usuario, id_libro, fecha_inicio, fecha_fin, prorrogado FROM prestamos";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearPrestamo(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar todos: " + e.getMessage());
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
                Prestamo r = new Prestamo();
                r.setIdPrestamo(rs.getInt("id_reserva"));
                r.setIdUsuario(rs.getInt("id_usuario"));
                r.setIdLibro(rs.getInt("id_libro"));
                Date f = rs.getDate("fecha_reserva");
                // Conversión java.sql.Date -> LocalDate con control de nulos
                r.setFechaInicio(f != null ? f.toLocalDate() : LocalDate.now());
                r.setFechaFin(r.getFechaInicio()); 
                r.setProrrogado(false);
                lista.add(r);
            }
        } catch (SQLException e) {
            System.err.println("Aviso: Tabla reservas inaccesible.");
        }
        return lista;
    }

    /**
     * MÉTODO AUXILIAR: Mapea una fila de ResultSet a un objeto Prestamo.
     * Facilita el mantenimiento si cambian las columnas en el futuro.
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