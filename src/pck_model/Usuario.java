/*Autores : CAMARGO OROPEZA DIEGO, LICONA IBARRA DIEGO ALEJANDRO Y VILLEGAS TURRUBIARTES MELINNA */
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
    private final String INSERT_USUARIO = "INSERT INTO usuario (id_rol, nombre, correo, contrasena_hash, activo, tarea, fecha_nacimiento) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";

    private final String DELETE_USER = "DELETE FROM usuario WHERE id_usuario = ?";

    public boolean eliminarUsuario(int id_usuario) {
        Connection cnx = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        int res = 0;

        try {
            cnx = DbConnection.getConnection();
            ps = cnx.prepareStatement(DELETE_USER);
            ps.setInt(1, id_usuario);
            res = ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(null, "Este usuario esta siendo referenciado por un prestamo, por favor rectifique", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return res > 0;
    }

    public DefaultTableModel setTitulosUsuariosView() {
        dtm = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        dtm.addColumn("ID");
        dtm.addColumn("Nombre");
        dtm.addColumn("Rol");
        dtm.addColumn("Correo");
        dtm.addColumn("Estado");
        dtm.addColumn("Tarea");
        dtm.addColumn("Fecha de Nacimiento");

        return dtm;
    }

    public DefaultTableModel construirTablaUsuarios() {
        Object[] row = new Object[7];
        Connection cnx = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        String estado;
        try {
            this.setTitulosUsuariosView();
            cnx = DbConnection.getConnection();
            ps = cnx.prepareStatement(SELECT_JOIN_ROL);
            rs = ps.executeQuery();
            while (rs.next()) {
                row[0] = rs.getInt("u.id_usuario");
                row[1] = rs.getString("u.nombre");
                row[2] = rs.getString("rol_nombre");
                row[3] = rs.getString("u.correo");
                if (rs.getBoolean("u.activo") == true) {
                    estado = "Activo";
                } else {
                    estado = "Inactivo";
                }
                row[4] = estado;
                row[5] = rs.getString("u.tarea");
                row[6] = rs.getDate("u.fecha_nacimiento");
                dtm.addRow(row);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return dtm;
    }

    public int insertUsuario(int id_rol, String nombre, String correo, String contrasena_hash, Boolean activo, String tarea, Date fecha_nacimiento) {
        Connection cnx = null;
        PreparedStatement ps = null;
        int res = Integer.MAX_VALUE;

        try {
            cnx = DbConnection.getConnection();
            ps = cnx.prepareStatement(INSERT_USUARIO);
            ps.setInt(1, id_rol);
            ps.setString(2, nombre);
            ps.setString(3, correo);
            ps.setString(4, contrasena_hash);
            ps.setBoolean(5, activo);
            ps.setString(6, tarea);
            ps.setDate(7, fecha_nacimiento);
            res = ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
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

        return res;
    }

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
