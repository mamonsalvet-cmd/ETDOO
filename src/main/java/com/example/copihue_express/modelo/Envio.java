package com.example.copihue_express.modelo;

import com.example.copihue_express.dao.EnvioDAO;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public abstract class Envio implements ICalculable {

    /* Constantes de Zonas de Destino */
    public static final String ZONA_LOCAL = "Local";
    public static final String ZONA_REGIONAL = "Regional";
    public static final String ZONA_NACIONAL = "Nacional";

    /* Constantes de Estados del Envío */
    public static final String ESTADO_ADMITIDO = "Admitido";
    public static final String ESTADO_EN_BODEGA = "En bodega";
    public static final String ESTADO_EN_RUTA = "En ruta";
    public static final String ESTADO_ENTREGADO = "Entregado";

    /* Constante de descuento por cliente frecuente (RN4) */
    public static final double PORCENTAJE_DESCUENTO_FRECUENTE = 0.10;

    private String codigoSeguimiento;
    private String descripcion;
    private String nombreDestinatario;
    private String ciudadDestino;
    private String zonaDestino;
    private String estado;
    private Remitente remitente;
    private boolean descuentoFrecuente;

    public Envio() {
        this.estado = ESTADO_ADMITIDO;
    }

    public Envio(String codigoSeguimiento, String descripcion, String nombreDestinatario,
                 String ciudadDestino, String zonaDestino, Remitente remitente) {
        this.setCodigoSeguimiento(codigoSeguimiento);
        this.setDescripcion(descripcion);
        this.setNombreDestinatario(nombreDestinatario);
        this.setCiudadDestino(ciudadDestino);
        this.setZonaDestino(zonaDestino);
        this.setRemitente(remitente);
        this.estado = ESTADO_ADMITIDO;
    }

    public abstract String getTipoNombre();
    public abstract String getPrefijoEsperado();

    public double getFactorZona() {
        return switch (this.zonaDestino) {
            case ZONA_LOCAL -> 1.0;
            case ZONA_REGIONAL -> 1.2;
            case ZONA_NACIONAL -> 1.5;
            default -> 1.0;
        };
    }

    @Override
    public int calcularCosto() {
        double subtotal = this.calcularCostoBase() * this.getFactorZona();
        int costoEntero = (int) Math.round(subtotal);
        if (this.descuentoFrecuente) {
            costoEntero = (int) Math.round(costoEntero * (1.0 - PORCENTAJE_DESCUENTO_FRECUENTE));
        }
        return costoEntero;
    }

    /* RN1: Devuelve únicamente el estado actual y el siguiente permitido en secuencia */
    public List<String> estadosPermitidosEdicion() {
        List<String> permitidos = new ArrayList<>();
        permitidos.add(this.estado);
        switch (this.estado) {
            case ESTADO_ADMITIDO -> permitidos.add(ESTADO_EN_BODEGA);
            case ESTADO_EN_BODEGA -> permitidos.add(ESTADO_EN_RUTA);
            case ESTADO_EN_RUTA -> permitidos.add(ESTADO_ENTREGADO);
        }
        return permitidos;
    }

    public String getCodigoSeguimiento() { return this.codigoSeguimiento; }
    public String getDescripcion() { return this.descripcion; }
    public String getNombreDestinatario() { return this.nombreDestinatario; }
    public String getCiudadDestino() { return this.ciudadDestino; }
    public String getZonaDestino() { return this.zonaDestino; }
    public String getEstado() { return this.estado; }
    public Remitente getRemitente() { return this.remitente; }
    public boolean isDescuentoFrecuente() { return this.descuentoFrecuente; }

    public void setCodigoSeguimiento(String nuevoCodigo) {
        if (nuevoCodigo == null || nuevoCodigo.isBlank()) {
            throw new IllegalArgumentException("El código de seguimiento es obligatorio.");
        }
        String limpio = nuevoCodigo.trim().toUpperCase();
        String patron = "^" + getPrefijoEsperado() + "-\\d{6}$";
        if (!limpio.matches(patron)) {
            throw new IllegalArgumentException("Código inválido para " + getTipoNombre()
                    + ": debe tener formato " + getPrefijoEsperado() + "-000000 (6 dígitos).");
        }
        this.codigoSeguimiento = limpio;
    }

    public void setDescripcion(String nuevaDescripcion) {
        if (nuevaDescripcion != null && !nuevaDescripcion.isBlank() && nuevaDescripcion.trim().length() <= 60) {
            this.descripcion = nuevaDescripcion.trim();
        } else {
            throw new IllegalArgumentException("La descripción del contenido es obligatoria (máximo 60 caracteres).");
        }
    }

    public void setNombreDestinatario(String nuevoDestinatario) {
        if (nuevoDestinatario != null && !nuevoDestinatario.isBlank() && nuevoDestinatario.trim().length() <= 100) {
            this.nombreDestinatario = nuevoDestinatario.trim();
        } else {
            throw new IllegalArgumentException("El nombre del destinatario es obligatorio.");
        }
    }

    public void setCiudadDestino(String nuevaCiudad) {
        if (nuevaCiudad != null && !nuevaCiudad.isBlank() && nuevaCiudad.trim().length() <= 80) {
            this.ciudadDestino = nuevaCiudad.trim();
        } else {
            throw new IllegalArgumentException("La ciudad de destino es obligatoria.");
        }
    }

    public void setZonaDestino(String nuevaZona) {
        if (ZONA_LOCAL.equals(nuevaZona) || ZONA_REGIONAL.equals(nuevaZona) || ZONA_NACIONAL.equals(nuevaZona)) {
            this.zonaDestino = nuevaZona;
        } else {
            throw new IllegalArgumentException("Debe seleccionar una zona de destino válida (Local, Regional o Nacional).");
        }
    }

    public void setEstado(String nuevoEstado) {
        if (ESTADO_ADMITIDO.equals(nuevoEstado) || ESTADO_EN_BODEGA.equals(nuevoEstado)
                || ESTADO_EN_RUTA.equals(nuevoEstado) || ESTADO_ENTREGADO.equals(nuevoEstado)) {
            this.estado = nuevoEstado;
        } else {
            throw new IllegalArgumentException("Debe seleccionar un estado válido.");
        }
    }

    public void setRemitente(Remitente nuevoRemitente) {
        if (nuevoRemitente != null) {
            this.remitente = nuevoRemitente;
        } else {
            throw new IllegalArgumentException("Debe asociar un remitente al envío.");
        }
    }

    public void setDescuentoFrecuente(boolean descuentoFrecuente) {
        this.descuentoFrecuente = descuentoFrecuente;
    }

    /* Dos envíos son iguales si tienen el mismo código de seguimiento (C5) */
    @Override
    public boolean equals(Object o) {
        if (o instanceof Envio e) {
            return e.getCodigoSeguimiento().equalsIgnoreCase(this.codigoSeguimiento);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return this.codigoSeguimiento == null ? 0 : this.codigoSeguimiento.toUpperCase().hashCode();
    }

    @Override
    public String toString() {
        return "[" + getTipoNombre() + "] " + this.codigoSeguimiento + " -> " + this.nombreDestinatario;
    }

    /* Persistencia: delega en el DAO (estilo exacto de la guía) */
    public static List<Envio> listar() throws SQLException {
        EnvioDAO dao = new EnvioDAO();
        return dao.read();
    }

    public void crear() throws SQLException {
        EnvioDAO dao = new EnvioDAO();
        dao.create(this);
    }

    public void actualizar() throws SQLException {
        EnvioDAO dao = new EnvioDAO();
        dao.update(this);
    }

    public void eliminar() throws SQLException {
        EnvioDAO dao = new EnvioDAO();
        dao.delete(this);
    }
}

