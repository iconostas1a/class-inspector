package academy.inspector;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class HierarchyBuilder {
    public static Map<String, Object> build(Class<?> clazz) {
        Class<?> root = clazz.getSuperclass();

        var chain = new ArrayList<Class<?>>();
        Class<?> current = clazz;

        while (current != null) {
            chain.add(current);
            if (current == root) break;
            current = current.getSuperclass();
        }
        Collections.reverse(chain);

        Map<String, Object> rootMap = new LinkedHashMap<>();
        Map<String, Object> cursor = rootMap;

        for (Class<?> node : chain) {
            Map<String, Object> children = new LinkedHashMap<>();
            cursor.put(node.getSimpleName(), children);
            cursor = children;
        }
        return rootMap;
    }
}
