package dao;

import model.Gasto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GastoDAO {

    public void create(Gasto gasto) throws SQLException {
        String getMaxIdSql = "SELECT COALESCE(MAX(id_gasto), 0) + 1 AS new_id FROM gastos";
        String insertSql = "INSERT INTO gastos (id_gasto, fecha_gasto, id_material, cantidad, costo_unitario, costo_total) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement getMaxIdStatement = connection.prepareStatement(getMaxIdSql);
                PreparedStatement insertStatement = connection.prepareStatement(insertSql)) {

            // Obtener el nuevo ID
            ResultSet resultSet = getMaxIdStatement.executeQuery();
            int newId = 1; // Valor por defecto en caso de que no haya registros
            if (resultSet.next()) {
                newId = resultSet.getInt("new_id");
            }

            // Preparar y ejecutar la inserción
            insertStatement.setInt(1, newId);
            insertStatement.setDate(2, gasto.getFechaGasto());
            insertStatement.setInt(3, gasto.getIdMaterial());
            insertStatement.setDouble(4, gasto.getCantidad());
            insertStatement.setDouble(5, gasto.getCostoUnitario());
            insertStatement.setDouble(6, gasto.getCostoTotal());
            insertStatement.executeUpdate();
        }
    }

    public Gasto read(int idGasto) throws SQLException {
        String sql = "SELECT * FROM gastos WHERE id_gasto = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idGasto);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                return new Gasto(
                        rs.getInt("id_gasto"),
                        rs.getDate("fecha_gasto"),
                        rs.getInt("id_material"),
                        rs.getDouble("cantidad"),
                        rs.getDouble("costo_unitario"),
                        rs.getDouble("costo_total"));
            }
        }
        return null;
    }

    public void update(Gasto gasto) throws SQLException {
        String sql = "UPDATE gastos SET fecha_gasto = ?, id_material = ?, cantidad = ?, costo_unitario = ?, costo_total = ? WHERE id_gasto = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, gasto.getFechaGasto());
            statement.setInt(2, gasto.getIdMaterial());
            statement.setDouble(3, gasto.getCantidad());
            statement.setDouble(4, gasto.getCostoUnitario());
            statement.setDouble(5, gasto.getCostoTotal());
            statement.setInt(6, gasto.getIdGasto());
            statement.executeUpdate();
        }
    }

    public void delete(int idGasto) throws SQLException {
        String sql = "DELETE FROM gastos WHERE id_gasto = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idGasto);
            statement.executeUpdate();
        }
    }

    public List<Gasto> getAll() throws SQLException {
        List<Gasto> gastos = new ArrayList<>();
        String sql = "SELECT * FROM gastos";
        try (Connection connection = DatabaseConnection.getConnection();
                Statement statement = connection.createStatement();
                ResultSet rs = statement.executeQuery(sql)) {
            while (rs.next()) {
                Gasto gasto = new Gasto(
                        rs.getInt("id_gasto"),
                        rs.getDate("fecha_gasto"),
                        rs.getInt("id_material"),
                        rs.getDouble("cantidad"),
                        rs.getDouble("costo_unitario"),
                        rs.getDouble("costo_total"));
                gastos.add(gasto);
            }
        }
        return gastos;
    }
}
