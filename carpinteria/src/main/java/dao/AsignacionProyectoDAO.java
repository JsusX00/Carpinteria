package dao;

import model.AsignacionProyecto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AsignacionProyectoDAO {

    public void create(AsignacionProyecto asignacion) throws SQLException {
        String sql = "INSERT INTO Asignacion_Proyecto (ID_Asignacion, ID_Proyecto, ID_Empleado, Horas_Asignadas) VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, asignacion.getIdAsignacion());
            statement.setInt(2, asignacion.getIdProyecto());
            statement.setInt(3, asignacion.getIdEmpleado());
            statement.setDouble(4, asignacion.getHorasAsignadas());
            statement.executeUpdate();
        }
    }

    public AsignacionProyecto read(int idAsignacion) throws SQLException {
        String sql = "SELECT * FROM Asignacion_Proyecto WHERE ID_Asignacion = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idAsignacion);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                AsignacionProyecto asignacion = new AsignacionProyecto();
                asignacion.setIdAsignacion(rs.getInt("ID_Asignacion"));
                asignacion.setIdProyecto(rs.getInt("ID_Proyecto"));
                asignacion.setIdEmpleado(rs.getInt("ID_Empleado"));
                asignacion.setHorasAsignadas(rs.getDouble("Horas_Asignadas"));
                return asignacion;
            }
        }
        return null;
    }

    public void update(AsignacionProyecto asignacion) throws SQLException {
        String sql = "UPDATE Asignacion_Proyecto SET ID_Proyecto = ?, ID_Empleado = ?, Horas_Asignadas = ? WHERE ID_Asignacion = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, asignacion.getIdProyecto());
            statement.setInt(2, asignacion.getIdEmpleado());
            statement.setDouble(3, asignacion.getHorasAsignadas());
            statement.setInt(4, asignacion.getIdAsignacion());
            statement.executeUpdate();
        }
    }

    public void delete(int idAsignacion) throws SQLException {
        String sql = "DELETE FROM Asignacion_Proyecto WHERE ID_Asignacion = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idAsignacion);
            statement.executeUpdate();
        }
    }

    public List<AsignacionProyecto> getAll() throws SQLException {
        List<AsignacionProyecto> asignaciones = new ArrayList<>();
        String sql = "SELECT * FROM Asignacion_Proyecto";
        try (Connection connection = DatabaseConnection.getConnection();
                Statement statement = connection.createStatement();
                ResultSet rs = statement.executeQuery(sql)) {
            while (rs.next()) {
                AsignacionProyecto asignacion = new AsignacionProyecto();
                asignacion.setIdAsignacion(rs.getInt("ID_Asignacion"));
                asignacion.setIdProyecto(rs.getInt("ID_Proyecto"));
                asignacion.setIdEmpleado(rs.getInt("ID_Empleado"));
                asignacion.setHorasAsignadas(rs.getDouble("Horas_Asignadas"));
                asignaciones.add(asignacion);
            }
        }
        return asignaciones;
    }

    // Método adicional para obtener asignaciones por proyecto
    public List<AsignacionProyecto> getByProyecto(int idProyecto) throws SQLException {
        List<AsignacionProyecto> asignaciones = new ArrayList<>();
        String sql = "SELECT * FROM Asignacion_Proyecto WHERE ID_Proyecto = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idProyecto);
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                AsignacionProyecto asignacion = new AsignacionProyecto();
                asignacion.setIdAsignacion(rs.getInt("ID_Asignacion"));
                asignacion.setIdProyecto(rs.getInt("ID_Proyecto"));
                asignacion.setIdEmpleado(rs.getInt("ID_Empleado"));
                asignacion.setHorasAsignadas(rs.getDouble("Horas_Asignadas"));
                asignaciones.add(asignacion);
            }
        }
        return asignaciones;
    }

    // Método adicional para obtener asignaciones por empleado
    public List<AsignacionProyecto> getByEmpleado(int idEmpleado) throws SQLException {
        List<AsignacionProyecto> asignaciones = new ArrayList<>();
        String sql = "SELECT * FROM Asignacion_Proyecto WHERE ID_Empleado = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idEmpleado);
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                AsignacionProyecto asignacion = new AsignacionProyecto();
                asignacion.setIdAsignacion(rs.getInt("ID_Asignacion"));
                asignacion.setIdProyecto(rs.getInt("ID_Proyecto"));
                asignacion.setIdEmpleado(rs.getInt("ID_Empleado"));
                asignacion.setHorasAsignadas(rs.getDouble("Horas_Asignadas"));
                asignaciones.add(asignacion);
            }
        }
        return asignaciones;
    }
}
