package com.example.copihue_express.ui;

import com.example.copihue_express.config.Conexion;

import java.sql.Connection;
import java.sql.SQLException;

public class TestConexion {
    public static void main(String[] args) {
        try (Connection conexion = Conexion.conectar()) {
            System.out.println("Conexión exitosa a MySQL");
            System.out.println("Base de datos: " + conexion.getCatalog());
        } catch (SQLException e) {
            System.err.println("No se pudo conectar a MySQL");
            e.printStackTrace();
        }
    }
}
