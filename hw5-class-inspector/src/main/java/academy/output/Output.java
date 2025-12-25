package academy.output;

import academy.inspector.InspectResult;

public interface Output {
    public String format(InspectResult inspectResult);
}
