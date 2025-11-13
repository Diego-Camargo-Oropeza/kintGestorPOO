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
public class Prestamo {

    private DefaultTableModel dtm;
    private static final String BORROW_ALL
            = "SELECT s.id_solicitud, s.folio, p.nombre AS producto, d.cantidad, "
            + "       s.estado, s.prioridad, s.fecha_solicitud AS fecha_creacion "
            + "FROM solicitud s "
            + "JOIN detalle d   ON d.id_solicitud = s.id_solicitud "
            + "JOIN producto p  ON p.id_producto  = d.id_producto "
            + "ORDER BY s.fecha_solicitud DESC, s.id_solicitud DESC";

    private static final String BORROW_FOR_TECH
            = "SELECT s.id_solicitud, s.folio, p.nombre AS producto, d.cantidad, "
            + "       s.estado, s.prioridad, s.fecha_solicitud AS fecha_creacion "
            + "FROM solicitud s "
            + "JOIN detalle d   ON d.id_solicitud = s.id_solicitud "
            + "JOIN producto p  ON p.id_producto  = d.id_producto "
            + "WHERE s.id_usuario = ? "
            + "ORDER BY s.fecha_solicitud DESC, s.id_solicitud DESC";

    private static final String USER_BORROWS_DETAIL = "SELECT\n"
            + "    u.nombre AS nombre_usuario,\n"
            + "    p.nombre AS producto_solicitado,\n"
            + "    ds.cantidad,\n"
            + "    s.fecha_solicitud\n"
            + "FROM\n"
            + "    usuario AS u\n"
            + "JOIN\n"
            + "    solicitud AS s ON u.id_usuario = s.id_usuario\n"
            + "JOIN\n"
            + "    detalle AS ds ON s.id_solicitud = ds.id_solicitud\n"
            + "JOIN\n"
            + "    producto AS p ON ds.id_producto = p.id_producto\n"
            + "WHERE\n"
            + "    s.id_solicitud = ?";

    private static final String APPROVE_DISSAPROVE = "UPDATE solicitud SET estado = ? WHERE id_solicitud = ?";

    public boolean actualizarEstado(int id_solicidud, String estado) {
        Connection cnx = null;
        PreparedStatement ps = null;
        int res = 0;
        try {
            cnx = DbConnection.getConnection();
            ps = cnx.prepareStatement(APPROVE_DISSAPROVE);
            ps.setString(1, estado);
            ps.setInt(2, id_solicidud);
            res = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return res > 0;
    }

    public ArrayList<Object> getDatosSolicitud(int id_solicitud) {
        ArrayList<Object> datos = new ArrayList<>();
        Connection cnx = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            cnx = DbConnection.getConnection();
            ps = cnx.prepareStatement(USER_BORROWS_DETAIL);
            ps.setInt(1, id_solicitud);
            rs = ps.executeQuery();
            if (rs.next()) {
                //0
                datos.add(rs.getString("nombre_usuario"));
                //1
                datos.add(rs.getString("producto_solicitado"));
                //2
                datos.add(rs.getInt("ds.cantidad"));
                //3
                datos.add(rs.getDate("fecha_solicitud"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return datos;
    }

    private DefaultTableModel setTitulosDashboard() {
        dtm = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        dtm.addColumn("Id de Solicitud");
        dtm.addColumn("Folio");
        dtm.addColumn("Nombre del Producto");
        dtm.addColumn("Cantidad Solicitada");
        dtm.addColumn("Estado");
        dtm.addColumn("Prioridad");
        dtm.addColumn("Fecha de solicitado");

        return dtm;
    }

    public DefaultTableModel construirTablaDashboard(int idUsuario, int idRol) {
        Object[] row = new Object[7];
        Connection cnx = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            this.setTitulosDashboard();
            cnx = DbConnection.getConnection();
            if (idRol == 1 || idRol == 2) {
                ps = cnx.prepareStatement(BORROW_ALL);
                rs = ps.executeQuery();
                while (rs.next()) {
                    row[0] = rs.getInt(1);
                    row[1] = rs.getString(2);
                    row[2] = rs.getString(3);
                    row[3] = rs.getInt(4);
                    row[4] = rs.getString(5);
                    row[5] = rs.getString(6);
                    row[6] = rs.getDate(7);
                    dtm.addRow(row);
                }
            } else {
                ps = cnx.prepareStatement(BORROW_FOR_TECH);
                ps.setInt(1, idUsuario);
                rs = ps.executeQuery();
                while (rs.next()) {
                    row[0] = rs.getInt(1);
                    row[1] = rs.getString(2);
                    row[2] = rs.getString(3);
                    row[3] = rs.getInt(4);
                    row[4] = rs.getString(5);
                    row[5] = rs.getString(6);
                    row[6] = rs.getDate(7);
                    dtm.addRow(row);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            try {
                if (ps != null) {
                    ps.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            try {
                if (cnx != null) {
                    cnx.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        return dtm;

    }

}
