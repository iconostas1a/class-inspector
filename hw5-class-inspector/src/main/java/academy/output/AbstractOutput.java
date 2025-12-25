package academy.output;

import academy.inspector.InspectResult;

public abstract class AbstractOutput implements Output {
    @Override
    public abstract String format(InspectResult inspectResult);

    protected static String shortName(String s) {
        if (s == null || s.isEmpty()) {
            return null;
        }
        int index = s.lastIndexOf('.');
        if (index > 0) {
            return s.substring(index + 1);
        } else {
            return s;
        }
    }

    protected static String shortType(String t) {
        if (t == null) return null;
        return t.replace("java.lang.", "").replace("java.util.", "");
    }
}
