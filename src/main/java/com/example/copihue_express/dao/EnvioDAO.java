package com.example.copihue_express.dao;

import com.example.copihue_express.config.Conexion;
import com.example.copihue_express.model.*;

import java.sql.*;
import java.util.ArrayList;

public class EnvioDAO implements ICrudable<Envio> {

    @Override
    public void create(Envio t) throws SQLException {
        String sql = "INSERT INTO envio (" +
                "codigo_seguimiento, tipo_envio, descripcion, nombre_destinatario, " +
                "ciudad_destino, zona_destino, estado, remitente_rut, " +
                "cantidad_hojas, tipo_servicio, peso_kilos, tamano_paquete, cantidad_bultos" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = Conexion.conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, t.getCodigoSeguimiento());
            ps.setString(2, t.getTipoNombre());
            ps.setString(3, t.getDescripcion());
            ps.setString(4, t.getNombreDestinatario());
            ps.setString(5, t.getCiudadDestino());
            ps.setString(6, t.getZonaDestino());
            ps.setString(7, t.getEstado());
            ps.setString(8, t.getRemitente().getRut());

            if (t instanceof Sobre sobre) {
                ps.setInt(9, sobre.getCantidadHojas());
                ps.setString(10, sobre.getTipoServicio());
                ps.setNull(11, Types.INTEGER);
                ps.setNull(12, Types.VARCHAR);
                ps.setNull(13, Types.INTEGER);
            } else if (t instanceof Paquete paquete) {
                ps.setNull(9, Types.INTEGER);
                ps.setNull(10, Types.VARCHAR);
                ps.setInt(11, paquete.getPesoKilos());
                ps.setString(12, paquete.getTamano());
                ps.setNull(13, Types.INTEGER);
            } else if (t instanceof Carga carga) {
                ps.setNull(9, Types.INTEGER);
                ps.setNull(10, Types.VARCHAR);
                ps.setInt(11, carga.getPesoKilos());
                ps.setNull(12, Types.VARCHAR);
                ps.setInt(13, carga.getCantidadBultos());
            }

            ps.executeUpdate();
        }
    }

    @Override
    public ArrayList<Envio> read() throws SQLException {
        ArrayList<Envio> envios = new ArrayList<>();
        String sql = "SELECT e.*, r.nombre_completo, r.telefono " +
                "FROM envio e " +
                "INNER JOIN remitente r ON e.remitente_rut = r.rut " +
                "ORDER BY e.codigo_seguimiento";
        try (Connection c = Conexion.conectar();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Remitente rem = new Remitente(
                        rs.getString("remitente_rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                );

                String codigo = rs.getString("codigo_seguimiento");
                String tipo = rs.getString("tipo_envio");
                String descripcion = rs.getString("descripcion");
                String destinatario = rs.getString("nombre_destinatario");
                String ciudad = rs.getString("ciudad_destino");
                String zona = rs.getString("zona_destino");
                String estado = rs.getString("estado");

                Envio envio;
                if ("Sobre".equalsIgnoreCase(tipo)) {
                    int hojas = rs.getInt("cantidad_hojas");
                    String servicio = rs.getString("tipo_servicio");
                    envio = new Sobre(codigo, descripcion, destinatario, ciudad, zona, rem, hojas, servicio);
                } else if ("Paquete".equalsIgnoreCase(tipo)) {
                    int peso = rs.getInt("peso_kilos");
                    String tamano = rs.getString("tamano_paquete");
                    envio = new Paquete(codigo, descripcion, destinatario, ciudad, zona, rem, peso, tamano);
                } else {
                    int peso = rs.getInt("peso_kilos");
                    int bultos = rs.getInt("cantidad_bultos");
                    envio = new Carga(codigo, descripcion, destinatario, ciudad, zona, rem, peso, bultos);
                }

                envio.setEstado(estado);
                envios.add(envio);
            }
        }
        return envios;
    }

    @Override
    public void update(Envio t) throws SQLException {
        String sql = "UPDATE envio SET " +
                "descripcion = ?, nombre_destinatario = ?, ciudad_destino = ?, " +
                "zona_destino = ?, estado = ?, cantidad_hojas = ?, tipo_servicio = ?, " +
                "peso_kilos = ?, tamano_paquete = ?, cantidad_bultos = ? " +
                "WHERE codigo_seguimiento = ?";
        try (Connection c = Conexion.conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, t.getDescripcion());
            ps.setString(2, t.getNombreDestinatario());
            ps.setString(3, t.getCiudadDestino());
            ps.setString(4, t.getZonaDestino());
            ps.setString(5, t.getEstado());

            if (t instanceof Sobre sobre) {
                ps.setInt(6, sobre.getCantidadHojas());
                ps.setString(7, sobre.getTipoServicio());
                ps.setNull(8, Types.INTEGER);
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.INTEGER);
            } else if (t instanceof Paquete paquete) {
                ps.setNull(6, Types.INTEGER);
                ps.setNull(7, Types.VARCHAR);
                ps.setInt(8, paquete.getPesoKilos());
                ps.setString(9, paquete.getTamano());
                ps.setNull(10, Types.INTEGER);
            } else if (t instanceof Carga carga) {
                ps.setNull(6, Types.INTEGER);
                ps.setNull(7, Types.VARCHAR);
                ps.setInt(8, carga.getPesoKilos());
                ps.setNull(9, Types.VARCHAR);
                ps.setInt(10, carga.getCantidadBultos());
            }

            ps.setString(11, t.getCodigoSeguimiento());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(Envio t) throws SQLException {
        String sql = "DELETE FROM envio WHERE codigo_seguimiento = ?";
        try (Connection c = Conexion.conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, t.getCodigoSeguimiento());
            ps.executeUpdate();
        }
    }
}
