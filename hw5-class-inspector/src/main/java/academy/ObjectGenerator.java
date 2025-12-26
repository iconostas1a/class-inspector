package academy;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Date;
import java.util.Deque;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Random;
import java.util.Set;

public class ObjectGenerator {
    private static final Random RANDOM = new Random();
    private static final int MAX_DEPTH = 3;

    private static final int MAX_COLLECTION_SIZE = 10;

    @SuppressWarnings("unchecked")
    public static <T> T create(Class<T> clazz, int depth, IdentityHashMap<Object, Boolean> seen) {
        if (depth > MAX_DEPTH) {
            return null;
        }
        Object simpleValue = simpleValue(clazz);
        if (simpleValue != null) {
            return (T) simpleValue;
        }
        if (clazz.isEnum()) {
            Object[] enumValues = clazz.getEnumConstants();
            return enumValues.length == 0 ? null : (T) enumValues[RANDOM.nextInt(enumValues.length)];
        }
        if (clazz.isArray()) {
            Class<?> component = clazz.getComponentType();
            int n = 1 + RANDOM.nextInt(MAX_COLLECTION_SIZE);
            Object arr = Array.newInstance(component, n);
            for (int i = 0; i < n; i++) {
                Array.set(arr, i, create(component, depth + 1, seen));
            }
            return (T) arr;
        }
        if (Collection.class.isAssignableFrom(clazz)) {
            return (T) defaultCollection(clazz);
        }
        if (Map.class.isAssignableFrom(clazz)) {
            return (T) defaultMap(clazz);
        }
        T object = createObject(clazz, depth, seen);
        if (object == null) {
            return null;
        }
        if (seen.put(object, Boolean.TRUE) != null) {
            return object;
        }
        fillClassFields(object, clazz, depth, seen);
        return object;
    }

    private static <T> T createObject(Class<T> clazz, int depth, IdentityHashMap<Object, Boolean> seen) {
        Constructor<?> noArgConstructor = Arrays.stream(clazz.getDeclaredConstructors())
                .filter(c -> c.getParameterCount() == 0)
                .findFirst()
                .orElse(null);
        if (noArgConstructor != null) {
            try {
                noArgConstructor.setAccessible(true);
                @SuppressWarnings("unchecked")
                T obj = (T) noArgConstructor.newInstance();
                return obj;
            } catch (ReflectiveOperationException | SecurityException e) {
                return null;
            }
        }

        Constructor<?>[] constructors = clazz.getDeclaredConstructors();
        if (constructors.length == 0) return null;

        Constructor<?> minArgs = Arrays.stream(constructors)
                .min(Comparator.comparingInt(Constructor::getParameterCount))
                .orElse(null);
        if (minArgs == null) return null;

        try {
            minArgs.setAccessible(true);

            Type[] paramTypes = minArgs.getGenericParameterTypes();
            Object[] args = new Object[paramTypes.length];
            for (int i = 0; i < paramTypes.length; i++) {
                args[i] = valueForType(paramTypes[i], depth + 1, seen);
            }

            @SuppressWarnings("unchecked")
            T obj = (T) minArgs.newInstance(args);
            return obj;
        } catch (ReflectiveOperationException | SecurityException | IllegalArgumentException e) {
            return null;
        }
    }

    private static Object valueForType(Type paramType, int depth, IdentityHashMap<Object, Boolean> seen) {
        if (depth > MAX_DEPTH) {
            return null;
        }
        if (paramType instanceof Class<?> c) {
            if (Collection.class.isAssignableFrom(c)) {
                return defaultCollection(c);
            }
            if (Map.class.isAssignableFrom(c)) {
                return defaultMap(c);
            }
            return create(c, depth, seen);
        }
        if (paramType instanceof ParameterizedType parameterizedType) {
            Type raw = parameterizedType.getRawType();
            if (raw instanceof Class<?> rawClass) {
                if (rawClass == Optional.class) {
                    Type inner = parameterizedType.getActualTypeArguments()[0];
                    return Optional.ofNullable(valueForType(inner, depth + 1, seen));
                }
                if (Collection.class.isAssignableFrom(rawClass)) {
                    Collection<Object> collection = defaultCollection(rawClass);
                    Type inner = parameterizedType.getActualTypeArguments()[0];
                    int n = 1 + RANDOM.nextInt(MAX_COLLECTION_SIZE);
                    for (int i = 0; i < n; i++) {
                        collection.add(valueForType(inner, depth + 1, seen));
                    }
                    return collection;
                }
                if (Map.class.isAssignableFrom(rawClass)) {
                    Map<Object, Object> map = defaultMap(rawClass);
                    Type keyType = parameterizedType.getActualTypeArguments()[0];
                    Type valueType = parameterizedType.getActualTypeArguments()[1];
                    int n = 1 + RANDOM.nextInt(MAX_COLLECTION_SIZE);
                    for (int i = 0; i < n; i++) {
                        map.put(valueForType(keyType, depth + 1, seen), valueForType(valueType, depth + 1, seen));
                    }
                    return map;
                }

                return create(rawClass, depth, seen);
            }
        }
        if (paramType instanceof GenericArrayType genericArrayType) {
            Type comp = genericArrayType.getGenericComponentType();
            int n = 1 + RANDOM.nextInt(MAX_COLLECTION_SIZE);
            Object[] arr = new Object[n];
            for (int i = 0; i < n; i++) {
                arr[i] = valueForType(comp, depth + 1, seen);
            }
            return arr;
        }
        return null;
    }

    private static void fillClassFields(Object obj, Class<?> clazz, int depth, IdentityHashMap<Object, Boolean> seen) {
        Class<?> current = clazz;
        while (current != null && current != Object.class) {
            for (Field field : current.getDeclaredFields()) {
                int modifiers = field.getModifiers();
                if (Modifier.isStatic(modifiers) || Modifier.isFinal(modifiers)) continue;
                try {
                    field.setAccessible(true);
                    Object v = valueForType(field.getGenericType(), depth + 1, seen);
                    field.set(obj, v);
                } catch (Exception ignored) {
                }
            }
            current = current.getSuperclass();
        }
    }

    private static Object simpleValue(Class<?> c) {
        if (c == String.class) {
            return "string" + RANDOM.nextInt();
        }
        if (c == Integer.class || c == int.class) {
            return RANDOM.nextInt();
        }
        if (c == Boolean.class || c == boolean.class) {
            return RANDOM.nextBoolean();
        }
        if (c == Double.class || c == double.class) {
            return RANDOM.nextDouble();
        }
        if (c == Float.class || c == float.class) {
            return RANDOM.nextFloat();
        }
        if (c == Long.class || c == long.class) {
            return RANDOM.nextLong();
        }
        if (c == Character.class || c == char.class) {
            return (char) ('a' + RANDOM.nextInt(26));
        }
        if (c == Short.class || c == short.class) {
            return (short) RANDOM.nextInt(Short.MAX_VALUE + 1);
        }
        if (c == Byte.class || c == byte.class) {
            return (byte) RANDOM.nextInt(256);
        }
        if (c == Date.class) return new Date(System.currentTimeMillis() - RANDOM.nextInt(1_000_000_000));
        if (c == LocalDate.class) return LocalDate.now().minusDays(RANDOM.nextInt(3650));
        if (c == LocalDateTime.class) return LocalDateTime.now().minusHours(RANDOM.nextInt(24 * 365));

        return null;
    }

    @SuppressWarnings("unchecked")
    private static Collection<Object> defaultCollection(Class<?> c) {
        if (List.class.isAssignableFrom(c) || c == Collection.class) {
            return new ArrayList<>();
        }
        if (Set.class.isAssignableFrom(c)) {
            return new HashSet<>();
        }
        if (Queue.class.isAssignableFrom(c) || Deque.class.isAssignableFrom(c)) {
            return new ArrayDeque<>();
        }
        try {
            return (Collection<Object>) c.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<Object, Object> defaultMap(Class<?> c) {
        if (c == Map.class) return new LinkedHashMap<>();

        try {
            return (Map<Object, Object>) c.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            return new LinkedHashMap<>();
        }
    }
}
