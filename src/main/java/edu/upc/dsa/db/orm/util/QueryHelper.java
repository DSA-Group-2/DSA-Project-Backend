package edu.upc.dsa.db.orm.util;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class QueryHelper {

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

    public static String createQuerySELECT(Object entity) {
        StringBuffer sb = new StringBuffer();
        sb.append("SELECT * FROM ").append(entity.getClass().getSimpleName().toLowerCase());
        sb.append(" WHERE ID = ?");

        return sb.toString();
    }


    public static String createSelectFindAll(Class theClass, HashMap<String, String> params) {

        Set<Map.Entry<String, String>> set = params.entrySet();

        StringBuffer sb = new StringBuffer("SELECT * FROM "+theClass.getSimpleName().toLowerCase()+" WHERE 1=1");
        for (String key: params.keySet()) {
            sb.append(" AND ").append(key).append("=?");
        }


        return sb.toString();
    }
}
