package model;

public class Material {
    private int idMaterial;
    private String nombreMaterial;
    private String descripcion;
    private int cantidadStock;
    private Double precioUnidad;
    private String medida; // Nuevo campo

    // Constructor por defecto
    public Material() {
    }

    // Constructor con todos los campos
    public Material(int idMaterial, String nombreMaterial, String descripcion,
            int cantidadStock, Double precioUnidad, String medida) {
        this.idMaterial = idMaterial;
        this.nombreMaterial = nombreMaterial;
        this.descripcion = descripcion;
        this.cantidadStock = cantidadStock;
        this.precioUnidad = precioUnidad;
        this.medida = medida; // Inicializar el nuevo campo
    }

    // Getters y Setters
    public int getIdMaterial() {
        return idMaterial;
    }

    public void setIdMaterial(int idMaterial) {
        this.idMaterial = idMaterial;
    }

    public String getNombreMaterial() {
        return nombreMaterial;
    }

    public void setNombreMaterial(String nombreMaterial) {
        this.nombreMaterial = nombreMaterial;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getCantidadStock() {
        return cantidadStock;
    }

    public void setCantidadStock(int cantidadStock) {
        this.cantidadStock = cantidadStock;
    }

    public Double getPrecioUnidad() {
        return precioUnidad;
    }

    public void setPrecioUnidad(Double precioUnidad) {
        this.precioUnidad = precioUnidad;
    }

    public String getMedida() {
        return medida;
    }

    public void setMedida(String medida) {
        this.medida = medida;
    }

    @Override
    public String toString() {
        return "Material{" +
                "idMaterial=" + idMaterial +
                ", nombreMaterial='" + nombreMaterial + '\'' +
                ", descripcion='" + descripcion + '\'' +
                ", cantidadStock=" + cantidadStock +
                ", precioUnidad=" + precioUnidad +
                ", medida='" + medida + '\'' + // Incluir el nuevo campo en toString
                '}';
    }
}
