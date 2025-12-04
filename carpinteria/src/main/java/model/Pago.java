package model;

import java.util.Date;

public class Pago {
    private int idPago;
    private Date fechaPago;
    private double monto;
    private int idProyecto;

    // Constructor por defecto
    public Pago() {
    }

    // Constructor con todos los campos
    public Pago(int idPago, Date fechaPago, Double monto, int idProyecto) {
        this.idPago = idPago;
        this.fechaPago = fechaPago;
        this.monto = monto;
        this.idProyecto = idProyecto;
    }

    // Getters y Setters
    public int getIdPago() {
        return idPago;
    }

    public void setIdPago(int idPago) {
        this.idPago = idPago;
    }

    public Date getFechaPago() {
        return fechaPago;
    }

    public void setFechaPago(Date fechaPago) {
        this.fechaPago = fechaPago;
    }

    public Double getMonto() {
        return monto;
    }

    public void setMonto(Double monto) {
        this.monto = monto;
    }

    public int getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(int idProyecto) {
        this.idProyecto = idProyecto;
    }

    @Override
    public String toString() {
        return "Pago{" +
                "idPago=" + idPago +
                ", fechaPago=" + fechaPago +
                ", monto=" + monto +
                ", idProyecto=" + idProyecto +
                '}';
    }
}