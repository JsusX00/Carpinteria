package model;

import java.sql.Date;

public class Gasto {
    private int idGasto;
    private Date fechaGasto;
    private int idMaterial;
    private double cantidad;
    private double costoUnitario;
    private double costoTotal;

    // Constructor por defecto
    public Gasto() {
    }

    // Constructor con todos los campos
    public Gasto(int idGasto, Date fechaGasto, int idMaterial, double cantidad, double costoUnitario,
            double costoTotal) {
        this.idGasto = idGasto;
        this.fechaGasto = fechaGasto;
        this.idMaterial = idMaterial;
        this.cantidad = cantidad;
        this.costoUnitario = costoUnitario;
        this.costoTotal = costoTotal;
    }

    // Getters y Setters
    public int getIdGasto() {
        return idGasto;
    }

    public void setIdGasto(int idGasto) {
        this.idGasto = idGasto;
    }

    public Date getFechaGasto() {
        return fechaGasto;
    }

    public void setFechaGasto(Date fechaGasto) {
        this.fechaGasto = fechaGasto;
    }

    public int getIdMaterial() {
        return idMaterial;
    }

    public void setIdMaterial(int idMaterial) {
        this.idMaterial = idMaterial;
    }

    public double getCantidad() {
        return cantidad;
    }

    public void setCantidad(double cantidad) {
        this.cantidad = cantidad;
    }

    public double getCostoUnitario() {
        return costoUnitario;
    }

    public void setCostoUnitario(double costoUnitario) {
        this.costoUnitario = costoUnitario;
    }

    public double getCostoTotal() {
        return costoTotal;
    }

    public void setCostoTotal(double costoTotal) {
        this.costoTotal = costoTotal;
    }

    @Override
    public String toString() {
        return "Gasto{" +
                "idGasto=" + idGasto +
                ", fechaGasto=" + fechaGasto +
                ", idMaterial=" + idMaterial +
                ", cantidad=" + cantidad +
                ", costoUnitario=" + costoUnitario +
                ", costoTotal=" + costoTotal +
                '}';
    }
}
