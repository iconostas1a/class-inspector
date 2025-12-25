package academy.output;

import academy.inspector.InspectResult;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JsonOutput extends AbstractOutput {
    private static final ObjectMapper MAPPER = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    List<String> interfaces;
    List<Map<String, Object>> fields;
    List<Map<String, Object>> methods;

    public JsonOutput() {
        interfaces = new ArrayList<>();
        fields = new ArrayList<>();
        methods = new ArrayList<>();
    }

    @Override
    public String format(InspectResult inspectResult) {
        try {
            Map<String, Object> root = new LinkedHashMap<>();
            root.put("class", shortName(inspectResult.clazz()));
            root.put("superclass", inspectResult.superclass() == null ? null : shortName(inspectResult.superclass()));
            for (String i : inspectResult.interfaces()) {
                interfaces.add(shortName(i));
            }
            root.put("interfaces", interfaces);

            for (var field : inspectResult.fields()) {
                Map<String, Object> f = new LinkedHashMap<>();
                f.put("access", field.access());
                f.put("name", field.name());
                f.put("type", shortType(field.type()));
                fields.add(f);
            }
            root.put("fields", fields);
            for (var m : inspectResult.methods()) {
                Map<String, Object> elems = new LinkedHashMap<>();
                elems.put("access", m.access());
                elems.put("name", m.name());
                List<String> params = new ArrayList<>();
                for (String p : m.params()) params.add(shortType(p));
                elems.put("params", params);

                elems.put("returnType", shortType(m.returnType()));
                methods.add(elems);
            }

            root.put("methods", methods);

            root.put("annotations", inspectResult.annotations());
            root.put("hierarchy", inspectResult.hierarchy());
            return MAPPER.writeValueAsString(root);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("failed to serialize json", e);
        }
    }
}
