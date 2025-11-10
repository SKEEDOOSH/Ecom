package com.gabriel.util;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

public class Transform<V, K> {

    private final Class<K> clazz;

    public Transform(Class<K> clazz) {
        this.clazz = clazz;
    }

    public K transform(V v) {
        if (v == null) return null;

        try {
            K k = clazz.getDeclaredConstructor().newInstance();

            // Collect all getter values from source object
            Method[] sourceMethods = v.getClass().getMethods();
            Map<String, Object> values = new HashMap<>();
            for (Method m : sourceMethods) {
                if (m.getName().startsWith("get") && m.getParameterCount() == 0) {
                    values.put(m.getName(), m.invoke(v));
                }
            }

            // Map to target object's setters
            Method[] targetMethods = clazz.getMethods();
            for (Method m : targetMethods) {
                if (m.getName().startsWith("set") && m.getParameterCount() == 1) {
                    String getterName = "get" + m.getName().substring(3); // setId -> getId
                    Object value = values.get(getterName);

                    // Skip null for primitives to avoid IllegalArgumentException
                    if (value == null && m.getParameterTypes()[0].isPrimitive()) {
                        continue;
                    }

                    m.invoke(k, value);
                }
            }

            return k;

        } catch (NoSuchMethodException | InstantiationException | IllegalAccessException | InvocationTargetException e) {
            e.printStackTrace();
            return null;
        }
    }
}
