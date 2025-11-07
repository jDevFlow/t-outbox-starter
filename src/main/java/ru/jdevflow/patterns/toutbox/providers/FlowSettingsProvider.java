package ru.jdevflow.patterns.toutbox.providers;

import ru.jdevflow.patterns.toutbox.configuration.FlowSettings;

/**
 * Обеспечивает доступ к настройкам отправителей.
 */
public interface FlowSettingsProvider {

    FlowSettings invoke(String flowName);
}
