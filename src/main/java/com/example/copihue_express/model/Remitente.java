package com.example.copihue_express.model;
import com.example.copihue_express.dao.RemitenteDAO;
import java.sql.SQLException;
import java.util.List;

public class Remitente {
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Remitente() {}

    public Remitente(String rut, String nombreCompleto, String telefono) {
        this.setRut(rut);
        this.setNombreCompleto(nombreCompleto);
        this.setTelefono(telefono);
    }

    public String getRut() { return this.rut; }
    public String getNombreCompleto() { return this.nombreCompleto; }
    public String getTelefono() { return this.telefono; }

    public void setRut(String rut) {
        if (rut != null && rut.trim().matches("^\\d{7,8}-[\\dKk]$")) {
            this.rut = rut.trim().toUpperCase();
        } else {
            throw new IllegalArgumentException("RUT inválido: debe ingresarse sin puntos y con guion (ej: 12345678-5).");
        }
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto != null && !nombreCompleto.isBlank() && nombreCompleto.trim().length() <= 100) {
            this.nombreCompleto = nombreCompleto.trim();
        } else {
            throw new IllegalArgumentException("El nombre completo del remitente es obligatorio.");
        }
    }

    public void setTelefono(String telefono) {
        if (telefono != null && telefono.trim().matches("^\\d{9}$")) {
            this.telefono = telefono.trim();
        } else {
            throw new IllegalArgumentException("El teléfono del remitente debe tener 9 dígitos (ej: 987654321).");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (o instanceof Remitente r) {
            return r.getRut().equalsIgnoreCase(this.rut);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return this.rut == null ? 0 : this.rut.toUpperCase().hashCode();
    }

    @Override
    public String toString() {
        return this.rut + " - " + this.nombreCompleto;
    }

    /* Persistencia: delega en el DAO */
    public static List<Remitente> listar() throws SQLException {
        RemitenteDAO dao = new RemitenteDAO();
        return dao.read();
    }

    public void crear() throws SQLException {
        RemitenteDAO dao = new RemitenteDAO();
        dao.create(this);
    }
}