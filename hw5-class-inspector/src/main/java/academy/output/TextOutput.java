package academy.output;

import academy.inspector.InspectResult;
import java.util.List;
import java.util.Map;

public class TextOutput extends AbstractOutput {
    @Override
    public String format(InspectResult inspectResult) {
        StringBuilder sb = new StringBuilder();
        sb.append("Class: ").append(shortName(inspectResult.clazz())).append("\n");
        sb.append("Superclass: ").append(shortName(inspectResult.superclass())).append("\n");
        sb.append("Interfaces:\n");
        for (String i : inspectResult.interfaces()) {
            sb.append("  - ").append(shortName(i)).append("\n");
        }

        sb.append("Fields:\n");
        for (var f : inspectResult.fields()) {
            sb.append("  - ")
                    .append(f.access())
                    .append(" ")
                    .append(f.name())
                    .append(" (")
                    .append(shortType(f.type()))
                    .append(")\n");
        }

        sb.append("Methods:\n");
        for (var m : inspectResult.methods()) {
            sb.append("  - ")
                    .append(m.access())
                    .append(" ")
                    .append(m.name())
                    .append("(")
                    .append(joinTypes(m.params()))
                    .append(") : ")
                    .append(shortType(m.returnType()))
                    .append("\n");
        }
        sb.append("Annotations:\n");
        for (String a : inspectResult.annotations()) {
            sb.append("  - ").append(a).append("\n");
        }

        sb.append("Hierarchy:\n");
        formatHierarchy(sb, inspectResult.hierarchy(), 0);

        return sb.toString();
    }

    private void formatHierarchy(StringBuilder sb, Map<String, Object> node, int depth) {
        for (var entry : node.entrySet()) {
            for (int i = 0; i < depth; i++) {
                sb.append("  ");
            }
            sb.append(entry.getKey()).append('\n');

            var next = (Map<String, Object>) entry.getValue();
            formatHierarchy(sb, next, depth + 1);
        }
    }

    private static String joinTypes(List<String> types) {
        if (types == null || types.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < types.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(shortType(types.get(i)));
        }
        return sb.toString();
    }
}
