package com.example.copihue_express.dao;

import java.sql.SQLException;
import java.util.ArrayList;

public interface ICrudable<T> {
    void create(T t) throws SQLException;
    ArrayList<T> read() throws SQLException;
    void update(T t) throws SQLException;
    void delete(T t) throws SQLException;
}
