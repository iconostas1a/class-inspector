package academy.inspector;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class Analyzer {
    public static InspectResult analyze(Class<?> clazz) {
        String className = clazz.getName();
        Class<?> superclass = clazz.getSuperclass();

        String superclassName = superclass == null ? null : superclass.getName();

        List<String> interfaces = Arrays.stream(clazz.getInterfaces())
                .map(Class::getName)
                .sorted()
                .collect(Collectors.toList());

        List<InspectResult.FieldInfo> fields = Arrays.stream(clazz.getDeclaredFields())
                .filter(f -> {
                    int m = f.getModifiers();
                    return !(Modifier.isStatic(m) || Modifier.isFinal(m));
                })
                .sorted(Comparator.comparing(Field::getName))
                .map(f -> new InspectResult.FieldInfo(
                        accessOf(f.getModifiers()), f.getName(), typeName(f.getGenericType())))
                .collect(Collectors.toList());

        List<InspectResult.MethodInfo> methods = Arrays.stream(clazz.getDeclaredMethods())
                .sorted(Comparator.comparing(Method::getName).thenComparingInt(Method::getParameterCount))
                .map(m -> new InspectResult.MethodInfo(
                        accessOf(m.getModifiers()),
                        m.getName(),
                        Arrays.stream(m.getGenericParameterTypes())
                                .map(Analyzer::typeName)
                                .collect(Collectors.toList()),
                        typeName(m.getGenericReturnType())))
                .collect(Collectors.toList());

        List<String> annotations = Arrays.stream(clazz.getAnnotations())
                .map(Analyzer::annotationName)
                .sorted()
                .collect(Collectors.toList());

        Map<String, Object> hierarchy = HierarchyBuilder.build(clazz);

        return new InspectResult(className, superclassName, interfaces, fields, methods, annotations, hierarchy);
    }

    private static String accessOf(int modifier) {
        if (Modifier.isPublic(modifier)) return "public";
        if (Modifier.isProtected(modifier)) return "protected";
        if (Modifier.isPrivate(modifier)) return "private";
        return "package-private";
    }

    private static String typeName(Type t) {
        if (t instanceof Class<?> c) return c.getSimpleName();

        return t.getTypeName().replace("java.lang.", "").replace("java.util.", "");
    }

    private static String annotationName(Annotation a) {
        return "@" + a.annotationType().getSimpleName();
    }
}
