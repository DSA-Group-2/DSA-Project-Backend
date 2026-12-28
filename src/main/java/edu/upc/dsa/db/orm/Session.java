package edu.upc.dsa.db.orm;

import java.util.HashMap;
import java.util.List;

public interface Session {
    int save(Object entity);                                           // Crud
    void close();
    Object get(Class theClass, int id);                                 // cRud
    void update(Object object);                                         // crUd
    void delete(Object object);                                         // cruD
    <T> List<T> findAll(Class<T> theClass);                               // cR
    <T> List<T> findAll(Class<T> theClass, HashMap params);
    <T> List<T> query(String query, Class theClass, HashMap params);
}
