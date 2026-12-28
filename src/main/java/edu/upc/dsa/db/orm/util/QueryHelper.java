package edu.upc.dsa.db.orm.util;

import java.util.Map;

public class QueryHelper {

    private QueryHelper(){}

    public static String createQueryINSERT(Object entity) {

        StringBuilder sb = new StringBuilder("INSERT INTO ");
        sb.append(entity.getClass().getSimpleName().toLowerCase()).append(" ");
        sb.append("(");

        String [] fields = edu.upc.dsa.db.orm.util.ObjectHelper.getFields(entity);

        boolean first = true;
        for (String field: fields) {

            if (!field.equals("id"))
            {
                if (!first)
                {
                    sb.append(", ");
                }
                sb.append(field);
                first = false;
            }
        }
        sb.append(") VALUES (?");
        first = true;
        for (String field: fields) {
            if (!field.equals("id"))
            {
                if (!first)
                {
                    sb.append(", ?");

                }
                first = false;
            }
        }
        sb.append(")");
        // INSERT INTO User (lastName, firstName, address, city) VALUES (?, ?, ?, ?)
        return sb.toString();
    }

    public static String createQuerySELECT(Class<?> theClass) {
        StringBuffer sb = new StringBuffer();
        sb.append("SELECT * FROM ").append(theClass.getSimpleName().toLowerCase());
        sb.append(" WHERE ID = ?");

        return sb.toString();
    }


    public static String createSelectFindAll(Class theClass, Map<String, String> params) {

        StringBuffer sb = new StringBuffer("SELECT * FROM "+theClass.getSimpleName().toLowerCase()+" WHERE 1=1");
        for (String key: params.keySet()) {
            sb.append(" AND ").append(key).append("=?");
        }


        return sb.toString();
    }

    public static String createQueryUPDATE(Object entity)
    {
        StringBuilder sb = new StringBuilder();
        sb.append("UPDATE ").append(entity.getClass().getSimpleName().toLowerCase()).append(" SET ");

        boolean first = true;
        for (String field : ObjectHelper.getFields(entity)) {
            if (!field.equals("id")) {
                if (!first) {
                    sb.append(", ");
                }
                sb.append(field).append("=?");
                first = false;
            }
        }
        sb.append(" WHERE id=?");
        return sb.toString();
    }
    public static String createQueryDELETE(Object entity)
    {
        StringBuffer sb = new StringBuffer();
        sb.append("DELETE FROM ").append(entity.getClass().getSimpleName().toLowerCase());
        sb.append(" WHERE ID = ?");

        return sb.toString();
    }
}
