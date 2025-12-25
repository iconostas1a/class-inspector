package academy;

import academy.inspector.Analyzer;
import academy.inspector.InspectResult;
import academy.output.JsonOutput;
import academy.output.Output;
import academy.output.TextOutput;
import java.util.IdentityHashMap;

public class ClassInspector {
    public static String inspect(Class<?> clazz, String format) {
        if (clazz == null) {
            throw new IllegalArgumentException("class can't be null");
        }
        if (!"TEXT".equals(format) && !"JSON".equals(format)) {
            throw new IllegalArgumentException("unsupported format: " + format);
        }
        InspectResult inspectResult = Analyzer.analyze(clazz);
        Output formatter = "TEXT".equals(format) ? new TextOutput() : new JsonOutput();

        return formatter.format(inspectResult);
    }

    public static <T> T create(Class<T> clazz) {
        return ObjectGenerator.create(clazz, 0, new IdentityHashMap<>());
    }
}
