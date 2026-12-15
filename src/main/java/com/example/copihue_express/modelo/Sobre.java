package com.example.copihue_express.modelo;

public class Sobre extends Envio {

    public static final String SERVICIO_NORMAL = "Normal";
    public static final String SERVICIO_CERTIFICADO = "Certificado";

    public static final int TARIFA_BASE = 3000;
    public static final int RECARGO_CERTIFICADO = 2000;
    public static final int RECARGO_MAS_50_HOJAS = 1000;

    private int cantidadHojas;
    private String tipoServicio;

    public Sobre() {
        super();
    }

    public Sobre(String codigoSeguimiento, String descripcion, String nombreDestinatario,
                 String ciudadDestino, String zonaDestino, Remitente remitente,
                 int cantidadHojas, String tipoServicio) {
        super(codigoSeguimiento, descripcion, nombreDestinatario, ciudadDestino, zonaDestino, remitente);
        this.setCantidadHojas(cantidadHojas);
        this.setTipoServicio(tipoServicio);
    }

    @Override
    public String getTipoNombre() { return "Sobre"; }

    @Override
    public String getPrefijoEsperado() { return "SB"; }

    public int getCantidadHojas() { return this.cantidadHojas; }
    public String getTipoServicio() { return this.tipoServicio; }

    public void setCantidadHojas(int cantidadHojas) {
        if (cantidadHojas >= 1 && cantidadHojas <= 100) {
            this.cantidadHojas = cantidadHojas;
        } else {
            throw new IllegalArgumentException("La cantidad de hojas de un Sobre debe estar entre 1 y 100.");
        }
    }

    public void setTipoServicio(String tipoServicio) {
        if (SERVICIO_NORMAL.equals(tipoServicio) || SERVICIO_CERTIFICADO.equals(tipoServicio)) {
            this.tipoServicio = tipoServicio;
        } else {
            throw new IllegalArgumentException("Debe seleccionar el servicio del Sobre (Normal o Certificado).");
        }
    }

    @Override
    public int calcularCostoBase() {
        int costo = TARIFA_BASE;
        if (SERVICIO_CERTIFICADO.equals(this.tipoServicio)) {
            costo += RECARGO_CERTIFICADO;
        }
        if (this.cantidadHojas > 50) {
            costo += RECARGO_MAS_50_HOJAS;
        }
        return costo;
    }
}