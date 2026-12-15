package com.example.copihue_express.modelo;

public class Carga extends Envio implements Pesable {

    public static final int TARIFA_BASE = 20000;
    public static final int VALOR_POR_KILO = 300;
    public static final int VALOR_POR_BULTO = 4000;

    private int pesoKilos;
    private int cantidadBultos;

    public Carga() {
        super();
    }

    public Carga(String codigoSeguimiento, String descripcion, String nombreDestinatario,
                 String ciudadDestino, String zonaDestino, Remitente remitente,
                 int pesoKilos, int cantidadBultos) {
        super(codigoSeguimiento, descripcion, nombreDestinatario, ciudadDestino, zonaDestino, remitente);
        this.setPesoKilos(pesoKilos);
        this.setCantidadBultos(cantidadBultos);
    }

    @Override
    public String getTipoNombre() { return "Carga"; }

    @Override
    public String getPrefijoEsperado() { return "CG"; }

    @Override
    public int getPesoKilos() { return this.pesoKilos; }
    public int getCantidadBultos() { return this.cantidadBultos; }

    public void setPesoKilos(int pesoKilos) {
        if (pesoKilos >= 31 && pesoKilos <= 1000) {
            this.pesoKilos = pesoKilos;
        } else {
            throw new IllegalArgumentException("El peso de una Carga debe ser un entero entre 31 y 1.000 kg.");
        }
    }

    public void setCantidadBultos(int cantidadBultos) {
        if (cantidadBultos >= 1 && cantidadBultos <= 10) {
            this.cantidadBultos = cantidadBultos;
        } else {
            throw new IllegalArgumentException("La cantidad de bultos de una Carga debe estar entre 1 y 10.");
        }
    }

    @Override
    public int calcularCostoBase() {
        return TARIFA_BASE + (VALOR_POR_KILO * this.pesoKilos) + (VALOR_POR_BULTO * this.cantidadBultos);
    }
}
