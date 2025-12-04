package dao;

import model.Pago;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PagoDAO {

    public void create(Pago pago) throws SQLException {
        String sql = "INSERT INTO Pago (id_pago, fecha_pago, monto_pago, id_proyecto) VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, pago.getIdPago());
            statement.setDate(2, new java.sql.Date(pago.getFechaPago().getTime()));
            statement.setDouble(3, pago.getMonto());
            statement.setInt(4, pago.getIdProyecto());
            statement.executeUpdate();
        }
    }

    public Pago read(int idPago) throws SQLException {
        String sql = "SELECT * FROM Pago WHERE id_pago = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idPago);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                Pago pago = new Pago();
                pago.setIdPago(rs.getInt("id_pago"));
                pago.setFechaPago(rs.getDate("fecha_pago"));
                pago.setMonto(rs.getDouble("monto_pago"));
                pago.setIdProyecto(rs.getInt("id_proyecto"));
                return pago;
            }
        }
        return null;
    }

    public void update(Pago pago) throws SQLException {
        String sql = "UPDATE Pago SET fecha_pago = ?, monto_pago = ?, id_proyecto = ? WHERE id_pago = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, new java.sql.Date(pago.getFechaPago().getTime()));
            statement.setDouble(2, pago.getMonto());
            statement.setInt(3, pago.getIdProyecto());
            statement.setInt(4, pago.getIdPago());
            statement.executeUpdate();
        }
    }

    public void delete(int idPago) throws SQLException {
        String sql = "DELETE FROM Pago WHERE id_pago = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idPago);
            statement.executeUpdate();
        }
    }

    public List<Pago> getAll() throws SQLException {
        List<Pago> pagos = new ArrayList<>();
        String sql = "SELECT * FROM Pago";
        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {
            while (rs.next()) {
                Pago pago = new Pago();
                pago.setIdPago(rs.getInt("id_pago"));
                pago.setFechaPago(rs.getDate("fecha_pago"));
                pago.setMonto(rs.getDouble("monto_pago"));
                pago.setIdProyecto(rs.getInt("id_proyecto"));
                pagos.add(pago);
            }
        }
        return pagos;
    }
}