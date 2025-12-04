package dao;

import model.Material;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MaterialDAO {

    public void create(Material material) throws SQLException {
        String sql = "INSERT INTO Material (ID_Material, Nombre_Material, Descripcion, Cantidad_Stock, Precio_Unidad, Medida) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, material.getIdMaterial());
            statement.setString(2, material.getNombreMaterial());
            statement.setString(3, material.getDescripcion());
            statement.setInt(4, material.getCantidadStock());
            statement.setDouble(5, material.getPrecioUnidad());
            statement.setString(6, material.getMedida()); // Nueva columna
            statement.executeUpdate();
        }
    }

    public Material read(int idMaterial) throws SQLException {
        String sql = "SELECT * FROM Material WHERE ID_Material = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idMaterial);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                Material material = new Material();
                material.setIdMaterial(rs.getInt("ID_Material"));
                material.setNombreMaterial(rs.getString("Nombre_Material"));
                material.setDescripcion(rs.getString("Descripcion"));
                material.setCantidadStock(rs.getInt("Cantidad_Stock"));
                material.setPrecioUnidad(rs.getDouble("Precio_Unidad"));
                material.setMedida(rs.getString("Medida")); // Nueva columna
                return material;
            }
        }
        return null;
    }

    public void update(Material material) throws SQLException {
        String sql = "UPDATE Material SET Nombre_Material = ?, Descripcion = ?, Cantidad_Stock = ?, Precio_Unidad = ?, Medida = ? WHERE ID_Material = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, material.getNombreMaterial());
            statement.setString(2, material.getDescripcion());
            statement.setInt(3, material.getCantidadStock());
            statement.setDouble(4, material.getPrecioUnidad());
            statement.setString(5, material.getMedida()); // Nueva columna
            statement.setInt(6, material.getIdMaterial());
            statement.executeUpdate();
        }
    }

    public void delete(int idMaterial) throws SQLException {
        String sql = "DELETE FROM Material WHERE ID_Material = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idMaterial);
            statement.executeUpdate();
        }
    }

    public List<Material> getAll() throws SQLException {
        List<Material> materiales = new ArrayList<>();
        String sql = "SELECT * FROM Material";
        try (Connection connection = DatabaseConnection.getConnection();
                Statement statement = connection.createStatement();
                ResultSet rs = statement.executeQuery(sql)) {
            while (rs.next()) {
                Material material = new Material();
                material.setIdMaterial(rs.getInt("ID_Material"));
                material.setNombreMaterial(rs.getString("Nombre_Material"));
                material.setDescripcion(rs.getString("Descripcion"));
                material.setCantidadStock(rs.getInt("Cantidad_Stock"));
                material.setPrecioUnidad(rs.getDouble("Precio_Unidad"));
                material.setMedida(rs.getString("Medida")); // Nueva columna
                materiales.add(material);
            }
        }
        return materiales;
    }

    public Material getMaterialById(int idMaterial) throws SQLException {
        String sql = "SELECT * FROM Material WHERE ID_Material = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idMaterial);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                Material material = new Material();
                material.setIdMaterial(rs.getInt("ID_Material"));
                material.setNombreMaterial(rs.getString("Nombre_Material"));
                material.setDescripcion(rs.getString("Descripcion"));
                material.setCantidadStock(rs.getInt("Cantidad_Stock"));
                material.setPrecioUnidad(rs.getDouble("Precio_Unidad"));
                material.setMedida(rs.getString("Medida"));
                return material;
            }
        }
        return null;
    }

}
