package ru.jdevflow.patterns.toutbox.providers;

import ru.jdevflow.patterns.toutbox.configuration.FlowSettings;

public interface DefaultFlowSettingsProvider {

    FlowSettings invoke();
}
