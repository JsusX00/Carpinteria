package dao;

import model.Proyecto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProyectoDAO {

    public void create(Proyecto proyecto) throws SQLException {
        String sql = "INSERT INTO Proyecto (ID_Proyecto, Nombre_Proyecto, Descripcion, Fecha_Inicio, Fecha_Fin_Estimada, Fecha_Fin_Real, Estado, ID_Cliente, Total) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, proyecto.getIdProyecto());
            statement.setString(2, proyecto.getNombreProyecto());
            statement.setString(3, proyecto.getDescripcion());
            statement.setDate(4, new java.sql.Date(proyecto.getFechaInicio().getTime()));
            statement.setDate(5,
                    proyecto.getFechaFinEstimada() != null ? new java.sql.Date(proyecto.getFechaFinEstimada().getTime())
                            : null);
            statement.setDate(6,
                    proyecto.getFechaFinReal() != null ? new java.sql.Date(proyecto.getFechaFinReal().getTime())
                            : null);
            statement.setString(7, proyecto.getEstado());
            statement.setInt(8, proyecto.getIdCliente());
            statement.setDouble(9, proyecto.getTotal());
            statement.executeUpdate();
        }
    }

    public Proyecto read(int idProyecto) throws SQLException {
        String sql = "SELECT * FROM Proyecto WHERE ID_Proyecto = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idProyecto);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                Proyecto proyecto = new Proyecto();
                proyecto.setIdProyecto(rs.getInt("ID_Proyecto"));
                proyecto.setNombreProyecto(rs.getString("Nombre_Proyecto"));
                proyecto.setDescripcion(rs.getString("Descripcion"));
                proyecto.setFechaInicio(rs.getDate("Fecha_Inicio"));
                proyecto.setFechaFinEstimada(rs.getDate("Fecha_Fin_Estimada"));
                proyecto.setFechaFinReal(rs.getDate("Fecha_Fin_Real"));
                proyecto.setEstado(rs.getString("Estado"));
                proyecto.setIdCliente(rs.getInt("ID_Cliente"));
                proyecto.setTotal(rs.getDouble("Total"));
                return proyecto;
            }
        }
        return null;
    }

    public void update(Proyecto proyecto) throws SQLException {
        String sql = "UPDATE Proyecto SET Nombre_Proyecto = ?, Descripcion = ?, Fecha_Inicio = ?, Fecha_Fin_Estimada = ?, Fecha_Fin_Real = ?, Estado = ?, ID_Cliente = ?, Total = ? WHERE ID_Proyecto = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, proyecto.getNombreProyecto());
            statement.setString(2, proyecto.getDescripcion());
            statement.setDate(3, new java.sql.Date(proyecto.getFechaInicio().getTime()));
            statement.setDate(4,
                    proyecto.getFechaFinEstimada() != null ? new java.sql.Date(proyecto.getFechaFinEstimada().getTime())
                            : null);
            statement.setDate(5,
                    proyecto.getFechaFinReal() != null ? new java.sql.Date(proyecto.getFechaFinReal().getTime())
                            : null);
            statement.setString(6, proyecto.getEstado());
            statement.setInt(7, proyecto.getIdCliente());
            statement.setDouble(8, proyecto.getTotal());
            statement.setInt(9, proyecto.getIdProyecto());
            statement.executeUpdate();
        }
    }

    public void delete(int idProyecto) throws SQLException {
        String sql = "DELETE FROM Proyecto WHERE ID_Proyecto = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idProyecto);
            statement.executeUpdate();
        }
    }

    public static List<Proyecto> getAll() throws SQLException {
        List<Proyecto> proyectos = new ArrayList<>();
        String sql = "SELECT * FROM Proyecto";
        try (Connection connection = DatabaseConnection.getConnection();
                Statement statement = connection.createStatement();
                ResultSet rs = statement.executeQuery(sql)) {
            while (rs.next()) {
                Proyecto proyecto = new Proyecto();
                proyecto.setIdProyecto(rs.getInt("ID_Proyecto"));
                proyecto.setNombreProyecto(rs.getString("Nombre_Proyecto"));
                proyecto.setDescripcion(rs.getString("Descripcion"));
                proyecto.setFechaInicio(rs.getDate("Fecha_Inicio"));
                proyecto.setFechaFinEstimada(rs.getDate("Fecha_Fin_Estimada"));
                proyecto.setFechaFinReal(rs.getDate("Fecha_Fin_Real"));
                proyecto.setEstado(rs.getString("Estado"));
                proyecto.setIdCliente(rs.getInt("ID_Cliente"));
                proyecto.setTotal(rs.getDouble("Total"));
                proyectos.add(proyecto);
            }
        }
        return proyectos;
    }

}
