package com.example.copihue_express.dao;

import com.example.copihue_express.config.Conexion;
import com.example.copihue_express.model.Remitente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class RemitenteDAO implements ICrudable<Remitente> {

    @Override
    public void create(Remitente t) throws SQLException {
        String sql = "INSERT INTO remitente (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
        try (Connection c = Conexion.conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, t.getRut());
            ps.setString(2, t.getNombreCompleto());
            ps.setString(3, t.getTelefono());
            ps.executeUpdate();
        }
    }

    @Override
    public ArrayList<Remitente> read() throws SQLException {
        ArrayList<Remitente> remitentes = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, telefono FROM remitente ORDER BY nombre_completo";
        try (Connection c = Conexion.conectar();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                remitentes.add(new Remitente(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                ));
            }
        }
        return remitentes;
    }

    @Override
    public void update(Remitente t) throws SQLException {
        String sql = "UPDATE remitente SET nombre_completo = ?, telefono = ? WHERE rut = ?";
        try (Connection c = Conexion.conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, t.getNombreCompleto());
            ps.setString(2, t.getTelefono());
            ps.setString(3, t.getRut());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(Remitente t) throws SQLException {
        String sql = "DELETE FROM remitente WHERE rut = ?";
        try (Connection c = Conexion.conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, t.getRut());
            ps.executeUpdate();
        }
    }
}