package model;

public class AsignacionProyecto {
    private int idAsignacion;
    private int idProyecto;
    private int idEmpleado;
    private Double horasAsignadas;

    // Constructor por defecto
    public AsignacionProyecto() {
    }

    // Constructor con todos los campos
    public AsignacionProyecto(int idAsignacion, int idProyecto, int idEmpleado,
            Double horasAsignadas) {
        this.idAsignacion = idAsignacion;
        this.idProyecto = idProyecto;
        this.idEmpleado = idEmpleado;
        this.horasAsignadas = horasAsignadas;
    }

    // Getters y Setters
    public int getIdAsignacion() {
        return idAsignacion;
    }

    public void setIdAsignacion(int idAsignacion) {
        this.idAsignacion = idAsignacion;
    }

    public int getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(int idProyecto) {
        this.idProyecto = idProyecto;
    }

    public int getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(int idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public Double getHorasAsignadas() {
        return horasAsignadas;
    }

    public void setHorasAsignadas(Double horasAsignadas) {
        this.horasAsignadas = horasAsignadas;
    }

    @Override
    public String toString() {
        return "AsignacionProyecto{" +
                "idAsignacion=" + idAsignacion +
                ", idProyecto=" + idProyecto +
                ", idEmpleado=" + idEmpleado +
                ", horasAsignadas=" + horasAsignadas +
                '}';
    }
}