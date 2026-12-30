package edu.upc.dsa.db.orm;

import edu.upc.dsa.db.orm.util.ObjectHelper;
import edu.upc.dsa.db.orm.util.QueryHelper;


import java.lang.reflect.InvocationTargetException;
import java.sql.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;


public class SessionImpl implements Session {
    private final Connection conn;

    public SessionImpl(Connection conn) {
        this.conn = conn;
    }

    public int save(Object entity) {


        // INSERT INTO Partida () ()
        String insertQuery = QueryHelper.createQueryINSERT(entity);
        // INSERT INTO User (lastName, firstName, address, city) VALUES (?, ?, ?,?)


        PreparedStatement pstm;

        try {
            pstm = conn.prepareStatement(insertQuery, Statement.RETURN_GENERATED_KEYS);
            int i = 1;

            for (String field : ObjectHelper.getFields(entity)) {
                if (!QueryHelper.isGeneratedId(entity.getClass(), field))
                {
                    pstm.setObject(i++, ObjectHelper.getter(entity, field));

                }
            }

            pstm.executeUpdate();

            ResultSet res = pstm.getGeneratedKeys();

            if (res.next())
            {
                return res.getInt(1);
            }
        }
        catch (SQLException | IllegalAccessException | NoSuchFieldException e)
        {
            throw new RuntimeException(e);
        }

        return 0;
    }

    public void close() {
        try {
            if (conn != null && !conn.isClosed()) conn.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    public Object get(Class theClass, int id) {
        try
        {
            String sql = adaptPlayerIdColumn(QueryHelper.createQuerySELECT(theClass), theClass);

            Object o = theClass.newInstance();

            PreparedStatement ptsm = conn.prepareStatement(sql);
            ptsm.setInt(1, id);

            ResultSet res = ptsm.executeQuery();

            if (!res.next()) {
                return null;
            }

            ResultSetMetaData rsmd = res.getMetaData();
            int numColumns = rsmd.getColumnCount();
            for (int i = 1; i <= numColumns; i++) {
                String key = rsmd.getColumnLabel(i);
                Object value = res.getObject(i);
                ObjectHelper.setter(o, key, value);
            }


            return o;
        }
        catch (SQLException | InstantiationException | IllegalAccessException e)
        {
            throw new RuntimeException(e);
        }

    }

    public void update(Object object) {
        if (object == null) {
            return;
        }

        try {
            String sql = adaptPlayerIdColumn(QueryHelper.createQueryUPDATE(object), object.getClass());
            PreparedStatement pstm = conn.prepareStatement(sql);
            if (object.getClass().getSimpleName().equalsIgnoreCase("Inventario")) {
                edu.upc.dsa.db.orm.model.Inventario row = (edu.upc.dsa.db.orm.model.Inventario) object;
                pstm.setInt(1, row.getCantidad());
                pstm.setInt(2, row.getId_jugador());
                pstm.setString(3, row.getId_producto());
                pstm.executeUpdate();
                return;
            }
            int i = 1;
            for (String field : ObjectHelper.getFields(object)) {
                if (!QueryHelper.isPrimaryKey(object.getClass(), field)) {
                    pstm.setObject(i++, ObjectHelper.getter(object, field));
                }
            }
            String idGetter = object.getClass().getSimpleName().equalsIgnoreCase("Productos")
                    ? "getId_producto" : "getId";
            pstm.setObject(i, object.getClass().getMethod(idGetter).invoke(object));
            pstm.executeUpdate();
        } catch (SQLException | IllegalAccessException | NoSuchFieldException | NoSuchMethodException |
                 InvocationTargetException e) {
            throw new RuntimeException(e);
        }
    }
    public void delete(Object object) {

        if (object == null) {
            return;
        }

        try {
            String sql = adaptPlayerIdColumn(QueryHelper.createQueryDELETE(object), object.getClass());

            PreparedStatement ptsm = conn.prepareStatement(sql);
            if (object.getClass().getSimpleName().equalsIgnoreCase("Inventario")) {
                edu.upc.dsa.db.orm.model.Inventario row = (edu.upc.dsa.db.orm.model.Inventario) object;
                ptsm.setInt(1, row.getId_jugador());
                ptsm.setString(2, row.getId_producto());
                ptsm.executeUpdate();
                return;
            }
            String idGetter = object.getClass().getSimpleName().equalsIgnoreCase("Productos")
                    ? "getId_producto" : "getId";
            ptsm.setObject(1, object.getClass().getMethod(idGetter).invoke(object));

            ptsm.executeUpdate();
        }
        catch (SQLException | IllegalAccessException | NoSuchMethodException |
               InvocationTargetException e)
        {
            throw new RuntimeException(e);
        }
    }

    public <T> List<T> findAll(Class<T> theClass) {
        return findAll(theClass, new HashMap());
    }

    public <T> List<T> findAll(Class<T> theClass, HashMap params) {
        List<T> results = new java.util.ArrayList<>();

        try {
            String theQuery = QueryHelper.createSelectFindAll(theClass, params);
            PreparedStatement pstm = conn.prepareStatement(theQuery);
            int i = 1;
            for (Object value : params.values()) {
                pstm.setObject(i++, value);
            }

            ResultSet rs = pstm.executeQuery();
            ResultSetMetaData rsmd = rs.getMetaData();
            int numColumns = rsmd.getColumnCount();
            while (rs.next()) {
                T entity = theClass.newInstance();
                for (int column = 1; column <= numColumns; column++) {
                    ObjectHelper.setter(entity, rsmd.getColumnLabel(column), rs.getObject(column));
                }
                results.add(entity);
            }
        }
        catch (SQLException | InstantiationException | IllegalAccessException e)
        {
            throw new RuntimeException(e);
        }

        return results;
    }
    public <T>  List<T> query(String query, Class theClass, HashMap params) {
        return Collections.emptyList();
    }

    private String adaptPlayerIdColumn(String sql, Class<?> entityClass) throws SQLException {
        if (!entityClass.getSimpleName().equalsIgnoreCase("Jugadores") || conn == null) return sql;
        String playerIdColumn = "id_jugador";
        boolean hasExpectedColumn = false;
        boolean hasLegacyIdColumn = false;
        DatabaseMetaData metadata = conn.getMetaData();
        try (ResultSet columns = metadata.getColumns(conn.getCatalog(), null,
                entityClass.getSimpleName().toLowerCase(), null)) {
            while (columns.next()) {
                String name = columns.getString("COLUMN_NAME");
                if (name.equalsIgnoreCase("id_jugador")) hasExpectedColumn = true;
                if (name.equalsIgnoreCase("id")) {
                    playerIdColumn = name;
                    hasLegacyIdColumn = true;
                }
            }
        }
        if (!hasExpectedColumn && !hasLegacyIdColumn) return sql;
        if (hasExpectedColumn) playerIdColumn = "id_jugador";
        return sql.replaceAll("(?i)\\bid_jugador\\b", playerIdColumn);
    }
}
