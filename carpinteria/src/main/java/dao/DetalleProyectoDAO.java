package dao;

import model.DetalleProyecto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DetalleProyectoDAO {

    public void create(DetalleProyecto detalle) throws SQLException {
        String sql = "INSERT INTO Detalle_Proyecto (ID_Detalle_Proyecto, ID_Proyecto, ID_Material, Cantidad_Utilizada, Horas_Trabajadas) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, detalle.getIdDetalleProyecto());
            statement.setInt(2, detalle.getIdProyecto());
            statement.setInt(3, detalle.getIdMaterial());
            statement.setInt(4, detalle.getCantidadUtilizada());
            statement.setDouble(5, detalle.getHorasTrabajadas());
            statement.executeUpdate();
        }
    }

    public DetalleProyecto read(int idDetalleProyecto) throws SQLException {
        String sql = "SELECT * FROM Detalle_Proyecto WHERE ID_Detalle_Proyecto = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idDetalleProyecto);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                DetalleProyecto detalle = new DetalleProyecto();
                detalle.setIdDetalleProyecto(rs.getInt("ID_Detalle_Proyecto"));
                detalle.setIdProyecto(rs.getInt("ID_Proyecto"));
                detalle.setIdMaterial(rs.getInt("ID_Material"));
                detalle.setCantidadUtilizada(rs.getInt("Cantidad_Utilizada"));
                detalle.setHorasTrabajadas(rs.getDouble("Horas_Trabajadas"));
                return detalle;
            }
        }
        return null;
    }

    public void update(DetalleProyecto detalle) throws SQLException {
        String sql = "UPDATE Detalle_Proyecto SET ID_Proyecto = ?, ID_Material = ?, Cantidad_Utilizada = ?, Horas_Trabajadas = ? WHERE ID_Detalle_Proyecto = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, detalle.getIdProyecto());
            statement.setInt(2, detalle.getIdMaterial());
            statement.setInt(3, detalle.getCantidadUtilizada());
            statement.setDouble(4, detalle.getHorasTrabajadas());
            statement.setInt(5, detalle.getIdDetalleProyecto());
            statement.executeUpdate();
        }
    }

    public void delete(int idDetalleProyecto) throws SQLException {
        String sql = "DELETE FROM Detalle_Proyecto WHERE ID_Detalle_Proyecto = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idDetalleProyecto);
            statement.executeUpdate();
        }
    }

    public List<DetalleProyecto> getAll() throws SQLException {
        List<DetalleProyecto> detalles = new ArrayList<>();
        String sql = "SELECT * FROM Detalle_Proyecto";
        try (Connection connection = DatabaseConnection.getConnection();
                Statement statement = connection.createStatement();
                ResultSet rs = statement.executeQuery(sql)) {
            while (rs.next()) {
                DetalleProyecto detalle = new DetalleProyecto();
                detalle.setIdDetalleProyecto(rs.getInt("ID_Detalle_Proyecto"));
                detalle.setIdProyecto(rs.getInt("ID_Proyecto"));
                detalle.setIdMaterial(rs.getInt("ID_Material"));
                detalle.setCantidadUtilizada(rs.getInt("Cantidad_Utilizada"));
                detalle.setHorasTrabajadas(rs.getDouble("Horas_Trabajadas"));
                detalles.add(detalle);
            }
        }
        return detalles;
    }

    public List<DetalleProyecto> getDetallesByProyecto(int idProyecto) throws SQLException {
        List<DetalleProyecto> detalles = new ArrayList<>();
        String sql = "SELECT * FROM Detalle_Proyecto WHERE ID_Proyecto = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idProyecto);
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                DetalleProyecto detalle = new DetalleProyecto();
                detalle.setIdDetalleProyecto(rs.getInt("ID_Detalle_Proyecto"));
                detalle.setIdProyecto(rs.getInt("ID_Proyecto"));
                detalle.setIdMaterial(rs.getInt("ID_Material"));
                detalle.setCantidadUtilizada(rs.getInt("Cantidad_Utilizada"));
                detalle.setHorasTrabajadas(rs.getDouble("Horas_Trabajadas"));
                detalles.add(detalle);
            }
        }
        return detalles;
    }

}