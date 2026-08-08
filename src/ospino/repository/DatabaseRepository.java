
package ospino.repository;

import ospino.model.Categoria;
import ospino.model.Evento;
import ospino.model.Expositor;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Persistencia usando una base de datos SQLite embebida (un solo archivo .db,
 * no necesita instalar servidor). Sirve para cumplir el requisito de que el
 * proyecto sea configurable entre memoria, archivo o base de datos.
 */
public class DatabaseRepository implements EventoRepository {

    private final String url;

    public DatabaseRepository(){
        this("jdbc:sqlite:eventos.db");
    }

    public DatabaseRepository(String url){
        this.url = url;
        crearTablaSiNoExiste();
    }

    private void crearTablaSiNoExiste(){
        String sql = "CREATE TABLE IF NOT EXISTS eventos (" +
                "id INTEGER PRIMARY KEY, nombre TEXT, fecha TEXT, direccion TEXT, " +
                "capacidad INTEGER, categoria TEXT, hora_ingreso TEXT, hora_salida TEXT, " +
                "temporada_alta INTEGER, exp_codigo TEXT, exp_nombre TEXT, exp_apellidos TEXT, " +
                "exp_sueldo REAL, exp_correo TEXT)";
        try (Connection con = DriverManager.getConnection(url);
             Statement st = con.createStatement()) {
            st.execute(sql);
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    @Override
    public Evento save(Evento e){
        String sql = "INSERT INTO eventos VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection con = DriverManager.getConnection(url)) {
            int id = (e.getId() > 0) ? e.getId() : siguienteId(con);
            Evento aGuardar = e.conId(id);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                llenarParametros(ps, aGuardar);
                ps.executeUpdate();
            }
            return aGuardar;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return e;
        }
    }

    private int siguienteId(Connection con) throws SQLException {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(id),0)+1 AS siguiente FROM eventos")) {
            rs.next();
            return rs.getInt("siguiente");
        }
    }

    private void llenarParametros(PreparedStatement ps, Evento e) throws SQLException {
        Expositor x = e.getExpositor();
        ps.setInt(1, e.getId());
        ps.setString(2, e.getNombre());
        ps.setString(3, e.getFecha().toString());
        ps.setString(4, e.getDireccion());
        ps.setInt(5, e.getCapacidad());
        ps.setString(6, e.getCategoria().name());
        ps.setString(7, e.getHoraIngreso().toString());
        ps.setString(8, e.getHoraSalida().toString());
        ps.setInt(9, e.isTemporadaAlta() ? 1 : 0);
        ps.setString(10, x.getCodigo());
        ps.setString(11, x.getNombre());
        ps.setString(12, x.getApellidos());
        ps.setDouble(13, x.getSueldo());
        ps.setString(14, x.getCorreo());
    }

    private Evento mapear(ResultSet rs) throws SQLException {
        Expositor x = new Expositor(rs.getString("exp_codigo"), rs.getString("exp_nombre"),
                rs.getString("exp_apellidos"), rs.getDouble("exp_sueldo"), rs.getString("exp_correo"));
        return new Evento(rs.getInt("id"), rs.getString("nombre"), LocalDate.parse(rs.getString("fecha")),
                rs.getString("direccion"), rs.getInt("capacidad"), Categoria.valueOf(rs.getString("categoria")),
                LocalTime.parse(rs.getString("hora_ingreso")), LocalTime.parse(rs.getString("hora_salida")),
                rs.getInt("temporada_alta") == 1, x);
    }

    @Override
    public List<Evento> findAll(){
        List<Evento> lista = new ArrayList<>();
        String sql = "SELECT * FROM eventos";
        try (Connection con = DriverManager.getConnection(url);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return lista;
    }

    @Override
    public Optional<Evento> findById(int id){
        String sql = "SELECT * FROM eventos WHERE id = ?";
        try (Connection con = DriverManager.getConnection(url);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapear(rs));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public boolean update(Evento e){
        String sql = "UPDATE eventos SET nombre=?, fecha=?, direccion=?, capacidad=?, categoria=?, " +
                "hora_ingreso=?, hora_salida=?, temporada_alta=?, exp_codigo=?, exp_nombre=?, " +
                "exp_apellidos=?, exp_sueldo=?, exp_correo=? WHERE id=?";
        try (Connection con = DriverManager.getConnection(url);
             PreparedStatement ps = con.prepareStatement(sql)) {
            Expositor x = e.getExpositor();
            ps.setString(1, e.getNombre());
            ps.setString(2, e.getFecha().toString());
            ps.setString(3, e.getDireccion());
            ps.setInt(4, e.getCapacidad());
            ps.setString(5, e.getCategoria().name());
            ps.setString(6, e.getHoraIngreso().toString());
            ps.setString(7, e.getHoraSalida().toString());
            ps.setInt(8, e.isTemporadaAlta() ? 1 : 0);
            ps.setString(9, x.getCodigo());
            ps.setString(10, x.getNombre());
            ps.setString(11, x.getApellidos());
            ps.setDouble(12, x.getSueldo());
            ps.setString(13, x.getCorreo());
            ps.setInt(14, e.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteById(int id){
        String sql = "DELETE FROM eventos WHERE id = ?";
        try (Connection con = DriverManager.getConnection(url);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }
}
