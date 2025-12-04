package dao;

import model.Empleado;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmpleadoDAO {

    public void create(Empleado empleado) throws SQLException {
        String sql = "INSERT INTO Empleado (ID_Empleado, Nombre, Apellido, Telefono, Cargo, Salario) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, empleado.getIdEmpleado());
            statement.setString(2, empleado.getNombre());
            statement.setString(3, empleado.getApellido());
            statement.setString(4, empleado.getTelefono());
            statement.setString(5, empleado.getCargo());
            statement.setDouble(6, empleado.getSalario());
            statement.executeUpdate();
        }
    }

    public Empleado read(int idEmpleado) throws SQLException {
        String sql = "SELECT * FROM Empleado WHERE ID_Empleado = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idEmpleado);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                Empleado empleado = new Empleado();
                empleado.setIdEmpleado(rs.getInt("ID_Empleado"));
                empleado.setNombre(rs.getString("Nombre"));
                empleado.setApellido(rs.getString("Apellido"));
                empleado.setTelefono(rs.getString("Telefono"));
                empleado.setCargo(rs.getString("Cargo"));
                empleado.setSalario(rs.getDouble("Salario"));
                return empleado;
            }
        }
        return null;
    }

    public void update(Empleado empleado) throws SQLException {
        String sql = "UPDATE Empleado SET Nombre = ?, Apellido = ?, Telefono = ?, Cargo = ?, Salario = ? WHERE ID_Empleado = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, empleado.getNombre());
            statement.setString(2, empleado.getApellido());
            statement.setString(3, empleado.getTelefono());
            statement.setString(4, empleado.getCargo());
            statement.setDouble(5, empleado.getSalario());
            statement.setInt(6, empleado.getIdEmpleado());
            statement.executeUpdate();
        }
    }

    public void delete(int idEmpleado) throws SQLException {
        String sql = "DELETE FROM Empleado WHERE ID_Empleado = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idEmpleado);
            statement.executeUpdate();
        }
    }

    public List<Empleado> getAll() throws SQLException {
        List<Empleado> empleados = new ArrayList<>();
        String sql = "SELECT * FROM Empleado";
        try (Connection connection = DatabaseConnection.getConnection();
                Statement statement = connection.createStatement();
                ResultSet rs = statement.executeQuery(sql)) {
            while (rs.next()) {
                Empleado empleado = new Empleado();
                empleado.setIdEmpleado(rs.getInt("ID_Empleado"));
                empleado.setNombre(rs.getString("Nombre"));
                empleado.setApellido(rs.getString("Apellido"));
                empleado.setTelefono(rs.getString("Telefono"));
                empleado.setCargo(rs.getString("Cargo"));
                empleado.setSalario(rs.getDouble("Salario"));
                empleados.add(empleado);
            }
        }
        return empleados;
    }
}