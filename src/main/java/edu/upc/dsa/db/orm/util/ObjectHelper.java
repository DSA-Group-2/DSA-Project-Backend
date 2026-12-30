package edu.upc.dsa.db.orm.util;


import java.lang.reflect.Field;

public class ObjectHelper {
    private ObjectHelper() {
        /* This utility class should not be instantiated */
    }

    public static String[] getFields(Object entity) {

        Class<?> theClass = entity.getClass();

        Field[] fields = theClass.getDeclaredFields();

        String[] sFields = new String[fields.length];
        int i=0;

        for (Field f: fields) sFields[i++]=f.getName();

        return sFields;

    }


    public static void setter(Object object, String property, Object value) {
        try {
            if (object.getClass().getSimpleName().equalsIgnoreCase("Jugadores")
                    && property.equalsIgnoreCase("id")) {
                property = "ID";
            }
            Field field;
            try {
                field = object.getClass().getDeclaredField(property);
            } catch (NoSuchFieldException ignored) {
                field = null;
                for (Field candidate : object.getClass().getDeclaredFields()) {
                    if (candidate.getName().equalsIgnoreCase(property)) {
                        field = candidate;
                        break;
                    }
                }
                if (field == null) {
                    throw new NoSuchFieldException(property);
                }
            }
            field.setAccessible(true);
            if (value == null || field.getType().isInstance(value)) {
                field.set(object, value);
            } else if (field.getType() == int.class || field.getType() == Integer.class) {
                field.set(object, ((Number) value).intValue());
            } else if (field.getType() == double.class || field.getType() == Double.class) {
                field.set(object, ((Number) value).doubleValue());
            } else if (field.getType() == long.class || field.getType() == Long.class) {
                field.set(object, ((Number) value).longValue());
            } else if (field.getType() == float.class || field.getType() == Float.class) {
                field.set(object, ((Number) value).floatValue());
            } else if (field.getType() == String.class) {
                field.set(object, value.toString());
            } else {
                throw new IllegalArgumentException("Unsupported value for field " + property);
            }
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    public static Object getter(Object object, String property) throws NoSuchFieldException, IllegalAccessException {
        Field field = object.getClass().getDeclaredField(property);
        field.setAccessible(true);
        return field.get(object);
    }
}
