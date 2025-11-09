/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pck_model;

import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import pck_connection.DbConnection;

/**
 *
 * @author dieca
 */
public class Producto {

    private static final int UMBRAL_BAJO_STOCK = 2;
    private DefaultTableModel dtm;
    private static final String SELECT_JOIN_TIPO
            = "SELECT p.id_producto, p.sku, p.nombre, p.descripcion, p.tipo, p.marca, "
            + "       p.id_categoria, COALESCE(c.nombre,'') AS categoria_nombre, "
            + "       p.u_medida, p.codigo_barras, p.stock, p.ubicacion, p.activo, "
            + "       p.fecha_creacion, p.fecha_edicion "
            + "FROM producto p "
            + "LEFT JOIN categoria c ON c.id_categoria = p.id_categoria ";

    private String INSERT = "INSERT INTO producto "
            + "(sku, nombre, descripcion, tipo, marca, id_categoria, u_medida, "
            + " codigo_barras, stock, ubicacion, activo, fecha_creacion) "
            + "VALUES (?,?,?,?,?,?,?,?,?,?,?,NOW())";

    private final String GET_CATEGORIAS = "SELECT nombre FROM categoria";

    private String SELECT_BY;

    public int insertarProducto(String sku, String nombre, String descripcion, String tipo, String marca, String categoria, String u_medida, String codigo_barras, int stock,
            String ubicacion, Boolean activo) {

        String getIdCategoria = "SELECT id_categoria FROM categoria WHERE nombre = ?";
        
        int id_categoria = 0;
        Connection cnx = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        int res = 0;
        try {
            cnx = DbConnection.getConnection();
            ps = cnx.prepareStatement(getIdCategoria);
            ps.setString(1, categoria);
            rs = ps.executeQuery();
            if (rs.next()) {
                id_categoria = rs.getInt("id_categoria");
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
        try {
            cnx = DbConnection.getConnection();
            ps = cnx.prepareStatement(INSERT);

            ps.setString(1, sku);
            ps.setString(2, nombre);
            ps.setString(3, descripcion);
            ps.setString(4, tipo);
            ps.setString(5, marca);
            ps.setInt(6, id_categoria);
            ps.setString(7, u_medida);
            ps.setString(8, codigo_barras);
            ps.setInt(9, stock);
            ps.setString(10, ubicacion);
            ps.setBoolean(11, activo);

            res = ps.executeUpdate();

        } catch (SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(null, "SKU o código de barras duplicado, rectifique", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return res;

    }

    public ArrayList<String> getCategorias() {

        ArrayList<String> categorias = new ArrayList<String>();
        Connection cnx = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            cnx = DbConnection.getConnection();
            ps = cnx.prepareStatement(GET_CATEGORIAS);
            rs = ps.executeQuery();
            while (rs.next()) {
                categorias.add(rs.getString("nombre"));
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

        return categorias;

    }

    public int getCuentaGlobal(int op) {
        final String COUNT_ALL = "SELECT COUNT(*) FROM producto";
        final String COUNT_LOW = "SELECT COUNT(*) FROM producto WHERE stock>0 AND stock<=?";
        final String COUNT_UNAVAILABLE = "SELECT COUNT(*) FROM producto WHERE stock <=0";

        Connection cnx = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        switch (op) {
            case 1 -> {
                try {
                    cnx = DbConnection.getConnection();
                    ps = cnx.prepareStatement(COUNT_ALL);
                    rs = ps.executeQuery();
                    return rs.next() ? rs.getInt(1) : 0;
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
            }
            case 2 -> {
                try {
                    cnx = DbConnection.getConnection();
                    ps = cnx.prepareStatement(COUNT_LOW);
                    ps.setInt(1, UMBRAL_BAJO_STOCK);
                    rs = ps.executeQuery();
                    return rs.next() ? rs.getInt(1) : 0;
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
            }
            case 3 -> {
                try {
                    cnx = DbConnection.getConnection();
                    ps = cnx.prepareStatement(COUNT_UNAVAILABLE);
                    rs = ps.executeQuery();
                    return rs.next() ? rs.getInt(1) : 0;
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
            }
            default -> {
                JOptionPane.showMessageDialog(null, "Por alguna razón se triggereó el default -_-", "Encontraste un bug", JOptionPane.WARNING_MESSAGE);
            }
        }
        return Integer.MAX_VALUE;

    }

    public DefaultTableModel setTitulosForInventario() {
        dtm = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        dtm.addColumn("ID");
        dtm.addColumn("SKU");
        dtm.addColumn("Barcode");
        dtm.addColumn("Nombre");
        dtm.addColumn("Tipo");
        dtm.addColumn("Marca");
        dtm.addColumn("Categoria");
        dtm.addColumn("Stock");
        dtm.addColumn("Ubicación");

        return dtm;
    }

    public DefaultTableModel construirTablaForInventario() {
        Object[] row = new Object[9];
        Connection cnx = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            this.setTitulosForInventario();
            cnx = DbConnection.getConnection();
            ps = cnx.prepareStatement(SELECT_JOIN_TIPO);
            rs = ps.executeQuery();

            while (rs.next()) {
                //ID
                row[0] = rs.getInt(1);
                //SKU
                row[1] = rs.getString(2);
                //CODIGO DE BARRAS
                row[2] = rs.getString(10);
                //NOMBRE
                row[3] = rs.getString(3);
                //TIPO
                row[4] = rs.getString(5);
                //MARCA
                row[5] = rs.getString(6);
                //CATEGORIA
                row[6] = rs.getString(8);
                //STOCK
                row[7] = rs.getInt(11);
                //UBICACION
                row[8] = rs.getString(12);
                dtm.addRow(row);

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

    public DefaultTableModel ordenarPorCriterio(int criterio, String parametro) {
        Object[] row = new Object[9];
        Connection cnx = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        if (criterio == 0) {
            SELECT_BY = SELECT_JOIN_TIPO + " WHERE p.id_producto = ?";
        } else if (criterio == 1) {
            SELECT_BY = SELECT_JOIN_TIPO + " WHERE p.nombre "
                    + " LIKE '" + parametro + "%'";

        } else if (criterio == 2) {
            SELECT_BY = SELECT_JOIN_TIPO + " WHERE p.sku = ?";
        } else {
            SELECT_BY = SELECT_JOIN_TIPO;
        }

        try {
            this.setTitulosForInventario();
            cnx = DbConnection.getConnection();
            ps = cnx.prepareStatement(SELECT_BY);

            switch (criterio) {
                case 0 -> {
                    ps.setInt(1, Integer.parseInt(parametro));
                }

                case 2 -> {
                    ps.setString(1, parametro);
                }
            }

            rs = ps.executeQuery();
            while (rs.next()) {
                //ID
                row[0] = rs.getInt(1);
                //SKU
                row[1] = rs.getString(2);
                //CODIGO DE BARRAS
                row[2] = rs.getString(10);
                //NOMBRE
                row[3] = rs.getString(3);
                //TIPO
                row[4] = rs.getString(5);
                //MARCA
                row[5] = rs.getString(6);
                //CATEGORIA
                row[6] = rs.getString(8);
                //STOCK
                row[7] = rs.getInt(11);
                //UBICACION
                row[8] = rs.getString(12);
                dtm.addRow(row);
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

    public DefaultTableModel ordenarPorTipo(int criterio) {

        String buildStatement = "";
        Object[] row = new Object[9];
        Connection cnx = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        switch (criterio) {
            case 1 -> {
                buildStatement = " WHERE p.tipo = 'MATERIAL'";
            }
            case 2 -> {
                buildStatement = " WHERE p.tipo = 'HERRAMIENTA'";
            }
            case 3 -> {
                buildStatement = " WHERE p.tipo = 'DISPOSITIVO'";
            }
        }

        SELECT_BY = SELECT_JOIN_TIPO + buildStatement;

        try {
            if (criterio == 0) {
                SELECT_BY = SELECT_JOIN_TIPO;
            }
            this.setTitulosForInventario();
            cnx = DbConnection.getConnection();
            ps = cnx.prepareStatement(SELECT_BY);

            rs = ps.executeQuery();
            while (rs.next()) {
                //ID
                row[0] = rs.getInt(1);
                //SKU
                row[1] = rs.getString(2);
                //CODIGO DE BARRAS
                row[2] = rs.getString(10);
                //NOMBRE
                row[3] = rs.getString(3);
                //TIPO
                row[4] = rs.getString(5);
                //MARCA
                row[5] = rs.getString(6);
                //CATEGORIA
                row[6] = rs.getString(8);
                //STOCK
                row[7] = rs.getInt(11);
                //UBICACION
                row[8] = rs.getString(12);
                dtm.addRow(row);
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
