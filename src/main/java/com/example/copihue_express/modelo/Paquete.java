package com.example.copihue_express.modelo;

public class Paquete extends Envio implements Pesable {

    public static final String TAMANO_PEQUENO = "Pequeño";
    public static final String TAMANO_MEDIANO = "Mediano";
    public static final String TAMANO_GRANDE = "Grande";

    public static final int TARIFA_BASE = 4500;
    public static final int VALOR_POR_KILO = 600;
    public static final int RECARGO_MEDIANO = 1500;
    public static final int RECARGO_GRANDE = 3000;

    private int pesoKilos;
    private String tamano;

    public Paquete() {
        super();
    }

    public Paquete(String codigoSeguimiento, String descripcion, String nombreDestinatario,
                   String ciudadDestino, String zonaDestino, Remitente remitente,
                   int pesoKilos, String tamano) {
        super(codigoSeguimiento, descripcion, nombreDestinatario, ciudadDestino, zonaDestino, remitente);
        this.setPesoKilos(pesoKilos);
        this.setTamano(tamano);
    }

    @Override
    public String getTipoNombre() { return "Paquete"; }

    @Override
    public String getPrefijoEsperado() { return "PQ"; }

    @Override
    public int getPesoKilos() { return this.pesoKilos; }
    public String getTamano() { return this.tamano; }

    public void setPesoKilos(int pesoKilos) {
        if (pesoKilos >= 1 && pesoKilos <= 30) {
            this.pesoKilos = pesoKilos;
        } else {
            throw new IllegalArgumentException("El peso de un Paquete debe ser un entero entre 1 y 30 kg.");
        }
    }

    public void setTamano(String tamano) {
        if (TAMANO_PEQUENO.equals(tamano) || TAMANO_MEDIANO.equals(tamano) || TAMANO_GRANDE.equals(tamano)) {
            this.tamano = tamano;
        } else {
            throw new IllegalArgumentException("Debe seleccionar el tamaño del Paquete (Pequeño, Mediano o Grande).");
        }
    }

    public int getRecargoTamano() {
        return switch (this.tamano) {
            case TAMANO_MEDIANO -> RECARGO_MEDIANO;
            case TAMANO_GRANDE -> RECARGO_GRANDE;
            default -> 0;
        };
    }

    @Override
    public int calcularCostoBase() {
        return TARIFA_BASE + (VALOR_POR_KILO * this.pesoKilos) + this.getRecargoTamano();
    }
}
