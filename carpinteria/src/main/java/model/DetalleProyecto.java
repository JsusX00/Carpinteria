package model;

public class DetalleProyecto {
    private int idDetalleProyecto;
    private int idProyecto;
    private int idMaterial;
    private int cantidadUtilizada;
    private Double horasTrabajadas;

    // Constructor por defecto
    public DetalleProyecto() {
    }

    // Constructor con todos los campos
    public DetalleProyecto(int idDetalleProyecto, int idProyecto, int idMaterial,
            int cantidadUtilizada, Double horasTrabajadas) {
        this.idDetalleProyecto = idDetalleProyecto;
        this.idProyecto = idProyecto;
        this.idMaterial = idMaterial;
        this.cantidadUtilizada = cantidadUtilizada;
        this.horasTrabajadas = horasTrabajadas;
    }

    // Getters y Setters
    public int getIdDetalleProyecto() {
        return idDetalleProyecto;
    }

    public void setIdDetalleProyecto(int idDetalleProyecto) {
        this.idDetalleProyecto = idDetalleProyecto;
    }

    public int getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(int idProyecto) {
        this.idProyecto = idProyecto;
    }

    public int getIdMaterial() {
        return idMaterial;
    }

    public void setIdMaterial(int idMaterial) {
        this.idMaterial = idMaterial;
    }

    public int getCantidadUtilizada() {
        return cantidadUtilizada;
    }

    public void setCantidadUtilizada(int cantidadUtilizada) {
        this.cantidadUtilizada = cantidadUtilizada;
    }

    public Double getHorasTrabajadas() {
        return horasTrabajadas;
    }

    public void setHorasTrabajadas(Double horasTrabajadas) {
        this.horasTrabajadas = horasTrabajadas;
    }

    @Override
    public String toString() {
        return "DetalleProyecto{" +
                "idDetalleProyecto=" + idDetalleProyecto +
                ", idProyecto=" + idProyecto +
                ", idMaterial=" + idMaterial +
                ", cantidadUtilizada=" + cantidadUtilizada +
                ", horasTrabajadas=" + horasTrabajadas +
                '}';
    }
}
