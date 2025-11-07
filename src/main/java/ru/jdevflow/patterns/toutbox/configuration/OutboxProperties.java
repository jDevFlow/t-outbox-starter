package ru.jdevflow.patterns.toutbox.configuration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "outbox")
public class OutboxProperties {


    private static final String DEFAULT_NAME_FLOW_SETTING = "default";
    private boolean defaultSubmitterEnabled;
    private boolean defaultWithError;
    private List<SubmitterSetting> submitters = new ArrayList<>();
    private Map<String, FlowSettings> flowSettings = new HashMap<>();

    public FlowSettings getDefaultFlowSettings() {
        return flowSettings.get(DEFAULT_NAME_FLOW_SETTING);
    }

    public boolean isDefaultSubmitterEnabled() {
        return defaultSubmitterEnabled;
    }
    public void setDefaultSubmitterEnabled(boolean defaultSubmitterEnabled) {
        this.defaultSubmitterEnabled = defaultSubmitterEnabled;
    }

    public boolean isDefaultWithError() {
        return defaultWithError;
    }

    public void setDefaultWithError(boolean defaultWithError) {
        this.defaultWithError = defaultWithError;
    }

    public List<SubmitterSetting> getSubmitters() {
        return submitters;
    }

    public void setSubmitters(List<SubmitterSetting> submitters) {
        this.submitters = submitters;
    }

    public Map<String, FlowSettings> getFlowSettings() {
        return this.flowSettings;
    }

    public void setFlowSettings(Map<String, FlowSettings> flowSettings) {
        this.flowSettings = flowSettings;
    }
}
