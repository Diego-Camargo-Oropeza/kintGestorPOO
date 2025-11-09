package pck_model;

import java.sql.*;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import pck_connection.DbConnection;

public class Usuario {

    private DefaultTableModel dtm;

    private final String SELECT_USUARIO = "SELECT * FROM usuario";
    private final String SELECT_JOIN_ROL = "SELECT u.id_usuario, u.id_rol, u.nombre, u.correo, u.contrasena_hash, "
            + "u.activo, u.tarea, u.fecha_nacimiento, r.nombre AS rol_nombre "
            + " FROM usuario u INNER JOIN rol r ON r.id_rol = u.id_rol ";

    public ArrayList<Object> getUserDataById(int id_usuario) {
        final String GET_DATA = SELECT_JOIN_ROL + " WHERE id_usuario = ?";

        Connection cnx = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        ArrayList<Object> dataList = new ArrayList<Object>();

        try {
            cnx = DbConnection.getConnection();
            ps = cnx.prepareStatement(GET_DATA);
            ps.setInt(1, id_usuario);
            rs = ps.executeQuery();

            if (rs.next()) {
                //0
                dataList.add(rs.getInt("u.id_usuario"));
                //1
                dataList.add(rs.getInt("u.id_rol"));
                //2
                dataList.add(rs.getString("u.nombre"));
                //3
                dataList.add(rs.getString("u.correo"));
                //4
                dataList.add(rs.getString("u.contrasena_hash"));
                //5
                dataList.add(rs.getBoolean("u.activo"));
                //6
                dataList.add(rs.getString("u.tarea"));
                //7
                dataList.add(rs.getDate("u.fecha_nacimiento"));
                //8 (nombre del rol)
                dataList.add(rs.getString("rol_nombre"));

                return dataList;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return dataList;

    }

    public int getIdUsuario(String correo) {
        final String GET_NOMBRE = "SELECT id_usuario FROM usuario WHERE correo = ?";

        Connection cnx = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            cnx = DbConnection.getConnection();
            ps = cnx.prepareStatement(GET_NOMBRE);
            ps.setString(1, correo);
            rs = ps.executeQuery();
            if (rs.next()) {
                int id = rs.getInt("id_usuario");
                return id;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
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

        return -1;
    }

    public String validarLogin(String correo, String plainPass) {

        final String LOGIN = "SELECT nombre, contrasena_hash"
                + " FROM usuario"
                + " WHERE correo = ? AND activo = 1";

        Connection cnx = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            cnx = DbConnection.getConnection();
            ps = cnx.prepareStatement(LOGIN);
            ps.setString(1, correo);
            rs = ps.executeQuery();

            if (rs.next()) {
                String hashDB = rs.getString("contrasena_hash");
                String nombreUsuario = rs.getString("nombre");
                String hashIngresado = pck_security.HashUtil.sha256Hex(plainPass);

                //Comparamos hash del formulario al de la bd
                if (hashIngresado.equalsIgnoreCase(hashDB)) {
                    return nombreUsuario;
                } else {
                    //Contraseña incorrecta
                    return null;
                }

                //No encontrado    
            } else {
                return null;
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

        return null;

    }

}
