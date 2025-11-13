/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pck_model;

import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.util.ArrayList;
import pck_connection.DbConnection;

/**
 *
 * @author dieca
 */
public class Categoria {

    private DefaultTableModel dtm;
    private static final String SELECT_CATEGORIES = "SELECT * FROM categoria";
    private static final String INSERT_CATEGORY = "INSERT INTO categoria (nombre, descripcion) VALUES (?,?)";
    private static final String UPDATE_CATEGORY = "UPDATE categoria SET nombre = ?, descripcion = ? WHERE id_categoria = ?";

    public int actualizarCategoria(int id_categoria, String nombre, String descripcion) {
        Connection cnx;
        PreparedStatement ps = null;
        int res = 0;

        try {
            cnx = DbConnection.getConnection();
            ps = cnx.prepareStatement(UPDATE_CATEGORY);
            ps.setString(1, nombre);
            ps.setString(2, descripcion);
            ps.setInt(3, id_categoria);
            res = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return res;
    }

    public ArrayList<Object> getCategoriaById(int id_categoria) {
        final String SELECT_CATEGORIES_BY_ID = SELECT_CATEGORIES + " WHERE id_categoria = ?";
        ArrayList<Object> categoriaDatos = new ArrayList<>();
        Connection cnx;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            cnx = DbConnection.getConnection();
            ps = cnx.prepareStatement(SELECT_CATEGORIES_BY_ID);
            ps.setInt(1, id_categoria);
            rs = ps.executeQuery();
            if (rs.next()) {
                categoriaDatos.add(rs.getString("nombre"));
                categoriaDatos.add(rs.getString("descripcion"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return categoriaDatos;
    }

    public int insertarCategoria(String nombre, String descripcion) {

        int res = 0;
        Connection cnx;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            cnx = DbConnection.getConnection();
            ps = cnx.prepareStatement(INSERT_CATEGORY);
            ps.setString(1, nombre);
            ps.setString(2, descripcion);

            res = ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return res;

    }

    public DefaultTableModel setTitulosCategoriaView() {
        dtm = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        dtm.addColumn("ID");
        dtm.addColumn("Nombre");
        dtm.addColumn("Descripción");

        return dtm;
    }

    public DefaultTableModel construirTablaForCategoria() {
        Object[] row = new Object[3];
        Connection cnx = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            this.setTitulosCategoriaView();
            cnx = DbConnection.getConnection();
            ps = cnx.prepareStatement(SELECT_CATEGORIES);
            rs = ps.executeQuery();
            while (rs.next()) {
                row[0] = rs.getInt(1);
                row[1] = rs.getString(2);
                row[2] = rs.getString(3);
                dtm.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return dtm;
    }

}
