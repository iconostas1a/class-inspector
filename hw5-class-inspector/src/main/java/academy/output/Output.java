package academy.output;

import academy.inspector.InspectResult;

public interface Output {
    String format(InspectResult inspectResult);
}
