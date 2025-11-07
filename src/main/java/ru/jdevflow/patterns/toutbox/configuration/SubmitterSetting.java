package ru.jdevflow.patterns.toutbox.configuration;

public class SubmitterSetting {
    private String name;
    private String flowSettings;

    public SubmitterSetting() {
    }

    public SubmitterSetting(String name, String flowSettings) {
        this.name = name;
        this.flowSettings = flowSettings;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getFlowSettings() {
        return flowSettings;
    }

    public void setFlowSettings(String flowSettings) {
        this.flowSettings = flowSettings;
    }
}
