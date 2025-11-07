package ru.jdevflow.patterns.toutbox.configuration;

import java.util.Map;

public class FlowSettings{
    private String name;
    private int maxCountAttempt;
    private Map<Integer, Integer> nextAttemptTimes;

    public FlowSettings(String name, int maxCountAttempt, Map<Integer, Integer> nextAttemptTimes) {
        this.name = name;
        this.maxCountAttempt = maxCountAttempt;
        this.nextAttemptTimes = nextAttemptTimes;
    }

    public FlowSettings() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getMaxCountAttempt() {
        return maxCountAttempt;
    }

    public void setMaxCountAttempt(int maxCountAttempt) {
        this.maxCountAttempt = maxCountAttempt;
    }

    public Map<Integer, Integer> getNextAttemptTimes() {
        return nextAttemptTimes;
    }

    public void setNextAttemptTimes(Map<Integer, Integer> nextAttemptTimes) {
        this.nextAttemptTimes = nextAttemptTimes;
    }
}
