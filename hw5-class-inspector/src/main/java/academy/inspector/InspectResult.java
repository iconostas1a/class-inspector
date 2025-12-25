package academy.inspector;

import java.util.List;
import java.util.Map;

public record InspectResult(
        String clazz,
        String superclass,
        List<String> interfaces,
        List<FieldInfo> fields,
        List<MethodInfo> methods,
        List<String> annotations,
        Map<String, Object> hierarchy) {
    public record FieldInfo(String access, String name, String type) {}

    public record MethodInfo(String access, String name, List<String> params, String returnType) {}
}
