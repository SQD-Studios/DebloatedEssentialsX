package com.earth2me.essentials.utils;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.Keyed;
import org.bukkit.Registry;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public final class RegistryUtil {
    private static final Table<Class<?>, String, Object> registryCache = HashBasedTable.create();

    private RegistryUtil() {
    }

    public static <T> Object[] values(Class<T> registry) {
        if (registry.getEnumConstants() != null) {
            return registry.getEnumConstants();
        }

        //noinspection unchecked
        final T[] values = (T[]) registryCache.get(registry, "$values");
        if (values != null) {
            return values;
        }

        final List<T> set = new ArrayList<>();

        for (final Field field : registry.getDeclaredFields()) {
            try {
                final Object value = field.get(null);
                if (value != null && registry.isAssignableFrom(value.getClass())) {
                    //noinspection unchecked
                    set.add((T) value);
                }
            } catch (NullPointerException | IllegalAccessException ignored) {
            }
        }

        //noinspection unchecked
        final T[] array = (T[]) new Object[set.size()];
        for (int i = 0; i < set.size(); i++) {
            array[i] = set.get(i);
        }
        registryCache.put(registry, "$values", array);

        return array;
    }

    public static <T> T valueOf(Class<T> registry, String... names) {
        for (final String name : names) {
            //noinspection unchecked
            T value = (T) registryCache.get(registry, name);
            if (value != null) {
                return value;
            }

            try {
                //noinspection unchecked
                value = (T) registry.getDeclaredField(name).get(null);
                if (value != null) {
                    registryCache.put(registry, name, value);
                    return value;
                }
            } catch (NoSuchFieldException | IllegalAccessException ignored) {
            }
        }
        return null;
    }

    public static Object get(final String registryKey, final Object key) {
        return invokeRegistryMethod(registryKey, "get", key);
    }

    public static Object getKey(final String registryKey, final Object value) {
        return invokeRegistryMethod(registryKey, "getKey", value);
    }

    private static Object invokeRegistryMethod(final String registryKey, final String methodName, final Object argument) {
        try {
            final Object registry = getRegistry(registryKey);
            Method matchingMethod = null;
            for (final Method method : registry.getClass().getMethods()) {
                if (method.getName().equals(methodName) && method.getParameterCount() == 1 && method.getParameterTypes()[0].isInstance(argument)) {
                    if (matchingMethod == null || matchingMethod.getParameterTypes()[0].isAssignableFrom(method.getParameterTypes()[0])) {
                        matchingMethod = method;
                    }
                }
            }
            if (matchingMethod == null) {
                throw new NoSuchMethodException(methodName);
            }
            return matchingMethod.invoke(registry, argument);
        } catch (final ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to access registry " + registryKey, e);
        }
    }

    private static Object getRegistry(final String registryKey) throws ReflectiveOperationException {
        try {
            Object key = RegistryKey.class.getField(registryKey).get(null);
            RegistryAccess registryAccess = RegistryAccess.registryAccess();
            return registryAccess.getRegistry((RegistryKey) key);
        } catch (final NoSuchFieldException ignored) {
            return Registry.class.getField(registryKey).get(null);
        }
    }
}
